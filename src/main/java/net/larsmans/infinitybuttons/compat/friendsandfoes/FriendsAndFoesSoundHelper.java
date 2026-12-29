package net.larsmans.infinitybuttons.compat.friendsandfoes;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/**
 * Safely resolves Friends&amp;Foes {@link SoundEvent} instances from the built-in sound registry
 * with vanilla fallbacks so missing or renamed sounds never throw when Friends&amp;Foes is absent.
 */
public final class FriendsAndFoesSoundHelper {

    public static final ResourceLocation SOUND_COPPER_GOLEM_SPIN =
            friendsAndFoesSoundId("entity.copper_golem.spin");
    public static final ResourceLocation SOUND_COPPER_GOLEM_OXIDATION =
            friendsAndFoesSoundId("entity.copper_golem.oxidation");
    public static final ResourceLocation SOUND_COPPER_GOLEM_REPAIR =
            friendsAndFoesSoundId("entity.copper_golem.repair");
    public static final ResourceLocation SOUND_CRAB_EGG_CRACK =
            friendsAndFoesSoundId("entity.crab.egg_crack");

    private FriendsAndFoesSoundHelper() {
    }

    public static SoundEvent resolve(ResourceLocation soundId, SoundEvent fallback) {
        return CompatSoundHelper.resolve(soundId, fallback);
    }

    public static SoundEvent resolvePath(String path, SoundEvent fallback) {
        return CompatSoundHelper.resolvePath(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, path, fallback);
    }

    public static SoundEvent copperGolemSpinSound() {
        return resolve(SOUND_COPPER_GOLEM_SPIN, SoundEvents.COPPER_PLACE);
    }

    public static SoundEvent copperGolemOxidationSound() {
        return resolve(SOUND_COPPER_GOLEM_OXIDATION, SoundEvents.COPPER_HIT);
    }

    public static SoundEvent copperGolemRepairSound() {
        return resolve(SOUND_COPPER_GOLEM_REPAIR, SoundEvents.AXE_SCRAPE);
    }

    public static SoundEvent crabEggCrackSound() {
        return resolve(SOUND_CRAB_EGG_CRACK, SoundEvents.TURTLE_EGG_CRACK);
    }

    public static ResourceLocation friendsAndFoesSoundId(String path) {
        return CompatSoundHelper.soundId(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, path);
    }

    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        return CompatSoundHelper.randomPitch(random, basePitch, spread);
    }
}
