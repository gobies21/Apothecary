package net.gobies.apothecary.effect;

import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class Teleportation extends InstantenousMobEffect {
    public Teleportation(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        teleportRandomly(entity, amplifier);
        return true;
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, @NotNull LivingEntity target, int amplifier, double health) {
        teleportRandomly(target, amplifier);
    }

    private void teleportRandomly(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel serverLevel) || entity.isPassenger()) return;

        double radius = CommonConfig.TELEPORTATION_RADIUS.get() * (amplifier + 1);
        double minDistance = (radius * 0.25) * (radius * 0.25);
        int minY = serverLevel.getMinBuildHeight() + 2;
        int maxBuildY = serverLevel.getMaxBuildHeight() - 3;

        RandomSource random = entity.getRandom();
        Vec3 origin = entity.position().add(0.0, 0.5, 0.0);

        for (int attempt = 0; attempt < 32; attempt++) {
            double dx = (random.nextDouble() - 0.5) * 2.0 * radius;
            double dz = (random.nextDouble() - 0.5) * 2.0 * radius;
            if (minDistance > dx * dx + dz * dz) continue;

            int blockX = Mth.floor(entity.getX() + dx);
            int blockZ = Mth.floor(entity.getZ() + dz);
            if (!serverLevel.isLoaded(new BlockPos(blockX, minY, blockZ))) continue;

            int surfaceY = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ);
            int maxY = Math.min(maxBuildY, Math.max(surfaceY, entity.getBlockY() + 32));
            if (minY >= maxY) continue;

            double targetX = blockX + 0.5;
            double targetY = Mth.nextInt(random, minY, maxY);
            double targetZ = blockZ + 0.5;

            if (entity.randomTeleport(targetX, targetY, targetZ, false)) {
                Vec3 destination = entity.position().add(0.0, 0.5, 0.0);
                AUtils.spawnPortalParticles(serverLevel, origin);
                AUtils.spawnPortalParticles(serverLevel, destination);

                serverLevel.playSound(null, destination.x, destination.y, destination.z, SoundEvents.CHORUS_FRUIT_TELEPORT, entity.getSoundSource(), 1.0F, 1.0F);
                entity.resetFallDistance();
                return;
            }
        }
    }
}