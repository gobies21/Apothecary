package net.gobies.apothecary.effect;

import com.mojang.blaze3d.platform.NativeImage;
import net.gobies.apothecary.compat.OreCompat;
import net.gobies.apothecary.config.CommonConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FastColor;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Vector3f;

import java.util.*;
import java.util.stream.Collectors;

public class Spelunker extends MobEffect {
    public Spelunker(MobEffectCategory category, int color) {
        super(category, color);
    }

    public record OutlineEdge(float x1, float y1, float z1, float x2, float y2, float z2, int color) {}
    public static final List<OutlineEdge> GLOWING_EDGES = new ArrayList<>();
    public static boolean DIRTY_BUFFER = false;
    private static final Direction[] Y_DIRECTIONS = {Direction.DOWN, Direction.UP};
    private static final Direction[] Z_DIRECTIONS = {Direction.NORTH, Direction.SOUTH};
    private static final Direction[] X_DIRECTIONS = {Direction.WEST, Direction.EAST};
    private static final TagKey<Block> FORGE_ORES_TAG = BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores"));

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        if (livingEntity.level() instanceof ClientLevel level && livingEntity instanceof Player player) {
            int radius = Math.min(24, CommonConfig.SPELUNKER_RADIUS.get() * (amplifier + 1));
            detectOres(player, level, livingEntity.blockPosition(), radius);
        }
        return true;
    }

    private void detectOres(Player player, ClientLevel level, BlockPos center, int radius) {
        GLOWING_EDGES.clear();
        DIRTY_BUFFER = true;
        if (player.isCrouching() || radius <= 0) return;

        Map<BlockPos, Integer> ores = new HashMap<>();
        BlockPos min = center.offset(-radius, -radius, -radius);
        BlockPos max = center.offset(radius, radius, radius);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;

            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            boolean isOre = state.is(FORGE_ORES_TAG) || OreCompat.isModdedOre(state.getBlock()) || CommonConfig.SPELUNKER_ORE_LIST.get().contains(key.toString());
            if (isOre) {
                ores.put(pos.immutable(), getOreColor(state));
            }
        }

        ores.forEach((pos, color) -> {
            for (Direction y : Y_DIRECTIONS) {
                for (Direction z : Z_DIRECTIONS) mergeEdge(ores, pos, color, Direction.EAST, y, z);
                for (Direction x : X_DIRECTIONS) mergeEdge(ores, pos, color, Direction.SOUTH, y, x);
            }
            for (Direction z : Z_DIRECTIONS) {
                for (Direction x : X_DIRECTIONS) mergeEdge(ores, pos, color, Direction.UP, z, x);
            }
        });
    }

    private void mergeEdge(Map<BlockPos, Integer> ores, BlockPos pos, int color, Direction axis, Direction sideA, Direction sideB) {
        if (!isExposed(ores, pos, color, sideA, sideB)) return;
        if (isExposed(ores, pos.relative(axis.getOpposite()), color, sideA, sideB)) return;

        int length = 1;
        while (isExposed(ores, pos.relative(axis, length), color, sideA, sideB)) {
            length++;
        }

        float x1 = pos.getX() + Math.max(0, sideA.getStepX() + sideB.getStepX());
        float y1 = pos.getY() + Math.max(0, sideA.getStepY() + sideB.getStepY());
        float z1 = pos.getZ() + Math.max(0, sideA.getStepZ() + sideB.getStepZ());

        float x2 = x1 + axis.getStepX() * length;
        float y2 = y1 + axis.getStepY() * length;
        float z2 = z1 + axis.getStepZ() * length;

        GLOWING_EDGES.add(new OutlineEdge(x1, y1, z1, x2, y2, z2, color));
    }

    private boolean isExposed(Map<BlockPos, Integer> ores, BlockPos pos, int color, Direction sideA, Direction sideB) {
        if (!hasMatching(ores, pos, color)) return false;

        boolean hasA = hasMatching(ores, pos.relative(sideA), color);
        boolean hasB = hasMatching(ores, pos.relative(sideB), color);

        if (hasA != hasB) return false;
        return !hasA || !hasMatching(ores, pos.relative(sideA).relative(sideB), color);
    }

    private boolean hasMatching(Map<BlockPos, Integer> ores, BlockPos pos, int color) {
        return Objects.equals(ores.get(pos), color);
    }

    private int getOreColor(BlockState state) {
        NativeImage image = Minecraft.getInstance().getBlockRenderer().getBlockModel(state).getParticleIcon(ModelData.EMPTY).contents().getOriginalImage();

        int[] pixels = image.getPixelsRGBA();
        int count = 0, totalRed = 0, totalGreen = 0, totalBlue = 0;

        for (int pixel : pixels) {
            if (FastColor.ABGR32.alpha(pixel) > 128) {
                count++;
                totalRed += FastColor.ABGR32.red(pixel);
                totalGreen += FastColor.ABGR32.green(pixel);
                totalBlue += FastColor.ABGR32.blue(pixel);
            }
        }

        if (count == 0) return 0xFFFF00;

        int avgRed = totalRed / count;
        int avgGreen = totalGreen / count;
        int avgBlue = totalBlue / count;

        int bestColor = 0xFFFF00;
        int bestScore = -1;

        for (int pixel : pixels) {
            if (FastColor.ABGR32.alpha(pixel) <= 128) continue;

            int r = FastColor.ABGR32.red(pixel);
            int g = FastColor.ABGR32.green(pixel);
            int b = FastColor.ABGR32.blue(pixel);

            int saturation = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
            int contrast = Math.abs(r - avgRed) + Math.abs(g - avgGreen) + Math.abs(b - avgBlue);
            int score = saturation * 4 + contrast;

            if (score > bestScore) {
                bestScore = score;
                bestColor = FastColor.ARGB32.color(255, r, g, b);
            }
        }

        return bestColor;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}