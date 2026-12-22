package net.gobies.apothecary.mixin;

import net.gobies.apothecary.recipe.ABrewing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {

    @Inject(
            method = "mix",
            at = @At("HEAD"),
            cancellable = true
    )
    private void redirectOutput(ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack output = ABrewing.INSTANCE.getOutput(input, ingredient);
        if (!output.isEmpty()) {
            cir.setReturnValue(output);
        }
    }

    @Inject(
            method = "mix",
            at = @At("RETURN"),
            cancellable = true
    )
    private void overrideOutput(ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack fallback = cir.getReturnValue();
        if (!fallback.isEmpty() && ABrewing.isPotionOverridden(input, fallback)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(
            method = "isInput",
            at = @At("HEAD"),
            cancellable = true
    )
    private void redirectInput(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ABrewing.INSTANCE.isInput(stack)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "isIngredient",
            at = @At("HEAD"),
            cancellable = true
    )
    private void redirectIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ABrewing.INSTANCE.isIngredient(stack)) {
            cir.setReturnValue(true);
        }
    }
}