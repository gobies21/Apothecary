package net.gobies.apothecary.event;
import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.effect.Blasting;
import net.gobies.apothecary.effect.Lightning;
import net.gobies.apothecary.effect.PotionSickness;
import net.gobies.apothecary.init.AEffects;
import net.gobies.apothecary.util.BlacklistedEffects;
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
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Objects;

public class EffectEvents {

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new EffectEvents());
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!CommonConfig.APOTHECARY_ENABLED.get()) return;
        LivingEntity livingEntity = event.getEntity();
        DamageSource source = event.getSource();
        float damageDealt = event.getAmount();
        if (source.is(DamageTypes.THORNS)) return;
        if (livingEntity.hasEffect(AEffects.Thorns.get()) && source.getEntity() != null && source.getEntity() instanceof LivingEntity attacker) {
            int amplifier = Objects.requireNonNull(livingEntity.getEffect(AEffects.Thorns.get())).getAmplifier();
            float damageReflect = (float) (damageDealt * CommonConfig.THORNS_DAMAGE_REFLECT.get() * (amplifier + 1)) + 1;

            DamageSource thornsDamage = new DamageSource(livingEntity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.THORNS), livingEntity, livingEntity);
            attacker.hurt(thornsDamage, damageReflect);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        MobEffectInstance effectInstance = event.getEffectInstance();

        if (effectInstance.getEffect() == AEffects.PotionSickness.get()) {
            event.setResult(MobEffectEvent.Result.ALLOW);
            return;
        }
        if (event.getEntity().hasEffect(AEffects.PotionSickness.get())) return;

        if (event.getEntity().hasEffect(AEffects.Purification.get()) && BlacklistedEffects.isHarmfulEffectApplicable(event.getEntity(), effectInstance)) {
            event.setResult(MobEffectEvent.Result.DENY);
        }
        if (event.getEntity().hasEffect(AEffects.Corruption.get()) && BlacklistedEffects.isBeneficialEffectApplicable(event.getEntity(), effectInstance)) {
            event.setResult(MobEffectEvent.Result.DENY);
        }

        if (event.getEntity() instanceof Player) return;
        if (event.getEffectInstance().getEffect() == AEffects.Confusion.get()) {
            if (event.getEntity().getMaxHealth() > CommonConfig.CONFUSION_HEALTH_THRESHOLD.get()) {
                event.setResult(Event.Result.DENY);
            }
        }
    }

    @SubscribeEvent
    public void onMobEffectRemovable(MobEffectEvent.Remove event) {
        if (event.getEntity() instanceof Player player) {
            if (player.hasEffect(AEffects.PotionSickness.get())) {
                if (player.getUseItem().is(Items.MILK_BUCKET)) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.side.isClient()) return;

        Player player = event.player;
        if (player.tickCount % 10 != 0) return;
        if (!CommonConfig.ENABLE_WORLD_EVENTS.get() && !CommonConfig.ENABLE_POTION_SICKNESS.get()) return;

        int beneficialEffectCount = (int) player.getActiveEffects().stream()
                .filter(instance -> instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL)
                .filter(instance -> instance.getEffect() != MobEffects.HEAL)
                .filter(instance -> instance.getEffect() != AEffects.Extension.get())
                .count();

        boolean hasPotionSickness = player.hasEffect(AEffects.PotionSickness.get());
        int maxAllowedEffects = CommonConfig.POTION_SICKNESS_MAX_EFFECTS.get();
        int amplifier = (beneficialEffectCount - maxAllowedEffects) - 1;

        if (beneficialEffectCount > maxAllowedEffects && !hasPotionSickness) {
            player.addEffect(new MobEffectInstance(AEffects.PotionSickness.get(), 320, amplifier));
            if (CommonConfig.POTION_SICKNESS_INSTANT_EFFECT.get()) {
                PotionSickness.applyRandomNegativeEffects(player, 1);
            }
            return;
        }

        if (hasPotionSickness && beneficialEffectCount > maxAllowedEffects) {
            MobEffectInstance potionSickness = player.getEffect(AEffects.PotionSickness.get());
            if (potionSickness != null && (potionSickness.getDuration() < 290 || potionSickness.getAmplifier() != amplifier)) {
                if (potionSickness.getAmplifier() > amplifier) {
                    player.removeEffect(AEffects.PotionSickness.get());
                }
                player.addEffect(new MobEffectInstance(AEffects.PotionSickness.get(), 320, amplifier, false, true, true));
            }
        }
        if (beneficialEffectCount <= maxAllowedEffects) {
            player.removeEffect(AEffects.PotionSickness.get());
        }
    }

    @SubscribeEvent
    public void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob && mob.hasEffect(AEffects.Confusion.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance().getEffect() == AEffects.Confusion.get()) {
            if (event.getEntity() instanceof Mob mob) {
                mob.setTarget(null);
            }
        }
    }

    @SubscribeEvent
    public void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult().getType() != HitResult.Type.BLOCK) return;
        if (!(event.getProjectile() instanceof ThrownPotion thrownPotion)) return;
        if (thrownPotion.level().isClientSide()) return;

        Level level = thrownPotion.level();
        Vec3 hitPos = event.getRayTraceResult().getLocation();

        for (MobEffectInstance effect : PotionUtils.getMobEffects(thrownPotion.getItem())) {
            if (effect.getEffect() == AEffects.Blasting.get()) {
                Blasting.explode(level, thrownPotion.getOwner(), event.getRayTraceResult().getLocation(), effect.getAmplifier());
                break;
            } else if (effect.getEffect() == AEffects.Lightning.get()) {
                Lightning.summonLightning(level, hitPos, effect.getAmplifier());
                break;
            }
        }
    }
}
