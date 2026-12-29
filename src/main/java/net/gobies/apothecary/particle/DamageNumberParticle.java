package net.gobies.apothecary.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.gobies.apothecary.config.ClientConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

public class DamageNumberParticle extends Particle {
    private String damage;
    private int damageColor;
    private @Nullable String expression;
    private int expressionColor = 0xFFAA00;
    private final int entityId;
    private final int typeId;
    private final double targetX;
    private double targetY;
    private final double targetZ;
    private static @Nullable DamageNumberParticle last;

    public DamageNumberParticle(ClientLevel level, double x, double y, double z, double damage, int entityId, int typeId) {
        super(level, x, y, z);
        this.entityId = entityId;
        this.typeId = typeId;
        this.lifetime = 17;
        this.gravity = 1.35F;
        this.friction = 0.85F;

        this.targetX = x + (this.random.nextDouble() - 0.5) * 0.5;
        this.targetY = y + 1.0 + this.random.nextDouble() * 0.2;
        this.targetZ = z + (this.random.nextDouble() - 0.5) * 0.5;
        this.setPos(this.targetX, this.targetY, this.targetZ);
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        this.yd = 0.32 + this.random.nextDouble() * 0.05;

        String name = null;
        if (typeId >= 0) {
            Registry<DamageType> registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
            ResourceLocation key = registry.getKey(Objects.requireNonNull(registry.byId(typeId)));
            if (key != null) name = key.toString();
        }

        this.damage = formatAmount(damage);
        this.damageColor = getColor(typeId, name);
        this.expression = getExpression(damage, typeId, name);

        last = this;
    }

    @Override
    public void render(@NotNull VertexConsumer consumer, @NotNull Camera camera, float partialTick) {
        float progress = (this.age + partialTick) / this.lifetime;
        float baseSize = 0.040F * ClientConfig.DAMAGE_NUMBER_SIZE.get().floatValue();

        Vec3 cameraPos = camera.getPosition();
        Vec3 anchor = new Vec3(
                Mth.lerp(partialTick, this.xo, this.x),
                Mth.lerp(partialTick, this.yo, this.y),
                Mth.lerp(partialTick, this.zo, this.z)
        );
        Vec3 renderPos = anchor.add(cameraPos.subtract(anchor).normalize().scale(0.9));

        PoseStack pose = new PoseStack();
        pose.translate(renderPos.x - cameraPos.x, renderPos.y - cameraPos.y, renderPos.z - cameraPos.z);
        pose.mulPose(camera.rotation());

        float damagePop = progress < 0.2F ? Mth.lerp(progress / 0.2F, 1.55F, 1.0F) : 1.0F;
        float damageFade = 1.0F - progress * progress;
        float damageScale = baseSize * damagePop * damageFade;
        int damageAlpha = Math.max(4, (int) (damageFade * 255.0F));

        pose.pushPose();
        pose.scale(damageScale, -damageScale, damageScale);
        drawText(pose, this.damage, 0.0F, this.damageColor, damageAlpha);
        pose.popPose();

        if (this.expression != null && progress < 0.75F) {
            float wordProgress = progress / 0.75F;
            float wordPop = wordProgress < 0.15F ? Mth.lerp(wordProgress / 0.15F, 1.7F, 1.15F) : 1.15F;
            float wordFade = 1.0F - wordProgress * wordProgress;
            float wordScale = baseSize * wordPop * wordFade;
            int wordAlpha = Math.max(4, (int) (wordFade * 255.0F));

            pose.pushPose();
            pose.scale(wordScale, -wordScale, wordScale);
            drawText(pose, this.expression, -11.0F, this.expressionColor, wordAlpha);
            pose.popPose();
        }

        Minecraft.getInstance().renderBuffers().bufferSource().endBatch();
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            if (last == this) last = null;
            this.remove();
            return;
        }

