package net.gobies.apothecary.util;

import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.init.AEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AUtils {

    /**
     * The final damage multiplier value of the damage multiplier attribute
     * Returns the damage multiplier as a percentage, e.g. 1.5 = 50%
     */
    public static float getDamageMultiplier(double damageMultiplier) {
        return (float) damageMultiplier;
    }

    /**
     * The final magic damage multiplier value of the magic damage attribute
     * Returns the damage multiplier as a percentage, e.g. 1.5 = 50%
     */
    public static float getMagicDamage(double magicDamage) {
        return (float) magicDamage;
    }

    /**
     * The final projectile damage multiplier value of the projectile damage attribute
     * Returns the damage multiplier as a percentage, e.g. 1.5 = 50%
     */
    public static float getProjectileDamage(double projectileDamage) {
        return (float) (projectileDamage);
    }

    /**
     * The final projectile velocity multiplier value of the projectile velocity attribute
     * Returns the damage multiplier as a percentage, e.g. 1.5 = 50%
     */
    public static float getProjectileVelocity(double projectileVelocity) {
        return (float) (projectileVelocity);
    }

    /**
     * The final draw speed multiplier value of the draw speed attribute
     * Returns the draw speed as a percentage, e.g. 1.5 = 50%
     */
    public static int getDrawSpeed(double drawSpeed, int ticks) {
        double speed = drawSpeed - 1.0;
        if (speed == 0.0) return 0;

        int currentTick = (int) Math.floor(ticks * speed);
        int previousTick = (int) Math.floor((ticks - 1) * speed);

        return currentTick - previousTick;
    }

    /**
     * The final damage resistance value of the damage resistance attribute
     * Example: a damage resistance value of 1.2 will be converted into 0.8
     * Damage * 0.8 = 20% damage resistance
     */
    public static float getDamageResistance(double damageResistance) {
        double resistanceCap = CommonConfig.MAX_DAMAGE_RESISTANCE.get();

        if (damageResistance >= 1.0) {
            double damageReduction = damageResistance - 1.0;
            damageReduction = Math.min(damageReduction, resistanceCap);
            return (float) (1.0 - damageReduction);
        } else {
            double vulnerability = 1.0 - damageResistance;
            return (float) (1.0 + vulnerability);
        }
    }

    /**
     * The final damage resistance value of the magic resistance attribute
     * Example: a magic resistance value of 5 will be converted to 0.75
     * Damage * 0.75 = 25% magic resistance
     */
    public static float getMagicShielding(double magicShielding) {
        double magicReduction = Math.min(magicShielding * 0.05, 1.0);
        return (float) (1.0 - magicReduction);
    }

    /**
     * The final jump height value of the jump height attribute
     * Example: a jump height value of 1.5 will be converted to 0.5
     * Jump Height + 0.5 = +0.5 extra jump height in blocks
     */
    public static double getJumpVelocity(double jumpHeight) {
        double targetHeight = 1.25D + (jumpHeight - 1.0D);
        return Math.sqrt(0.16D * targetHeight);
    }

    /**
     * The final fall distance value of the jump height attribute
     * Example: a jump height value of 1.5 will be converted to 0.5
     * Jump Height + 0.5 = +0.5 max fall damage distance
     */
    public static float getFallDistanceModifier(double jumpHeight) {
        return (float) (jumpHeight - 1) * 2;
    }

    /**
     * The final dig speed value of the dig speed attribute
     * Returns the dig speed as a percentage, e.g. 1.5 = 50%
     */
    public static float getDigSpeedMultiplier(double digSpeed) {
        return (float) digSpeed;
    }

    private record ValidPotion(Holder<Potion> potion, int amplifier, int weight) {}

    public static ItemStack determinePotionByRarity(RandomSource random) {
        List<? extends String> entries = CommonConfig.POTION_SELECTOR.get();
        List<ValidPotion> validPotions = new ArrayList<>();
        int totalWeight = 0;

        for (String entry : entries) {
            if (entry == null || entry.isEmpty()) continue;

            int index = entry.indexOf(',');
            if (index <= 0 || index == entry.length() - 1) continue;

            try {
                String potionId = entry.substring(0, index).trim();
                ResourceLocation resourceLocation = ResourceLocation.tryParse(potionId);
                Holder<Potion> potion = resourceLocation != null ? BuiltInRegistries.POTION.getHolder(resourceLocation).orElse(null) : null;
                if (potion == null || potion.value().getEffects().isEmpty()) continue;

                int amplifier = 0;
                int weight;

                int nextIndex = entry.indexOf(',', index + 1);
                if (nextIndex > index) {
                    amplifier = Math.max(0, Integer.parseInt(entry.substring(index + 1, nextIndex).trim()));
                    weight = Integer.parseInt(entry.substring(nextIndex + 1).trim());
                } else {
                    weight = Integer.parseInt(entry.substring(index + 1).trim());
                }

                if (weight <= 0) continue;

                validPotions.add(new ValidPotion(potion, amplifier, weight));
                totalWeight += weight;
            } catch (NumberFormatException e) {
                Apothecary.LOGGER.warn("Invalid potion selector config entry: {}", entry);
            }
        }

        if (totalWeight <= 0) {
            return PotionContents.createItemStack(Items.SPLASH_POTION, Potions.POISON);
        }

        int roll = random.nextInt(totalWeight);
        int sum = 0;
        ValidPotion selected = validPotions.getFirst();

        for (ValidPotion entry : validPotions) {
            sum += entry.weight;
            if (roll < sum) {
                selected = entry;
                break;
            }
        }

        ItemStack stack = PotionContents.createItemStack(Items.SPLASH_POTION, selected.potion);
        if (selected.amplifier > 0) {
            List<MobEffectInstance> effects = new ArrayList<>();
            for (MobEffectInstance effect : selected.potion.value().getEffects()) {
                effects.add(new MobEffectInstance(effect.getEffect(), effect.getDuration(), selected.amplifier));
            }
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.of(selected.potion), Optional.empty(), effects));
        }

        return stack;
    }

    public static void spawnPortalParticles(ServerLevel world, Vec3 position) {
        if (position != null && world != null) {
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        Vec3 particlePos = position.add(x * 0.3, y * 0.5, z * 0.3);
                        for (ServerPlayer player : world.players()) {
                            world.sendParticles(player, ParticleTypes.PORTAL, true, particlePos.x, particlePos.y, particlePos.z, 10, 0.1D, 0.1D, 0.1D, 0.1D);
                        }
                    }
                }
            }
        }
    }

    public static float getViewRange(MobEffectInstance blindness) {
        return Math.max(4.5F, 12.0F - blindness.getAmplifier() * 2.5F);
    }

    public static boolean isPotionDisabled(Potion potion) {
        ResourceLocation key = BuiltInRegistries.POTION.getKey(potion);
        if (key == null || !key.getNamespace().equals(Apothecary.MOD_ID)) return false;
        if (!CommonConfig.APOTHECARY_ENABLED.get() || !CommonConfig.POTIONS_ENABLED.get()) return true;
        for (MobEffectInstance instance : potion.getEffects()) {
            if (instance.is(MobEffects.WITHER) && !CommonConfig.ENABLE_WITHER.get()) return true;
            if (instance.is(MobEffects.HEALTH_BOOST) && !CommonConfig.ENABLE_HEALTH_BOOST.get()) return true;
            if (instance.is(MobEffects.DAMAGE_RESISTANCE) && !CommonConfig.ENABLE_RESISTANCE.get()) return true;
            if (instance.is(AEffects.Archery) && !CommonConfig.ENABLE_ARCHERY.get()) return true;
            if (instance.is(AEffects.Blasting) && !CommonConfig.ENABLE_BLASTING.get()) return true;
            if (instance.is(AEffects.BrokenArmor) && !CommonConfig.ENABLE_BROKEN_ARMOR.get()) return true;
            if (instance.is(AEffects.Burning) && !CommonConfig.ENABLE_BURNING.get()) return true;
            if (instance.is(AEffects.Confusion) && !CommonConfig.ENABLE_CONFUSION.get()) return true;
            if (instance.is(AEffects.Corrosion) && !CommonConfig.ENABLE_CORROSION.get()) return true;
            if (instance.is(AEffects.Corruption) && !CommonConfig.ENABLE_CORRUPTION.get()) return true;
            if (instance.is(AEffects.DiamondSkin) && !CommonConfig.ENABLE_DIAMOND_SKIN.get()) return true;
            if (instance.is(AEffects.Extension) && !CommonConfig.ENABLE_EXTENSION.get()) return true;
            if (instance.is(AEffects.Flight) && !CommonConfig.ENABLE_FLIGHT.get()) return true;
            if (instance.is(AEffects.Frail) && !CommonConfig.ENABLE_FRAIL.get()) return true;
            if (instance.is(AEffects.IronSkin) && !CommonConfig.ENABLE_IRON_SKIN.get()) return true;
            if (instance.is(AEffects.Launching) && !CommonConfig.ENABLE_LAUNCHING.get()) return true;
            if (instance.is(AEffects.Lethargy) && !CommonConfig.ENABLE_LETHARGY.get()) return true;
            if (instance.is(AEffects.Lightning) && !CommonConfig.ENABLE_LIGHTNING.get()) return true;
            if (instance.is(AEffects.MagicDrain) && !CommonConfig.ENABLE_MAGIC_DRAIN.get()) return true;
            if (instance.is(AEffects.MagicPower) && !CommonConfig.ENABLE_MAGIC_POWER.get()) return true;
            if (instance.is(AEffects.MagicShield) && !CommonConfig.ENABLE_MAGIC_SHIELD.get()) return true;
            if (instance.is(AEffects.ManaExhaustion) && !CommonConfig.ENABLE_MANA_EXHAUSTION.get()) return true;
            if (instance.is(AEffects.ManaRegeneration) && !CommonConfig.ENABLE_MANA_REGENERATION.get()) return true;
            if (instance.is(AEffects.Misfire) && !CommonConfig.ENABLE_MISFIRE.get()) return true;
            if (instance.is(AEffects.PotionSickness) && !CommonConfig.ENABLE_POTION_SICKNESS.get()) return true;
            if (instance.is(AEffects.Purification) && !CommonConfig.ENABLE_PURIFICATION.get()) return true;
            if (instance.is(AEffects.QuickDraw) && !CommonConfig.ENABLE_QUICK_DRAW.get()) return true;
            if (instance.is(AEffects.Reach) && !CommonConfig.ENABLE_REACH.get()) return true;
            if (instance.is(AEffects.Repairing) && !CommonConfig.ENABLE_REPAIRING.get()) return true;
            if (instance.is(AEffects.Reversion) && !CommonConfig.ENABLE_REVERSION.get()) return true;
            if (instance.is(AEffects.RupturedArmor) && !CommonConfig.ENABLE_RUPTURED_ARMOR.get()) return true;
            if (instance.is(AEffects.Shocked) && !CommonConfig.ENABLE_SHOCKED.get()) return true;
            if (instance.is(AEffects.ShatteredShield) && !CommonConfig.ENABLE_SHATTERED_SHIELD.get()) return true;
            if (instance.is(AEffects.Shuffling) && !CommonConfig.ENABLE_SHUFFLING.get()) return true;
            if (instance.is(AEffects.Spelunker) && !CommonConfig.ENABLE_SPELUNKER.get()) return true;
            if (instance.is(AEffects.Stride) && !CommonConfig.ENABLE_STRIDE.get()) return true;
            if (instance.is(AEffects.Teleportation) && !CommonConfig.ENABLE_TELEPORTATION.get()) return true;
            if (instance.is(AEffects.Thorns) && !CommonConfig.ENABLE_THORNS.get()) return true;
            if (instance.is(AEffects.Vulnerable) && !CommonConfig.ENABLE_VULNERABLE.get()) return true;
            if (instance.is(AEffects.Wrath) && !CommonConfig.ENABLE_WRATH.get()) return true;
        }
        return false;
    }
}
