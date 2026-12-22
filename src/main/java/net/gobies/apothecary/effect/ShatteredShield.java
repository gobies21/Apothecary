package net.gobies.apothecary.effect;

import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.init.AAttributes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public class ShatteredShield extends MobEffect {
    public ShatteredShield(MobEffectCategory category, int color) {
        super(category, color);
    }

    private static final ResourceLocation MAGIC_SHIELDING_KEY = ResourceLocation.fromNamespaceAndPath("apothecary", "effect.shattered_shield.magic_shielding");

    @Override
    public void createModifiers(int amplifier, @NotNull BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        double magicShielding = -CommonConfig.SHATTERED_SHIELD_DECREASE.get();
        this.addAttributeModifier(AAttributes.MAGIC_SHIELDING, MAGIC_SHIELDING_KEY, magicShielding, AttributeModifier.Operation.ADD_VALUE);
        super.createModifiers(amplifier, consumer);
    }
}
