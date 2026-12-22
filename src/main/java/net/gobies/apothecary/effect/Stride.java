package net.gobies.apothecary.effect;

import net.gobies.apothecary.config.CommonConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public class Stride extends MobEffect {
    public Stride(MobEffectCategory category, int color) {
        super(category, color);
    }

    private static final ResourceLocation STEP_HEIGHT_KEY = ResourceLocation.fromNamespaceAndPath("apothecary", "effect.stride.step_height");

    @Override
    public void createModifiers(int amplifier, @NotNull BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        double stepHeight = CommonConfig.STRIDE_STEP_HEIGHT.get();
        this.addAttributeModifier(Attributes.STEP_HEIGHT, STEP_HEIGHT_KEY, stepHeight, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        super.createModifiers(amplifier, consumer);
    }
}