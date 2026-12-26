package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.compat.jade.JadeDisguiseHelper;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class JadeDisguiseHelperTest {

    @Test
    void testShouldHideServerForceHideOverridesClientToggle() {
        assertFalse(JadeDisguiseHelper.shouldHide(false, false));
        assertTrue(JadeDisguiseHelper.shouldHide(false, true));
        assertTrue(JadeDisguiseHelper.shouldHide(true, false));
        assertTrue(JadeDisguiseHelper.shouldHide(true, true));
    }

    @Test
    void testSecretButtonDisguisesAsVanillaBlock() {
        Block bookshelfButton = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get();
        Block oakPlankButton = InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON.get();

        assertEquals(JadeDisguiseHelper.Category.SECRET_BUTTON, JadeDisguiseHelper.getCategory(bookshelfButton));
        assertEquals(JadeDisguiseHelper.Category.SECRET_BUTTON, JadeDisguiseHelper.getCategory(oakPlankButton));

        BlockState pressedBookshelf = bookshelfButton.defaultBlockState().setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(Blocks.BOOKSHELF.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(pressedBookshelf));
        assertEquals(Blocks.OAK_PLANKS.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(oakPlankButton.defaultBlockState()));

        assertNull(JadeDisguiseHelper.getDisguisedState(pressedBookshelf, false, false));
        assertEquals(Blocks.BOOKSHELF.defaultBlockState(), JadeDisguiseHelper.getDisguisedState(pressedBookshelf, true, false));
        assertEquals(Blocks.BOOKSHELF.defaultBlockState(), JadeDisguiseHelper.getDisguisedState(pressedBookshelf, false, true));
    }

    @Test
    void testTorchAndWallTorchButtonsHidePressedState() {
        Block torchButton = InfinityButtonsBlocks.TORCH_BUTTON.get();
        Block wallTorchButton = InfinityButtonsBlocks.WALL_TORCH_BUTTON.get();
        Block soulTorchLever = InfinityButtonsBlocks.SOUL_TORCH_LEVER.get();
        Block soulWallTorchLever = InfinityButtonsBlocks.SOUL_WALL_TORCH_LEVER.get();

        assertEquals(JadeDisguiseHelper.Category.TORCH_BUTTON, JadeDisguiseHelper.getCategory(torchButton));
        assertEquals(JadeDisguiseHelper.Category.TORCH_BUTTON, JadeDisguiseHelper.getCategory(wallTorchButton));
        assertEquals(JadeDisguiseHelper.Category.TORCH_BUTTON, JadeDisguiseHelper.getCategory(soulTorchLever));
        assertEquals(JadeDisguiseHelper.Category.TORCH_BUTTON, JadeDisguiseHelper.getCategory(soulWallTorchLever));

        assertEquals(
                Blocks.TORCH.defaultBlockState(),
                JadeDisguiseHelper.resolveDisguiseState(torchButton.defaultBlockState().setValue(TorchButton.PRESSED, true))
        );
        assertEquals(
                Blocks.WALL_TORCH.defaultBlockState(),
                JadeDisguiseHelper.resolveDisguiseState(wallTorchButton.defaultBlockState().setValue(TorchButton.PRESSED, true))
        );
        assertEquals(
                Blocks.SOUL_TORCH.defaultBlockState(),
                JadeDisguiseHelper.resolveDisguiseState(soulTorchLever.defaultBlockState().setValue(TorchButton.PRESSED, true))
        );
        assertEquals(
                Blocks.SOUL_WALL_TORCH.defaultBlockState(),
                JadeDisguiseHelper.resolveDisguiseState(soulWallTorchLever.defaultBlockState().setValue(TorchButton.PRESSED, true))
        );
    }

    @Test
    void testRedstoneTorchButtonsHideLitState() {
        Block redstoneTorchButton = InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get();
        Block redstoneWallTorchLever = InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get();

        assertEquals(JadeDisguiseHelper.Category.TORCH_BUTTON, JadeDisguiseHelper.getCategory(redstoneTorchButton));
        assertEquals(JadeDisguiseHelper.Category.TORCH_BUTTON, JadeDisguiseHelper.getCategory(redstoneWallTorchLever));

        BlockState unlitRedstoneTorch = redstoneTorchButton.defaultBlockState().setValue(RedstoneTorchButton.LIT, false);
        BlockState litRedstoneTorch = redstoneTorchButton.defaultBlockState().setValue(RedstoneTorchButton.LIT, true);
        BlockState litWallRedstoneTorch = redstoneWallTorchLever.defaultBlockState().setValue(RedstoneTorchButton.LIT, true);

        assertEquals(Blocks.REDSTONE_TORCH.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(unlitRedstoneTorch));
        assertEquals(Blocks.REDSTONE_TORCH.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(litRedstoneTorch));
        assertEquals(Blocks.REDSTONE_WALL_TORCH.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(litWallRedstoneTorch));
    }

    @Test
    void testLanternButtonPreservesHangingAndWaterloggedState() {
        Block lanternButton = InfinityButtonsBlocks.LANTERN_BUTTON.get();
        Block soulLanternLever = InfinityButtonsBlocks.SOUL_LANTERN_LEVER.get();

        assertEquals(JadeDisguiseHelper.Category.LANTERN_BUTTON, JadeDisguiseHelper.getCategory(lanternButton));
        assertEquals(JadeDisguiseHelper.Category.LANTERN_BUTTON, JadeDisguiseHelper.getCategory(soulLanternLever));

        BlockState dryPressed = lanternButton.defaultBlockState()
                .setValue(LanternBlock.WATERLOGGED, false)
                .setValue(LanternButton.PRESSED, true);
        BlockState dryDisguise = JadeDisguiseHelper.resolveDisguiseState(dryPressed);
        assertNotNull(dryDisguise);
        assertEquals(Blocks.LANTERN, dryDisguise.getBlock());
        assertTrue(dryDisguise.getValue(LanternBlock.HANGING));
        assertFalse(dryDisguise.getValue(LanternBlock.WATERLOGGED));

        BlockState waterloggedPressed = soulLanternLever.defaultBlockState()
                .setValue(LanternBlock.WATERLOGGED, true)
                .setValue(LanternButton.PRESSED, true);
        BlockState waterloggedDisguise = JadeDisguiseHelper.resolveDisguiseState(waterloggedPressed);
        assertNotNull(waterloggedDisguise);
        assertEquals(Blocks.SOUL_LANTERN, waterloggedDisguise.getBlock());
        assertTrue(waterloggedDisguise.getValue(LanternBlock.HANGING));
        assertTrue(waterloggedDisguise.getValue(LanternBlock.WATERLOGGED));
    }

    @Test
    void testNonHiddenBlockIsIgnored() {
        Block largeButton = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get();
        assertNull(JadeDisguiseHelper.getCategory(largeButton));
        assertNull(JadeDisguiseHelper.getCategory(Blocks.STONE));
        assertNull(JadeDisguiseHelper.getCategory(null));
        assertNull(JadeDisguiseHelper.resolveDisguiseState(largeButton.defaultBlockState()));
        assertNull(JadeDisguiseHelper.resolveDisguiseState(Blocks.STONE.defaultBlockState()));
        assertNull(JadeDisguiseHelper.resolveDisguiseState(null));
        assertNull(JadeDisguiseHelper.getDisguisedState(Blocks.STONE.defaultBlockState(), true, true));
    }

    @Test
    void testServerForceHideReadsSyncedConfigAndResetsOnClear() {
        InfinityButtonsConfig.resetDefaults();
        try {
            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.SECRET_BUTTON));
            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.TORCH_BUTTON));
            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.LANTERN_BUTTON));

            InfinityButtonsConfig.applySyncedServerConfig(new InfinityButtonsConfig.ServerConfig(
                    AlarmEnum.RANGE, 12, true, true, false, true
            ));

            assertTrue(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.SECRET_BUTTON));
            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.TORCH_BUTTON));
            assertTrue(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.LANTERN_BUTTON));

            InfinityButtonsConfig.clearSyncedServerConfig();

            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.SECRET_BUTTON));
            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.TORCH_BUTTON));
            assertFalse(JadeDisguiseHelper.isServerForceHidden(JadeDisguiseHelper.Category.LANTERN_BUTTON));
        } finally {
            InfinityButtonsConfig.resetDefaults();
        }
    }
}
