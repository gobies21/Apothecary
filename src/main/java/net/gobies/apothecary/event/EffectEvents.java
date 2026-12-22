package net.gobies.apothecary.event;

import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.effect.Blasting;
import net.gobies.apothecary.effect.Lightning;
import net.gobies.apothecary.effect.PotionSickness;
import net.gobies.apothecary.init.AEffects;
import net.gobies.apothecary.util.BlacklistedEffects;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Objects;

public class EffectEvents {

    public static void register() {
        NeoForge.EVENT_BUS.register(new EffectEvents());
    }

    @SubscribeEvent
    public void onLivingHurt(LivingIncomingDamageEvent event) {
        if (!CommonConfig.APOTHECARY_ENABLED.get()) return;
        LivingEntity livingEntity = event.getEntity();
        DamageSource source = event.getSource();
        float damageDealt = event.getAmount();
        if (source.is(DamageTypes.THORNS)) return;
        if (livingEntity.hasEffect(AEffects.Thorns) && source.getEntity() != null && source.getEntity() instanceof LivingEntity attacker) {
            int amplifier = Objects.requireNonNull(livingEntity.getEffect(AEffects.Thorns)).getAmplifier();
            float damageReflect = (float) (damageDealt * CommonConfig.THORNS_DAMAGE_REFLECT.get() * (amplifier + 1)) + 1;

            DamageSource thornsDamage = new DamageSource(livingEntity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.THORNS), livingEntity, livingEntity);
            attacker.hurt(thornsDamage, damageReflect);
        }
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        MobEffectInstance effectInstance = event.getEffectInstance();

        if (effectInstance.getEffect().is(AEffects.PotionSickness.getKey())) {
            event.setResult(MobEffectEvent.Applicable.Result.APPLY);
            return;
        }
        if (event.getEntity().hasEffect(AEffects.PotionSickness)) return;

        if (event.getEntity().hasEffect(AEffects.Purification) && BlacklistedEffects.isHarmfulEffectApplicable(event.getEntity(), effectInstance)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
        if (event.getEntity().hasEffect(AEffects.Corruption) && BlacklistedEffects.isBeneficialEffectApplicable(event.getEntity(), effectInstance)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }

        if (event.getEntity() instanceof Player) return;
        if (event.getEffectInstance().getEffect().value() == AEffects.Confusion.get()) {
            if (event.getEntity().getMaxHealth() > CommonConfig.CONFUSION_HEALTH_THRESHOLD.get()) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        }
    }

    @SubscribeEvent
    public void onMobEffectRemovable(MobEffectEvent.Remove event) {
        if (event.getEntity() instanceof Player player) {
            if (player.hasEffect(AEffects.PotionSickness)) {
                if (player.getUseItem().is(Items.MILK_BUCKET)) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (player.tickCount % 10 != 0) return;
        if (!CommonConfig.ENABLE_WORLD_EVENTS.get() && !CommonConfig.ENABLE_POTION_SICKNESS.get()) return;

        int beneficialEffectCount = (int) player.getActiveEffects().stream()
                .filter(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL)
                .filter(instance -> instance.getEffect().value() != MobEffects.HEAL.value())
                .filter(instance -> instance.getEffect().value() != AEffects.Extension.get())
                .count();

        boolean hasPotionSickness = player.hasEffect(AEffects.PotionSickness);
        int maxAllowedEffects = CommonConfig.POTION_SICKNESS_MAX_EFFECTS.get();
        int amplifier = (beneficialEffectCount - maxAllowedEffects) - 1;

        if (beneficialEffectCount > maxAllowedEffects && !hasPotionSickness) {
            player.addEffect(new MobEffectInstance(AEffects.PotionSickness, 320, amplifier));
            if (CommonConfig.POTION_SICKNESS_INSTANT_EFFECT.get()) {
                PotionSickness.applyRandomNegativeEffects(player, 1);
            }
            return;
        }

        if (hasPotionSickness && beneficialEffectCount > maxAllowedEffects) {
            MobEffectInstance potionSickness = player.getEffect(AEffects.PotionSickness);
            if (potionSickness != null && (potionSickness.getDuration() < 290 || potionSickness.getAmplifier() != amplifier)) {
                if (potionSickness.getAmplifier() > amplifier) {
                    player.removeEffect(AEffects.PotionSickness);
                }
                player.addEffect(new MobEffectInstance(AEffects.PotionSickness, 320, amplifier, false, true, true));
            }
        }
        if (beneficialEffectCount <= maxAllowedEffects) {
            player.removeEffect(AEffects.PotionSickness);
        }
    }

    @SubscribeEvent
    public void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob && mob.hasEffect(AEffects.Confusion)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity livingEntity = event.getEntity();
        if (event.getEffectInstance().getEffect().value() == AEffects.Confusion.get()) {
            if (livingEntity instanceof Mob mob) {
                mob.setTarget(null);
            }
        }
        if (event.getEffectInstance().getEffect().value() == AEffects.Burning.get()) {
            livingEntity.setRemainingFireTicks(25);
        }
    }

    @SubscribeEvent
    public void onEffectExpired(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null) {
            if (event.getEffectInstance().getEffect().is(AEffects.Flight.getKey())) {
                if (event.getEntity() instanceof Player player) {
                    removeFlight(player);
                }
            }
        }
        if (event.getEffectInstance() != null) {
            if (event.getEffectInstance().getEffect().is(AEffects.Flight.getKey())) {
                event.getEntity().setRemainingFireTicks(0);
                event.getEntity().extinguishFire();
            }
        }
    }

    @SubscribeEvent
    public void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEffect().is(AEffects.Flight.getKey())) {
            if (event.getEntity() instanceof Player player) {
                removeFlight(player);
            }
        }
        if (event.getEffect().is(AEffects.Burning.getKey())) {
            event.getEntity().setRemainingFireTicks(0);
            event.getEntity().extinguishFire();
        }
    }

    private static void removeFlight(Player player) {
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult().getType() != HitResult.Type.BLOCK) return;
        if (!(event.getProjectile() instanceof ThrownPotion thrownPotion)) return;
        if (thrownPotion.level().isClientSide()) return;

        Level level = thrownPotion.level();
        Vec3 hitPos = event.getRayTraceResult().getLocation();
        PotionContents contents = thrownPotion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);

        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (effect.is(AEffects.Blasting)) {
                Blasting.explode(level, thrownPotion.getOwner(), event.getRayTraceResult().getLocation(), effect.getAmplifier());
                break;
            } else if (effect.is(AEffects.Lightning)) {
                Lightning.summonLightning(level, hitPos, effect.getAmplifier());
                break;
            }
        }
    }
}
