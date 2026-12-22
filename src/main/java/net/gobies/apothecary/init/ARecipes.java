package net.gobies.apothecary.init;

import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.recipe.ABrewingRecipe;
import net.gobies.apothecary.recipe.ABrewingRecipeSerializer;
import net.gobies.apothecary.recipe.PotionIngredient;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class ARecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES;
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS;
    public static final DeferredHolder<RecipeType<?>, RecipeType<ABrewingRecipe>> BREWING_TYPE;
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ABrewingRecipe>> BREWING_SERIALIZER;

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
        eventBus.addListener((RegisterEvent event) -> event.register(NeoForgeRegistries.Keys.INGREDIENT_TYPES, helper -> helper.register(ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "potion"), PotionIngredient.SERIALIZER)));
    }

    static {
        RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Apothecary.MOD_ID);
        RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Apothecary.MOD_ID);
        BREWING_TYPE = RECIPE_TYPES.register("brewing", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "brewing")));
        BREWING_SERIALIZER = RECIPE_SERIALIZERS.register("brewing", ABrewingRecipeSerializer::new);
    }
}