package net.gobies.apothecary.mixin;

import net.gobies.apothecary.recipe.ABrewing;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BrewingRecipeRegistry.class, remap = false)
public abstract class BrewingRecipeRegistryMixin {

    @Inject(
            method = "getOutput",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void redirectOutput(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack output = ABrewing.INSTANCE.getOutput(input, ingredient);
        if (!output.isEmpty()) {
            cir.setReturnValue(output);
        }
    }

    @Inject(
            method = "getOutput",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void overrideOutput(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack fallback = cir.getReturnValue();
        if (!fallback.isEmpty() && ABrewing.isPotionOverridden(input, fallback)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(
            method = "isValidInput",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void redirectInput(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ABrewing.INSTANCE.isInput(stack)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "isValidIngredient",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void redirectIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ABrewing.INSTANCE.isIngredient(stack)) {
            cir.setReturnValue(true);
        }
    }
}