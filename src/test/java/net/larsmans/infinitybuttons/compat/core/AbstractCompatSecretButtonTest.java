package net.larsmans.infinitybuttons.compat.core;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonSecretButton;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsSecretButton;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesSecretButton;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrSecretButton;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresSecretButton;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersSecretButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageSecretButton;
import net.larsmans.infinitybuttons.compat.vinery.VinerySecretButton;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AbstractCompatSecretButtonTest {

    private static final VoxelShape TEST_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    private enum MinimalVariant implements CompatSecretButtonVariant {
        DEFAULT_ONLY;

        @Override
        public String blockId() {
            return "test_minimal_secret_button";
        }

        @Override
        public String disguiseTargetPath() {
            return "minimal_target";
        }

        @Override
        public int pressTicks() {
            return 25;
        }

        @Override
        public ButtonFeedbackProfile feedbackProfile() {
            return ButtonFeedbackProfiles.SECRET_STONE;
        }

        @Override
        public Block fallbackDustBlock() {
            return Blocks.STONE_BRICKS;
        }
    }

    private enum TestVariant implements CompatSecretButtonVariant {
        SOLID_WITH_REGISTERED_SOUND(
                "test_solid_secret_button",
                "solid_target",
                30,
                false,
                false,
                false,
                CompatSoundHelper.soundId("minecraft", "block.wooden_button.click_on"),
                CompatSoundHelper.soundId("minecraft", "block.wooden_button.click_off"),
                SoundEvents.LEVER_CLICK,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        CUTOUT_ANY_FACE_MISSING_SOUND(
                "test_cutout_secret_button",
                "cutout_target",
                20,
                true,
                false,
                true,
                CompatSoundHelper.soundId("nonexistent_compat_mod", "block.missing.press"),
                CompatSoundHelper.soundId("nonexistent_compat_mod", "block.missing.release"),
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundEvents.AMETHYST_BLOCK_BREAK,
                ButtonFeedbackProfiles.SECRET_CRYSTAL,
                Blocks.AMETHYST_BLOCK
        ),
        TRANSLUCENT_NULL_SOUND_ID(
                "test_translucent_secret_button",
                "translucent_target",
                35,
                false,
                true,
                false,
                null,
                null,
                SoundEvents.BUCKET_EMPTY,
                SoundEvents.BUCKET_FILL,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.GLASS
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final int pressTicks;
        private final boolean cutout;
        private final boolean translucent;
        private final boolean anyFaceClickable;
        @Nullable
        private final ResourceLocation pressSoundId;
        @Nullable
        private final ResourceLocation releaseSoundId;
        @Nullable
        private final SoundEvent fallbackPressSound;
        @Nullable
        private final SoundEvent fallbackReleaseSound;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        @SuppressWarnings("checkstyle:ParameterNumber")
        TestVariant(
                String blockId,
                String disguiseTargetPath,
                int pressTicks,
                boolean cutout,
                boolean translucent,
                boolean anyFaceClickable,
                @Nullable ResourceLocation pressSoundId,
                @Nullable ResourceLocation releaseSoundId,
                @Nullable SoundEvent fallbackPressSound,
                @Nullable SoundEvent fallbackReleaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.pressTicks = pressTicks;
            this.cutout = cutout;
            this.translucent = translucent;
            this.anyFaceClickable = anyFaceClickable;
            this.pressSoundId = pressSoundId;
            this.releaseSoundId = releaseSoundId;
            this.fallbackPressSound = fallbackPressSound;
            this.fallbackReleaseSound = fallbackReleaseSound;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
        }

        @Override
        public String blockId() {
            return this.blockId;
        }

        @Override
        public String disguiseTargetPath() {
            return this.disguiseTargetPath;
        }

        @Override
        public int pressTicks() {
            return this.pressTicks;
        }

        @Override
        public boolean isCutout() {
            return this.cutout;
        }

        @Override
        public boolean isTranslucent() {
            return this.translucent;
        }

        @Override
        public boolean isAnyFaceClickable() {
            return this.anyFaceClickable;
        }

        @Override
        @Nullable
        public ResourceLocation pressSoundId() {
            return this.pressSoundId;
        }

        @Override
        @Nullable
        public ResourceLocation releaseSoundId() {
            return this.releaseSoundId;
        }

        @Override
        @Nullable
        public SoundEvent fallbackPressSound() {
            return this.fallbackPressSound;
        }

        @Override
        @Nullable
        public SoundEvent fallbackReleaseSound() {
            return this.fallbackReleaseSound;
        }

        @Override
        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        @Override
        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }
    }

    private static final class TestCompatSecretButton extends AbstractCompatSecretButton<TestVariant> {
        private TestCompatSecretButton(
                BlockBehaviour.Properties properties,
                TestVariant variant,
                Supplier<Block> jadeBlockSupplier
        ) {
            super(properties, variant, TEST_SHAPE, jadeBlockSupplier);
        }

        @Override
        public MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return simpleCodec(props -> new TestCompatSecretButton(props, this.variant, () -> Blocks.AIR));
        }
    }

    private static final class MinimalCompatSecretButton extends AbstractCompatSecretButton<MinimalVariant> {
        private MinimalCompatSecretButton(
                BlockBehaviour.Properties properties,
                MinimalVariant variant,
                Supplier<Block> jadeBlockSupplier
        ) {
            super(properties, variant, Shapes.block(), jadeBlockSupplier);
        }

        @Override
        public MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return simpleCodec(props -> new MinimalCompatSecretButton(props, this.variant, () -> Blocks.AIR));
        }
    }

    @Test
    void testVariantInterfaceDefaultsAndBaseButtonBehavior() {
        MinimalVariant variant = MinimalVariant.DEFAULT_ONLY;
        assertFalse(variant.isCutout());
        assertFalse(variant.isTranslucent());
        assertFalse(variant.isAnyFaceClickable());
        assertNull(variant.pressSoundId());
        assertNull(variant.releaseSoundId());
        assertNull(variant.fallbackPressSound());
        assertNull(variant.fallbackReleaseSound());

        MinimalCompatSecretButton button = TestBlockFactory.constructTestBlock(() -> new MinimalCompatSecretButton(
                TestBlockFactory.testBlockProperties("test_minimal_defaults"),
                variant,
                () -> Blocks.AIR
        ));
        assertSame(variant, button.getVariant());
        assertFalse(button.isCutout());
        assertFalse(button.isTranslucent());
        assertFalse(button.hasRecessedPressedModel());
        assertEquals(25, button.getPressTicks());
        assertSame(Blocks.STONE_BRICKS, button.resolveDustBlock());
        assertSame(SoundEvents.STONE_BUTTON_CLICK_ON, button.getClickSound(true));
        assertSame(SoundEvents.STONE_BUTTON_CLICK_OFF, button.getClickSound(false));
        assertNull(BlockRenderLayerHelper.classify(button));
    }

    @Test
    void testDustResolutionClickableFaceSoundResolutionAndRenderLayerClassification() {
        TestCompatSecretButton solid = TestBlockFactory.constructTestBlock(() -> new TestCompatSecretButton(
                TestBlockFactory.testBlockProperties("test_solid_base"),
                TestVariant.SOLID_WITH_REGISTERED_SOUND,
                () -> Blocks.BOOKSHELF
        ));
        assertSame(Blocks.BOOKSHELF, solid.resolveDustBlock());
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, solid.getClickSound(true));
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_OFF, solid.getClickSound(false));
        assertNull(BlockRenderLayerHelper.classify(solid));
        BlockState solidNorth = solid.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        assertTrue(solid.isClickableFace(solidNorth, Direction.NORTH));
        assertFalse(solid.isClickableFace(solidNorth, Direction.SOUTH));
        assertFalse(solid.isClickableFace(solidNorth, Direction.UP));

        TestCompatSecretButton cutout = TestBlockFactory.constructTestBlock(() -> new TestCompatSecretButton(
                TestBlockFactory.testBlockProperties("test_cutout_base"),
                TestVariant.CUTOUT_ANY_FACE_MISSING_SOUND,
                () -> Blocks.AIR
        ));
        assertSame(Blocks.AMETHYST_BLOCK, cutout.resolveDustBlock());
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, cutout.getClickSound(true));
        assertSame(SoundEvents.AMETHYST_BLOCK_BREAK, cutout.getClickSound(false));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(cutout));
        BlockState cutoutNorth = cutout.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        for (Direction face : Direction.values()) {
            assertTrue(cutout.isClickableFace(cutoutNorth, face),
                    () -> "Expected anyFaceClickable variant to allow clicking face " + face);
        }

        TestCompatSecretButton translucent = TestBlockFactory.constructTestBlock(() -> new TestCompatSecretButton(
                TestBlockFactory.testBlockProperties("test_translucent_base"),
                TestVariant.TRANSLUCENT_NULL_SOUND_ID,
                () -> null
        ));
        assertSame(Blocks.GLASS, translucent.resolveDustBlock());
        assertSame(SoundEvents.BUCKET_EMPTY, translucent.getClickSound(true));
        assertSame(SoundEvents.BUCKET_FILL, translucent.getClickSound(false));
        assertEquals(BlockRenderLayerHelper.RenderLayer.TRANSLUCENT, BlockRenderLayerHelper.classify(translucent));
    }

    @Test
    void testCompatBlockFactoryRegisterSecretButtonBuildsPropertiesAndRegistersBlockAndItem() {
        CompatBlockFactory factory = CompatBlockFactory.create("test_secret_compat");

        RegistryEntry<Block> solidEntry = factory.registerSecretButton(
                TestVariant.SOLID_WITH_REGISTERED_SOUND,
                MapColor.WOOD,
                SoundType.WOOD,
                2.5f,
                TestCompatSecretButton::new
        );
        RegistryEntry<Block> litEntry = factory.registerSecretButton(
                TestVariant.CUTOUT_ANY_FACE_MISSING_SOUND,
                MapColor.COLOR_PINK,
                SoundType.AMETHYST,
                1.5f,
                true,
                true,
                state -> state.getValue(AbstractCompatSecretButton.PRESSED) ? 15 : 8,
                TestCompatSecretButton::new
        );

        assertEquals(2, factory.blockRegistry().getEntries().size());
        assertEquals(2, factory.itemRegistry().getEntries().size());
        assertEquals("test_solid_secret_button", solidEntry.getId().getPath());
        assertEquals("test_cutout_secret_button", litEntry.getId().getPath());

        Block solidBlock = TestBlockFactory.constructCompatTestBlock(solidEntry);
        assertTrue(solidBlock instanceof TestCompatSecretButton);
        assertEquals(0, solidBlock.defaultBlockState().getLightEmission());
        assertFalse(solidBlock.defaultBlockState().requiresCorrectToolForDrops());

        Block litBlock = TestBlockFactory.constructCompatTestBlock(litEntry);
        assertTrue(litBlock instanceof TestCompatSecretButton);
        assertTrue(litBlock.defaultBlockState().requiresCorrectToolForDrops());
        assertEquals(8, litBlock.defaultBlockState().getLightEmission());
        assertEquals(
                15,
                litBlock.defaultBlockState().setValue(AbstractCompatSecretButton.PRESSED, true).getLightEmission()
        );
        assertNotNull(((TestCompatSecretButton) litBlock).codec());

        assertThrows(
                NullPointerException.class,
                () -> factory.registerSecretButton(
                        (TestVariant) null,
                        MapColor.STONE,
                        SoundType.STONE,
                        1.0f,
                        TestCompatSecretButton::new
                )
        );
        assertThrows(
                NullPointerException.class,
                () -> factory.registerSecretButton(
                        TestVariant.SOLID_WITH_REGISTERED_SOUND,
                        null,
                        SoundType.STONE,
                        1.0f,
                        TestCompatSecretButton::new
                )
        );
        assertThrows(
                NullPointerException.class,
                () -> factory.registerSecretButton(
                        TestVariant.SOLID_WITH_REGISTERED_SOUND,
                        MapColor.STONE,
                        null,
                        1.0f,
                        TestCompatSecretButton::new
                )
        );
        assertThrows(
                NullPointerException.class,
                () -> factory.registerSecretButton(
                        TestVariant.SOLID_WITH_REGISTERED_SOUND,
                        MapColor.STONE,
                        SoundType.STONE,
                        1.0f,
                        null
                )
        );
    }

    @Test
    void testAllTenCompatSecretButtonsExtendAbstractCompatSecretButton() {
        List<Class<?>> buttonClasses = List.of(
                CobblemonSecretButton.class,
                CookingForBlockheadsSecretButton.class,
                FishOfThievesSecretButton.class,
                GalosphereSecretButton.class,
                LootrSecretButton.class,
                McwFurnituresSecretButton.class,
                McwLightsSecretButton.class,
                StorageDrawersSecretButton.class,
                TomsStorageSecretButton.class,
                VinerySecretButton.class
        );
        for (Class<?> buttonClass : buttonClasses) {
            assertTrue(
                    AbstractCompatSecretButton.class.isAssignableFrom(buttonClass),
                    () -> buttonClass.getSimpleName() + " must extend AbstractCompatSecretButton"
            );
        }

        List<Class<?>> variantClasses = List.of(
                CobblemonSecretButton.Variant.class,
                CookingForBlockheadsSecretButton.Variant.class,
                FishOfThievesSecretButton.Variant.class,
                GalosphereSecretButton.Variant.class,
                LootrSecretButton.Variant.class,
                McwFurnituresSecretButton.Variant.class,
                McwLightsSecretButton.Variant.class,
                StorageDrawersSecretButton.Variant.class,
                TomsStorageSecretButton.Variant.class,
                VinerySecretButton.Variant.class
        );
        for (Class<?> variantClass : variantClasses) {
            assertTrue(
                    CompatSecretButtonVariant.class.isAssignableFrom(variantClass),
                    () -> variantClass.getName() + " must implement CompatSecretButtonVariant"
            );
        }
    }
}
