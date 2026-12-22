package net.gobies.apothecary.mixin;

import net.gobies.apothecary.config.CommonConfig;
import net.gobies.apothecary.util.AUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Witch.class)
public abstract class WitchMixin {

    @Unique
    private int apothecary$potionsThrown = 0;

    @Unique
    private long apothecary$lastCooldownTime = 0;

    @Unique
    private long apothecary$lastHealTime = 0;

    @Inject(
            method = "performRangedAttack",
            at = @At("HEAD"),
            cancellable = true
    )
    private void apothecaryPotions(LivingEntity pTarget, float pDistanceFactor, CallbackInfo ci) {
        if (!CommonConfig.APOTHECARY_ENABLED.get()) return;
        if (CommonConfig.ENABLE_WORLD_EVENTS.get()) {
            Witch witch = (Witch) (Object) this;
            long currentTime = witch.level().getGameTime();

            if (!witch.isDrinkingPotion() && pTarget instanceof Player player) {
                if (currentTime - apothecary$lastCooldownTime < 20L * CommonConfig.WITCH_POTION_COOLDOWN.get()) {
                    return;
                }

                if (apothecary$potionsThrown < CommonConfig.WITCH_POTION_COUNT.get()) {
                    ItemStack potionStack = AUtils.determinePotionByRarity(witch.getRandom());
                    List<MobEffectInstance> effects = new ArrayList<>();
                    potionStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects().forEach(effects::add);

                    if (!effects.isEmpty() && !player.hasEffect(effects.getFirst().getEffect())) {
                        ThrownPotion thrownPotion = new ThrownPotion(witch.level(), witch);
                        double d0 = player.getX() + player.getDeltaMovement().x - witch.getX();
                        double d1 = player.getEyeY() - (double) 1.1F - witch.getY();
                        double d2 = player.getZ() + player.getDeltaMovement().z - witch.getZ();
                        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
                        thrownPotion.setItem(potionStack);
                        thrownPotion.setXRot(thrownPotion.getXRot() + 20.0F);
                        thrownPotion.shoot(d0, d1 + d3 * 0.2, d2, 0.75F, 8.0F);
                        if (!witch.isSilent()) {
                            witch.level().playSound(null, witch.getX(), witch.getY(), witch.getZ(), SoundEvents.WITCH_THROW, witch.getSoundSource(), 1.0F, 0.8F + witch.getRandom().nextFloat() * 0.4F);
                        }

                        witch.level().addFreshEntity(thrownPotion);
                        apothecary$potionsThrown++;

                        if (apothecary$potionsThrown >= CommonConfig.WITCH_POTION_COUNT.get()) {
                            apothecary$lastCooldownTime = currentTime;
                            apothecary$potionsThrown = 0;
                        }

                        ci.cancel();
                    }
                } else {
                    apothecary$lastCooldownTime = currentTime;
                    apothecary$potionsThrown = 0;
                }
            }
        }
    }

    @Redirect(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/Witch;getHealth()F"
            )
    )
    private float checkCooldown(Witch witch) {
        if (CommonConfig.APOTHECARY_ENABLED.get() && CommonConfig.ENABLE_WORLD_EVENTS.get()) {
            long time = witch.level().getGameTime();
            if (time - apothecary$lastHealTime < (20L * CommonConfig.WITCH_HEAL_COOLDOWN.get())) {
                return witch.getMaxHealth();
            }
        }
        return witch.getHealth();
    }

    @Inject(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/Witch;setUsingItem(Z)V"
            )
    )
    private void setHealTime(CallbackInfo ci) {
        Witch witch = (Witch) (Object) this;
        if (witch.getMainHandItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.HEALING)) {
            apothecary$lastHealTime = witch.level().getGameTime();
        }
    }
}