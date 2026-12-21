package net.gobies.apothecary;

import com.mojang.logging.LogUtils;
import net.gobies.apothecary.client.overlay.ArmorOverlay;
import net.gobies.apothecary.compat.iceandfire.IceandFireCompat;
import net.gobies.apothecary.compat.ironsspellbooks.IronsSpellbooksCompat;
import net.gobies.apothecary.compat.jlme.NaturalBlockingHandler;
import net.gobies.apothecary.compat.moreartifacts.MoreArtifactsCompat;
import net.gobies.apothecary.compat.spartanweaponry.SpartanWeaponryCompat;
import net.gobies.apothecary.config.ClientConfig;
import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.event.AttributeEvents;
import net.gobies.apothecary.event.EffectEvents;
import net.gobies.apothecary.event.WorldEvents;
import net.gobies.apothecary.helper.AttributeHelper;
import net.gobies.apothecary.init.*;
import net.gobies.apothecary.network.PacketHandler;
import net.gobies.apothecary.recipe.ABrewing;
import net.gobies.apothecary.util.AUtils;
import net.gobies.apothecary.util.ModLoadedUtil;
import net.gobies.apothecary.util.StackSizeSetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mod(Apothecary.MOD_ID)
public class Apothecary {

    public static final String MOD_ID = "apothecary";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Apothecary() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);
        AEffects.register(modBus);
        APotions.register(modBus);
        AAttributes.register(modBus);
        ARecipes.register(modBus);
        EffectEvents.register();
        AttributeEvents.register();
        WorldEvents.register();
        PacketHandler.registerMessages();
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::registerGuiOverlays);
        modBus.addListener(AttributeHelper::attachAttributes);
        modBus.addListener(Apothecary::disablePotions);
        modBus.addListener(EventPriority.LOWEST, this::loadComplete);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    public void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ABrewing::register);

        if (ModLoadedUtil.isIronsSpellbooksLoaded()) {
            IronsSpellbooksCompat.loadCompat();
            LOGGER.info("[Apothecary] Iron's Spellbooks Compat Loaded");
        }
        if (ModList.get().isLoaded("iceandfire")) {
            IceandFireCompat.loadCompat();
            LOGGER.info("[Apothecary] Ice and Fire Compat Loaded");
        }
        if (ModList.get().isLoaded("jlme")) {
            NaturalBlockingHandler.loadCompat();
            LOGGER.info("[Apothecary] JLME Compat Loaded");
        }
        if (ModLoadedUtil.isMoreArtifactsLoaded()) {
            MoreArtifactsCompat.loadCompat();
            LOGGER.info("[Apothecary] More Artifacts Compat Loaded");
        }
    }

    public void loadComplete(final FMLLoadCompleteEvent event) {
        event.enqueueWork(StackSizeSetter::setStackSize);
    }

    private static void disablePotions(BuildCreativeModeTabContentsEvent event) {
        List<ItemStack> removed = new ArrayList<>();
        for (Map.Entry<ItemStack, CreativeModeTab.TabVisibility> entry : event.getEntries()) {
            ItemStack stack = entry.getKey();
            if (AUtils.isPotionDisabled(PotionUtils.getPotion(stack)) || SpartanWeaponryCompat.isOilDisabled(stack)) {
                removed.add(stack);
            }
        }
        removed.forEach(event.getEntries()::remove);
    }

     private void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.ARMOR_LEVEL.id(), "armor_overlay", ArmorOverlay.ARMOR_HUD);
        event.registerAbove(new ResourceLocation(Apothecary.MOD_ID, "armor_overlay"), "armor_toughness_overlay", ArmorOverlay.ARMOR_TOUGHNESS_HUD);
        event.registerAbove(new ResourceLocation(Apothecary.MOD_ID, "armor_toughness_overlay"), "magic_shield_overlay", ArmorOverlay.MAGIC_SHIELDING_HUD);
        event.registerBelow(VanillaGuiOverlay.ARMOR_LEVEL.id(), "resistance_overlay", ArmorOverlay.RESISTANCE_HUD);
    }
}
