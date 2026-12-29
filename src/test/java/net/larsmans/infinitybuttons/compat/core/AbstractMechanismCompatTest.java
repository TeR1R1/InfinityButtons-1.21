package net.larsmans.infinitybuttons.compat.core;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureMechanismButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismBlockEntity;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AbstractMechanismCompatTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testCompatMechanismHierarchyUsesSharedBaseClasses() {
        assertTrue(Modifier.isAbstract(AbstractMechanismCompatButton.class.getModifiers()),
                "AbstractMechanismCompatButton must be abstract");
        assertTrue(Modifier.isAbstract(AbstractMechanismCompatBlockEntity.class.getModifiers()),
                "AbstractMechanismCompatBlockEntity must be abstract");
        assertEquals(AbstractMechanismCompatButton.class, AnotherFurnitureMechanismButton.class.getSuperclass(),
                "AnotherFurnitureMechanismButton must directly extend AbstractMechanismCompatButton");
        assertEquals(AbstractMechanismCompatButton.class, SupplementariesMechanismButton.class.getSuperclass(),
                "SupplementariesMechanismButton must directly extend AbstractMechanismCompatButton");
        assertEquals(AbstractMechanismCompatBlockEntity.class, AnotherFurnitureMechanismBlockEntity.class.getSuperclass(),
                "AnotherFurnitureMechanismBlockEntity must directly extend AbstractMechanismCompatBlockEntity");
        assertEquals(AbstractMechanismCompatBlockEntity.class, SupplementariesMechanismBlockEntity.class.getSuperclass(),
                "SupplementariesMechanismBlockEntity must directly extend AbstractMechanismCompatBlockEntity");
    }

    @Test
    void testResolveCompatSoundHandlesValidMissingAndInvalidIdentifiers() {
        assertSame(
                SoundEvents.STONE_BUTTON_CLICK_ON,
                AbstractMechanismCompatButton.resolveCompatSound(
                        "minecraft",
                        "block.stone_button.click_on",
                        SoundEvents.LEVER_CLICK
                ),
                "Valid registered sound identifier should resolve from BuiltInRegistries"
        );
        assertSame(
                SoundEvents.LEVER_CLICK,
                AbstractMechanismCompatButton.resolveCompatSound(
                        "nonexistent_compat_mod",
                        "block.missing.sound",
                        SoundEvents.LEVER_CLICK
                ),
                "Unregistered compat sound identifier should return fallback"
        );
        assertSame(
                SoundEvents.BELL_BLOCK,
                AbstractMechanismCompatButton.resolveCompatSound(
                        "Invalid Mod ID!",
                        "BAD PATH WITH SPACES",
                        SoundEvents.BELL_BLOCK
                ),
                "Invalid ResourceLocation characters must return fallback without throwing"
        );
        assertSame(
                SoundEvents.SAND_FALL,
                SupplementariesMechanismButton.resolveSupplementariesSound(
                        "INVALID PATH!",
                        SoundEvents.SAND_FALL
                ),
                "Supplementaries sound resolution must safely return fallback on invalid path"
        );
        assertSame(
                SoundEvents.BELL_BLOCK,
                AnotherFurnitureMechanismButton.resolveAnotherFurnitureSound(
                        "INVALID PATH!",
                        SoundEvents.BELL_BLOCK
                ),
                "AnotherFurniture sound resolution must safely return fallback on invalid path"
        );
    }

    @Test
    void testPlayLocalLayeredSoundSafelyGuardsNullLevel() {
        assertDoesNotThrow(
                () -> AbstractMechanismCompatButton.playLocalLayeredSound(
                        null,
                        BlockPos.ZERO,
                        SoundEvents.AMETHYST_BLOCK_CHIME,
                        0.25f,
                        1.5f
                ),
                "playLocalLayeredSound must guard null Level even when enhanced sounds are enabled"
        );
    }

    @Test
    void testSharedBaseClassHooksAndHelpersRecognizeGenericSubclasses() {
        StubMechanismButton button = constructTestBlock(StubMechanismButton::new);
        BlockEntityType<StubMechanismBlockEntity> type = constructTestBlockEntityType(button);
        button.bindBlockEntityType(type);

        assertEquals(Blocks.COPPER_BLOCK, button.getJadeBlock());
        assertEquals("stub_mechanism_button", button.getTooltipKey());
        assertEquals(0.65f, button.getClickVolume(button.defaultBlockState(), true), EPSILON);
        assertEquals(0.65f, button.getClickVolume(button.defaultBlockState(), false), EPSILON);
        assertEquals(1.0f, button.getClickBasePitch(button.defaultBlockState(), true), EPSILON);
        assertEquals(0.88f, button.getClickBasePitch(button.defaultBlockState(), false), EPSILON);

        assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(button));
        BlockState disguised = DisguiseHelper.resolveDisguiseState(button.defaultBlockState());
        assertNotNull(disguised);
        assertSame(Blocks.COPPER_BLOCK, disguised.getBlock());
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(button));

        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 10L, 1L);
        assertNotNull(button.getTicker(clientLevel, button.defaultBlockState(), type));
        assertNull(button.getTicker(clientLevel, button.defaultBlockState(), constructTestBlockEntityType(Blocks.STONE)));
    }

    @Test
    void testSharedStateMachineRespectsCustomInitialPressedTicks() {
        StubMechanismButton button = constructTestBlock(StubMechanismButton::new);
        BlockEntityType<StubMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(3, 64, -1);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractMechanismCompatButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractMechanismCompatButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 7L);

        StubMechanismBlockEntity pressedBe = new StubMechanismBlockEntity(type, pos, pressed, 12.5f);
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, pressed, pressedBe);
        assertTrue(pressedBe.isAnimationInitialized());
        assertEquals(12.5f, pressedBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(20.0f, pressedBe.getInterpolatedReleaseTicks(1.0f), EPSILON);
        assertTrue(button.events.isEmpty());

        StubMechanismBlockEntity transitionBe = new StubMechanismBlockEntity(type, pos, unpressed, 12.5f);
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, unpressed, transitionBe);
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, pressed, transitionBe);
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, unpressed, transitionBe);
        assertEquals(List.of("press", "tick:1", "release"), button.events);
        assertEquals(0.5f, transitionBe.getInterpolatedReleaseTicks(0.5f), EPSILON);

        StubMechanismBlockEntity ignoredBe = new StubMechanismBlockEntity(type, pos, unpressed, 12.5f);
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, Blocks.STONE.defaultBlockState(), ignoredBe);
        assertFalse(ignoredBe.isAnimationInitialized());
    }

    private static final class StubMechanismBlockEntity extends AbstractMechanismCompatBlockEntity {
        private final float initialPressedTicks;

        StubMechanismBlockEntity(
                BlockEntityType<?> type,
                BlockPos pos,
                BlockState state,
                float initialPressedTicks
        ) {
            super(type, pos, state);
            this.initialPressedTicks = initialPressedTicks;
        }

        @Override
        protected float getInitialPressedTicks() {
            return this.initialPressedTicks;
        }
    }

    private static final class StubMechanismButton extends AbstractMechanismCompatButton {
        private final List<String> events = new ArrayList<>();
        private BlockEntityType<StubMechanismBlockEntity> blockEntityType;

        StubMechanismButton() {
            super(
                    testBlockProperties("test_stub_mechanism_button"),
                    () -> Blocks.COPPER_BLOCK,
                    "stub_mechanism_button",
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block()
            );
        }

        void bindBlockEntityType(BlockEntityType<StubMechanismBlockEntity> blockEntityType) {
            this.blockEntityType = blockEntityType;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new StubMechanismBlockEntity(this.blockEntityType, pos, state, 12.5f);
        }

        @Override
        protected BlockEntityType<? extends AbstractMechanismCompatBlockEntity> getMechanismBlockEntityType() {
            return this.blockEntityType;
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return simpleCodec(props -> new StubMechanismButton());
        }

        @Override
        public int getPressTicks() {
            return 20;
        }

        @Override
        protected SoundEvent getClickSound(boolean pressed) {
            return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        }

        @Override
        public MaterialFeedbackType getMaterialFeedbackType() {
            return MaterialFeedbackType.METAL;
        }

        @Override
        protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
            this.events.add("press");
        }

        @Override
        protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
            this.events.add("tick:" + activeTick);
        }

        @Override
        protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
            this.events.add("release");
        }

        @Override
        protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        }
    }
}
