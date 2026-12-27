package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.CopperButton;
import net.larsmans.infinitybuttons.block.custom.button.DiamondButton;
import net.larsmans.infinitybuttons.block.custom.button.EmeraldButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.button.StickyCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.WaxedCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.LargeConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.SmallConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientButtonAnimationObserverTest {

    @Test
    void testTrackedAnimatedBlockIncludesCoreButtonsAndExcludesNonButtonsAndEntityBlocks() {
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.OAK_LARGE_BUTTON.get()));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get()));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.LANTERN_BUTTON.get()));

        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(null));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(Blocks.STONE));
        assertTrue(Blocks.CHEST instanceof EntityBlock);
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(Blocks.CHEST));
    }

    @Test
    void testEntityBlockButtonSubclassesAreExcludedFromWorldAnimationObserver() {
        assertTrue(AbstractHorizontalButton.class.isAssignableFrom(SupplementariesMechanismButton.class));
        assertTrue(EntityBlock.class.isAssignableFrom(SupplementariesMechanismButton.class));

        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(SupplementariesMechanismButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(FaucetButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(CrankButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(HourglassButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntityButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntityHorizontalButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntitySafeEmergencyButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntityLanternButton.class));

        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(AbstractButton.class));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(AbstractHorizontalButton.class));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(SafeEmergencyButton.class));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(LanternButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(Block.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(null));
    }

    @Test
    void testAllCoreInfinityButtonsBlocksAndClassesAreTrackedByObserver() {
        Class<?>[] coreButtonClasses = new Class<?>[] {
            WoodenButton.class,
            StoneButton.class,
            CopperButton.class,
            WaxedCopperButton.class,
            StickyCopperButton.class,
            PrismarineButton.class,
            EmeraldButton.class,
            DiamondButton.class,
            ArrowButton.class,
            FallingButton.class,
            Doorbell.class,
            DoorbellButton.class,
            LampButton.class,
            SmallConsoleButton.class,
            ConsoleButton.class,
            LargeConsoleButton.class,
            LetterButton.class,
            EmergencyButton.class,
            SafeEmergencyButton.class,
            TorchButton.class,
            WallTorchButton.class,
            RedstoneTorchButton.class,
            RedstoneWallTorchButton.class,
            LanternButton.class,
            AbstractSecretButton.class
        };
        for (Class<?> buttonClass : coreButtonClasses) {
            assertTrue(
                    ClientButtonAnimationObserver.isTrackedAnimatedBlockType(buttonClass),
                    () -> "Expected core button class to be tracked: " + buttonClass.getName()
            );
        }

        int totalCoreBlocks = 0;
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            assertTrue(
                    ClientButtonAnimationObserver.isTrackedAnimatedBlock(block),
                    () -> "Expected core registered block to be tracked for animation: " + entry.getId()
            );
            assertTrue(
                    ClientButtonAnimationObserver.isTrackedAnimatedBlockType(block.getClass()),
                    () -> "Expected core registered block class to be tracked: " + entry.getId()
            );
            totalCoreBlocks++;
        }
        assertTrue(totalCoreBlocks > 150,
                "Expected InfinityButtonsBlocks to contain >150 core blocks, found: " + totalCoreBlocks);
    }

    private abstract static class TestEntityButton extends AbstractButton implements EntityBlock {
        protected TestEntityButton(Properties properties) {
            super(false, properties);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    private abstract static class TestEntityHorizontalButton extends AbstractHorizontalButton implements EntityBlock {
        protected TestEntityHorizontalButton(Properties properties) {
            super(properties, null, null, null, null, null, null, null, null);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    private abstract static class TestEntitySafeEmergencyButton extends SafeEmergencyButton implements EntityBlock {
        protected TestEntitySafeEmergencyButton(Properties properties) {
            super(properties);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    private abstract static class TestEntityLanternButton extends LanternButton implements EntityBlock {
        protected TestEntityLanternButton(Properties properties) {
            super(properties, false, Blocks.LANTERN);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }
}
