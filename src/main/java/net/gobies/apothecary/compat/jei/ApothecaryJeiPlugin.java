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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SuppressWarnings("unused")
@JeiPlugin
public class ApothecaryJeiPlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return new ResourceLocation(Apothecary.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;

        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();
        List<IJeiBrewingRecipe> jeiRecipes = new ArrayList<>();

        for (ABrewingRecipe parent : level.getRecipeManager().getAllRecipesFor(ARecipes.BREWING_TYPE.get())) {
            for (ABrewingRecipe recipe : parent.expandSteps()) {
                addRecipeEntries(factory, jeiRecipes, recipe);
            }
        }

        registration.addRecipes(RecipeTypes.BREWING, jeiRecipes);
    }

    private static void addRecipeEntries(IVanillaRecipeFactory factory, List<IJeiBrewingRecipe> out, ABrewingRecipe recipe) {
        if (recipe.getIngredients().size() != 1) return;

        ItemStack result = recipe.output();
        Potion outputPotion = PotionUtils.getPotion(result);
        if (AUtils.isPotionDisabled(outputPotion)) return;

        List<ItemStack> ingredients = List.of(recipe.getIngredients().get(0).getItems());
        if (ingredients.isEmpty()) return;

        if (!(recipe.input() instanceof PotionIngredient) && outputPotion == Potions.EMPTY && result.getItem() instanceof PotionItem outBottle) {
            for (Item inBottle : getMatching(recipe.input().getItems())) {
                for (Potion potion : ForgeRegistries.POTIONS.getValues()) {
                    if (potion == Potions.EMPTY || AUtils.isPotionDisabled(potion)) continue;
                    ResourceLocation potionId = ForgeRegistries.POTIONS.getKey(potion);
                    if (potionId != null) {
                        addRecipe(factory, out, ingredients, inBottle, potion, outBottle, potion, recipe.id().getPath() + "/" + potionId.getNamespace() + "_" + potionId.getPath());
                    }
                }
            }
            return;
        }

        if (recipe.input() instanceof PotionIngredient potionInput && outputPotion != Potions.EMPTY) {
            for (Item bottle : getMatching(potionInput.getItems())) {
                addRecipe(factory, out, ingredients, bottle, potionInput.potion(), bottle, outputPotion, recipe.id().getPath());
            }
            return;
        }

        List<ItemStack> inputs = List.of(recipe.input().getItems());
        if (!inputs.isEmpty()) {
            ResourceLocation uid = new ResourceLocation(Apothecary.MOD_ID, recipe.id().getNamespace() + "/" + recipe.id().getPath());
            out.add(factory.createBrewingRecipe(ingredients, inputs, result.copy(), uid));
        }
    }

    private static void addRecipe(IVanillaRecipeFactory factory, List<IJeiBrewingRecipe> out, List<ItemStack> ingredients, Item inBottle, Potion inPotion, Item outBottle, Potion outPotion, String uid) {
        ResourceLocation bottleId = ForgeRegistries.ITEMS.getKey(inBottle);
        if (bottleId == null) return;

        out.add(factory.createBrewingRecipe(ingredients, List.of(PotionUtils.setPotion(new ItemStack(inBottle), inPotion)), PotionUtils.setPotion(new ItemStack(outBottle), outPotion), new ResourceLocation(Apothecary.MOD_ID, uid + "/" + bottleId.getPath())));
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