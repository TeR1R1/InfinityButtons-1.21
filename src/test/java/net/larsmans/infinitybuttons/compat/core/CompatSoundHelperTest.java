package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class CompatSoundHelperTest {

    private static final float EPSILON = 1.0e-5f;

    @Test
    void testResolveReturnsRegisteredSoundOrFallbackAndValidatesNulls() {
        ResourceLocation registeredId = CompatSoundHelper.soundId("minecraft", "block.stone_button.click_on");
        assertSame(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(registeredId, SoundEvents.LEVER_CLICK),
                "Registered sound ID must resolve from BuiltInRegistries.SOUND_EVENT"
        );

        ResourceLocation missingId = CompatSoundHelper.soundId("nonexistent_compat_mod", "block.missing.sound");
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolve(missingId, SoundEvents.LEVER_CLICK),
                "Unregistered sound ID must return fallback"
        );

        assertThrows(
                NullPointerException.class,
                () -> CompatSoundHelper.resolve(null, SoundEvents.LEVER_CLICK),
                "Null soundId must throw NullPointerException"
        );
        assertThrows(
                NullPointerException.class,
                () -> CompatSoundHelper.resolve(registeredId, null),
                "Null fallback must throw NullPointerException"
        );
    }

    @Test
    void testResolvePathHandlesRegisteredMissingBlankInvalidAndNullArguments() {
        assertSame(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolvePath("minecraft", "block.stone_button.click_on", SoundEvents.LEVER_CLICK),
                "Registered modId + path must resolve from BuiltInRegistries.SOUND_EVENT"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath("nonexistent_compat_mod", "block.missing.sound", SoundEvents.LEVER_CLICK),
                "Missing compat sound path must return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath(null, "block.stone_button.click_on", SoundEvents.LEVER_CLICK),
                "Null modId must safely return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath("   ", "block.stone_button.click_on", SoundEvents.LEVER_CLICK),
                "Blank modId must safely return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath("minecraft", null, SoundEvents.LEVER_CLICK),
                "Null path must safely return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath("minecraft", "   ", SoundEvents.LEVER_CLICK),
                "Blank path must safely return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath("Invalid Mod!", "block.stone_button.click_on", SoundEvents.LEVER_CLICK),
                "Invalid modId must safely return fallback without throwing"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolvePath("minecraft", "not a valid path!", SoundEvents.LEVER_CLICK),
                "Invalid path must safely return fallback without throwing"
        );
        assertThrows(
                NullPointerException.class,
                () -> CompatSoundHelper.resolvePath("minecraft", "block.stone_button.click_on", null),
                "Null fallback must throw NullPointerException"
        );
    }

    @Test
    void testResolveIdHandlesRegisteredMissingBlankInvalidAndNullArguments() {
        assertSame(
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                CompatSoundHelper.resolveId("minecraft:block.wooden_button.click_on", SoundEvents.LEVER_CLICK),
                "Registered full sound ID must resolve from BuiltInRegistries.SOUND_EVENT"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolveId("nonexistent_compat_mod:block.missing.sound", SoundEvents.LEVER_CLICK),
                "Missing full sound ID must return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolveId(null, SoundEvents.LEVER_CLICK),
                "Null soundId string must safely return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolveId("   ", SoundEvents.LEVER_CLICK),
                "Blank soundId string must safely return fallback"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                CompatSoundHelper.resolveId("not a valid id!", SoundEvents.LEVER_CLICK),
                "Invalid soundId string must safely return fallback without throwing"
        );
        assertThrows(
                NullPointerException.class,
                () -> CompatSoundHelper.resolveId("minecraft:block.wooden_button.click_on", null),
                "Null fallback must throw NullPointerException"
        );
    }

    @Test
    void testSoundIdConstructsExpectedResourceLocationAndValidatesNulls() {
        ResourceLocation id = CompatSoundHelper.soundId("aether", "block.altar.crackle");
        assertEquals("aether", id.getNamespace());
        assertEquals("block.altar.crackle", id.getPath());

        assertThrows(NullPointerException.class, () -> CompatSoundHelper.soundId(null, "block.altar.crackle"));
        assertThrows(NullPointerException.class, () -> CompatSoundHelper.soundId("aether", null));
    }

    @Test
    void testRandomPitchRespectsSpreadClampingAndValidatesNullRandom() {
        RandomSource random = RandomSource.create(2026L);
        for (int i = 0; i < 64; i++) {
            float pitch = CompatSoundHelper.randomPitch(random, 1.0f, 0.14f);
            assertTrue(pitch >= 0.93f - EPSILON && pitch <= 1.07f + EPSILON,
                    "Expected pitch within [0.93, 1.07], got " + pitch);
        }

        assertEquals(0.5f, CompatSoundHelper.randomPitch(random, 0.1f, 0.0f), EPSILON);
        assertEquals(2.0f, CompatSoundHelper.randomPitch(random, 3.0f, 0.0f), EPSILON);
        assertEquals(1.25f, CompatSoundHelper.randomPitch(random, 1.25f, -0.5f), EPSILON);

        for (int i = 0; i < 64; i++) {
            float pitch = CompatSoundHelper.randomPitch(random, 1.0f, 5.0f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Clamped pitch out of [0.5, 2.0]: " + pitch);
        }

        assertThrows(
                NullPointerException.class,
                () -> CompatSoundHelper.randomPitch(null, 1.0f, 0.1f),
                "Null RandomSource must throw NullPointerException"
        );
    }
}
