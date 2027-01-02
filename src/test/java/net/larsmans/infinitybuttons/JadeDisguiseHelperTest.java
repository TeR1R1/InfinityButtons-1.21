package net.larsmans.infinitybuttons;

//? if <1.21.4 {
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
//?}
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.FullBlockBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.TileSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedOvenSecretButton;
import net.larsmans.infinitybuttons.compat.jade.JadeDisguiseHelper;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchBlocks;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrSecretButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrTrophyButton;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonSecretButton;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherStoveSecretButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageSecretButton;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
//? if neoforge {
import net.minecraft.core.BlockPos;
//?}
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
    void testWallTorchAndRedstoneWallTorchButtonsPreserveHorizontalFacing() {
        Block wallTorchButton = InfinityButtonsBlocks.WALL_TORCH_BUTTON.get();
        Block soulWallTorchLever = InfinityButtonsBlocks.SOUL_WALL_TORCH_LEVER.get();
        Block redstoneWallTorchButton = InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get();
        Block redstoneWallTorchLever = InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get();

        WallTorchButton compatWallTorch = constructTestBlock(() -> new WallTorchButton(
                testBlockProperties("compat_facing_wall_torch_button"),
                ParticleTypes.FLAME,
                false,
                () -> Blocks.WALL_TORCH
        ));
        WallTorchButton compatAirWallTorch = constructTestBlock(() -> new WallTorchButton(
                testBlockProperties("compat_air_facing_wall_torch_button"),
                ParticleTypes.FLAME,
                false,
                () -> Blocks.AIR
        ));

        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState pressedWallTorch = wallTorchButton.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(TorchButton.PRESSED, true);
            BlockState expectedWallTorch = Blocks.WALL_TORCH.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing);
            assertEquals(expectedWallTorch, DisguiseHelper.resolveDisguiseState(pressedWallTorch));
            assertEquals(expectedWallTorch, JadeDisguiseHelper.resolveDisguiseState(pressedWallTorch));

            BlockState pressedSoulWallTorch = soulWallTorchLever.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(TorchButton.PRESSED, true);
            BlockState expectedSoulWallTorch = Blocks.SOUL_WALL_TORCH.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing);
            assertEquals(expectedSoulWallTorch, DisguiseHelper.resolveDisguiseState(pressedSoulWallTorch));
            assertEquals(expectedSoulWallTorch, JadeDisguiseHelper.resolveDisguiseState(pressedSoulWallTorch));

            BlockState expectedRedstoneWallTorch = Blocks.REDSTONE_WALL_TORCH.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing);
            for (boolean lit : new boolean[]{false, true}) {
                BlockState redstoneButtonState = redstoneWallTorchButton.defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, facing)
                        .setValue(RedstoneTorchButton.LIT, lit);
                assertEquals(expectedRedstoneWallTorch, DisguiseHelper.resolveDisguiseState(redstoneButtonState));
                assertEquals(expectedRedstoneWallTorch, JadeDisguiseHelper.resolveDisguiseState(redstoneButtonState));

                BlockState redstoneLeverState = redstoneWallTorchLever.defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, facing)
                        .setValue(RedstoneTorchButton.LIT, lit);
                assertEquals(expectedRedstoneWallTorch, DisguiseHelper.resolveDisguiseState(redstoneLeverState));
                assertEquals(expectedRedstoneWallTorch, JadeDisguiseHelper.resolveDisguiseState(redstoneLeverState));
            }

            BlockState compatPressedState = compatWallTorch.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(TorchButton.PRESSED, true);
            assertEquals(expectedWallTorch, DisguiseHelper.resolveDisguiseState(compatPressedState));
            assertEquals(expectedWallTorch, JadeDisguiseHelper.resolveDisguiseState(compatPressedState));

            BlockState compatAirState = compatAirWallTorch.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(TorchButton.PRESSED, true);
            assertNull(DisguiseHelper.resolveDisguiseState(compatAirState));
            assertNull(JadeDisguiseHelper.resolveDisguiseState(compatAirState));
        }

        assertEquals(
                Blocks.TORCH.defaultBlockState(),
                DisguiseHelper.resolveDisguiseState(InfinityButtonsBlocks.TORCH_BUTTON.get().defaultBlockState().setValue(TorchButton.PRESSED, true))
        );
        assertEquals(
                Blocks.REDSTONE_TORCH.defaultBlockState(),
                DisguiseHelper.resolveDisguiseState(InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState().setValue(RedstoneTorchButton.LIT, false))
        );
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

    @Test
    void testLazySecretButtonsResolveAfterConstructionWithoutCachingAir() {
        assertLazySecretButtonResolution(
                supplier -> new BigBrickSecretButton(testBlockProperties("lazy_big_brick_secret_button"), supplier),
                Blocks.STONE_BRICKS
        );
        assertLazySecretButtonResolution(
                supplier -> new FullBlockBrickSecretButton(testBlockProperties("lazy_full_brick_secret_button"), supplier),
                Blocks.POLISHED_GRANITE
        );
        assertLazySecretButtonResolution(
                supplier -> new TileSecretButton(testBlockProperties("lazy_tile_secret_button"), supplier),
                Blocks.DEEPSLATE_TILES
        );
        assertLazySecretButtonResolution(
                supplier -> new BookshelfSecretButton(testBlockProperties("lazy_bookshelf_secret_button"), supplier),
                Blocks.BOOKSHELF
        );
        assertLazySecretButtonResolution(
                supplier -> new ChiseledStoneBrickSecretButton(testBlockProperties("lazy_chiseled_secret_button"), supplier),
                Blocks.CHISELED_STONE_BRICKS
        );
    }

    @Test
    void testDirectionalSecretButtonsPreserveHorizontalFacingAndNonDirectionalStayDefault() {
        NetherStoveSecretButton stoveButton = constructTestBlock(() -> new NetherStoveSecretButton(
                testBlockProperties("directional_nether_stove_secret_button"),
                () -> Blocks.FURNACE
        ));
        HandcraftedOvenSecretButton ovenButton = constructTestBlock(() -> new HandcraftedOvenSecretButton(
                testBlockProperties("directional_handcrafted_oven_secret_button"),
                () -> Blocks.BLAST_FURNACE
        ));
        BigBrickSecretButton nonDirectionalButton = constructTestBlock(() -> new BigBrickSecretButton(
                testBlockProperties("nondirectional_brick_secret_button"),
                () -> Blocks.STONE_BRICKS
        ));

        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState stoveState = stoveButton.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(AbstractSecretButton.PRESSED, true);
            BlockState expectedStove = Blocks.FURNACE.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing);
            assertEquals(expectedStove, DisguiseHelper.resolveDisguiseState(stoveState));
            assertEquals(expectedStove, JadeDisguiseHelper.resolveDisguiseState(stoveState));

            BlockState ovenState = ovenButton.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(AbstractSecretButton.PRESSED, true);
            BlockState expectedOven = Blocks.BLAST_FURNACE.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing);
            assertEquals(expectedOven, DisguiseHelper.resolveDisguiseState(ovenState));
            assertEquals(expectedOven, JadeDisguiseHelper.resolveDisguiseState(ovenState));

            BlockState brickState = nonDirectionalButton.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing);
            assertEquals(Blocks.STONE_BRICKS.defaultBlockState(), DisguiseHelper.resolveDisguiseState(brickState));
            assertEquals(Blocks.STONE_BRICKS.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(brickState));
        }
    }

    @Test
    void testLazySecretButtonDustBlockRecoversFromAir() {
        AtomicReference<Block> chiseledTarget = new AtomicReference<>(Blocks.AIR);
        ChiseledStoneBrickSecretButton chiseledButton = constructTestBlock(() -> new ChiseledStoneBrickSecretButton(
                testBlockProperties("lazy_dust_chiseled_secret_button"),
                chiseledTarget::get
        ));
        assertSame(Blocks.STONE_BRICKS, chiseledButton.resolveDustBlock());

        chiseledTarget.set(Blocks.CHISELED_NETHER_BRICKS);
        assertSame(Blocks.CHISELED_NETHER_BRICKS, chiseledButton.getJadeBlock());
        assertSame(Blocks.CHISELED_NETHER_BRICKS, chiseledButton.resolveDustBlock());

        AtomicReference<Block> bookshelfTarget = new AtomicReference<>(Blocks.AIR);
        BookshelfSecretButton bookshelfButton = constructTestBlock(() -> new BookshelfSecretButton(
                testBlockProperties("lazy_dust_bookshelf_secret_button"),
                bookshelfTarget::get
        ));
        assertSame(Blocks.BOOKSHELF, bookshelfButton.resolveDustBlock());

        bookshelfTarget.set(Blocks.CHISELED_BOOKSHELF);
        assertSame(Blocks.CHISELED_BOOKSHELF, bookshelfButton.getJadeBlock());
        assertSame(Blocks.CHISELED_BOOKSHELF, bookshelfButton.resolveDustBlock());
    }

    @Test
    void testCompatSourcesForbidSynchronousResolveModBlockAndImmediateStyleApi() throws IOException {
        for (Method method : CompatBlockFactory.class.getDeclaredMethods()) {
            assertFalse(
                    "resolveModBlock".equals(method.getName()),
                    "CompatBlockFactory must not expose synchronous resolveModBlock"
            );
        }
        for (Method method : CompatSecretButtonStyle.class.getDeclaredMethods()) {
            if ("create".equals(method.getName())) {
                Class<?>[] params = method.getParameterTypes();
                assertFalse(
                        params.length >= 2 && params[1] == Block.class,
                        "CompatSecretButtonStyle.create must only accept lazy Supplier<Block>, found immediate Block overload"
                );
            }
        }

        Path compatRoot = resolveCompatSourceRoot();
        List<String> violations = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(compatRoot)) {
            List<Path> javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();
            assertFalse(javaFiles.isEmpty(), "Expected compat Java sources under " + compatRoot);
            for (Path javaFile : javaFiles) {
                String content = Files.readString(javaFile, StandardCharsets.UTF_8);
                if (content.contains("resolveModBlock")) {
                    violations.add(compatRoot.relativize(javaFile).toString().replace('\\', '/'));
                }
            }
        }
        assertTrue(
                violations.isEmpty(),
                "Found forbidden synchronous resolveModBlock references under compat/: " + violations
        );
    }

    private static Path resolveCompatSourceRoot() {
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i < 6 && dir != null; i++) {
            Path candidate = dir.resolve("src/main/java/net/larsmans/infinitybuttons/compat");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Could not locate src/main/java/net/larsmans/infinitybuttons/compat from "
                + Path.of("").toAbsolutePath());
    }

    @Test
    void testLazyTorchAndWallTorchButtonsResolveAfterConstructionWithoutCachingAir() {
        assertLazyTorchButtonResolution(
                supplier -> new TorchButton(testBlockProperties("lazy_torch_button"), ParticleTypes.FLAME, false, supplier),
                Blocks.TORCH
        );
        assertLazyTorchButtonResolution(
                supplier -> new WallTorchButton(testBlockProperties("lazy_wall_torch_button"), ParticleTypes.FLAME, true, supplier),
                Blocks.WALL_TORCH
        );
    }

    @Test
    void testLazyFarmersDelightKitchenButtonDisguiseResolvesWithoutCachingAir() {
        AtomicReference<Block> target = new AtomicReference<>(Blocks.AIR);
        AtomicInteger calls = new AtomicInteger();
        Supplier<Block> supplier = () -> {
            calls.incrementAndGet();
            return target.get();
        };

        FarmersDelightKitchenButton button = constructTestBlock(() -> new FarmersDelightKitchenButton(
                testBlockProperties("lazy_fd_cooking_pot_button"),
                FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT,
                supplier
        ));
        assertEquals(0, calls.get(), "Disguise supplier must not be queried during block construction");
        assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button));
        assertNull(button.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));

        target.set(Blocks.CAULDRON);
        assertSame(Blocks.CAULDRON, button.getJadeBlock());
        assertEquals(Blocks.CAULDRON.defaultBlockState(), DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(Blocks.CAULDRON.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
    }

    @Test
    void testNullAndAirDisguiseTargetsReturnNullForAllDisguisedBlockTypes() {
        BigBrickSecretButton nullSecret = constructTestBlock(() -> new BigBrickSecretButton(testBlockProperties("null_secret_button"), (Block) null));
        BigBrickSecretButton airSecret = constructTestBlock(() -> new BigBrickSecretButton(testBlockProperties("air_secret_button"), Blocks.AIR));
        BigBrickSecretButton nullSupplierSecret = constructTestBlock(() -> new BigBrickSecretButton(testBlockProperties("null_supplier_secret_button"), (Supplier<Block>) null));

        TorchButton nullTorch = constructTestBlock(() -> new TorchButton(testBlockProperties("null_torch_button"), ParticleTypes.FLAME, false, (Block) null));
        TorchButton airTorch = constructTestBlock(() -> new TorchButton(testBlockProperties("air_torch_button"), ParticleTypes.FLAME, false, Blocks.AIR));
        TorchButton nullSupplierTorch = constructTestBlock(() -> new TorchButton(testBlockProperties("null_supplier_torch_button"), ParticleTypes.FLAME, false, (Supplier<Block>) null));

        WallTorchButton airWallTorch = constructTestBlock(() -> new WallTorchButton(testBlockProperties("air_wall_torch_button"), ParticleTypes.FLAME, true, Blocks.AIR));

        RedstoneTorchButton nullRedstoneTorch = constructTestBlock(
                () -> new RedstoneTorchButton(testBlockProperties("null_redstone_torch_button"), false, (Block) null));
        RedstoneTorchButton airRedstoneTorch = constructTestBlock(
                () -> new RedstoneTorchButton(testBlockProperties("air_redstone_torch_button"), false, Blocks.AIR));

        LanternButton nullLantern = constructTestBlock(() -> new LanternButton(testBlockProperties("null_lantern_button"), false, null));
        LanternButton airLantern = constructTestBlock(() -> new LanternButton(testBlockProperties("air_lantern_button"), false, Blocks.AIR));

        assertNull(nullSecret.getJadeBlock());
        assertNull(airSecret.getJadeBlock());
        assertNull(nullSupplierSecret.getJadeBlock());
        assertNull(nullTorch.getJadeBlock());
        assertNull(airTorch.getJadeBlock());
        assertNull(nullSupplierTorch.getJadeBlock());
        assertNull(airWallTorch.getJadeBlock());

        Block[] invalidBlocks = new Block[]{
            nullSecret, airSecret, nullSupplierSecret,
            nullTorch, airTorch, nullSupplierTorch, airWallTorch,
            nullRedstoneTorch, airRedstoneTorch,
            nullLantern, airLantern
        };
        for (Block block : invalidBlocks) {
            assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "DisguiseHelper must return null for null/air target on " + block.getClass().getSimpleName());
            assertNull(JadeDisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "JadeDisguiseHelper must return null for null/air target on " + block.getClass().getSimpleName());
        }
    }

    @Test
    void testLazyBlockByIdResolvesRegisteredAndFiltersUnregisteredBlocks() {
        BigBrickSecretButton registeredButton = constructTestBlock(() -> new BigBrickSecretButton(
                testBlockProperties("lazy_registered_block_button"),
                IBRegistrationHelpers.lazyBlockById("minecraft", "granite")
        ));
        assertSame(Blocks.GRANITE, registeredButton.getJadeBlock());
        assertEquals(Blocks.GRANITE.defaultBlockState(), DisguiseHelper.resolveDisguiseState(registeredButton.defaultBlockState()));

        BigBrickSecretButton missingCompatButton = constructTestBlock(() -> new BigBrickSecretButton(
                testBlockProperties("lazy_missing_compat_block_button"),
                IBRegistrationHelpers.lazyBlockById("create", "nonexistent_compat_block")
        ));
        assertNull(missingCompatButton.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(missingCompatButton.defaultBlockState()));
        assertNull(JadeDisguiseHelper.resolveDisguiseState(missingCompatButton.defaultBlockState()));
    }

    //? if neoforge {
    @Test
    void testEnchantPowerBonusUsesLazyJadeBlock() {
        AbstractSecretButton bookshelfButton = (AbstractSecretButton) InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get();
        AbstractSecretButton plankButton = (AbstractSecretButton) InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON.get();
        assertEquals(1.0f, bookshelfButton.getEnchantPowerBonus(bookshelfButton.defaultBlockState(), null, BlockPos.ZERO));
        assertEquals(0.0f, plankButton.getEnchantPowerBonus(plankButton.defaultBlockState(), null, BlockPos.ZERO));

        AtomicReference<Block> target = new AtomicReference<>(Blocks.AIR);
        BookshelfSecretButton lazyBookshelf = constructTestBlock(() -> new BookshelfSecretButton(
                testBlockProperties("lazy_enchant_bookshelf_secret_button"),
                target::get
        ));
        assertEquals(0.0f, lazyBookshelf.getEnchantPowerBonus(lazyBookshelf.defaultBlockState(), null, BlockPos.ZERO));

        target.set(Blocks.BOOKSHELF);
        assertEquals(1.0f, lazyBookshelf.getEnchantPowerBonus(lazyBookshelf.defaultBlockState(), null, BlockPos.ZERO));
    }
    //?}

    @Test
    void testLazyRedstoneTorchAndEternalStarlightButtonsDisguiseCategories() {
        AtomicReference<Block> standingTarget = new AtomicReference<>(Blocks.AIR);
        AtomicInteger standingCalls = new AtomicInteger();
        RedstoneTorchButton lazyStanding = constructTestBlock(() -> new RedstoneTorchButton(
                testBlockProperties("lazy_redstone_torch_button"),
                false,
                () -> {
                    standingCalls.incrementAndGet();
                    return standingTarget.get();
                }
        ));
        assertEquals(0, standingCalls.get(), "RedstoneTorchButton supplier must be lazy");
        assertNull(lazyStanding.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(lazyStanding.defaultBlockState()));

        standingTarget.set(Blocks.REDSTONE_TORCH);
        assertSame(Blocks.REDSTONE_TORCH, lazyStanding.getJadeBlock());
        assertEquals(Blocks.REDSTONE_TORCH.defaultBlockState(),
                DisguiseHelper.resolveDisguiseState(lazyStanding.defaultBlockState()));

        AtomicReference<Block> wallTarget = new AtomicReference<>(Blocks.AIR);
        RedstoneWallTorchButton lazyWall = constructTestBlock(() -> new RedstoneWallTorchButton(
                testBlockProperties("lazy_redstone_wall_torch_button"),
                false,
                wallTarget::get
        ));
        assertNull(lazyWall.getJadeBlock());
        wallTarget.set(Blocks.REDSTONE_WALL_TORCH);
        BlockState eastWall = lazyWall.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(RedstoneTorchButton.LIT, false);
        assertEquals(
                Blocks.REDSTONE_WALL_TORCH.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST),
                DisguiseHelper.resolveDisguiseState(eastWall)
        );

        for (Block secretButton : List.of(
                constructTestBlock(EternalStarlightBlocks.CHISELED_GRIMSTONE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(EternalStarlightBlocks.CHISELED_VOIDSTONE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(EternalStarlightBlocks.CHISELED_GOLEM_STEEL_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(secretButton));
            assertNull(DisguiseHelper.resolveDisguiseState(secretButton.defaultBlockState()));
        }

        Block doomedTorch = constructTestBlock(EternalStarlightBlocks.DOOMED_TORCH_BUTTON::createUnregisteredInstance);
        Block doomedRedstoneTorch = constructTestBlock(
                EternalStarlightBlocks.DOOMED_REDSTONE_TORCH_BUTTON::createUnregisteredInstance);
        assertEquals(DisguiseHelper.Category.TORCH_BUTTON, DisguiseHelper.getCategory(doomedTorch));
        assertEquals(DisguiseHelper.Category.TORCH_BUTTON, DisguiseHelper.getCategory(doomedRedstoneTorch));
        assertNull(DisguiseHelper.resolveDisguiseState(doomedTorch.defaultBlockState()));
        assertNull(DisguiseHelper.resolveDisguiseState(doomedRedstoneTorch.defaultBlockState()));

        for (Block secretButton : List.of(
                constructTestBlock(RegionsUnexploredBlocks.ALPHA_PLANK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(RegionsUnexploredBlocks.BAOBAB_PLANK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(RegionsUnexploredBlocks.RU_REDWOOD_PLANK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BwgBlocks.BLUE_ENCHANTED_BOOKSHELF_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BwgBlocks.CHISELED_DACITE_BRICK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BwgBlocks.CHISELED_RED_ROCK_BRICK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BwgBlocks.CHISELED_FROSTED_AMBER_BRICK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BumblezoneBlocks.ANCIENT_WAX_BRICKS_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BumblezoneBlocks.ANCIENT_WAX_COMPOUND_EYES_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(BumblezoneBlocks.ANCIENT_WAX_DIAMOND_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_TOASTER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_WHITE_OVEN_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_COW_JAR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_SPICE_RACK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_TOOL_RACK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CookingForBlockheadsBlocks.CFB_CUTTING_BOARD_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_KITCHEN_SINK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_KITCHEN_CABINET_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_GLASS_KITCHEN_CABINET_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_DRAWER_COUNTER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_BOOKSHELF_DRAWER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwFurnituresBlocks.MCWFURNITURES_OAK_TRIPLE_DRAWER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_CONTROLLER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_CONTROLLER_IO_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_COMPACTING_DRAWER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_OAK_FULL_DRAWERS_1_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_OAK_FULL_DRAWERS_2_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(StorageDrawersBlocks.STORAGEDRAWERS_OAK_FULL_DRAWERS_4_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_OAK_FISH_PLAQUE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_IRON_FRAME_OAK_FISH_PLAQUE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_GOLDEN_FRAME_OAK_FISH_PLAQUE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_GILDED_OAK_FISH_PLAQUE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_RIPE_PINEAPPLE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(FishOfThievesBlocks.FISHOFTHIEVES_FISH_BONE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_IRON_MICROWAVE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_IRON_TOASTER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_LIGHT_SWITCH_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_TRASHCAN_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_SHOWER_HANDLE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(PfmCompatBlocks.PFM_IRON_STOVE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(ToughAsNailsCompatBlocks.TAN_TEMPERATURE_GAUGE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(ToughAsNailsCompatBlocks.TAN_THERMOREGULATOR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(ToughAsNailsCompatBlocks.TAN_WATER_PURIFIER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(ToughAsNailsCompatBlocks.TAN_RAIN_COLLECTOR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(MagnumTorchBlocks.MAGNUMTORCH_DIAMOND_MAGNUM_TORCH_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(MagnumTorchBlocks.MAGNUMTORCH_EMERALD_MAGNUM_TORCH_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(MagnumTorchBlocks.MAGNUMTORCH_AMETHYST_MAGNUM_TORCH_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(TorchMasterBlocks.TORCHMASTER_MEGATORCH_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(TorchMasterBlocks.TORCHMASTER_DREADLAMP_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(TorchMasterBlocks.TORCHMASTER_FERAL_FLARE_LANTERN_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(secretButton));
            assertNull(DisguiseHelper.resolveDisguiseState(secretButton.defaultBlockState()));
        }
    }

    @Test
    void testAetherSecretAndAmbrosiumTorchButtonsDisguiseCategories() {
        for (Block secretButton : List.of(
                constructTestBlock(AetherBlocks.CARVED_STONE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(AetherBlocks.ANGELIC_STONE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(AetherBlocks.HELLFIRE_STONE_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(secretButton),
                    () -> "Expected SECRET_BUTTON disguise category for " + secretButton.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(secretButton.defaultBlockState()),
                    "Aether dungeon stone secret button disguise should resolve to null when Aether is absent"
            );
        }

        Block ambrosiumTorch = constructTestBlock(
                AetherBlocks.AMBROSIUM_TORCH_BUTTON::createUnregisteredInstance
        );
        assertTrue(ambrosiumTorch instanceof TorchButton,
                "Expected ambrosium_torch_button to be a TorchButton");
        WallTorchButton ambrosiumWallTorch = constructTestBlock(() -> new WallTorchButton(
                testBlockProperties("ambrosium_wall_torch_button"),
                ParticleTypes.FLAME,
                false,
                () -> Blocks.AIR
        ));
        assertEquals(DisguiseHelper.Category.TORCH_BUTTON, DisguiseHelper.getCategory(ambrosiumTorch));
        assertEquals(DisguiseHelper.Category.TORCH_BUTTON, DisguiseHelper.getCategory(ambrosiumWallTorch));
        assertNull(
                DisguiseHelper.resolveDisguiseState(ambrosiumTorch.defaultBlockState()),
                "Ambrosium torch button disguise should resolve to null when Aether is absent"
        );
        assertNull(
                DisguiseHelper.resolveDisguiseState(ambrosiumWallTorch.defaultBlockState()),
                "Ambrosium wall torch button disguise should resolve to null when Aether is absent"
        );
    }

    @Test
    void testTomsStorageSecretAndTerminalButtonsDisguiseCategory() {
        for (Block block : List.of(
                constructTestBlock(TomsStorageBlocks.TOMS_FILING_CABINET_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(TomsStorageBlocks.TOMS_INVENTORY_CONNECTOR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(TomsStorageBlocks.TOMS_TRIM_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(TomsStorageBlocks.TOMS_STORAGE_TERMINAL_BUTTON::createUnregisteredInstance),
                constructTestBlock(TomsStorageBlocks.TOMS_CRAFTING_TERMINAL_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(block),
                    () -> "Expected SECRET_BUTTON disguise category for " + block.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "Tom's Simple Storage button disguise should resolve to null when toms_storage is absent"
            );
        }

        TomsStorageSecretButton horizontalFilingCabinet = constructTestBlock(() -> new TomsStorageSecretButton(
                testBlockProperties("toms_filing_cabinet_disguise_test"),
                TomsStorageSecretButton.Variant.FILING_CABINET,
                () -> Blocks.FURNACE
        ));
        BlockState eastState = horizontalFilingCabinet.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(
                Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST),
                DisguiseHelper.resolveDisguiseState(eastState),
                "Horizontal disguise target should preserve FACING direction"
        );
    }

    @Test
    void testLootrTrophyAndBarrelSecretButtonsDisguiseCategory() {
        for (Block block : List.of(
                constructTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(LootrBlocks.LOOTR_BARREL_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(LootrBlocks.LOOTR_OPENED_BARREL_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(block),
                    () -> "Expected SECRET_BUTTON disguise category for " + block.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "Lootr button disguise should resolve to null when lootr is absent"
            );
        }

        LootrSecretButton sixWayBarrel = constructTestBlock(() -> new LootrSecretButton(
                testBlockProperties("lootr_barrel_disguise_test"),
                LootrSecretButton.Variant.BARREL,
                () -> Blocks.BARREL
        ));
        BlockState southState = sixWayBarrel.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(
                Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.SOUTH),
                DisguiseHelper.resolveDisguiseState(southState),
                "6-way FACING disguise target (BarrelBlock) should preserve horizontal FACING direction"
        );

        AtomicReference<Block> trophyTarget = new AtomicReference<>(Blocks.AIR);
        AtomicInteger trophyCalls = new AtomicInteger();
        LootrTrophyButton trophyButton = constructTestBlock(() -> new LootrTrophyButton(
                testBlockProperties("lootr_trophy_disguise_test"),
                () -> {
                    trophyCalls.incrementAndGet();
                    return trophyTarget.get();
                }
        ));
        assertEquals(0, trophyCalls.get(), "LootrTrophyButton disguise supplier must be lazy");
        assertNull(trophyButton.getJadeBlock());
        trophyTarget.set(Blocks.FURNACE);
        BlockState westTrophyState = trophyButton.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST)
                .setValue(LootrTrophyButton.PRESSED, true);
        assertEquals(
                Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST),
                DisguiseHelper.resolveDisguiseState(westTrophyState),
                "LootrTrophyButton disguise should preserve horizontal FACING direction"
        );
    }

    @Test
    void testMcwLightsSecretButtonsDisguiseCategoryAndFacing() {
        for (Block block : List.of(
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_WHITE_LAMP_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_CEILING_LIGHT_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_LAVA_LAMP_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_BELL_LANTERN_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_FESTIVE_LANTERN_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_FRAMED_TORCH_BUTTON::createUnregisteredInstance),
                constructTestBlock(McwLightsBlocks.MCWLIGHTS_GOLDEN_CANDLE_HOLDER_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(block),
                    () -> "Expected SECRET_BUTTON disguise category for " + block.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "McwLights button disguise should resolve to null when mcwlights is absent"
            );
        }

        McwLightsSecretButton directionalLamp = constructTestBlock(() -> new McwLightsSecretButton(
                testBlockProperties("mcwlights_white_lamp_disguise_test"),
                McwLightsSecretButton.Variant.WHITE_LAMP,
                () -> Blocks.FURNACE
        ));
        BlockState eastState = directionalLamp.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(
                Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST),
                DisguiseHelper.resolveDisguiseState(eastState),
                "McwLightsSecretButton disguise target should preserve horizontal FACING direction"
        );
    }

    @Test
    void testGalosphereSecretButtonsDisguiseCategoryAndFacing() {
        for (Block block : List.of(
                constructTestBlock(GalosphereBlocks.GALOSPHERE_BURROW_ANCHOR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(GalosphereBlocks.GALOSPHERE_COMBUSTION_TABLE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(GalosphereBlocks.GALOSPHERE_CHANDELIER_BUTTON::createUnregisteredInstance),
                constructTestBlock(GalosphereBlocks.GALOSPHERE_PINK_SALT_LAMP_BUTTON::createUnregisteredInstance),
                constructTestBlock(GalosphereBlocks.GALOSPHERE_LUMIERE_LAMP_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(GalosphereBlocks.GALOSPHERE_ALLURITE_LAMP_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(block),
                    () -> "Expected SECRET_BUTTON disguise category for " + block.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "Galosphere button disguise should resolve to null when galosphere is absent"
            );
        }

        GalosphereSecretButton directionalAnchor = constructTestBlock(() -> new GalosphereSecretButton(
                testBlockProperties("galosphere_burrow_anchor_disguise_test"),
                GalosphereSecretButton.Variant.BURROW_ANCHOR,
                () -> Blocks.FURNACE
        ));
        BlockState northState = directionalAnchor.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(
                Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH),
                DisguiseHelper.resolveDisguiseState(northState),
                "GalosphereSecretButton disguise target should preserve horizontal FACING direction"
        );
    }

    @Test
    void testCobblemonSecretButtonsDisguiseCategoryAndFacing() {
        for (Block block : List.of(
                constructTestBlock(CobblemonBlocks.COBBLEMON_HEALING_MACHINE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CobblemonBlocks.COBBLEMON_FOSSIL_ANALYZER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CobblemonBlocks.COBBLEMON_MONITOR_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CobblemonBlocks.COBBLEMON_DISPLAY_CASE_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(CobblemonBlocks.COBBLEMON_GILDED_CHEST_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(block),
                    () -> "Expected SECRET_BUTTON disguise category for " + block.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "Cobblemon button disguise should resolve to null when cobblemon is absent"
            );
        }

        CobblemonSecretButton directionalMachine = constructTestBlock(() -> new CobblemonSecretButton(
                testBlockProperties("cobblemon_healing_machine_disguise_test"),
                CobblemonSecretButton.Variant.HEALING_MACHINE,
                () -> Blocks.FURNACE
        ));
        BlockState northState = directionalMachine.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(
                Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH),
                DisguiseHelper.resolveDisguiseState(northState),
                "CobblemonSecretButton disguise target should preserve horizontal FACING direction"
        );
    }

    @Test
    void testVinerySecretButtonsDisguiseCategoryAndFacing() {
        for (Block block : List.of(
                constructTestBlock(VineryBlocks.VINERY_WINE_BOX_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(VineryBlocks.VINERY_DARK_CHERRY_DRAWER_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(VineryBlocks.VINERY_OAK_WINE_RACK_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(VineryBlocks.VINERY_FERMENTATION_BARREL_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(VineryBlocks.VINERY_GRAPEVINE_POT_SECRET_BUTTON::createUnregisteredInstance),
                constructTestBlock(VineryBlocks.VINERY_STORAGE_POT_SECRET_BUTTON::createUnregisteredInstance)
        )) {
            assertEquals(
                    DisguiseHelper.Category.SECRET_BUTTON,
                    DisguiseHelper.getCategory(block),
                    () -> "Expected SECRET_BUTTON disguise category for " + block.getClass().getSimpleName()
            );
            assertNull(
                    DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                    "Vinery button disguise should resolve to null when vinery is absent"
            );
        }

        VinerySecretButton directionalBox = constructTestBlock(() -> new VinerySecretButton(
                testBlockProperties("vinery_wine_box_disguise_test"),
                VinerySecretButton.Variant.WINE_BOX,
                () -> Blocks.FURNACE
        ));
        BlockState eastState = directionalBox.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AbstractSecretButton.PRESSED, true);
        assertEquals(
                Blocks.FURNACE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST),
                DisguiseHelper.resolveDisguiseState(eastState),
                "VinerySecretButton disguise target should preserve horizontal FACING direction"
        );
    }

    @Test
    void testCrankButtonSyncsSixWayFacingDisguiseTarget() {
        CrankButton crankButton = constructTestBlock(() -> new CrankButton(
                testBlockProperties("crank_six_way_disguise_test"),
                () -> Blocks.DISPENSER
        ));
        for (Direction facing : List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)) {
            BlockState crankState = crankButton.defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, facing)
                    .setValue(CrankButton.PRESSED, true);
            assertEquals(
                    Blocks.DISPENSER.defaultBlockState().setValue(BlockStateProperties.FACING, facing),
                    DisguiseHelper.resolveDisguiseState(crankState),
                    () -> "CrankButton 6-way FACING disguise must sync facing=" + facing
            );
        }
    }

    @Test
    void testLootrAndTomsStorageCodecsRetainLazyModDisguiseSuppliers() {
        //? if <1.21.4 {
        JsonObject payload = new JsonObject();
        payload.add("properties", new JsonObject());

        LootrSecretButton barrel = constructTestBlock(() -> new LootrSecretButton(
                testBlockProperties("lootr_barrel_codec_test"),
                LootrSecretButton.Variant.BARREL,
                () -> Blocks.BARREL
        ));
        Block rebuiltBarrel = constructTestBlock(() -> barrel.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltBarrel instanceof LootrSecretButton);
        assertNull(
                ((LootrSecretButton) rebuiltBarrel).getJadeBlock(),
                "Codec-rebuilt LootrSecretButton must retain lazy lootr mod lookup rather than degrading to fallbackDustBlock"
        );

        LootrTrophyButton trophy = constructTestBlock(() -> new LootrTrophyButton(
                testBlockProperties("lootr_trophy_codec_test"),
                () -> Blocks.GOLD_BLOCK
        ));
        Block rebuiltTrophy = constructTestBlock(() -> trophy.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltTrophy instanceof LootrTrophyButton);
        assertNull(
                ((LootrTrophyButton) rebuiltTrophy).getJadeBlock(),
                "Codec-rebuilt LootrTrophyButton must retain lazy lootr mod lookup"
        );

        TomsStorageSecretButton cabinet = constructTestBlock(() -> new TomsStorageSecretButton(
                testBlockProperties("toms_cabinet_codec_test"),
                TomsStorageSecretButton.Variant.FILING_CABINET,
                () -> Blocks.IRON_BLOCK
        ));
        Block rebuiltCabinet = constructTestBlock(() -> cabinet.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltCabinet instanceof TomsStorageSecretButton);
        assertNull(
                ((TomsStorageSecretButton) rebuiltCabinet).getJadeBlock(),
                "Codec-rebuilt TomsStorageSecretButton must retain lazy toms_storage mod lookup rather than degrading to fallbackDustBlock"
        );

        McwLightsSecretButton whiteLamp = constructTestBlock(() -> new McwLightsSecretButton(
                testBlockProperties("mcwlights_lamp_codec_test"),
                McwLightsSecretButton.Variant.WHITE_LAMP,
                () -> Blocks.REDSTONE_LAMP
        ));
        Block rebuiltLamp = constructTestBlock(() -> whiteLamp.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltLamp instanceof McwLightsSecretButton);
        assertNull(
                ((McwLightsSecretButton) rebuiltLamp).getJadeBlock(),
                "Codec-rebuilt McwLightsSecretButton must retain lazy mcwlights mod lookup rather than degrading to fallbackDustBlock"
        );

        GalosphereSecretButton burrowAnchor = constructTestBlock(() -> new GalosphereSecretButton(
                testBlockProperties("galosphere_anchor_codec_test"),
                GalosphereSecretButton.Variant.BURROW_ANCHOR,
                () -> Blocks.DEEPSLATE
        ));
        Block rebuiltAnchor = constructTestBlock(() -> burrowAnchor.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltAnchor instanceof GalosphereSecretButton);
        assertNull(
                ((GalosphereSecretButton) rebuiltAnchor).getJadeBlock(),
                "Codec-rebuilt GalosphereSecretButton must retain lazy galosphere mod lookup rather than degrading to fallbackDustBlock"
        );

        CobblemonSecretButton healingMachine = constructTestBlock(() -> new CobblemonSecretButton(
                testBlockProperties("cobblemon_healing_machine_codec_test"),
                CobblemonSecretButton.Variant.HEALING_MACHINE,
                () -> Blocks.IRON_BLOCK
        ));
        Block rebuiltMachine = constructTestBlock(() -> healingMachine.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltMachine instanceof CobblemonSecretButton);
        assertNull(
                ((CobblemonSecretButton) rebuiltMachine).getJadeBlock(),
                "Codec-rebuilt CobblemonSecretButton must retain lazy cobblemon mod lookup rather than degrading to fallbackDustBlock"
        );

        VinerySecretButton wineBox = constructTestBlock(() -> new VinerySecretButton(
                testBlockProperties("vinery_wine_box_codec_test"),
                VinerySecretButton.Variant.WINE_BOX,
                () -> Blocks.OAK_PLANKS
        ));
        Block rebuiltBox = constructTestBlock(() -> wineBox.codec().codec()
                .parse(JsonOps.INSTANCE, payload)
                .getOrThrow());
        assertTrue(rebuiltBox instanceof VinerySecretButton);
        assertNull(
                ((VinerySecretButton) rebuiltBox).getJadeBlock(),
                "Codec-rebuilt VinerySecretButton must retain lazy vinery mod lookup rather than degrading to fallbackDustBlock"
        );
        //?}
    }

    private static void assertLazySecretButtonResolution(
            Function<Supplier<Block>, AbstractSecretButton> factory,
            Block expectedBlock
    ) {
        AtomicReference<Block> target = new AtomicReference<>(Blocks.AIR);
        AtomicInteger calls = new AtomicInteger();
        Supplier<Block> supplier = () -> {
            calls.incrementAndGet();
            return target.get();
        };

        AbstractSecretButton button = constructTestBlock(() -> factory.apply(supplier));
        assertEquals(0, calls.get(), "Disguise supplier must not be queried during block construction");

        assertNull(button.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertNull(JadeDisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(3, calls.get(), "Blocks.AIR must not be cached across early lookups");

        target.set(null);
        assertNull(button.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(5, calls.get(), "null must not be cached across early lookups");

        target.set(expectedBlock);
        assertSame(expectedBlock, button.getJadeBlock());
        assertEquals(expectedBlock.defaultBlockState(), DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(expectedBlock.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(6, calls.get(), "Resolved non-air block should be cached after first successful lookup");
    }

    private static void assertLazyTorchButtonResolution(
            Function<Supplier<Block>, TorchButton> factory,
            Block expectedBlock
    ) {
        AtomicReference<Block> target = new AtomicReference<>(Blocks.AIR);
        AtomicInteger calls = new AtomicInteger();
        Supplier<Block> supplier = () -> {
            calls.incrementAndGet();
            return target.get();
        };

        TorchButton button = constructTestBlock(() -> factory.apply(supplier));
        assertEquals(0, calls.get(), "Disguise supplier must not be queried during block construction");

        assertNull(button.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertNull(JadeDisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(3, calls.get(), "Blocks.AIR must not be cached across early lookups");

        target.set(null);
        assertNull(button.getJadeBlock());
        assertNull(DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(5, calls.get(), "null must not be cached across early lookups");

        target.set(expectedBlock);
        assertSame(expectedBlock, button.getJadeBlock());
        assertEquals(expectedBlock.defaultBlockState(), DisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(expectedBlock.defaultBlockState(), JadeDisguiseHelper.resolveDisguiseState(button.defaultBlockState()));
        assertEquals(6, calls.get(), "Resolved non-air block should be cached after first successful lookup");
    }
}
