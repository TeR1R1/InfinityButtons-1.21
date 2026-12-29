package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractWallButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
//? if neoforge && <1.21.4 {
import net.larsmans.infinitybuttons.compat.create.CreateContraptionCompat;
//?}
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
//? if neoforge && <1.21.4 {
import net.minecraft.world.level.block.Blocks;
//?}
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.PushReaction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
//? if neoforge && <1.21.4 {
import static org.junit.jupiter.api.Assertions.assertNull;
//?}
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AttachedButtonContractTest {

    @Test
    void testBottomAttachedButtonsReturnDown() {
        List<Block> floorAttachedBlocks = List.of(
                constructTestBlock(HandcraftedBlocks.TERRACOTTA_MEDIUM_POT_BUTTON::createUnregisteredInstance),
                constructTestBlock(MyNethersDelightBlocks.BLAZIER_BUTTON::createUnregisteredInstance),
                constructTestBlock(FarmersDelightBlocks.CUTTING_BOARD_BUTTON::createUnregisteredInstance),
                constructTestBlock(FarmersDelightBlocks.SKILLET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FarmersDelightBlocks.COOKING_POT_BUTTON::createUnregisteredInstance),
                constructTestBlock(SupplementariesBlocks.HOURGLASS_BUTTON::createUnregisteredInstance),
                InfinityButtonsBlocks.TORCH_BUTTON.get(),
                InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get(),
                constructTestBlock(MyNethersDelightBlocks.POWDERY_TORCH_BUTTON::createUnregisteredInstance),
                constructTestBlock(AnotherFurnitureBlocks.SERVICE_BELL_BUTTON::createUnregisteredInstance)
        );

        assertInstanceOf(DecorativePropButton.class, floorAttachedBlocks.get(0));
        assertInstanceOf(DecorativePropButton.class, floorAttachedBlocks.get(1));
        assertInstanceOf(FarmersDelightKitchenButton.class, floorAttachedBlocks.get(2));
        assertInstanceOf(HourglassButton.class, floorAttachedBlocks.get(5));
        assertInstanceOf(TorchButton.class, floorAttachedBlocks.get(6));
        assertInstanceOf(RedstoneTorchButton.class, floorAttachedBlocks.get(7));

        for (Block block : floorAttachedBlocks) {
            AttachedButtonBlock attached = assertInstanceOf(AttachedButtonBlock.class, block,
                    block.getClass().getSimpleName() + " must implement AttachedButtonBlock");
            assertEquals(Direction.DOWN, attached.getAttachmentDirection(block.defaultBlockState()),
                    block.getClass().getSimpleName() + " must attach to Direction.DOWN");
        }
    }

    @Test
    void testWallAttachedButtonsReturnFacingOpposite() {
        List<Block> wallAttachedBlocks = List.of(
                constructTestBlock(SupplementariesBlocks.FAUCET_BUTTON::createUnregisteredInstance),
                constructTestBlock(SupplementariesBlocks.CRANK_BUTTON::createUnregisteredInstance),
                InfinityButtonsBlocks.DOORBELL_BUTTON.get(),
                constructTestBlock(HandcraftedBlocks.BEAR_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON::createUnregisteredInstance),
                InfinityButtonsBlocks.WALL_TORCH_BUTTON.get(),
                InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get()
        );

        assertInstanceOf(FaucetButton.class, wallAttachedBlocks.get(0));
        assertInstanceOf(CrankButton.class, wallAttachedBlocks.get(1));
        assertInstanceOf(AbstractWallButton.class, wallAttachedBlocks.get(2));
        assertInstanceOf(AbstractWallButton.class, wallAttachedBlocks.get(3));
        assertInstanceOf(WallTorchButton.class, wallAttachedBlocks.get(5));
        assertInstanceOf(RedstoneWallTorchButton.class, wallAttachedBlocks.get(6));

        for (Block block : wallAttachedBlocks) {
            AttachedButtonBlock attached = assertInstanceOf(AttachedButtonBlock.class, block,
                    block.getClass().getSimpleName() + " must implement AttachedButtonBlock");
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
                assertEquals(facing.getOpposite(), attached.getAttachmentDirection(state),
                        block.getClass().getSimpleName() + " facing " + facing + " must attach to " + facing.getOpposite());
            }
        }
    }

    @Test
    void testCeilingAttachedLanternButtonReturnsUp() {
        Block lantern = InfinityButtonsBlocks.LANTERN_BUTTON.get();
        assertInstanceOf(LanternButton.class, lantern);
        AttachedButtonBlock attached = assertInstanceOf(AttachedButtonBlock.class, lantern);
        assertEquals(Direction.UP, attached.getAttachmentDirection(lantern.defaultBlockState()));
    }

    @Test
    void testThreeWayFaceAttachedButtonsMatchAttachFaceProperty() {
        List<Block> faceAttachedBlocks = List.of(
                InfinityButtonsBlocks.RED_EMERGENCY_BUTTON.get(),
                InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get(),
                InfinityButtonsBlocks.OAK_LARGE_BUTTON.get(),
                constructTestBlock(BopBlocks.GLOWSHROOM_BUTTON::createUnregisteredInstance)
        );

        assertInstanceOf(EmergencyButton.class, faceAttachedBlocks.get(0));
        assertInstanceOf(SafeEmergencyButton.class, faceAttachedBlocks.get(1));
        assertInstanceOf(AbstractButton.class, faceAttachedBlocks.get(2));

        for (Block block : faceAttachedBlocks) {
            AttachedButtonBlock attached = assertInstanceOf(AttachedButtonBlock.class, block,
                    block.getClass().getSimpleName() + " must implement AttachedButtonBlock");

            BlockState floorState = block.defaultBlockState()
                    .setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.FLOOR);
            assertEquals(Direction.DOWN, attached.getAttachmentDirection(floorState));

            BlockState ceilingState = block.defaultBlockState()
                    .setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.CEILING);
            assertEquals(Direction.UP, attached.getAttachmentDirection(ceilingState));

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState wallState = block.defaultBlockState()
                        .setValue(FaceAttachedHorizontalDirectionalBlock.FACE, AttachFace.WALL)
                        .setValue(FaceAttachedHorizontalDirectionalBlock.FACING, facing);
                assertEquals(facing.getOpposite(), attached.getAttachmentDirection(wallState),
                        block.getClass().getSimpleName() + " wall state facing " + facing + " must attach to " + facing.getOpposite());
            }
        }
    }

    @Test
    void testFreeStandingAndSecretBlocksDoNotImplementAttachedButtonBlock() {
        Block secretBlock = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get();
        assertInstanceOf(AbstractSecretButton.class, secretBlock);
        assertFalse(secretBlock instanceof AttachedButtonBlock,
                "AbstractSecretButton must not implement AttachedButtonBlock");

        Block createSecretBlock = constructTestBlock(CreateBlocks.CUT_ANDESITE_BRICK_SECRET_BUTTON::createUnregisteredInstance);
        assertInstanceOf(AbstractSecretButton.class, createSecretBlock);
        assertFalse(createSecretBlock instanceof AttachedButtonBlock,
                "Compat secret buttons must not implement AttachedButtonBlock");

        //? if neoforge {
        Block jarBlock = constructTestBlock(TwilightForestBlocks.FIREFLY_JAR_BUTTON::createUnregisteredInstance);
        assertInstanceOf(TwilightJarButton.class, jarBlock);
        assertFalse(jarBlock instanceof AttachedButtonBlock,
                "Free-standing TwilightJarButton must not implement AttachedButtonBlock");
        //?}
    }

    //? if neoforge && <1.21.4 {
    @Test
    void testCreateContraptionCompatIncludesTwilightJarButtonAsStandaloneMovable() {
        List<Block> standaloneBlocks = List.of(
                constructTestBlock(TwilightForestBlocks.FIREFLY_JAR_BUTTON::createUnregisteredInstance),
                constructTestBlock(TwilightForestBlocks.CICADA_JAR_BUTTON::createUnregisteredInstance),
                InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()
        );

        for (Block block : standaloneBlocks) {
            assertFalse(block instanceof AttachedButtonBlock,
                    block.getClass().getSimpleName() + " must remain free-standing (not AttachedButtonBlock)");
            assertTrue(CreateContraptionCompat.isStandaloneMovableBlock(block),
                    block.getClass().getSimpleName() + " must be recognized as standalone movable in CreateContraptionCompat");

            BlockState state = block.defaultBlockState();
            assertEquals(Boolean.FALSE, CreateContraptionCompat.checkBrittle(state),
                    block.getClass().getSimpleName() + " must not be brittle in Create contraptions");
            assertEquals(Boolean.TRUE, CreateContraptionCompat.checkMovementAllowed(state),
                    block.getClass().getSimpleName() + " must be explicitly allowed to move in Create contraptions");
            for (Direction direction : Direction.values()) {
                assertEquals(Boolean.FALSE, CreateContraptionCompat.checkAttached(state, direction),
                        block.getClass().getSimpleName() + " must not be treated as attached for direction " + direction);
            }
        }

        Block wallTorch = InfinityButtonsBlocks.WALL_TORCH_BUTTON.get();
        BlockState eastWallTorch = wallTorch.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        assertEquals(Boolean.TRUE, CreateContraptionCompat.checkBrittle(eastWallTorch));
        assertEquals(Boolean.TRUE, CreateContraptionCompat.checkMovementAllowed(eastWallTorch));
        assertEquals(Boolean.TRUE, CreateContraptionCompat.checkAttached(eastWallTorch, Direction.WEST));
        assertEquals(Boolean.FALSE, CreateContraptionCompat.checkAttached(eastWallTorch, Direction.EAST));
        assertEquals(Boolean.FALSE, CreateContraptionCompat.checkAttached(eastWallTorch, Direction.DOWN));

        BlockState stoneState = Blocks.STONE.defaultBlockState();
        assertFalse(CreateContraptionCompat.isStandaloneMovableBlock(Blocks.STONE));
        assertNull(CreateContraptionCompat.checkBrittle(stoneState));
        assertNull(CreateContraptionCompat.checkMovementAllowed(stoneState));
        assertNull(CreateContraptionCompat.checkAttached(stoneState, Direction.DOWN));
    }
    //?}

    @Test
    void testAttachedButtonBlockInterfaceIsPureVanilla() {
        assertTrue(AttachedButtonBlock.class.isInterface(), "AttachedButtonBlock must be an interface");
        for (Field field : AttachedButtonBlock.class.getDeclaredFields()) {
            assertFalse(field.getType().getName().startsWith("com.simibubi.create."),
                    "AttachedButtonBlock field must not reference Create: " + field);
        }
        for (Method method : AttachedButtonBlock.class.getDeclaredMethods()) {
            assertFalse(method.getReturnType().getName().startsWith("com.simibubi.create."),
                    "AttachedButtonBlock return type must not reference Create: " + method);
            for (Class<?> paramType : method.getParameterTypes()) {
                assertFalse(paramType.getName().startsWith("com.simibubi.create."),
                        "AttachedButtonBlock parameter type must not reference Create: " + method);
            }
        }
    }

    @Test
    void testAllRegisteredBlocksMatchAttachedPushReactionContract() {
        Map<String, Block> allBlocks = TestBlockFactory.constructAllRegisteredBlocks();
        assertFalse(allBlocks.isEmpty(), "Expected registered core and compat blocks");

        int attachedCount = 0;
        int movableCount = 0;
        for (Map.Entry<String, Block> entry : allBlocks.entrySet()) {
            String blockId = entry.getKey();
            Block block = entry.getValue();
            PushReaction pushReaction = block.defaultBlockState().getPistonPushReaction();
            if (block instanceof AttachedButtonBlock) {
                attachedCount++;
                assertEquals(
                        PushReaction.DESTROY,
                        pushReaction,
                        "AttachedButtonBlock '" + blockId + "' (" + block.getClass().getSimpleName()
                                + ") must use PushReaction.DESTROY"
                );
            } else {
                movableCount++;
                assertEquals(
                        PushReaction.NORMAL,
                        pushReaction,
                        "Non-attached block '" + blockId + "' (" + block.getClass().getSimpleName()
                                + ") must preserve PushReaction.NORMAL"
                );
            }
        }

        assertTrue(attachedCount > 0, "Expected at least one AttachedButtonBlock");
        assertTrue(movableCount > 0, "Expected at least one movable non-attached button block");
    }
}
