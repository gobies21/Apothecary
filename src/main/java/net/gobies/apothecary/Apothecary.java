package net.gobies.apothecary;

import com.mojang.logging.LogUtils;
import net.gobies.apothecary.client.overlay.ArmorOverlay;
import net.gobies.apothecary.compat.AttributeCompat;
import net.gobies.apothecary.compat.ironsspellbooks.IronsSpellbooksCompat;
import net.gobies.apothecary.compat.spartanweaponry.SpartanWeaponryCompat;
import net.gobies.apothecary.config.ClientConfig;
import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.event.AttributeEvents;
import net.gobies.apothecary.event.EffectEvents;
import net.gobies.apothecary.event.WorldEvents;
import net.gobies.apothecary.helper.AttributeHelper;
import net.gobies.apothecary.init.AAttributes;
import net.gobies.apothecary.init.AEffects;
import net.gobies.apothecary.init.APotions;
import net.gobies.apothecary.init.ARecipes;
import net.gobies.apothecary.recipe.ABrewing;
import net.gobies.apothecary.util.AUtils;
import net.gobies.apothecary.util.ModLoadedUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

import java.util.List;

@Mod(Apothecary.MOD_ID)
public class Apothecary {

    public static final String MOD_ID = "apothecary";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Apothecary(IEventBus modBus, ModContainer container) {
        AEffects.register(modBus);
        APotions.register(modBus);
        AAttributes.register(modBus);
        ARecipes.register(modBus);
        EffectEvents.register();
        WorldEvents.register();
        AttributeEvents.register();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::registerGuiOverlays);
        modBus.addListener(AttributeHelper::attachAttributes);
        modBus.addListener(AttributeCompat::attachAttributes);
        modBus.addListener(Apothecary::disablePotions);
        container.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    public void commonSetup(final FMLCommonSetupEvent event) {
        NeoForge.EVENT_BUS.addListener(ABrewing::register);

        if (ModLoadedUtil.isIronsSpellbooksLoaded()) {
            IronsSpellbooksCompat.loadCompat();
            LOGGER.info("[Apothecary] Iron's Spellbooks Compat Loaded");
        }
        if (ModList.get().isLoaded("iceandfire")) {
            //IceandFireCompat.loadCompat();
            LOGGER.info("[Apothecary] Ice and Fire Compat Loaded");
        }
        if (ModList.get().isLoaded("jlme")) {
            //NaturalBlockingHandler.loadCompat();
            LOGGER.info("[Apothecary] JLME Compat Loaded");
        }
        if (ModLoadedUtil.isMoreArtifactsLoaded()) {
            //MoreArtifactsCompat.loadCompat();
            LOGGER.info("[Apothecary] More Artifacts Compat Loaded");
        }
    }

    private static void disablePotions(BuildCreativeModeTabContentsEvent event) {
        for (ItemStack stack : List.copyOf(event.getParentEntries())) {
            Potion potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().map(Holder::value).orElse(null);
            if (AUtils.isPotionDisabled(potion) || SpartanWeaponryCompat.isOilDisabled(stack)) {
                event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        }
        for (ItemStack stack : List.copyOf(event.getSearchEntries())) {
            Potion potion = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().map(Holder::value).orElse(null);
            if (AUtils.isPotionDisabled(potion) || SpartanWeaponryCompat.isOilDisabled(stack)) {
                event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
            }
        }
    }

    private void registerGuiOverlays(RegisterGuiLayersEvent event) {
        ResourceLocation armorOverlay = ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "armor_overlay");
        ResourceLocation toughnessOverlay = ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "armor_toughness_overlay");
        ResourceLocation magicShieldOverlay = ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "magic_shield_overlay");
        ResourceLocation resistanceOverlay = ResourceLocation.fromNamespaceAndPath(Apothecary.MOD_ID, "resistance_overlay");

        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, armorOverlay, ArmorOverlay.ARMOR_HUD);
        event.registerAbove(armorOverlay, toughnessOverlay, ArmorOverlay.ARMOR_TOUGHNESS_HUD);
        event.registerAbove(toughnessOverlay, magicShieldOverlay, ArmorOverlay.MAGIC_SHIELDING_HUD);
        event.registerBelow(VanillaGuiLayers.ARMOR_LEVEL, resistanceOverlay, ArmorOverlay.RESISTANCE_HUD);
    }
}
