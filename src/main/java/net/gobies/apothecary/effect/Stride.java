package net.gobies.apothecary.effect;

import net.gobies.apothecary.config.CommonConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

public class Stride extends MobEffect {
    public Stride(MobEffectCategory category, int color) {
        super(category, color);
    }

    private static final UUID STEP_HEIGHT = UUID.fromString("f18f1c4b-bc96-43e6-ba13-3a61cae9d6fa");

    @Override
    public void addAttributeModifiers(@NotNull LivingEntity livingEntity, @NotNull AttributeMap attributeMap, int amplifier) {
        this.getAttributeModifiers().put(ForgeMod.STEP_HEIGHT_ADDITION.get(), createModifier());
        super.addAttributeModifiers(livingEntity, attributeMap, amplifier);
    }

    @Override
    public @NotNull Map<Attribute, AttributeModifier> getAttributeModifiers() {
        Map<Attribute, AttributeModifier> modifiers = super.getAttributeModifiers();
        modifiers.put(ForgeMod.STEP_HEIGHT_ADDITION.get(), createModifier());
        return modifiers;
    }

    private AttributeModifier createModifier() {
        return new AttributeModifier(STEP_HEIGHT, this::getDescriptionId, CommonConfig.STRIDE_STEP_HEIGHT.get(), AttributeModifier.Operation.ADDITION);
    }
}