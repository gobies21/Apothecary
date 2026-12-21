package net.gobies.apothecary.recipe;

import net.gobies.apothecary.event.ClientEvents;
import net.gobies.apothecary.init.ARecipes;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ABrewing implements IBrewingRecipe {

    public static final ABrewing INSTANCE = new ABrewing();

    public static void register() {
        BrewingRecipeRegistry.addRecipe(INSTANCE);
    }

    @Override
    public boolean isInput(@NotNull ItemStack input) {
        for (ABrewingRecipe recipe : getActiveRecipes()) {
            if (recipe.input().test(input)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isIngredient(@NotNull ItemStack ingredient) {
        for (ABrewingRecipe recipe : getActiveRecipes()) {
            if (recipe.getIngredients().get(0).test(ingredient)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public @NotNull ItemStack getOutput(@NotNull ItemStack input, @NotNull ItemStack ingredient) {
        for (ABrewingRecipe recipe : getActiveRecipes()) {
            if (recipe.input().test(input) && recipe.getIngredients().get(0).test(ingredient)) {
                return recipe.assembleOutput(input);
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean isPotionOverridden(ItemStack input, ItemStack output) {
        if (output.isEmpty()) return false;

        Potion potion = PotionUtils.getPotion(output);
        if (output.getItem() instanceof PotionItem && potion != Potions.EMPTY) {
            return getAllRecipes().stream().anyMatch(recipe -> recipe.input().test(input) && PotionUtils.getPotion(recipe.output()) == potion);
        }

        return getAllRecipes().stream().anyMatch(recipe -> recipe.input().test(input) && ItemStack.isSameItemSameTags(recipe.assembleOutput(input), output));
    }

    private static List<ABrewingRecipe> getActiveRecipes() {
        return getAllRecipes().stream().filter(recipe -> recipe.getIngredients().size() == 1 && !AUtils.isPotionDisabled(PotionUtils.getPotion(recipe.output()))).toList();
    }

    private static List<ABrewingRecipe> getAllRecipes() {
        Level level = getLevel();
        if (level == null) return List.of();

        return level.getRecipeManager().getAllRecipesFor(ARecipes.BREWING_TYPE.get()).stream().flatMap(recipe -> recipe.expandSteps().stream()).toList();
    }

    private static Level getLevel() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) return server.overworld();
        return FMLEnvironment.dist.isClient() ? ClientEvents.getClientLevel() : null;
    }
}