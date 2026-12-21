package net.gobies.apothecary.mixin;

import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.init.AAttributes;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, priority = 1500)
public abstract class LivingEntityMixin {

    @Inject(
            method = "createLivingAttributes",
            at = @At("RETURN")
    )
    private static void addAttributes(final CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue()
                .add(AAttributes.DAMAGE_RESISTANCE.get())
                .add(AAttributes.MAGIC_SHIELDING.get())
                .add(AAttributes.DAMAGE_MULTIPLIER.get())
                .add(AAttributes.JUMP_HEIGHT.get())
                .add(AAttributes.MAGIC_DAMAGE.get())
                .add(AAttributes.PROJECTILE_DAMAGE.get())
                .add(AAttributes.PROJECTILE_VELOCITY.get())
                .add(AAttributes.DRAW_SPEED.get());
    }

    @Redirect(
            method = "getDamageAfterMagicAbsorb",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"
            )
    )
    private boolean redirectResistance(LivingEntity instance, MobEffect effect) {
        if (effect == MobEffects.DAMAGE_RESISTANCE) {
            return false;
        }
        return instance.hasEffect(effect);
    }

    @Redirect(
            method = "getJumpBoostPower",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z"
            )
    )
    private boolean redirectJumpBoost(LivingEntity instance, MobEffect effect) {
        if (effect == MobEffects.JUMP) {
            return false;
        }
        return instance.hasEffect(effect);
    }

    @Inject(
            method = "getVisibilityPercent",
            at = @At("RETURN"),
            cancellable = true
    )
    private void modifyVisibility(Entity lookingEntity, CallbackInfoReturnable<Double> cir) {
        LivingEntity target = (LivingEntity) (Object) this;
        double visibility = cir.getReturnValue();

        MobEffectInstance glowing = target.getEffect(MobEffects.GLOWING);
        if (glowing != null) {
            visibility *= 1.0 + (0.25 * (glowing.getAmplifier() + 1));
        }

        if (lookingEntity instanceof LivingEntity livingEntity) {
            MobEffectInstance blindness = livingEntity.getEffect(MobEffects.BLINDNESS);
            if (blindness != null && CommonConfig.BLINDNESS_SCALE.get()) {
                double viewRange = AUtils.getViewRange(blindness);
                if (livingEntity.distanceToSqr(target) > viewRange * viewRange) {
                    cir.setReturnValue(0.0);
                    return;
                }

                AttributeInstance followRange = livingEntity.getAttribute(Attributes.FOLLOW_RANGE);
                if (followRange != null && followRange.getValue() > 0) {
                    visibility *= viewRange / followRange.getValue();
                }
            }
            MobEffectInstance darkness = livingEntity.getEffect(MobEffects.DARKNESS);
            if (darkness != null) {
                visibility *= 0.5 / (darkness.getAmplifier() + 1);
            }
        }

        cir.setReturnValue(visibility);
    }

    @Inject(
            method = "travel",
            at = @At("HEAD")
    )
    private void speedFall(Vec3 travelVector, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.hasEffect(MobEffects.SLOW_FALLING) || !entity.isCrouching() || entity.onGround() || !CommonConfig.SLOW_FALLING_SPEED_FALL.get()) return;
        if (entity.isInWater() || entity.isInLava() || entity.onClimbable()) return;

        Vec3 motion = entity.getDeltaMovement();
        if (motion.y < 0) {
            entity.setDeltaMovement(motion.x, Math.max(-0.90, motion.y - 0.06), motion.z);
        }
    }
}