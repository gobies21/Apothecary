package net.gobies.apothecary.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.stream.Stream;

public record PotionIngredient(Holder<Potion> potion, @Nullable Ingredient filter) implements ICustomIngredient {

    @Override
    public boolean test(@NotNull ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (filter != null && !filter.test(stack)) return false;
        return stack.getItem() instanceof PotionItem && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(potion);
    }

    @Override
    public @NotNull Stream<ItemStack> getItems() {
        return Stream.of(PotionContents.createItemStack(Items.POTION, potion));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull IngredientType<?> getType() {
        return SERIALIZER;
    }

    public static final MapCodec<PotionIngredient> CODEC = MapCodec.unit(() -> {
        throw new UnsupportedOperationException();
    });

    public static final StreamCodec<RegistryFriendlyByteBuf, PotionIngredient> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.holderRegistry(Registries.POTION), i -> i.potion,
            ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), i -> Optional.ofNullable(i.filter),
            (potion, filter) -> new PotionIngredient(potion, filter.orElse(null))
    );

    public static final IngredientType<PotionIngredient> SERIALIZER = new IngredientType<>(CODEC, STREAM_CODEC);
}