package net.gobies.apothecary.util;

import net.minecraftforge.fml.ModList;

public class ModLoadedUtil {

    private static final boolean moreArtifacts = ModList.get().isLoaded("moreartifacts");
    private static final boolean ironsSpellbooks = ModList.get().isLoaded("irons_spellbooks");
    private static final boolean spartanWeaponry = ModList.get().isLoaded("spartanweaponry");

    public static boolean isMoreArtifactsLoaded() {
        return moreArtifacts;
    }
    public static boolean isIronsSpellbooksLoaded() {
        return ironsSpellbooks;
    }
    public static boolean isSpartanWeaponryLoaded() {
        return spartanWeaponry;
    }
}
