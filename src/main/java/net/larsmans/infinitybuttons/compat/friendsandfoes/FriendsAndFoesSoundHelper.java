package net.larsmans.infinitybuttons.compat.friendsandfoes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

import java.util.Objects;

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
        Objects.requireNonNull(soundId, "soundId");
        Objects.requireNonNull(fallback, "fallback");
        //? if >=1.21.4 {
        /*SoundEvent resolved = BuiltInRegistries.SOUND_EVENT.getValue(soundId);
        *///?} else {
        SoundEvent resolved = BuiltInRegistries.SOUND_EVENT.get(soundId);
        //?}
        return resolved != null ? resolved : fallback;
    }

    public static SoundEvent resolvePath(String path, SoundEvent fallback) {
        Objects.requireNonNull(fallback, "fallback");
        if (path == null || path.isBlank()) {
            return fallback;
        }
        ResourceLocation soundId = ResourceLocation.tryBuild(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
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
        return ResourceLocation.fromNamespaceAndPath(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID, path);
    }

    /**
     * Returns {@code basePitch} perturbed uniformly within {@code [-spread * 0.5, +spread * 0.5]},
     * clamped to a safe audible range {@code [0.5f, 2.0f]}.
     */
    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        float jitter = (random.nextFloat() - 0.5f) * Math.max(0.0f, spread);
        return Math.max(0.5f, Math.min(2.0f, basePitch + jitter));
    }
}
