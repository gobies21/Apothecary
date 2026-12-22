package net.gobies.apothecary.event;

import com.mojang.blaze3d.shaders.FogShape;
import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.config.ClientConfig;
import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.init.AEffects;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

@EventBusSubscriber(modid = Apothecary.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onRenderTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (stack.getItem() instanceof PotionItem && contents != null && contents.hasEffects()) {
            if (ClientConfig.ENABLE_POTION_DESCRIPTIONS.get()) {
                if (Screen.hasShiftDown()) {
                    contents.forEachEffect(effect -> {
                        String potionDescription = effect.getEffect().value().getDescriptionId();
                        event.getToolTip().add(Component.translatable(potionDescription + ".description").withStyle(ChatFormatting.GRAY));
                    });
                } else {
                    event.getToolTip().add(Component.translatable("tooltip.apothecary.potion_info").withStyle(ChatFormatting.GRAY));
                }
            }
            if (ClientConfig.ADDITIONAL_POTION_TOOLTIPS.get()) {
                contents.potion().ifPresent(potionHolder -> {
                    if (!potionHolder.value().getEffects().isEmpty()) {
                        MobEffectInstance effectInstance = potionHolder.value().getEffects().getFirst();

                        int amplifier = effectInstance.getAmplifier();
                        MobEffect getEffect = effectInstance.getEffect().value();

                        // Positive effects
                        if (getEffect == AEffects.Spelunker.get()) {
                            int radius = CommonConfig.SPELUNKER_RADIUS.get() * (amplifier + 1);
                            applyTooltips(event);
                            event.getToolTip().add(4, (Component.literal("+" + radius + " Detection Radius").withStyle(ChatFormatting.BLUE)));
                        }
                        if (getEffect == AEffects.Thorns.get()) {
                            int damageReflect = (int) (100 * CommonConfig.THORNS_DAMAGE_REFLECT.get() * (amplifier + 1));
                            applyTooltips(event);
                            event.getToolTip().add(4, (Component.literal("+" + damageReflect + "% Damage Reflect").withStyle(ChatFormatting.BLUE)));
                        }
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!(event.getCamera().getEntity() instanceof LivingEntity entity)) return;
        if (!CommonConfig.BLINDNESS_SCALE.get()) return;

        MobEffectInstance blindness = entity.getEffect(MobEffects.BLINDNESS);
        if (blindness == null) return;

        float far = AUtils.getViewRange(blindness);
        float near = far * 0.25F;

        if (blindness.getDuration() < 20) {
            float fade = 1.0F - (blindness.getDuration() / 20.0F);
            near += (event.getFarPlaneDistance() * 0.75F - near) * fade;
            far += (event.getFarPlaneDistance() - far) * fade;
        }

        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void MovementEvent(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        Input input = event.getInput();
        if (player.hasEffect(AEffects.Confusion)) {
            input.leftImpulse *= -1;
            input.forwardImpulse *= -1;
            input.up = !input.up;
            input.down = !input.down;
            input.jumping = Minecraft.getInstance().options.keyShift.isDown();
            input.shiftKeyDown = Minecraft.getInstance().options.keyJump.isDown();
        }
        if (!CommonConfig.APOTHECARY_ENABLED.get()) return;
        if (input.forwardImpulse == 0 && input.leftImpulse == 0) return;

        MobEffectInstance blindness = player.getEffect(MobEffects.BLINDNESS);
        if (blindness != null && CommonConfig.BLINDNESS_DRIFT.get()) {
            applyDrift(input, player.tickCount / 15, blindness.getAmplifier(), 0.20F, 0.20F, 0.85F, 0.0F);
        }

        MobEffectInstance nausea = player.getEffect(MobEffects.CONFUSION);
        if (nausea != null && CommonConfig.NAUSEA_SWAY.get()) {
            float scale = player.isSprinting() ? 1.2F : 1.0F;
            applyDrift(input, player.tickCount / 10, nausea.getAmplifier(), 0.35F, 0.25F * scale, 1.5F, 0.4F);
        }
    }

    private static void applyDrift(Input input, int seed, int amplifier, float baseChance, float minStrength, float maxStrength, float speed) {
        Random random = new Random(seed);
        random.nextInt();
        if (random.nextFloat() < baseChance + (amplifier * 0.025F)) {
            float direction = random.nextBoolean() ? 1.0F : -1.0F;
            float strength = Math.min(maxStrength, minStrength * (1.0F + random.nextFloat()) * (amplifier + 1));

            if (input.forwardImpulse != 0) {
                input.leftImpulse = Mth.clamp(input.leftImpulse + direction * strength, -1.0F, 1.0F);
                if (speed > 0.0F) {
                    input.forwardImpulse = Mth.clamp(input.forwardImpulse + direction * strength * speed, -1.0F, 1.0F);
                }
            } else {
                input.forwardImpulse = Mth.clamp(input.forwardImpulse + direction * strength, -1.0F, 1.0F);
                if (speed > 0.0F) {
                    input.leftImpulse = Mth.clamp(input.leftImpulse + direction * strength * speed, -1.0F, 1.0F);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderBlockOverlay(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE && event.getPlayer().hasEffect(MobEffects.FIRE_RESISTANCE)) {
            event.setCanceled(true);
        }
    }

    private static void applyTooltips(ItemTooltipEvent event) {
        event.getToolTip().add(2, (Component.literal("")));
        event.getToolTip().add(3, (Component.literal("When Applied:").withStyle(ChatFormatting.DARK_PURPLE)));
    }

    private static void addNumberTooltip(List<Component> tooltipList, String descriptionId, int value) {
        tooltipList.add(Component.translatable(descriptionId + ".description")
                .append(Component.translatable("tooltip.apothecary.number", value))
                .withStyle(ChatFormatting.GRAY));
    }

    private static void addPercentageTooltip(List<Component> tooltipList, String descriptionId, double value) {
        int percentage = (int) (value * 100);
        tooltipList.add(Component.translatable(descriptionId + ".description")
                .append(Component.translatable("tooltip.apothecary.percentage", percentage))
                .withStyle(ChatFormatting.GRAY));
    }

    @Nullable
    public static Level getClientLevel() {
        return Minecraft.getInstance().level;
    }
}