package net.gobies.apothecary.config;

import net.gobies.apothecary.Apothecary;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Apothecary.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientConfig {

    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_ENCHANTED_GLOW;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_POTION_DESCRIPTIONS;
    public static ForgeConfigSpec.ConfigValue<Boolean> ADDITIONAL_POTION_TOOLTIPS;

    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_OVERLAYS;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_ARMOR_OVERLAY;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_ARMOR_TOUGHNESS_OVERLAY;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_RESISTANCE_OVERLAY;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_MAGIC_SHIELDING_OVERLAY;
    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_DAMAGE_NUMBERS;

    public static ForgeConfigSpec.ConfigValue<String> DAMAGE_COLOR;
    public static ForgeConfigSpec.ConfigValue<Double> DAMAGE_NUMBER_SIZE;
    public static ForgeConfigSpec.ConfigValue<String> CRIT_COLOR;
    public static ForgeConfigSpec.ConfigValue<String> HEAL_COLOR;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DAMAGE_TYPE_COLORS;
    public static ForgeConfigSpec.ConfigValue<Boolean> CAP_DAMAGE;

    public static ForgeConfigSpec.ConfigValue<Boolean> ENABLE_DAMAGE_EXPRESSIONS;
    public static ForgeConfigSpec.ConfigValue<Double> EXPRESSION_DAMAGE_PERCENT;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DAMAGE_EXPRESSIONS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> CRIT_EXPRESSIONS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> DAMAGE_TYPE_EXPRESSIONS;
    public static ForgeConfigSpec.ConfigValue<String> DECIMAL_FORMAT;

    static {
        BUILDER.push("General");
        ENABLE_ENCHANTED_GLOW = BUILDER.comment("Enable potions having enchanted glow").define("Glow", false);
        ENABLE_POTION_DESCRIPTIONS = BUILDER.comment("Enable potion descriptions as tooltips").define("Descriptions", false);
        ADDITIONAL_POTION_TOOLTIPS = BUILDER.comment("Shows information about what the potions do in their tooltips").define("Additional_Tooltips", true);
        BUILDER.pop();

        BUILDER.push("Overlays");
        ENABLE_OVERLAYS = BUILDER.comment("Global toggle for all overlays").define("Enable_Overlays", true);
        ENABLE_ARMOR_OVERLAY = BUILDER.comment("Enable armor overlay, displays armor over 20 and 40").define("Armor_Overlay", true);
        ENABLE_ARMOR_TOUGHNESS_OVERLAY = BUILDER.comment("Enable armor toughness overlay, displays armor toughness").define("Armor_Toughness_Overlay", true);
        ENABLE_RESISTANCE_OVERLAY = BUILDER.comment("Enable resistance overlay, displays resistance around armor icons").define("Resistance_Overlay", true);
        ENABLE_MAGIC_SHIELDING_OVERLAY = BUILDER.comment("Enable magic shielding overlay, displays magic shielding").define("Magic_Shielding_Overlay", true);
        BUILDER.pop();

        BUILDER.push("Damage_Numbers");
        ENABLE_DAMAGE_NUMBERS = BUILDER.comment("Enable damage numbers").define("Enable_Damage_Numbers", false);
        DAMAGE_NUMBER_SIZE = BUILDER.comment("Size of damage numbers").defineInRange("Damage_Number_Size", 1.0, 0.0, 5.0);
        DAMAGE_COLOR = BUILDER.comment("Default color for damage numbers").define("Damage_Color", "#FF5555");
        CRIT_COLOR = BUILDER.comment("Default color for critical damage numbers").define("Crit_Color", "#FF5555");
        HEAL_COLOR = BUILDER.comment("Default color for healing numbers").define("Heal_Color", "#55FF55");
        DAMAGE_TYPE_COLORS = BUILDER.comment("Damage type hex colors").defineListAllowEmpty("Damage_Type_Colors", List.of("minecraft:magic=#D966FF", "minecraft:indirect_magic=#D966FF", "minecraft:sonic_boom=#D966FF", "minecraft:thorns=#D966FF", "minecraft:in_fire=#F27100", "minecraft:on_fire=#F27100", "minecraft:lava=#F27100", "minecraft:freeze=#7AD7F0", "minecraft:wither=#736156"), entry -> entry instanceof String s && s.contains("=#"));
        ENABLE_DAMAGE_EXPRESSIONS = BUILDER.comment("Show comic-style expression words above big hits or crits").define("Enable_Damage_Expressions", true);
        EXPRESSION_DAMAGE_PERCENT = BUILDER.comment("Minimum percentage of a target's max health a hit must deal to show a damage expression (0.25 = 25%)").defineInRange("Min_Damage_Percent", 0.25, 0.0, 1.0);
        DAMAGE_EXPRESSIONS = BUILDER.comment("Default expressions when dealing damage above min damage").defineListAllowEmpty("Damage_Expressions", List.of("POW!", "WHACK!", "SMACK!", "CRACK!", "BAM!", "SLASH!", "BONK!"), entry -> entry instanceof String);
        CRIT_EXPRESSIONS = BUILDER.comment("Crit expressions when dealing critical hits").defineList("Crit_Expressions", List.of("CRIT!", "SMASH!", "WHAM!", "CRUNCH!", "THWACK!"), entry -> entry instanceof String);
        DAMAGE_TYPE_EXPRESSIONS = BUILDER.comment("Damage type expressions, allows multiple expressions per damage type and optional hex colors (e.g. 'minecraft:magic=ZAP!', 'minecraft:arrow=HEADSHOT!, BOOM!, #123456')").defineListAllowEmpty("Damage_Type_Expressions", List.of(
                "minecraft:arrow=POW!, BANG!, THWACK!, HEADSHOT!, SNIPE!",
                "minecraft:magic=ZAP!, KAZAM!, SHAZAM!, ARCANE!, HEXED!",
                "minecraft:indirect_magic=ZAP!, KAZAM!, SHAZAM!, ARCANE!, HEXED!"
        ), entry -> entry instanceof String s && s.contains("="));
        DECIMAL_FORMAT = BUILDER.comment("Decimal format for damage numbers (#.## will display 1.23)").define("Decimal_Format", "#");
        CAP_DAMAGE = BUILDER.comment("Cap damage numbers to the targets remaining health").define("Cap_Damage", false);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}