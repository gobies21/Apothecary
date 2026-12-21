package net.gobies.apothecary.mixin;

import net.gobies.apothecary.config.CommonConfig;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(
            method = "getNightVisionScale",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void fadeNightVision(LivingEntity entity, float partialTick, CallbackInfoReturnable<Float> cir) {
        MobEffectInstance nightVision = entity.getEffect(MobEffects.NIGHT_VISION);
        if (nightVision == null || !CommonConfig.NIGHT_VISION_FADE.get()) {
            return;
        }

        if (nightVision.isInfiniteDuration() || nightVision.getDuration() >= 100) {
            cir.setReturnValue(1.0F);
        } else {
            float remaining = nightVision.getDuration() - partialTick;
            cir.setReturnValue(Math.max(0.0F, remaining / 100.0F));
        }
    }
}