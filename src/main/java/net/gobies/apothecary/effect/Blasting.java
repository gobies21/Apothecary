package net.gobies.apothecary.effect;

import net.gobies.apothecary.config.CommonConfig;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class Blasting extends InstantenousMobEffect {
    public Blasting(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        explode(null, entity, amplifier);
        return true;
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, @NotNull LivingEntity target, int amplifier, double health) {
        explode(indirectSource != null ? indirectSource : source, target, amplifier);
    }

    private void explode(@Nullable Entity source, LivingEntity target, int amplifier) {
        explode(target.level(), source, new Vec3(target.getX(), target.getY(0.5), target.getZ()), amplifier);
    }

    public static void explode(Level level, @Nullable Entity source, Vec3 pos, int amplifier) {
        if (level.isClientSide()) return;

        double power = 0.75F + (CommonConfig.BLASTING_POWER.get() * amplifier);
        level.explode(null, level.damageSources().explosion(source, source), null, pos.x, pos.y, pos.z, (float) power, CommonConfig.BLASTING_FIRE.get(), Level.ExplosionInteraction.NONE);
    }
}