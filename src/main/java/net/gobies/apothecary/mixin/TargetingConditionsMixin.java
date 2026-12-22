package net.gobies.apothecary.mixin;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensing;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TargetingConditions.class)
public abstract class TargetingConditionsMixin {

    @Redirect(
            method = "test",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/sensing/Sensing;hasLineOfSight(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean viewThroughBlocks(Sensing sensing, Entity target) {
        if (target instanceof LivingEntity living && living.hasEffect(MobEffects.GLOWING)) {
            return true;
        }
        return sensing.hasLineOfSight(target);
    }
}