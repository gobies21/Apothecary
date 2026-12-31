package net.gobies.apothecary.compat.ironsspellbooks;

import io.redspace.ironsspellbooks.entity.mobs.dead_king_boss.DeadKingBoss;
import io.redspace.ironsspellbooks.entity.mobs.necromancer.NecromancerEntity;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.spells.SpellDamageSource;
import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.init.AAttributes;
import net.gobies.apothecary.init.AEffects;
import net.gobies.apothecary.util.AUtils;
import net.gobies.apothecary.util.DurationUtils;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class IronsSpellbooksCompat {

    public static void loadCompat() {
        NeoForge.EVENT_BUS.register(new IronsSpellbooksCompat());
    }

    @SubscribeEvent
    public void onLivingHurt(LivingIncomingDamageEvent event) {
        if (!CommonConfig.APOTHECARY_ENABLED.get()) return;
        if (CommonConfig.ENABLE_WORLD_EVENTS.get()) {
            LivingEntity entity = event.getEntity();
            Entity mob = event.getSource().getEntity();
            int randomShortDuration = DurationUtils.getRandomShortDuration();
            int randomLongDuration = DurationUtils.getRandomLongDuration();
            MobEffectInstance currentEffect = entity.getEffect(AEffects.MagicDrain);
            int newAmplifier = (currentEffect != null) ? Math.min(currentEffect.getAmplifier() + 1, 2) : 0;
            if (mob instanceof NecromancerEntity || (mob instanceof DeadKingBoss)) {
                if (entity.getRandom().nextFloat() < 0.05) {
                    entity.addEffect(new MobEffectInstance(AEffects.MagicDrain, randomShortDuration, newAmplifier));
                }
                currentEffect = entity.getEffect(AEffects.ManaExhaustion);
                newAmplifier = (currentEffect != null) ? Math.min(currentEffect.getAmplifier() + 1, 2) : 0;
                if (entity.getRandom().nextFloat() < 0.05) {
                    entity.addEffect(new MobEffectInstance(AEffects.ManaExhaustion, randomLongDuration, newAmplifier));
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onSpellDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        if (!(event.getSource() instanceof SpellDamageSource spellSource)) return;

        float finalAmount = event.getAmount();

        if (spellSource.getEntity() instanceof LivingEntity attacker) {
            var attribute = attacker.getAttribute(AAttributes.MAGIC_DAMAGE);
            if (attribute != null) {
                double flatBonus = 0.0D;
                double multiplier = 1.0D;

                for (var modifier : attribute.getModifiers()) {
                    if (modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                        flatBonus += modifier.amount();
                    } else if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE) {
                        multiplier += modifier.amount();
                    } else if (modifier.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
                        multiplier *= (1.0D + modifier.amount());
                    }
                }

                finalAmount += AUtils.getMagicDamage(flatBonus);
                finalAmount *= AUtils.getMagicDamage(multiplier);
            }
        }

        if (victim.getAttribute(AAttributes.MAGIC_SHIELDING) != null) {
            double magicResistance = AAttributes.getMagicResistanceValue(victim);
            double halvedResistance = magicResistance * 0.5D;
            finalAmount *= AUtils.getMagicShielding(halvedResistance);
        }

        event.setAmount(Math.max(0.0F, finalAmount));
    }

    public static Holder<Attribute> manaRegenerationAttribute() {
        return AttributeRegistry.MANA_REGEN;
    }
}

