package net.gobies.apothecary.recipe;

import net.gobies.apothecary.init.ARecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public record ABrewingRecipe(ResourceLocation id, Ingredient input, NonNullList<Ingredient> ingredients, ItemStack output, List<ABrewingRecipe> variants) implements Recipe<Container> {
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
            Potion outPotion = PotionUtils.getPotion(result);
            if (outPotion != Potions.EMPTY) {
                return PotionUtils.setPotion(new ItemStack(baseStack.getItem()), outPotion);
            }
            return PotionUtils.setPotion(result, PotionUtils.getPotion(baseStack));
        }
        return result;
    }

    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        if (ingredients.isEmpty() || !input.test(container.getItem(0))) return false;

        List<ItemStack> inputs = new ArrayList<>();
        for (int slot = 1; slot < container.getContainerSize(); slot++) {
            if (!container.getItem(slot).isEmpty()) inputs.add(container.getItem(slot));
        }
        return RecipeMatcher.findMatches(inputs, ingredients) != null;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess access) {
        return assembleOutput(container.getItem(0));
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess access) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) { return true; }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() { return ingredients; }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public @NotNull ResourceLocation getId() { return id; }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() { return ARecipes.BREWING_SERIALIZER.get(); }

    @Override
    public @NotNull RecipeType<?> getType() { return ARecipes.BREWING_TYPE.get(); }
}