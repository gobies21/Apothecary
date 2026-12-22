package net.gobies.apothecary.compat.spartanweaponry;

import net.gobies.apothecary.util.AUtils;
import net.gobies.apothecary.util.ModLoadedUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.component.CustomData;

public class SpartanWeaponryCompat {


    public static boolean isOilDisabled(ItemStack stack) {
        if (!stack.has(DataComponents.CUSTOM_DATA)) return false;
        Potion potion = null;
        if (ModLoadedUtil.isSpartanWeaponryLoaded()) {
            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            potion = BuiltInRegistries.POTION.get(ResourceLocation.tryParse(tag.getCompound("Oil").getString("Potion")));
        }
        return potion != null && AUtils.isPotionDisabled(potion);
    }
}
