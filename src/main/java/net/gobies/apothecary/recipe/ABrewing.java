package net.gobies.apothecary.recipe;

import net.gobies.apothecary.event.ClientEvents;
import net.gobies.apothecary.init.ARecipes;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ABrewing implements IBrewingRecipe {

    public static final ABrewing INSTANCE = new ABrewing();

    public static void register(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addRecipe(INSTANCE);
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
            if (recipe.getIngredients().getFirst().test(ingredient)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public @NotNull ItemStack getOutput(@NotNull ItemStack input, @NotNull ItemStack ingredient) {
        for (ABrewingRecipe recipe : getActiveRecipes()) {
            if (recipe.input().test(input) && recipe.getIngredients().getFirst().test(ingredient)) {
                return recipe.assembleOutput(input);
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean isPotionOverridden(ItemStack input, ItemStack output) {
        if (output.isEmpty()) return false;

        Potion potion = output.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().map(Holder::value).orElse(null);
        if (output.getItem() instanceof PotionItem && potion != null) {
            return getAllRecipes().stream().anyMatch(recipe -> {
                if (!recipe.input().test(input)) return false;
                Potion recipePotion = recipe.output().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().map(Holder::value).orElse(null);
                return recipePotion != null ? recipePotion == potion : ItemStack.isSameItemSameComponents(recipe.assembleOutput(input), output);
            });
        }

        return getAllRecipes().stream().anyMatch(recipe -> recipe.input().test(input) && ItemStack.isSameItemSameComponents(recipe.assembleOutput(input), output));
    }

    private static List<ABrewingRecipe> getActiveRecipes() {
        return getAllRecipes().stream().filter(recipe -> recipe.getIngredients().size() == 1 && !AUtils.isPotionDisabled(recipe.output().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().map(Holder::value).orElse(null))).toList();
    }

    private static List<ABrewingRecipe> getAllRecipes() {
        Level level = getLevel();
        if (level == null) return List.of();

        return level.getRecipeManager().getAllRecipesFor(ARecipes.BREWING_TYPE.get()).stream().flatMap(holder -> holder.value().expandSteps().stream()).toList();
    }

    private static Level getLevel() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) return server.overworld();
        return FMLEnvironment.dist.isClient() ? ClientEvents.getClientLevel() : null;
    }
}