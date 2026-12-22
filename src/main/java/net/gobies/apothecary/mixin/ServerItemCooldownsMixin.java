package net.gobies.apothecary.mixin;

import net.gobies.apothecary.init.AAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Objects;

@Mixin(ServerItemCooldowns.class)
public abstract class ServerItemCooldownsMixin extends ItemCooldowns {

    @Shadow
    @Final
    private ServerPlayer player;

    @Override
    public void addCooldown(@NotNull Item item, int ticks) {
        ItemStack stack = this.player.getMainHandItem().is(item) ? this.player.getMainHandItem() : this.player.getOffhandItem();
        boolean hasAttribute = stack.is(item) && stack.getAttributeModifiers().modifiers().stream().anyMatch(entry -> Objects.equals(entry.attribute(), AAttributes.DRAW_SPEED));
        if (item instanceof ProjectileWeaponItem || hasAttribute) {
            double drawSpeed = AAttributes.getDrawSpeedValue(this.player);
            double defaultValue = AAttributes.DRAW_SPEED.get().getDefaultValue();

            if (drawSpeed > 0 && drawSpeed != defaultValue) {
                ticks = Math.max(1, (int) Math.round(ticks / drawSpeed));
            }
        }

        super.addCooldown(item, ticks);
    }
}