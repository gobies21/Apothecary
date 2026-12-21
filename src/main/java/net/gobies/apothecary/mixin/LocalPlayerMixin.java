package net.gobies.apothecary.mixin;

import com.mojang.authlib.GameProfile;
import net.gobies.apothecary.init.AEffects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
    public LocalPlayerMixin(ClientLevel level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public void turn(double yRot, double xRot) {
        MobEffectInstance confusion = this.getEffect(AEffects.Confusion.get());
        if (confusion != null && confusion.getAmplifier() >= 1) {
            super.turn(-yRot, -xRot);
        } else {
            super.turn(yRot, xRot);
        }
    }
}