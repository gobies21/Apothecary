package net.gobies.apothecary.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.init.ARecipes;
import net.gobies.apothecary.recipe.ABrewing;
import net.gobies.apothecary.recipe.ABrewingRecipe;
import net.gobies.apothecary.recipe.PotionIngredient;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SuppressWarnings("unused")
@JeiPlugin
public class ApothecaryJeiPlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        List<IJeiBrewingRecipe> jeiRecipes = new ArrayList<>();

        for (RecipeHolder<ABrewingRecipe> holder : level.getRecipeManager().getAllRecipesFor(ARecipes.BREWING_TYPE.get())) {
            for (ABrewingRecipe recipe : holder.value().expandSteps()) {
                addRecipeEntries(factory, jeiRecipes, recipe, holder.id());
            }
        }

        registration.addRecipes(RecipeTypes.BREWING, jeiRecipes);
    }

    private static void addRecipeEntries(IVanillaRecipeFactory factory, List<IJeiBrewingRecipe> out, ABrewingRecipe recipe, ResourceLocation recipeId) {
        if (recipe.getIngredients().size() != 1) return;

        ItemStack result = recipe.output();
        Holder<Potion> outputPotion = result.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().orElse(null);
        if (outputPotion != null && AUtils.isPotionDisabled(outputPotion.value())) return;

        List<ItemStack> ingredients = List.of(recipe.getIngredients().getFirst().getItems());
        if (ingredients.isEmpty()) return;

        ICustomIngredient customInput = recipe.input().getCustomIngredient();

        if (!(customInput instanceof PotionIngredient) && outputPotion == null && result.getItem() instanceof PotionItem outBottle) {
            for (Item inBottle : getMatching(recipe.input().getItems())) {
                for (Holder.Reference<Potion> potion : BuiltInRegistries.POTION.holders().toList()) {
                    if (AUtils.isPotionDisabled(potion.value())) continue;
                    ResourceLocation potionId = potion.key().location();
                    addRecipe(factory, out, ingredients, inBottle, potion, outBottle, potion, recipeId.getPath() + "/" + potionId.getNamespace() + "_" + potionId.getPath());
                }
            }
            return;
        }

        if (customInput instanceof PotionIngredient potionInput && outputPotion != null) {
            for (Item bottle : getMatching(recipe.input().getItems())) {
                addRecipe(factory, out, ingredients, bottle, potionInput.potion(), bottle, outputPotion, recipeId.getPath());
            }
            return;
        }

        List<ItemStack> inputs = List.of(recipe.input().getItems());
        if (!inputs.isEmpty()) {
            ResourceLocation uid = ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, recipeId.getNamespace() + "/" + recipeId.getPath());
            out.add(factory.createBrewingRecipe(ingredients, inputs, result.copy(), uid));
        }
    }

    private static void addRecipe(IVanillaRecipeFactory factory, List<IJeiBrewingRecipe> out, List<ItemStack> ingredients, Item inBottle, Holder<Potion> inPotion, Item outBottle, Holder<Potion> outPotion, String uid) {
        ResourceLocation bottleId = BuiltInRegistries.ITEM.getKey(inBottle);
        out.add(factory.createBrewingRecipe(
                ingredients,
                List.of(PotionContents.createItemStack(inBottle, inPotion)),
                PotionContents.createItemStack(outBottle, outPotion),
                ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, uid + "/" + bottleId.getPath())
        ));
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime runtime) {
        List<IJeiBrewingRecipe> recipes = runtime.getRecipeManager()
                .createRecipeLookup(RecipeTypes.BREWING)
                .get()
                .filter(r -> r.getUid() == null || !r.getUid().getNamespace().equals(Apothecary.MOD_ID))
                .filter(r -> r.getPotionInputs().stream().anyMatch(in -> ABrewing.isPotionOverridden(in, r.getPotionOutput())))
                .toList();

        if (!recipes.isEmpty()) {
            runtime.getRecipeManager().hideRecipes(RecipeTypes.BREWING, recipes);
        }
    }

    private static List<Item> getMatching(ItemStack[] stacks) {
        return Arrays.stream(stacks).map(ItemStack::getItem).filter(PotionItem.class::isInstance).distinct().toList();
    }
}