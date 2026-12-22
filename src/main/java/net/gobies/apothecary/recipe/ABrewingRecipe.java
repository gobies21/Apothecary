package net.gobies.apothecary.recipe;

import net.gobies.apothecary.init.ARecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record ABrewingRecipe(ResourceLocation id, Ingredient input, NonNullList<Ingredient> ingredients, ItemStack output, List<ABrewingRecipe> variants) implements Recipe<RecipeInput> {
    public List<ABrewingRecipe> expandSteps() {
        if (variants.isEmpty()) return List.of(this);
        List<ABrewingRecipe> steps = new ArrayList<>(variants.size() + 1);
        steps.add(this);
        steps.addAll(variants);
        return steps;
    }

    public ItemStack assembleOutput(ItemStack baseStack) {
        ItemStack result = output.copy();
        if (baseStack.getItem() instanceof PotionItem && result.getItem() instanceof PotionItem) {
            PotionContents outContents = result.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (outContents.potion().isPresent()) {
                return PotionContents.createItemStack(baseStack.getItem(), outContents.potion().get());
            }
            PotionContents baseContents = baseStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (baseContents.potion().isPresent()) {
                return PotionContents.createItemStack(result.getItem(), baseContents.potion().get());
            }
        }
        return result;
    }

    @Override
    public boolean matches(@NotNull RecipeInput container, @NotNull Level level) {
        if (ingredients.isEmpty() || !input.test(container.getItem(0))) return false;

        List<ItemStack> inputs = new ArrayList<>();
        for (int slot = 1; slot < container.size(); slot++) {
            if (!container.getItem(slot).isEmpty()) inputs.add(container.getItem(slot));
        }
        RecipeMatcher.findMatches(inputs, ingredients);
        return true;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull RecipeInput container, @NotNull HolderLookup.Provider access) {
        return assembleOutput(container.getItem(0));
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull HolderLookup.Provider access) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) { return true; }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() { return ingredients; }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() { return ARecipes.BREWING_SERIALIZER.get(); }

    @Override
    public @NotNull RecipeType<?> getType() { return ARecipes.BREWING_TYPE.get(); }
}