        this.yd -= 0.04 * this.gravity;
        this.targetY += this.yd;
        this.yd *= this.friction;
        this.setPos(this.targetX, this.targetY, this.targetZ);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    private static void drawText(PoseStack pose, String line, float y, int rgb, int alpha) {
        int textColor = FastColor.ARGB32.multiply(FastColor.ARGB32.color(alpha, 255, 255, 255), 0xFF000000 | rgb);

        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        Matrix4f matrix = pose.last().pose();
        float x = -mc.font.width(line) / 2.0F;

        mc.font.drawInBatch(line, x, y, textColor, true, matrix, buffer, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    private static int getColor(int typeId, @Nullable String name) {
        if (typeId <= -3) return (-typeId - 3) & 0xFFFFFF;

        String hex;
        if (typeId == -1) {
            hex = ClientConfig.HEAL_COLOR.get();
        } else if (typeId == -2) {
            hex = ClientConfig.CRIT_COLOR.get();
        } else {
            List<String> colors = getValues(ClientConfig.DAMAGE_TYPE_COLORS.get(), name);
            hex = colors.isEmpty() ? ClientConfig.DAMAGE_COLOR.get() : colors.getFirst();
        }

        try {
            return Integer.parseInt(hex.replace("#", ""), 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xFF5555;
        }
    }

    private @Nullable String getExpression(double damage, int typeId, @Nullable String name) {
        if (typeId == -1 || typeId <= -3 || !ClientConfig.ENABLE_DAMAGE_EXPRESSIONS.get()) return null;

        double amount = getDisplayAmount(damage);
        double minPercent = ClientConfig.EXPRESSION_DAMAGE_PERCENT.get();
        if (minPercent > 0.0 && this.level.getEntity(this.entityId) instanceof LivingEntity target) {
            if (amount < target.getMaxHealth() * minPercent) return null;
        }

        if (typeId == -2) return pickRandom(ClientConfig.CRIT_EXPRESSIONS.get());

        if (name != null) {
            for (String entry : ClientConfig.DAMAGE_TYPE_EXPRESSIONS.get()) {
                if (!entry.startsWith(name + "=")) continue;

                String string = entry.substring(name.length() + 1);
                int hash = string.lastIndexOf('#');
                if (hash != -1) {
                    try {
                        this.expressionColor = Integer.parseInt(string.substring(hash + 1).trim(), 16) & 0xFFFFFF;
                    } catch (NumberFormatException ignored) {}
                    string = string.substring(0, hash);
                }

                List<String> words = new ArrayList<>();
                for (String part : string.split(",")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) words.add(trimmed);
                }
                return pickRandom(words);
            }
        }

        return pickRandom(ClientConfig.DAMAGE_EXPRESSIONS.get());
    }

    private @Nullable String pickRandom(List<? extends String> options) {
        return options.isEmpty() ? null : options.get(this.random.nextInt(options.size()));
    }

    public static boolean merge(int entityId, float damage, int typeId) {
        if (last == null || last.age > 1 || last.entityId != entityId) return false;
        if ((last.typeId == -1) != (typeId == -1)) return false;

        double totalDamage = Double.parseDouble(last.damage) + Math.abs(damage);
        last.damage = last.formatAmount(totalDamage);

        boolean isCrit = typeId == -2 || last.typeId == -2;
        if (isCrit) {
            last.damageColor = getColor(-2, null);
            if (last.expression == null) {
                last.expression = last.getExpression(totalDamage, -2, null);
                last.expressionColor = 0xFFAA00;
            }
        } else {
            String name = null;
            if (typeId >= 0) {
                Registry<DamageType> registry = last.level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
                ResourceLocation key = registry.getKey(Objects.requireNonNull(registry.byId(typeId)));
                if (key != null) name = key.toString();
            }
            if (getColor(typeId, name) == getColor(0, null)) last.damageColor = getColor(0, null);
            if (last.expression == null) last.expression = last.getExpression(totalDamage, typeId, name);
        }

        return true;
    }

    private static List<String> getValues(List<? extends String> entries, @Nullable String type) {
        if (type == null) return List.of();
        String prefix = type + "=";
        List<String> results = new ArrayList<>();

        for (String entry : entries) {
            if (!entry.startsWith(prefix)) continue;
            for (String part : entry.substring(prefix.length()).split(",")) {
                String value = part.trim();
                if (!value.isEmpty()) results.add(value);
            }
        }
        return results;
    }

    private double getDisplayAmount(double value) {
        double max = 999999.0;
        if (ClientConfig.CAP_DAMAGE.get() && this.level.getEntity(this.entityId) instanceof LivingEntity target && target.getHealth() > 0.0F) {
            max = Math.max(1.0, Math.min(max, target.getHealth() + target.getAbsorptionAmount()));
        }
        return Mth.clamp(Math.abs(value), 1.0, max);
    }

    private String formatAmount(double value) {
        double amount = getDisplayAmount(value);
        try {
            return new DecimalFormat(ClientConfig.DECIMAL_FORMAT.get(), DecimalFormatSymbols.getInstance(Locale.ROOT)).format(amount);
        } catch (IllegalArgumentException e) {
            return String.valueOf(Math.round(amount));
        }
    }
}