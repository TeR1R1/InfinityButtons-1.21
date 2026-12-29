package net.larsmans.infinitybuttons.compat.friendsandfoes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.friendsandfoes.client.CopperRodBlockEntityRenderer;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class FriendsAndFoesCompatTest {

    private static final float EPSILON = 1.0e-5f;

    @Test
    void testCopperRodAnimationPosesAndRendererFallbackAndIdleCulling() {
        for (CopperRodButton.Variant variant : CopperRodButton.Variant.values()) {
            CopperRodAnimation.CopperRodPose rest = CopperRodAnimation.CopperRodPose.restFor(variant);
            CopperRodAnimation.CopperRodPose staticOff = CopperRodAnimation.CopperRodPose.staticFor(variant, false);
            CopperRodAnimation.CopperRodPose staticOn = CopperRodAnimation.CopperRodPose.staticFor(variant, true);

            assertEquals(rest, staticOff, "Unpressed static pose must match rest pose for " + variant);
            assertNotEquals(staticOff, staticOn, "Pressed static pose must differ from unpressed pose for " + variant);
            assertTrue(staticOn.baseHeightPx() < staticOff.baseHeightPx(), "Pressed base must depress for " + variant);
            assertTrue(staticOn.rodHeightPx() < staticOff.rodHeightPx(), "Pressed rod must depress for " + variant);

            CopperRodAnimation.CopperRodPose animated = CopperRodAnimation.solvePose(
                    variant, 0.75f, 3.0f, 18.0f, true, 0.5f
            );
            assertTrue(Float.isFinite(animated.baseHeightPx()) && animated.baseHeightPx() >= 1.0f && animated.baseHeightPx() <= 2.0f);
            assertTrue(Float.isFinite(animated.rodHeightPx()) && animated.rodHeightPx() >= 1.8f && animated.rodHeightPx() <= 4.8f);
            assertTrue(Float.isFinite(animated.tipSpinDeg()));
            assertTrue(Float.isFinite(animated.chargeGlow()) && animated.chargeGlow() >= 0.0f && animated.chargeGlow() <= 1.0f);

            // Verify native Friends&Foes texture binding
            ResourceLocation tex = CopperRodBlockEntityRenderer.textureFor(variant);
            assertEquals("friendsandfoes", tex.getNamespace());
            assertTrue(tex.getPath().endsWith("_lightning_rod"));
        }

        // Verify CopperRodBlockEntityRenderer static fallback (buttonAnimations=false) and >32-block idle culling
        CopperRodButton exposedBlock = TestBlockFactory.constructTestBlock(
                () -> new CopperRodButton(CopperRodButton.Variant.EXPOSED)
        );
        BlockEntityType<CopperRodBlockEntity> beType =
                TestBlockFactory.constructTestBlockEntityType(exposedBlock);
        CopperRodBlockEntity be = new CopperRodBlockEntity(beType, BlockPos.ZERO, exposedBlock.defaultBlockState());

        Vec3 nearCamera = new Vec3(4.0, 0.5, 0.5);
        Vec3 farCamera = new Vec3(40.0, 0.5, 0.5);

        // 1. buttonAnimations=false -> static fallback regardless of camera distance
        CopperRodAnimation.CopperRodPose disabledOff = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, false, nearCamera, false
        );
        CopperRodAnimation.CopperRodPose disabledOn = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, true, nearCamera, false
        );
        assertEquals(CopperRodAnimation.CopperRodPose.staticFor(CopperRodButton.Variant.EXPOSED, false), disabledOff);
        assertEquals(CopperRodAnimation.CopperRodPose.staticFor(CopperRodButton.Variant.EXPOSED, true), disabledOn);

        // 2. Idle beyond 32 blocks -> culled to rest pose
        CopperRodAnimation.CopperRodPose culledIdle = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, false, farCamera, true
        );
        assertEquals(CopperRodAnimation.CopperRodPose.restFor(CopperRodButton.Variant.EXPOSED), culledIdle);

        // 3. Pressed beyond 32 blocks -> still animates (not culled)
        CopperRodAnimation.CopperRodPose farPressed = CopperRodBlockEntityRenderer.resolveRenderPose(
                CopperRodButton.Variant.EXPOSED, be, 0.5f, true, farCamera, true
        );
        assertEquals(1.0f, farPressed.chargeGlow(), EPSILON);
    }

    @Test
    void testSoundHelperFallbacksWhenFriendsAndFoesAbsent() {
        assertSame(SoundEvents.COPPER_PLACE, FriendsAndFoesSoundHelper.copperGolemSpinSound());
        assertSame(SoundEvents.COPPER_HIT, FriendsAndFoesSoundHelper.copperGolemOxidationSound());
        assertSame(SoundEvents.AXE_SCRAPE, FriendsAndFoesSoundHelper.copperGolemRepairSound());
        assertSame(SoundEvents.TURTLE_EGG_CRACK, FriendsAndFoesSoundHelper.crabEggCrackSound());
        assertSame(SoundEvents.COPPER_HIT, FriendsAndFoesSoundHelper.resolvePath("", SoundEvents.COPPER_HIT));
        assertSame(SoundEvents.COPPER_HIT, FriendsAndFoesSoundHelper.resolvePath("invalid path!", SoundEvents.COPPER_HIT));

        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 20; i++) {
            float pitch = FriendsAndFoesSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Expected clamped pitch, got " + pitch);
        }
    }

    @Test
    void testBeehiveSecretButtonsDisguiseAndCrabEggSafeEmergencyButton() {
        List<RegistryEntry<Block>> beehives = List.of(
                FriendsAndFoesBlocks.ACACIA_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.BAMBOO_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.BIRCH_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.CHERRY_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.CRIMSON_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.DARK_OAK_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.JUNGLE_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.MANGROVE_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.SPRUCE_BEEHIVE_SECRET_BUTTON,
                FriendsAndFoesBlocks.WARPED_BEEHIVE_SECRET_BUTTON
        );
        for (RegistryEntry<Block> entry : beehives) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertInstanceOf(PlankSecretButton.class, block, "Expected PlankSecretButton for " + entry.getId());
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block));
            assertNull(BlockRenderLayerHelper.classify(block), "Beehive secret button must be opaque: " + entry.getId());
        }

        Block crabEggButton = TestBlockFactory.constructCompatTestBlock(
                FriendsAndFoesBlocks.CRAB_EGG_SAFE_EMERGENCY_BUTTON
        );
        assertInstanceOf(CrabEggSafeEmergencyButton.class, crabEggButton);
        assertInstanceOf(SafeEmergencyButton.class, crabEggButton);
        assertEquals(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, BlockRenderLayerHelper.classify(crabEggButton));

        for (RegistryEntry<Block> rodEntry : List.of(
                FriendsAndFoesBlocks.EXPOSED_LIGHTNING_ROD_BUTTON,
                FriendsAndFoesBlocks.WEATHERED_LIGHTNING_ROD_BUTTON,
                FriendsAndFoesBlocks.OXIDIZED_LIGHTNING_ROD_BUTTON
        )) {
            Block rodBlock = TestBlockFactory.constructCompatTestBlock(rodEntry);
            assertInstanceOf(CopperRodButton.class, rodBlock);
            assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(rodBlock));
        }
    }

    @Test
    void testCopperGolemCopperButtonsTagsAreNonReplacingAndOptional() throws IOException {
        Path dataRoot = resolveDataRoot();
        for (String kind : List.of("block", "item")) {
            Path tagPath = dataRoot.resolve("friendsandfoes/tags/" + kind + "/copper_buttons.json");
            assertTrue(Files.isRegularFile(tagPath), "Missing Copper Golem tag: " + tagPath);
            JsonObject root = JsonParser.parseString(Files.readString(tagPath, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertFalse(root.get("replace").getAsBoolean(), "Tag must set replace=false: " + tagPath);

            JsonArray values = root.getAsJsonArray("values");
            Map<String, Boolean> entries = new LinkedHashMap<>();
            for (JsonElement element : values) {
                JsonObject obj = element.getAsJsonObject();
                entries.put(obj.get("id").getAsString(), obj.get("required").getAsBoolean());
            }
            for (String expectedId : List.of(
                    "#infinitybuttons:copper_buttons",
                    "#infinitybuttons:copper_large_buttons",
                    "infinitybuttons:exposed_lightning_rod_button",
                    "infinitybuttons:weathered_lightning_rod_button",
                    "infinitybuttons:oxidized_lightning_rod_button"
            )) {
                assertTrue(entries.containsKey(expectedId), "Missing " + expectedId + " in " + tagPath);
                assertFalse(entries.get(expectedId), expectedId + " must have required=false in " + tagPath);
            }
        }
    }

    private static Path resolveDataRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/resources/data");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/resources/data");
    }
}
