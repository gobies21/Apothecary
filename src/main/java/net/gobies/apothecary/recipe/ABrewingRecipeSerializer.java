package net.gobies.apothecary.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ABrewingRecipeSerializer implements RecipeSerializer<ABrewingRecipe> {

    @Override
    public @NotNull ABrewingRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json) {
        Ingredient input = parseInput(id, GsonHelper.getAsJsonObject(json, "base"));
        NonNullList<Ingredient> ingredients = parseIngredients(id, json);
        ItemStack output = parseOutput(id, GsonHelper.getAsJsonObject(json, "result"));

        List<ABrewingRecipe> variants = new ArrayList<>();
        for (String key : List.of("long", "strong")) {
            if (json.has(key)) {
                JsonObject sub = GsonHelper.getAsJsonObject(json, key);
                variants.add(new ABrewingRecipe(
                        id.withSuffix("_" + key),
                        new PotionIngredient(PotionUtils.getPotion(output), null),
                        parseIngredients(id, sub),
                        parseOutput(id, GsonHelper.getAsJsonObject(sub, "result")),
                        List.of()
                ));
            }
        }

        return new ABrewingRecipe(id, input, ingredients, output, variants);
    }

    @Override
    public @NotNull ABrewingRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buf) {
        return new ABrewingRecipe(id, Ingredient.fromNetwork(buf), buf.readCollection(NonNullList::createWithCapacity, Ingredient::fromNetwork), buf.readItem(), buf.readList(b -> fromNetwork(b.readResourceLocation(), b)));
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull ABrewingRecipe recipe) {
        recipe.input().toNetwork(buf);
        buf.writeCollection(recipe.ingredients(), (b, i) -> i.toNetwork(b));
        buf.writeItem(recipe.output());
        buf.writeCollection(recipe.variants(), (b, v) -> {
            b.writeResourceLocation(v.getId());
            toNetwork(b, v);
        });
    }

    private static Ingredient parseInput(ResourceLocation id, JsonObject json) {
        Potion potion = parsePotion(json);
        Ingredient itemOrTag = (json.has("item") || json.has("tag")) ? Ingredient.fromJson(json) : null;
        if (potion == null && itemOrTag == null) {
            throw new JsonSyntaxException("Brewing recipe base must specify 'potion', 'item', or 'tag': " + id);
        }
        return potion != null ? new PotionIngredient(potion, itemOrTag) : itemOrTag;
    }

    private static ItemStack parseOutput(ResourceLocation id, JsonObject json) {
        Potion potion = parsePotion(json);
        boolean hasItem = json.has("item");
        if (!hasItem && potion == null) {
            throw new JsonSyntaxException("Brewing recipe result must specify 'potion' or 'item': " + id);
        }
        ItemStack stack = hasItem ? CraftingHelper.getItemStack(json, true) : new ItemStack(Items.POTION);
        return potion != null ? PotionUtils.setPotion(stack, potion) : stack;
    }

    private static NonNullList<Ingredient> parseIngredients(ResourceLocation id, JsonObject json) {
        JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
        if (array.size() > 3) {
            throw new JsonSyntaxException("Brewing recipe must have an ingredient: " + id);
        }
        NonNullList<Ingredient> list = NonNullList.withSize(array.size(), Ingredient.EMPTY);
        for (int i = 0; i < array.size(); i++) {
            list.set(i, Ingredient.fromJson(array.get(i)));
        }
        return list;
    }

    private static @Nullable Potion parsePotion(JsonObject json) {
        if (!json.has("potion")) return null;
        String name = GsonHelper.getAsString(json, "potion");
        Potion potion = ForgeRegistries.POTIONS.getValue(ResourceLocation.tryParse(name));
        if (potion == null || potion == Potions.EMPTY) throw new JsonSyntaxException("Unknown potion: " + name);
        return potion;
    }
}