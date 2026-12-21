package net.gobies.apothecary.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


public class Lightning extends InstantenousMobEffect {
    public Lightning(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        summonLightning(entity.level(), entity.position(), amplifier);
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity pSource, @Nullable Entity pIndirectSource, @NotNull LivingEntity entity, int pAmplifier, double pHealth) {
        summonLightning(entity.level(), entity.position(), pAmplifier);
    }

    public static void summonLightning(Level level, Vec3 pos, int amplifier) {
        if (level.isClientSide()) return;
        BlockPos blockPos = BlockPos.containing(pos);
        LightningBolt lightningBolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
        lightningBolt.setDamage(lightningBolt.getDamage() * (amplifier + 1));
        lightningBolt.setPos(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5);
        level.addFreshEntity(lightningBolt);
    }
}