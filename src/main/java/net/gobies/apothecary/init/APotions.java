package net.gobies.apothecary.init;

import net.gobies.apothecary.Apothecary;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class APotions {
    public static final DeferredRegister<Potion> POTIONS;

    // Apothecary potions
    public static final RegistryObject<Potion> IronSkin;
    public static final RegistryObject<Potion> LongIronSkin;
    public static final RegistryObject<Potion> StrongIronSkin;
    public static final RegistryObject<Potion> DiamondSkin;
    public static final RegistryObject<Potion> LongDiamondSkin;
    public static final RegistryObject<Potion> StrongDiamondSkin;
    public static final RegistryObject<Potion> MagicShield;
    public static final RegistryObject<Potion> LongMagicShield;
    public static final RegistryObject<Potion> StrongMagicShield;
    public static final RegistryObject<Potion> Archery;
    public static final RegistryObject<Potion> LongArchery;
    public static final RegistryObject<Potion> StrongArchery;
    public static final RegistryObject<Potion> QuickDraw;
    public static final RegistryObject<Potion> LongQuickDraw;
    public static final RegistryObject<Potion> StrongQuickDraw;
    public static final RegistryObject<Potion> Wrath;
    public static final RegistryObject<Potion> LongWrath;
    public static final RegistryObject<Potion> StrongWrath;
    public static final RegistryObject<Potion> Flight;
    public static final RegistryObject<Potion> Reach;
    public static final RegistryObject<Potion> LongReach;
    public static final RegistryObject<Potion> StrongReach;
    public static final RegistryObject<Potion> Repairing;
    public static final RegistryObject<Potion> LongRepairing;
    public static final RegistryObject<Potion> StrongRepairing;
    public static final RegistryObject<Potion> MagicPower;
    public static final RegistryObject<Potion> LongMagicPower;
    public static final RegistryObject<Potion> StrongMagicPower;
    public static final RegistryObject<Potion> ManaRegeneration;
    public static final RegistryObject<Potion> LongManaRegeneration;
    public static final RegistryObject<Potion> StrongManaRegeneration;
    public static final RegistryObject<Potion> Thorns;
    public static final RegistryObject<Potion> LongThorns;
    public static final RegistryObject<Potion> StrongThorns;
    public static final RegistryObject<Potion> Purification;
    public static final RegistryObject<Potion> Spelunker;
    public static final RegistryObject<Potion> LongSpelunker;
    public static final RegistryObject<Potion> StrongSpelunker;
    public static final RegistryObject<Potion> Extension;
    public static final RegistryObject<Potion> Stride;
    public static final RegistryObject<Potion> LongStride;
    public static final RegistryObject<Potion> StrongStride;
    public static final RegistryObject<Potion> BrokenArmor;
    public static final RegistryObject<Potion> LongBrokenArmor;
    public static final RegistryObject<Potion> StrongBrokenArmor;
    public static final RegistryObject<Potion> RupturedArmor;
    public static final RegistryObject<Potion> LongRupturedArmor;
    public static final RegistryObject<Potion> StrongRupturedArmor;
    public static final RegistryObject<Potion> ShatteredShield;
    public static final RegistryObject<Potion> LongShatteredShield;
    public static final RegistryObject<Potion> StrongShatteredShield;
    public static final RegistryObject<Potion> Misfire;
    public static final RegistryObject<Potion> LongMisfire;
    public static final RegistryObject<Potion> Lethargy;
    public static final RegistryObject<Potion> LongLethargy;
    public static final RegistryObject<Potion> Frail;
    public static final RegistryObject<Potion> LongFrail;
    public static final RegistryObject<Potion> StrongFrail;
    public static final RegistryObject<Potion> Vulnerable;
    public static final RegistryObject<Potion> LongVulnerable;
    public static final RegistryObject<Potion> StrongVulnerable;
    public static final RegistryObject<Potion> Corrosion;
    public static final RegistryObject<Potion> LongCorrosion;
    public static final RegistryObject<Potion> StrongCorrosion;
    public static final RegistryObject<Potion> MagicDrain;
    public static final RegistryObject<Potion> LongMagicDrain;
    public static final RegistryObject<Potion> StrongMagicDrain;
    public static final RegistryObject<Potion> ManaExhaustion;
    public static final RegistryObject<Potion> LongManaExhaustion;
    public static final RegistryObject<Potion> StrongManaExhaustion;
    public static final RegistryObject<Potion> Confusion;
    public static final RegistryObject<Potion> LongConfusion;
    public static final RegistryObject<Potion> StrongConfusion;
    public static final RegistryObject<Potion> Corruption;
    public static final RegistryObject<Potion> Burning;
    public static final RegistryObject<Potion> LongBurning;
    public static final RegistryObject<Potion> StrongBurning;
    public static final RegistryObject<Potion> Shocked;
    public static final RegistryObject<Potion> LongShocked;
    public static final RegistryObject<Potion> StrongShocked;
    public static final RegistryObject<Potion> Shuffling;
    public static final RegistryObject<Potion> Lightning;
    public static final RegistryObject<Potion> StrongLightning;
    public static final RegistryObject<Potion> StrongExtension;
    public static final RegistryObject<Potion> Reversion;
    public static final RegistryObject<Potion> StrongReversion;
    public static final RegistryObject<Potion> Launching;
    public static final RegistryObject<Potion> StrongLaunching;
    public static final RegistryObject<Potion> Blasting;
    public static final RegistryObject<Potion> StrongBlasting;
    public static final RegistryObject<Potion> Teleportation;
    public static final RegistryObject<Potion> StrongTeleportation;

    // Vanilla potions
    public static final RegistryObject<Potion> HealthBoost;
    public static final RegistryObject<Potion> LongHealthBoost;
    public static final RegistryObject<Potion> StrongHealthBoost;
    public static final RegistryObject<Potion> Resistance;
    public static final RegistryObject<Potion> LongResistance;
    public static final RegistryObject<Potion> StrongResistance;
    public static final RegistryObject<Potion> Wither;
    public static final RegistryObject<Potion> LongWither;
    public static final RegistryObject<Potion> StrongWither;

    public static void register (IEventBus eventBus) {
        POTIONS.register(eventBus);
    }

    static {
        POTIONS = DeferredRegister.create(ForgeRegistries.POTIONS, Apothecary.MOD_ID);

        // Positive Effects
        IronSkin = POTIONS.register("iron_skin", () -> new Potion(new MobEffectInstance(AEffects.IronSkin.get(),3600,0)));
        LongIronSkin = POTIONS.register("long_iron_skin", () -> new Potion(new MobEffectInstance(AEffects.IronSkin.get(),9600,0)));
        StrongIronSkin = POTIONS.register("strong_iron_skin", () -> new Potion(new MobEffectInstance(AEffects.IronSkin.get(),1800,1)));

        DiamondSkin = POTIONS.register("diamond_skin", () -> new Potion(new MobEffectInstance(AEffects.DiamondSkin.get(),3600,0)));
        LongDiamondSkin = POTIONS.register("long_diamond_skin", () -> new Potion(new MobEffectInstance(AEffects.DiamondSkin.get(),9600,0)));
        StrongDiamondSkin = POTIONS.register("strong_diamond_skin", () -> new Potion(new MobEffectInstance(AEffects.DiamondSkin.get(),1800,1)));

        MagicShield = POTIONS.register("magic_shield", () -> new Potion(new MobEffectInstance(AEffects.MagicShield.get(),3600,0)));
        LongMagicShield = POTIONS.register("long_magic_shield", () -> new Potion(new MobEffectInstance(AEffects.MagicShield.get(),9600,0)));
        StrongMagicShield = POTIONS.register("strong_magic_shield", () -> new Potion(new MobEffectInstance(AEffects.MagicShield.get(),1800,1)));

        Archery = POTIONS.register("archery", () -> new Potion(new MobEffectInstance(AEffects.Archery.get(),3600,0)));
        LongArchery = POTIONS.register("long_archery", () -> new Potion(new MobEffectInstance(AEffects.Archery.get(),9600,0)));
        StrongArchery = POTIONS.register("strong_archery", () -> new Potion(new MobEffectInstance(AEffects.Archery.get(),1800,1)));

        QuickDraw = POTIONS.register("quick_draw", () -> new Potion(new MobEffectInstance(AEffects.QuickDraw.get(),3600,0)));
        LongQuickDraw = POTIONS.register("long_quick_draw", () -> new Potion(new MobEffectInstance(AEffects.QuickDraw.get(),9600,0)));
        StrongQuickDraw = POTIONS.register("strong_quick_draw", () -> new Potion(new MobEffectInstance(AEffects.QuickDraw.get(),1800,1)));

        Wrath = POTIONS.register("wrath", () -> new Potion(new MobEffectInstance(AEffects.Wrath.get(),3600,0)));
        LongWrath = POTIONS.register("long_wrath", () -> new Potion(new MobEffectInstance(AEffects.Wrath.get(),9600,0)));
        StrongWrath = POTIONS.register("strong_wrath", () -> new Potion(new MobEffectInstance(AEffects.Wrath.get(),1800,1)));

        Flight = POTIONS.register("flight", () -> new Potion(new MobEffectInstance(AEffects.Flight.get(),3600,0)));

        Reach = POTIONS.register("reach", () -> new Potion(new MobEffectInstance(AEffects.Reach.get(),3600,0)));
        LongReach = POTIONS.register("long_reach", () -> new Potion(new MobEffectInstance(AEffects.Reach.get(),9600,0)));
        StrongReach = POTIONS.register("strong_reach", () -> new Potion(new MobEffectInstance(AEffects.Reach.get(),1800,1)));

        Repairing = POTIONS.register("repairing", () -> new Potion(new MobEffectInstance(AEffects.Repairing.get(),3600,0)));
        LongRepairing = POTIONS.register("long_repairing", () -> new Potion(new MobEffectInstance(AEffects.Repairing.get(),9600,0)));
        StrongRepairing = POTIONS.register("strong_repairing", () -> new Potion(new MobEffectInstance(AEffects.Repairing.get(),1800,1)));

        MagicPower = POTIONS.register("magic_power", () -> new Potion(new MobEffectInstance(AEffects.MagicPower.get(),3600,0)));
        LongMagicPower = POTIONS.register("long_magic_power", () -> new Potion(new MobEffectInstance(AEffects.MagicPower.get(),9600,0)));
        StrongMagicPower = POTIONS.register("strong_magic_power", () -> new Potion(new MobEffectInstance(AEffects.MagicPower.get(),1800,1)));

        ManaRegeneration = POTIONS.register("mana_regeneration", () -> new Potion(new MobEffectInstance(AEffects.ManaRegeneration.get(),3600,0)));
        LongManaRegeneration = POTIONS.register("long_mana_regeneration", () -> new Potion(new MobEffectInstance(AEffects.ManaRegeneration.get(),9600,0)));
        StrongManaRegeneration = POTIONS.register("strong_mana_regeneration", () -> new Potion(new MobEffectInstance(AEffects.ManaRegeneration.get(),1800,1)));

        Thorns = POTIONS.register("thorns", () -> new Potion(new MobEffectInstance(AEffects.Thorns.get(),3600,0)));
        LongThorns = POTIONS.register("long_thorns", () -> new Potion(new MobEffectInstance(AEffects.Thorns.get(),9600,0)));
        StrongThorns = POTIONS.register("strong_thorns", () -> new Potion(new MobEffectInstance(AEffects.Thorns.get(),1800,1)));

        Purification = POTIONS.register("purification", () -> new Potion(new MobEffectInstance(AEffects.Purification.get(),1,0)));

        Spelunker = POTIONS.register("spelunker", () -> new Potion(new MobEffectInstance(AEffects.Spelunker.get(),3600,0)));
        LongSpelunker = POTIONS.register("long_spelunker", () -> new Potion(new MobEffectInstance(AEffects.Spelunker.get(),9600,0)));
        StrongSpelunker = POTIONS.register("strong_spelunker", () -> new Potion(new MobEffectInstance(AEffects.Spelunker.get(),1800,1)));

        Extension = POTIONS.register("extension", () -> new Potion(new MobEffectInstance(AEffects.Extension.get(),1,0)));
        StrongExtension = POTIONS.register("strong_extension", () -> new Potion(new MobEffectInstance(AEffects.Extension.get(),1,1)));

        Stride = POTIONS.register("stride", () -> new Potion(new MobEffectInstance(AEffects.Stride.get(),3600,0)));
        LongStride = POTIONS.register("long_stride", () -> new Potion(new MobEffectInstance(AEffects.Stride.get(),9600,0)));
        StrongStride = POTIONS.register("strong_stride", () -> new Potion(new MobEffectInstance(AEffects.Stride.get(),1800,1)));

        // Negative Effects
        BrokenArmor = POTIONS.register("broken_armor", () -> new Potion(new MobEffectInstance(AEffects.BrokenArmor.get(),900,0)));
        LongBrokenArmor = POTIONS.register("long_broken_armor", () -> new Potion(new MobEffectInstance(AEffects.BrokenArmor.get(),1800,0)));
        StrongBrokenArmor = POTIONS.register("strong_broken_armor", () -> new Potion(new MobEffectInstance(AEffects.BrokenArmor.get(),450,1)));

        RupturedArmor = POTIONS.register("ruptured_armor", () -> new Potion(new MobEffectInstance(AEffects.RupturedArmor.get(),900,0)));
        LongRupturedArmor = POTIONS.register("long_ruptured_armor", () -> new Potion(new MobEffectInstance(AEffects.RupturedArmor.get(),1800,0)));
        StrongRupturedArmor = POTIONS.register("strong_ruptured_armor", () -> new Potion(new MobEffectInstance(AEffects.RupturedArmor.get(),450,1)));

        ShatteredShield = POTIONS.register("shattered_shield", () -> new Potion(new MobEffectInstance(AEffects.ShatteredShield.get(),900,0)));
        LongShatteredShield = POTIONS.register("long_shattered_shield", () -> new Potion(new MobEffectInstance(AEffects.ShatteredShield.get(),1800,0)));
        StrongShatteredShield = POTIONS.register("strong_shattered_shield", () -> new Potion(new MobEffectInstance(AEffects.ShatteredShield.get(),450,1)));

        Misfire = POTIONS.register("misfire", () -> new Potion(new MobEffectInstance(AEffects.Misfire.get(),1800,0)));
        LongMisfire = POTIONS.register("long_misfire", () -> new Potion(new MobEffectInstance(AEffects.Misfire.get(),4800,0)));

        Lethargy = POTIONS.register("lethargy", () -> new Potion(new MobEffectInstance(AEffects.Lethargy.get(),1800,0)));
        LongLethargy = POTIONS.register("long_lethargy", () -> new Potion(new MobEffectInstance(AEffects.Lethargy.get(),4800,0)));

        Frail = POTIONS.register("frail", () -> new Potion(new MobEffectInstance(AEffects.Frail.get(),900,0)));
        LongFrail = POTIONS.register("long_frail", () -> new Potion(new MobEffectInstance(AEffects.Frail.get(),1800,0)));
        StrongFrail = POTIONS.register("strong_frail", () -> new Potion(new MobEffectInstance(AEffects.Frail.get(),450,1)));

        Vulnerable = POTIONS.register("vulnerable", () -> new Potion(new MobEffectInstance(AEffects.Vulnerable.get(),900,0)));
        LongVulnerable = POTIONS.register("long_vulnerable", () -> new Potion(new MobEffectInstance(AEffects.Vulnerable.get(),1800,0)));
        StrongVulnerable = POTIONS.register("strong_vulnerable", () -> new Potion(new MobEffectInstance(AEffects.Vulnerable.get(),450,1)));

        Corrosion = POTIONS.register("corrosion", () -> new Potion(new MobEffectInstance(AEffects.Corrosion.get(),900,0)));
        LongCorrosion = POTIONS.register("long_corrosion", () -> new Potion(new MobEffectInstance(AEffects.Corrosion.get(),1800,0)));
        StrongCorrosion = POTIONS.register("strong_corrosion", () -> new Potion(new MobEffectInstance(AEffects.Corrosion.get(),450,1)));

        MagicDrain = POTIONS.register("magic_drain", () -> new Potion(new MobEffectInstance(AEffects.MagicDrain.get(),900,0)));
        LongMagicDrain = POTIONS.register("long_magic_drain", () -> new Potion(new MobEffectInstance(AEffects.MagicDrain.get(),1800,0)));
        StrongMagicDrain = POTIONS.register("strong_magic_drain", () -> new Potion(new MobEffectInstance(AEffects.MagicDrain.get(),450,1)));

        ManaExhaustion = POTIONS.register("mana_exhaustion", () -> new Potion(new MobEffectInstance(AEffects.ManaExhaustion.get(),900,0)));
        LongManaExhaustion = POTIONS.register("long_mana_exhaustion", () -> new Potion(new MobEffectInstance(AEffects.ManaExhaustion.get(),1800,0)));
        StrongManaExhaustion = POTIONS.register("strong_mana_exhaustion", () -> new Potion(new MobEffectInstance(AEffects.ManaExhaustion.get(),450,1)));

        Confusion = POTIONS.register("confusion", ( ) -> new Potion(new MobEffectInstance(AEffects.Confusion.get(),900,0)));
        LongConfusion = POTIONS.register("long_confusion", () -> new Potion(new MobEffectInstance(AEffects.Confusion.get(),1800,0)));
        StrongConfusion = POTIONS.register("strong_confusion", () -> new Potion(new MobEffectInstance(AEffects.Confusion.get(),450,1)));

        Corruption = POTIONS.register("corruption", () -> new Potion(new MobEffectInstance(AEffects.Corruption.get(),1,0)));

        Burning = POTIONS.register("burning", () -> new Potion(new MobEffectInstance(AEffects.Burning.get(),900,0)));
        LongBurning = POTIONS.register("long_burning", () -> new Potion(new MobEffectInstance(AEffects.Burning.get(),1800,0)));
        StrongBurning = POTIONS.register("strong_burning", () -> new Potion(new MobEffectInstance(AEffects.Burning.get(),450,1)));

        Shocked = POTIONS.register("shocked", () -> new Potion(new MobEffectInstance(AEffects.Shocked.get(),900,0)));
        LongShocked = POTIONS.register("long_shocked", () -> new Potion(new MobEffectInstance(AEffects.Shocked.get(),1800,0)));
        StrongShocked = POTIONS.register("strong_shocked", () -> new Potion(new MobEffectInstance(AEffects.Shocked.get(),450,1)));

        Shuffling = POTIONS.register("shuffling", () -> new Potion(new MobEffectInstance(AEffects.Shuffling.get(),1,0)));

        Lightning = POTIONS.register("lightning", () -> new Potion(new MobEffectInstance(AEffects.Lightning.get(),1,0)));
        StrongLightning = POTIONS.register("strong_lightning", () -> new Potion(new MobEffectInstance(AEffects.Lightning.get(),1,1)));

        Reversion = POTIONS.register("reversion", () -> new Potion(new MobEffectInstance(AEffects.Reversion.get(),1,0)));
        StrongReversion = POTIONS.register("strong_reversion", () -> new Potion(new MobEffectInstance(AEffects.Reversion.get(),1,1)));

        Launching = POTIONS.register("launching", () -> new Potion(new MobEffectInstance(AEffects.Launching.get(),1,0)));
        StrongLaunching = POTIONS.register("strong_launching", () -> new Potion(new MobEffectInstance(AEffects.Launching.get(),1,1)));

        Blasting = POTIONS.register("blasting", () -> new Potion(new MobEffectInstance(AEffects.Blasting.get(),1,0)));
        StrongBlasting = POTIONS.register("strong_blasting", () -> new Potion(new MobEffectInstance(AEffects.Blasting.get(),1,1)));

        // Neutral Effects
        Teleportation = POTIONS.register("teleportation", () -> new Potion(new MobEffectInstance(AEffects.Teleportation.get(),1,0)));
        StrongTeleportation = POTIONS.register("strong_teleportation", () -> new Potion(new MobEffectInstance(AEffects.Teleportation.get(),1,1)));

        // Vanilla potions
        HealthBoost = POTIONS.register("health_boost", () -> new Potion(new MobEffectInstance(MobEffects.HEALTH_BOOST,3600,0)));
        LongHealthBoost = POTIONS.register("long_health_boost", () -> new Potion(new MobEffectInstance(MobEffects.HEALTH_BOOST,9600,0)));
        StrongHealthBoost = POTIONS.register("strong_health_boost", () -> new Potion(new MobEffectInstance(MobEffects.HEALTH_BOOST,1800,1)));

        Resistance = POTIONS.register("resistance", () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,3600,0)));
        LongResistance = POTIONS.register("long_resistance", () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,9600,0)));
        StrongResistance = POTIONS.register("strong_resistance", () -> new Potion(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,1800,1)));

        Wither = POTIONS.register("wither", () -> new Potion(new MobEffectInstance(MobEffects.WITHER,900,0)));
        LongWither = POTIONS.register("long_wither", () -> new Potion(new MobEffectInstance(MobEffects.WITHER,1800,0)));
        StrongWither = POTIONS.register("strong_wither", () -> new Potion(new MobEffectInstance(MobEffects.WITHER,450,1)));}
}
