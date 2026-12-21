package net.gobies.apothecary.compat.spartanweaponry;

import net.gobies.apothecary.util.AUtils;
import net.gobies.apothecary.util.ModLoadedUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.registries.ForgeRegistries;

public class SpartanWeaponryCompat {

    public static boolean isOilDisabled(ItemStack stack) {
        if (!stack.hasTag()) return false;
        Potion potion = null;
        if (stack.getTag() != null && ModLoadedUtil.isSpartanWeaponryLoaded()) {
            potion = ForgeRegistries.POTIONS.getValue(ResourceLocation.tryParse(stack.getTag().getCompound("Oil").getString("Potion")));
        }
        return potion != null && potion != Potions.EMPTY && AUtils.isPotionDisabled(potion);
    }
}
