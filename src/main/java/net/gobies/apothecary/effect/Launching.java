package net.gobies.apothecary.effect;

import net.gobies.apothecary.config.CommonConfig;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class Launching extends InstantenousMobEffect {
    public Launching(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        launchUpward(entity, amplifier);
        return true;
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, @NotNull LivingEntity target, int amplifier, double health) {
        launchUpward(target, amplifier);
    }

    private void launchUpward(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide() || entity.isPassenger()) return;

        double blocks = CommonConfig.LAUNCHING_DISTANCE.get() * (amplifier + 1);
        double resistance = Math.min(0.5, entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) * 0.5);
        double velocity = Math.sqrt(0.16 * blocks) * (1.0 - resistance);

        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x, Math.max(motion.y, velocity), motion.z);
        entity.hurtMarked = true;
    }
}