package net.gobies.apothecary.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.*;
import net.gobies.apothecary.Apothecary;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ABrewingRecipeSerializer implements RecipeSerializer<ABrewingRecipe> {

    public static final MapCodec<ABrewingRecipe> CODEC = MapCodec.assumeMapUnsafe(ExtraCodecs.JSON.comapFlatMap(
            element -> {
                try {
                    return DataResult.success(fromJson(ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "brewing"), element.getAsJsonObject()));
                } catch (Exception e) {
                    return DataResult.error(e::getMessage);
                }
            },
            recipe -> { throw new UnsupportedOperationException(); }
    ));

    public static final StreamCodec<RegistryFriendlyByteBuf, ABrewingRecipe> STREAM_CODEC = StreamCodec.ofMember(ABrewingRecipeSerializer::toNetwork, ABrewingRecipeSerializer::fromNetwork);

    @Override
    public @NotNull MapCodec<ABrewingRecipe> codec() {
        return CODEC;
    }

    @Override
    public @NotNull StreamCodec<RegistryFriendlyByteBuf, ABrewingRecipe> streamCodec() {
        return STREAM_CODEC;
    }

    public static ABrewingRecipe fromJson(ResourceLocation id, JsonObject json) {
        Ingredient input = parseInput(id, GsonHelper.getAsJsonObject(json, "base"));
        NonNullList<Ingredient> ingredients = parseIngredients(id, json);
        ItemStack output = parseOutput(id, GsonHelper.getAsJsonObject(json, "result"));

        List<ABrewingRecipe> variants = new ArrayList<>();
        for (String key : List.of("long", "strong")) {
            if (json.has(key)) {
                JsonObject sub = GsonHelper.getAsJsonObject(json, key);
                Holder<Potion> outPotion = output.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().orElse(null);
                variants.add(new ABrewingRecipe(
                        id.withSuffix("_" + key),
                        new PotionIngredient(outPotion, null).toVanilla(),
                        parseIngredients(id, sub),
                        parseOutput(id, GsonHelper.getAsJsonObject(sub, "result")),
                        List.of()
                ));
            }
        }

        return new ABrewingRecipe(id, input, ingredients, output, variants);
    }

    private static ABrewingRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
        return new ABrewingRecipe(
                buffer.readResourceLocation(),
                Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                buffer.readCollection(NonNullList::createWithCapacity, b -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer)),
                ItemStack.STREAM_CODEC.decode(buffer),
                buffer.readList(b -> fromNetwork(buffer))
        );
    }

    private static void toNetwork(ABrewingRecipe recipe, RegistryFriendlyByteBuf buffer) {
        buffer.writeResourceLocation(recipe.id());
        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.input());
        buffer.writeCollection(recipe.ingredients(), (b, i) -> Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, i));
        ItemStack.STREAM_CODEC.encode(buffer, recipe.output());
        buffer.writeCollection(recipe.variants(), (b, v) -> toNetwork(v, buffer));
    }

    private static Ingredient parseInput(ResourceLocation id, JsonObject json) {
        Holder<Potion> potion = parsePotion(json);
        Ingredient itemOrTag = (json.has("item") || json.has("tag")) ? Ingredient.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonSyntaxException::new) : null;
        if (potion == null && itemOrTag == null) {
            throw new JsonSyntaxException("Brewing recipe base must specify 'potion', 'item', or 'tag': " + id);
        }
        return potion != null ? new PotionIngredient(potion, itemOrTag).toVanilla() : itemOrTag;
    }

    private static ItemStack parseOutput(ResourceLocation id, JsonObject json) {
        Holder<Potion> potion = parsePotion(json);
        boolean hasItem = json.has("item") || json.has("id");
        if (!hasItem && potion == null) {
            throw new JsonSyntaxException("Brewing recipe result must specify 'potion' or 'item': " + id);
        }

        ItemStack stack = new ItemStack(Items.POTION);
        if (hasItem) {
            String itemName = GsonHelper.getAsString(json, json.has("item") ? "item" : "id");
            Item item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(itemName))
                    .orElseThrow(() -> new JsonSyntaxException("Unknown item: " + itemName));
            stack = new ItemStack(item, GsonHelper.getAsInt(json, "count", 1));
        }
        if (potion != null) {
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
        }
        return stack;
    }

    private static NonNullList<Ingredient> parseIngredients(ResourceLocation id, JsonObject json) {
        JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
        if (array.size() > 3) {
            throw new JsonSyntaxException("Brewing recipe must have an ingredient: " + id);
        }
        NonNullList<Ingredient> list = NonNullList.withSize(array.size(), Ingredient.EMPTY);
        for (int i = 0; i < array.size(); i++) {
            list.set(i, Ingredient.CODEC.parse(JsonOps.INSTANCE, array.get(i)).getOrThrow(JsonSyntaxException::new));
        }
        return list;
    }

    private static @Nullable Holder<Potion> parsePotion(JsonObject json) {
        if (!json.has("potion")) return null;
        String name = GsonHelper.getAsString(json, "potion");
        return BuiltInRegistries.POTION.getHolder(Objects.requireNonNull(ResourceLocation.tryParse(name))).orElseThrow(() -> new JsonSyntaxException("Unknown potion: " + name));
    }
}