package net.gobies.apothecary.event;

import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.init.AEffects;
import net.gobies.apothecary.network.DamageNumberPacket;
import net.gobies.apothecary.network.PacketHandler;
import net.gobies.apothecary.util.DurationUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class WorldEvents {

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new WorldEvents());
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!CommonConfig.APOTHECARY_ENABLED.get()) return;
        if (event.isCanceled()) return;
        LivingEntity livingEntity = event.getEntity();
        Entity entity = event.getSource().getEntity();
        if (livingEntity != null && CommonConfig.ENABLE_WORLD_EVENTS.get()) {
            float damageAmount = event.getAmount();
            int randomMediumDuration = DurationUtils.getRandomMediumDuration();
            int randomShortDuration = DurationUtils.getRandomShortDuration();
            int randomVeryShortDuration = DurationUtils.getRandomVeryShortDuration();
            int randomLongDuration = DurationUtils.getRandomLongDuration();
            int baseAmplifier = 0;
            int rangedAmplifier = livingEntity.getRandom().nextFloat() < 0.75 ? 0 : 1;
            MobEffectInstance currentEffect = livingEntity.getEffect(AEffects.BrokenArmor.get());
            int newAmplifier = (currentEffect != null) ? Math.min(currentEffect.getAmplifier() + 1, 4) : 0;
            if (event.getSource().is(DamageTypes.EXPLOSION) || event.getSource().is(DamageTypes.PLAYER_EXPLOSION)) {
                if (CommonConfig.ENABLE_BROKEN_ARMOR.get()) {
                    if (livingEntity.getArmorValue() > 0) {
                        if (livingEntity.getRandom().nextFloat() < 0.4) {
                            livingEntity.addEffect(new MobEffectInstance(AEffects.BrokenArmor.get(), randomLongDuration, newAmplifier));

                        }
                    }
                    if (CommonConfig.ENABLE_RUPTURED_ARMOR.get()) {
                        if (damageAmount > 10.0) {
                            currentEffect = livingEntity.getEffect(AEffects.RupturedArmor.get());
                            newAmplifier = (currentEffect != null) ? Math.min(currentEffect.getAmplifier() + 1, 2) : 0;
                            if (livingEntity.getRandom().nextFloat() < 0.1) {
                                livingEntity.addEffect(new MobEffectInstance(AEffects.RupturedArmor.get(), randomMediumDuration, newAmplifier));
                            }
                        }
                    }
                }
            }

            if (CommonConfig.ENABLE_SHOCKED.get()) {
                if (event.getSource().is(DamageTypes.LIGHTNING_BOLT)) {
                    livingEntity.addEffect(new MobEffectInstance(AEffects.Shocked.get(), randomVeryShortDuration, rangedAmplifier));
                }
            }

            if (CommonConfig.ENABLE_FRAIL.get()) {
                if (entity instanceof Mob mob && mob.isAggressive()) {
                    currentEffect = livingEntity.getEffect(AEffects.Frail.get());
                    newAmplifier = (currentEffect != null) ? Math.min(currentEffect.getAmplifier() + 1, 2) : 0;
                    if (livingEntity.getRandom().nextFloat() < 0.05) {
                        livingEntity.addEffect(new MobEffectInstance(AEffects.Frail.get(), randomMediumDuration, newAmplifier));
                    }
                }
            }

            if (CommonConfig.ENABLE_RUPTURED_ARMOR.get()) {
                if (entity instanceof PiglinBrute) {
                    currentEffect = livingEntity.getEffect(AEffects.RupturedArmor.get());
                    newAmplifier = (currentEffect != null) ? Math.min(currentEffect.getAmplifier() + 1, 2) : 0;
                    if (livingEntity.getArmorValue() > 4) {
                        livingEntity.addEffect(new MobEffectInstance(AEffects.RupturedArmor.get(), randomShortDuration, newAmplifier));
                    }
                }
            }

            if (CommonConfig.ENABLE_BURNING.get()) {
                if (entity instanceof Blaze) {
                    if (livingEntity.getRandom().nextFloat() < 0.25) {
                        livingEntity.addEffect(new MobEffectInstance(AEffects.Burning.get(), randomShortDuration, baseAmplifier));
                    }
                }
            }

            if (CommonConfig.ENABLE_CONFUSION.get()) {
                if (entity instanceof Illusioner) {
                    if (livingEntity.getRandom().nextFloat() < 0.1) {
                        livingEntity.addEffect(new MobEffectInstance(AEffects.Confusion.get(), randomShortDuration, baseAmplifier));
                    }
                }
            }
            if (CommonConfig.ENABLE_LETHARGY.get()) {
                if (event.getSource().is(DamageTypes.ARROW) || event.getSource().getDirectEntity() instanceof AbstractArrow) {
                    if (livingEntity.isUsingItem() && (livingEntity.getUseItem().getItem() instanceof ProjectileWeaponItem)) {
                        if (livingEntity.getRandom().nextFloat() < 0.1) {
                            livingEntity.addEffect(new MobEffectInstance(AEffects.Lethargy.get(), DurationUtils.getRandomShortDuration(), 0));
                        }
                    }
                }
            }
        }
    }

    private static int critTargetId = -1;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onCrit(CriticalHitEvent event) {
        if (event.getEntity().level().isClientSide() || event.getTarget() == null) return;
        boolean isCrit = event.getResult() == Event.Result.ALLOW || (event.getResult() == Event.Result.DEFAULT && event.isVanillaCritical());

        critTargetId = isCrit ? event.getTarget().getId() : -1;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;

        boolean crit = entity.getId() == critTargetId;
        critTargetId = -1;

        if (event.getAmount() > 0.05F) {
            int type = crit ? -2 : level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getId(event.getSource().type());
            PacketHandler.sendNear(new DamageNumberPacket(entity.getId(), event.getAmount(), type), level, entity.getX(), entity.getY(), entity.getZ(), 24.0);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public void onHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level() instanceof ServerLevel level && event.getAmount() > 0.05F && entity.getHealth() < entity.getMaxHealth()) {
            PacketHandler.sendNear(new DamageNumberPacket(entity.getId(), event.getAmount(), -1), level, entity.getX(), entity.getY(), entity.getZ(), 24.0);
        }
    }
}