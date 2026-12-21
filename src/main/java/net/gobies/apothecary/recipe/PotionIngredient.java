package net.gobies.apothecary.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.stream.Stream;

public class PotionIngredient extends AbstractIngredient {
    private final Potion potion;
    private final @Nullable Ingredient filter;

    public PotionIngredient(Potion potion, @Nullable Ingredient filter) {
        super(Stream.of(new ItemValue(PotionUtils.setPotion(new ItemStack(Items.POTION), potion))));
        this.potion = potion;
        this.filter = filter;
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (filter != null && !filter.test(stack)) return false;
        return stack.getItem() instanceof PotionItem && PotionUtils.getPotion(stack) == potion;
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    public Potion potion() {
        return potion;
    }

    @Override
    public @NotNull IIngredientSerializer<? extends Ingredient> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public @NotNull JsonElement toJson() {
        JsonObject json = filter != null ? filter.toJson().getAsJsonObject() : new JsonObject();
        json.addProperty("type", Objects.requireNonNull(CraftingHelper.getID(SERIALIZER)).toString());
        json.addProperty("potion", Objects.requireNonNull(ForgeRegistries.POTIONS.getKey(potion)).toString());
        return json;
    }

    public static final IIngredientSerializer<PotionIngredient> SERIALIZER = new IIngredientSerializer<>() {
        @Override
        public @NotNull PotionIngredient parse(@NotNull FriendlyByteBuf buffer) {
            return new PotionIngredient(buffer.readRegistryIdUnsafe(ForgeRegistries.POTIONS), buffer.readNullable(Ingredient::fromNetwork));
        }

        @Override
        public @NotNull PotionIngredient parse(@NotNull JsonObject json) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void write(@NotNull FriendlyByteBuf buf, @NotNull PotionIngredient ingredient) {
            buf.writeRegistryIdUnsafe(ForgeRegistries.POTIONS, ingredient.potion);
            buf.writeNullable(ingredient.filter, (b, i) -> i.toNetwork(b));
        }
    };
}