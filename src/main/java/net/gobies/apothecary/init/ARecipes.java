package net.gobies.apothecary.init;

import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.recipe.ABrewingRecipe;
import net.gobies.apothecary.recipe.ABrewingRecipeSerializer;
import net.gobies.apothecary.recipe.PotionIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

public class ARecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES;
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS;
    public static final RegistryObject<RecipeType<ABrewingRecipe>> BREWING_TYPE;
    public static final RegistryObject<RecipeSerializer<ABrewingRecipe>> BREWING_SERIALIZER;

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
        eventBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ForgeRegistries.Keys.RECIPE_SERIALIZERS)) {
                CraftingHelper.register(new ResourceLocation(Apothecary.MOD_ID, "potion"), PotionIngredient.SERIALIZER);
            }
        });
    }

    static {
        RECIPE_TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Apothecary.MOD_ID);
        RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Apothecary.MOD_ID);
        BREWING_TYPE = RECIPE_TYPES.register("brewing", () -> RecipeType.simple(new ResourceLocation(Apothecary.MOD_ID, "brewing")));
        BREWING_SERIALIZER = RECIPE_SERIALIZERS.register("brewing", ABrewingRecipeSerializer::new);
    }
}