package net.larsmans.infinitybuttons.block.custom.secretbutton;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsSecretButton;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesSecretButton;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.pfm.PfmSecretButton;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsSecretButton;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchSecretButton;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterSecretButton;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class SecretButtonClickableFaceTest {

    private static final double EPSILON = 1.0e-6;

    @Test
    void testTraditionalFullBlockSecretButtonsOnlyRespondToFacingFace() {
        BookshelfSecretButton bookshelf = TestBlockFactory.constructTestBlock(() -> new BookshelfSecretButton(
                TestBlockFactory.testBlockProperties("test_clickable_bookshelf_secret"),
                Blocks.BOOKSHELF
        ));
        PlankSecretButton plank = TestBlockFactory.constructTestBlock(() -> new PlankSecretButton(
                TestBlockFactory.testBlockProperties("test_clickable_plank_secret"),
                Blocks.OAK_PLANKS
        ));

        for (AbstractSecretButton button : List.of(bookshelf, plank)) {
            assertFacingOnlyAllOrientations(button, button.getClass().getSimpleName());
            assertPressedStateAlwaysFails(button, button.getClass().getSimpleName());
        }
    }

    @Test
    void testAllRegisteredSecretButtonsHavePositiveFacingProjectedAreaAndHonorFacingClick() {
        int checkedSecretButtons = 0;
        BlockPos pos = new BlockPos(6, 65, -4);

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (!(block instanceof AbstractSecretButton secretButton)) {
                continue;
            }
            checkedSecretButtons++;
            String label = entry.getId().toString();

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressed = secretButton.defaultBlockState()
                        .setValue(AbstractSecretButton.FACING, facing)
                        .setValue(AbstractSecretButton.PRESSED, false);

                VoxelShape shape = unpressed.getShape(EmptyBlockGetter.INSTANCE, pos);
                assertFalse(shape.isEmpty(),
                        () -> label + " unpressed VoxelShape must not be empty for facing=" + facing);
                double projectedArea = computeProjectedAreaOnFace(shape, facing);
                assertTrue(projectedArea > EPSILON,
                        () -> label + " unpressed VoxelShape must have non-zero projected area on FACING=" + facing
                                + " (got " + projectedArea + ")");

                for (Direction hitFace : Direction.values()) {
                    boolean expectedClickable = secretButton.isClickableFace(unpressed, hitFace);
                    if (hitFace == facing) {
                        assertTrue(expectedClickable,
                                () -> label + " must always allow clicking its FACING face " + facing);
                    }
                    RecordingClientLevel clientLevel = RecordingClientLevel.create();
                    clientLevel.setBlockState(pos, unpressed);
                    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), hitFace, pos, false);

                    InteractionResult result = secretButton.useWithoutItem(unpressed, clientLevel, pos, null, hit);
                    if (expectedClickable) {
                        assertEquals(InteractionResult.SUCCESS, result,
                                () -> label + " facing " + facing + " should activate on " + hitFace);
                        assertTrue(clientLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED));
                        assertFalse(clientLevel.sounds().isEmpty(),
                                () -> label + " should emit click sound when activated on " + hitFace);
                    } else {
                        assertEquals(InteractionResult.FAIL, result,
                                () -> label + " facing " + facing + " should return FAIL on " + hitFace);
                        assertFalse(clientLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED));
                        assertTrue(clientLevel.sounds().isEmpty(),
                                () -> label + " must not emit click sound on rejected face " + hitFace);
                    }
                }

                // Server-side click on FACING must also dispatch BLOCK_EVENT_PRESS
                RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 150L, 42L);
                serverLevel.setBlockState(pos, unpressed);
                BlockHitResult facingHit = new BlockHitResult(Vec3.atCenterOf(pos), facing, pos, false);
                secretButton.useWithoutItem(unpressed, serverLevel, pos, null, facingHit);
                assertTrue(serverLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED));
                assertEquals(1, serverLevel.blockEvents().size(),
                        () -> label + " server-side FACING activation should emit one blockEvent");
                assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_PRESS, serverLevel.blockEvents().get(0).eventId());
            }
            assertPressedStateAlwaysFails(secretButton, label);
        }

        assertTrue(checkedSecretButtons >= 20,
                "Expected at least 20 registered core AbstractSecretButton blocks, found " + checkedSecretButtons);
    }

    private static double computeProjectedAreaOnFace(VoxelShape shape, Direction facing) {
        double area = 0.0d;
        for (AABB box : shape.toAabbs()) {
            double boxArea = switch (facing.getAxis()) {
                case X -> (box.maxY - box.minY) * (box.maxZ - box.minZ);
                case Y -> (box.maxX - box.minX) * (box.maxZ - box.minZ);
                case Z -> (box.maxX - box.minX) * (box.maxY - box.minY);
            };
            if (boxArea > 0.0d) {
                area += boxArea;
            }
        }
        return area;
    }

    @Test
    void testThinFloorPropsActivateFromUpFaceAndAllSixDirections() {
        CookingForBlockheadsSecretButton cuttingBoard = TestBlockFactory.constructTestBlock(
                () -> new CookingForBlockheadsSecretButton(
                        TestBlockFactory.testBlockProperties("test_clickable_cfb_cutting_board"),
                        CookingForBlockheadsSecretButton.Variant.CUTTING_BOARD,
                        () -> Blocks.OAK_PLANKS
                )
        );
        FishOfThievesSecretButton fishBone = TestBlockFactory.constructTestBlock(
                () -> new FishOfThievesSecretButton(
                        TestBlockFactory.testBlockProperties("test_clickable_fot_fish_bone"),
                        FishOfThievesSecretButton.Variant.FISH_BONE,
                        () -> Blocks.BONE_BLOCK
                )
        );
        ToughAsNailsSecretButton temperatureGauge = TestBlockFactory.constructTestBlock(
                () -> new ToughAsNailsSecretButton(
                        TestBlockFactory.testBlockProperties("test_clickable_tan_temperature_gauge"),
                        ToughAsNailsSecretButton.Variant.TEMPERATURE_GAUGE,
                        () -> Blocks.DAYLIGHT_DETECTOR
                )
        );

        for (AbstractSecretButton button : List.of(cuttingBoard, fishBone, temperatureGauge)) {
            String label = button.getClass().getSimpleName();
            assertAnyFaceAllOrientations(button, label);
            assertPrimaryFaceActivation(button, Direction.UP, label);
            assertPressedStateAlwaysFails(button, label);
        }
    }

    @Test
    void testCeilingLightActivatesFromDownFaceAndAllSixDirections() {
        McwLightsSecretButton ceilingLight = TestBlockFactory.constructTestBlock(
                () -> new McwLightsSecretButton(
                        TestBlockFactory.testBlockProperties("test_clickable_mcw_ceiling_light"),
                        McwLightsSecretButton.Variant.CEILING_LIGHT,
                        () -> Blocks.REDSTONE_LAMP
                )
        );

        assertAnyFaceAllOrientations(ceilingLight, "mcwlights_ceiling_light_secret_button");
        assertPrimaryFaceActivation(ceilingLight, Direction.DOWN, "mcwlights_ceiling_light_secret_button");
        assertPressedStateAlwaysFails(ceilingLight, "mcwlights_ceiling_light_secret_button");
    }

    @Test
    void testCookingForBlockheadsVariantClickableFaceMatrix() {
        Set<CookingForBlockheadsSecretButton.Variant> expectedAnyFace = EnumSet.of(
                CookingForBlockheadsSecretButton.Variant.TOASTER,
                CookingForBlockheadsSecretButton.Variant.COW_JAR,
                CookingForBlockheadsSecretButton.Variant.CUTTING_BOARD
        );

        for (CookingForBlockheadsSecretButton.Variant variant : CookingForBlockheadsSecretButton.Variant.values()) {
            boolean anyFace = expectedAnyFace.contains(variant);
            assertEquals(anyFace, variant.isAnyFaceClickable(),
                    () -> "Unexpected anyFaceClickable flag for " + variant.blockId());
            CookingForBlockheadsSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new CookingForBlockheadsSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            if (anyFace) {
                assertAnyFaceAllOrientations(button, variant.blockId());
            } else {
                assertFacingOnlyAllOrientations(button, variant.blockId());
            }
        }
    }

    @Test
    void testFishOfThievesVariantClickableFaceMatrix() {
        Set<FishOfThievesSecretButton.Variant> expectedAnyFace = EnumSet.of(
                FishOfThievesSecretButton.Variant.RIPE_PINEAPPLE,
                FishOfThievesSecretButton.Variant.FISH_BONE
        );

        for (FishOfThievesSecretButton.Variant variant : FishOfThievesSecretButton.Variant.values()) {
            boolean anyFace = expectedAnyFace.contains(variant);
            assertEquals(anyFace, variant.isAnyFaceClickable(),
                    () -> "Unexpected anyFaceClickable flag for " + variant.blockId());
            FishOfThievesSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new FishOfThievesSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            if (anyFace) {
                assertAnyFaceAllOrientations(button, variant.blockId());
            } else {
                assertFacingOnlyAllOrientations(button, variant.blockId());
            }
        }
    }

    @Test
    void testToughAsNailsVariantClickableFaceMatrix() {
        Set<ToughAsNailsSecretButton.Variant> expectedAnyFace = EnumSet.of(
                ToughAsNailsSecretButton.Variant.TEMPERATURE_GAUGE
        );

        for (ToughAsNailsSecretButton.Variant variant : ToughAsNailsSecretButton.Variant.values()) {
            boolean anyFace = expectedAnyFace.contains(variant);
            assertEquals(anyFace, variant.isAnyFaceClickable(),
                    () -> "Unexpected anyFaceClickable flag for " + variant.blockId());
            ToughAsNailsSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new ToughAsNailsSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            if (anyFace) {
                assertAnyFaceAllOrientations(button, variant.blockId());
            } else {
                assertFacingOnlyAllOrientations(button, variant.blockId());
            }
        }
    }

    @Test
    void testMcwLightsAllSevenVariantsAllowAllSixDirections() {
        for (McwLightsSecretButton.Variant variant : McwLightsSecretButton.Variant.values()) {
            McwLightsSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new McwLightsSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            assertAnyFaceAllOrientations(button, variant.blockId());
        }
    }

    @Test
    void testMagnumTorchAllThreeVariantsAllowAllSixDirections() {
        for (MagnumTorchSecretButton.Variant variant : MagnumTorchSecretButton.Variant.values()) {
            MagnumTorchSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new MagnumTorchSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            assertAnyFaceAllOrientations(button, variant.blockId());
        }
    }

    @Test
    void testTorchMasterAllThreeVariantsAllowAllSixDirections() {
        for (TorchMasterSecretButton.Variant variant : TorchMasterSecretButton.Variant.values()) {
            TorchMasterSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new TorchMasterSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            assertAnyFaceAllOrientations(button, variant.blockId());
        }
    }

    @Test
    void testPfmVariantClickableFaceMatrix() {
        Set<PfmSecretButton.Variant> expectedAnyFace = EnumSet.of(
                PfmSecretButton.Variant.IRON_TOASTER,
                PfmSecretButton.Variant.TRASHCAN
        );

        for (PfmSecretButton.Variant variant : PfmSecretButton.Variant.values()) {
            boolean anyFace = expectedAnyFace.contains(variant);
            assertEquals(anyFace, variant.isAnyFaceClickable(),
                    () -> "Unexpected anyFaceClickable flag for " + variant.blockId());
            PfmSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new PfmSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            if (anyFace) {
                assertAnyFaceAllOrientations(button, variant.blockId());
            } else {
                assertFacingOnlyAllOrientations(button, variant.blockId());
            }
        }
    }

    @Test
    void testGalosphereVariantClickableFaceMatrix() {
        Set<GalosphereSecretButton.Variant> expectedAnyFace = EnumSet.of(
                GalosphereSecretButton.Variant.CHANDELIER,
                GalosphereSecretButton.Variant.PINK_SALT_LAMP
        );

        for (GalosphereSecretButton.Variant variant : GalosphereSecretButton.Variant.values()) {
            boolean anyFace = expectedAnyFace.contains(variant);
            assertEquals(anyFace, variant.isAnyFaceClickable(),
                    () -> "Unexpected anyFaceClickable flag for " + variant.blockId());
            GalosphereSecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new GalosphereSecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            if (anyFace) {
                assertAnyFaceAllOrientations(button, variant.blockId());
            } else {
                assertFacingOnlyAllOrientations(button, variant.blockId());
            }
        }
    }

    @Test
    void testVineryVariantClickableFaceMatrix() {
        Set<VinerySecretButton.Variant> expectedAnyFace = EnumSet.of(
                VinerySecretButton.Variant.GRAPEVINE_POT,
                VinerySecretButton.Variant.STORAGE_POT
        );

        for (VinerySecretButton.Variant variant : VinerySecretButton.Variant.values()) {
            boolean anyFace = expectedAnyFace.contains(variant);
            assertEquals(anyFace, variant.isAnyFaceClickable(),
                    () -> "Unexpected anyFaceClickable flag for " + variant.blockId());
            VinerySecretButton button = TestBlockFactory.constructTestBlock(
                    () -> new VinerySecretButton(
                            TestBlockFactory.testBlockProperties("test_matrix_" + variant.blockId()),
                            variant,
                            () -> variant.fallbackDustBlock()
                    )
            );
            if (anyFace) {
                assertAnyFaceAllOrientations(button, variant.blockId());
            } else {
                assertFacingOnlyAllOrientations(button, variant.blockId());
            }
        }
    }

    @Test
    void testParticleAnchorsRemainVisibleForThinFloorAndCeilingSecretButtons() {
        RecordingClientLevel clientLevel = RecordingClientLevel.create();
        BlockPos pos = new BlockPos(12, 68, -7);

        List<AbstractSecretButton> nonFullButtons = List.of(
                TestBlockFactory.constructTestBlock(() -> new CookingForBlockheadsSecretButton(
                        TestBlockFactory.testBlockProperties("test_anchor_cfb_cutting_board"),
                        CookingForBlockheadsSecretButton.Variant.CUTTING_BOARD,
                        () -> Blocks.OAK_PLANKS
                )),
                TestBlockFactory.constructTestBlock(() -> new FishOfThievesSecretButton(
                        TestBlockFactory.testBlockProperties("test_anchor_fot_fish_bone"),
                        FishOfThievesSecretButton.Variant.FISH_BONE,
                        () -> Blocks.BONE_BLOCK
                )),
                TestBlockFactory.constructTestBlock(() -> new ToughAsNailsSecretButton(
                        TestBlockFactory.testBlockProperties("test_anchor_tan_temperature_gauge"),
                        ToughAsNailsSecretButton.Variant.TEMPERATURE_GAUGE,
                        () -> Blocks.DAYLIGHT_DETECTOR
                )),
                TestBlockFactory.constructTestBlock(() -> new McwLightsSecretButton(
                        TestBlockFactory.testBlockProperties("test_anchor_mcw_ceiling_light_vis"),
                        McwLightsSecretButton.Variant.CEILING_LIGHT,
                        () -> Blocks.REDSTONE_LAMP
                ))
        );

        for (AbstractSecretButton button : nonFullButtons) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState state = button.defaultBlockState()
                        .setValue(AbstractSecretButton.FACING, facing)
                        .setValue(AbstractSecretButton.PRESSED, true);
                AABB bounds = state.getShape(EmptyBlockGetter.INSTANCE, pos).bounds();
                Vec3 anchor = button.resolveParticleAnchor(clientLevel, pos, state);

                double localX = anchor.x - pos.getX();
                double localY = anchor.y - pos.getY();
                double localZ = anchor.z - pos.getZ();

                assertTrue(Double.isFinite(localX) && Double.isFinite(localY) && Double.isFinite(localZ),
                        "Particle anchor must be finite");
                assertTrue(localY >= bounds.minY - EPSILON && localY <= bounds.maxY + EPSILON,
                        () -> "Particle anchor Y must stay aligned with block shape height for " + button);
                assertFalse(
                        localX > bounds.minX && localX < bounds.maxX
                                && localY > bounds.minY && localY < bounds.maxY
                                && localZ > bounds.minZ && localZ < bounds.maxZ,
                        () -> "Particle anchor must not spawn occluded inside solid shape bounds for " + button
                );
            }
        }
    }

    private static void assertAnyFaceAllOrientations(AbstractSecretButton button, String label) {
        BlockPos pos = new BlockPos(2, 64, -5);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState unpressed = button.defaultBlockState()
                    .setValue(AbstractSecretButton.FACING, facing)
                    .setValue(AbstractSecretButton.PRESSED, false);
            for (Direction hitFace : Direction.values()) {
                assertTrue(button.isClickableFace(unpressed, hitFace),
                        () -> label + " facing " + facing + " should allow clicking " + hitFace);

                RecordingClientLevel clientLevel = RecordingClientLevel.create();
                clientLevel.setBlockState(pos, unpressed);
                BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), hitFace, pos, false);

                InteractionResult result = button.useWithoutItem(unpressed, clientLevel, pos, null, hit);
                assertEquals(InteractionResult.SUCCESS, result,
                        () -> label + " facing " + facing + " clicked on " + hitFace + " should succeed");
                assertTrue(clientLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED),
                        () -> label + " facing " + facing + " clicked on " + hitFace + " should set PRESSED=true");
                assertEquals(1, clientLevel.scheduledTicks().size(),
                        () -> label + " should schedule release tick on activation");
                assertEquals(button.getPressTicks(), clientLevel.scheduledTicks().get(0).delay(),
                        () -> label + " should schedule release tick with getPressTicks()");
            }
        }
    }

    private static void assertFacingOnlyAllOrientations(AbstractSecretButton button, String label) {
        BlockPos pos = new BlockPos(-3, 70, 4);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState unpressed = button.defaultBlockState()
                    .setValue(AbstractSecretButton.FACING, facing)
                    .setValue(AbstractSecretButton.PRESSED, false);
            for (Direction hitFace : Direction.values()) {
                boolean expectedClickable = hitFace == facing;
                assertEquals(expectedClickable, button.isClickableFace(unpressed, hitFace),
                        () -> label + " facing " + facing + " clickable mismatch on " + hitFace);

                RecordingClientLevel clientLevel = RecordingClientLevel.create();
                clientLevel.setBlockState(pos, unpressed);
                BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), hitFace, pos, false);

                InteractionResult result = button.useWithoutItem(unpressed, clientLevel, pos, null, hit);
                if (expectedClickable) {
                    assertEquals(InteractionResult.SUCCESS, result,
                            () -> label + " facing " + facing + " should succeed on FACING face");
                    assertTrue(clientLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED),
                            () -> label + " facing " + facing + " should set PRESSED=true on FACING face");
                    assertEquals(1, clientLevel.scheduledTicks().size());
                    assertFalse(clientLevel.sounds().isEmpty(),
                            () -> label + " should emit click sound on FACING activation");
                } else {
                    assertEquals(InteractionResult.FAIL, result,
                            () -> label + " facing " + facing + " should FAIL on non-FACING face " + hitFace);
                    assertFalse(clientLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED),
                            () -> label + " facing " + facing + " must remain unpressed on " + hitFace);
                    assertTrue(clientLevel.scheduledTicks().isEmpty(),
                            () -> label + " must not schedule ticks when click fails");
                    assertTrue(clientLevel.sounds().isEmpty(),
                            () -> label + " must not emit click sound when click fails");
                }
            }
        }
    }

    private static void assertPrimaryFaceActivation(AbstractSecretButton button, Direction primaryFace, String label) {
        BlockPos pos = new BlockPos(0, 65, 0);
        BlockState unpressed = button.defaultBlockState()
                .setValue(AbstractSecretButton.FACING, Direction.NORTH)
                .setValue(AbstractSecretButton.PRESSED, false);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 200L, 99L);
        serverLevel.setBlockState(pos, unpressed);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), primaryFace, pos, false);

        InteractionResult serverResult = button.useWithoutItem(unpressed, serverLevel, pos, null, hit);
        //? if >=1.21.4 {
        /*assertEquals(InteractionResult.SUCCESS, serverResult,
                () -> label + " server-side click on " + primaryFace + " should return SUCCESS");
        *///?} else {
        assertEquals(InteractionResult.CONSUME, serverResult,
                () -> label + " server-side click on " + primaryFace + " should return CONSUME");
        //?}
        assertTrue(serverLevel.getBlockState(pos).getValue(AbstractSecretButton.PRESSED),
                () -> label + " server-side click on " + primaryFace + " should activate button");
    }

    private static void assertPressedStateAlwaysFails(AbstractSecretButton button, String label) {
        BlockPos pos = new BlockPos(1, 64, 1);
        BlockState pressed = button.defaultBlockState()
                .setValue(AbstractSecretButton.FACING, Direction.NORTH)
                .setValue(AbstractSecretButton.PRESSED, true);
        for (Direction hitFace : Direction.values()) {
            RecordingClientLevel clientLevel = RecordingClientLevel.create();
            clientLevel.setBlockState(pos, pressed);
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), hitFace, pos, false);

            InteractionResult result = button.useWithoutItem(pressed, clientLevel, pos, null, hit);
            assertEquals(InteractionResult.FAIL, result,
                    () -> label + " already pressed must return FAIL on " + hitFace);
            assertTrue(clientLevel.scheduledTicks().isEmpty());
        }
    }
}
