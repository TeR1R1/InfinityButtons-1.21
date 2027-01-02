package net.larsmans.infinitybuttons.compat;

//? if neoforge {
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.animation.ButtonAnimationCategory;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationObserver;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightForestClientCompat;
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightMechanismArticulatedRenderer;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Set;
import java.util.TreeSet;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class TwilightForestCompatTest {

    @Test
    void testTwilightForestInteractiveBlocksRegistered() {
        Set<String> registeredPaths = new TreeSet<>();
        for (RegistryEntry<? extends Block> entry : TwilightForestBlocks.BLOCKS.getEntries()) {
            registeredPaths.add(entry.getId().getPath());
        }

        Set<String> expectedBlocks = Set.of(
                "carminite_reactor_button",
                "firefly_jar_button",
                "cicada_jar_button"
        );
        assertTrue(registeredPaths.containsAll(expectedBlocks),
                "Expected Twilight Forest interactive blocks to be registered, found: " + registeredPaths);
    }

    @Test
    void testCarminiteReactorButtonPropertiesDisguiseAndRenderLayer() {
        BlockBehaviour.Properties props = testBlockProperties("carminite_reactor_button")
                .strength(1.5f, 6.0f)
                .lightLevel(state -> state.getValue(CarminiteReactorButton.PRESSED) ? 13 : 4);
        CarminiteReactorButton reactor = constructTestBlock(
                () -> new CarminiteReactorButton(props, () -> Blocks.REDSTONE_BLOCK)
        );

        assertInstanceOf(AbstractSecretButton.class, reactor);
        assertEquals(30, reactor.getPressTicks());

        BlockState idle = reactor.defaultBlockState();
        BlockState pressed = idle.setValue(CarminiteReactorButton.PRESSED, true);
        assertEquals(4, idle.getLightEmission(), "Idle carminite reactor button should emit light 4");
        assertEquals(13, pressed.getLightEmission(), "Pressed carminite reactor button should emit light 13");
        assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(reactor));
        assertEquals(Blocks.REDSTONE_BLOCK.defaultBlockState(), DisguiseHelper.resolveDisguiseState(idle));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(reactor));
        assertTrue(BlockRenderLayerHelper.isCutoutBlock(reactor));
        assertEquals(SoundEvents.BEACON_ACTIVATE,
                CompatSoundHelper.resolve(CarminiteReactorButton.PRESS_SOUND_ID, SoundEvents.BEACON_ACTIVATE));
        assertFalse(reactor instanceof EntityBlock,
                "Carminite reactor button must use zero-BlockEntity client animation framework");
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(reactor),
                "Carminite reactor button must be tracked by ClientButtonAnimationObserver");
    }

    @Test
    void testFireflyAndCicadaJarButtonsPropertiesLightAndRenderLayer() {
        TwilightJarButton fireflyJar = constructTestBlock(() -> new TwilightJarButton(
                testBlockProperties("firefly_jar_button")
                        .noOcclusion()
                        .lightLevel(TwilightJarButton.JarType.FIREFLY::lightForState),
                TwilightJarButton.JarType.FIREFLY
        ));
        TwilightJarButton cicadaJar = constructTestBlock(() -> new TwilightJarButton(
                testBlockProperties("cicada_jar_button")
                        .noOcclusion()
                        .lightLevel(TwilightJarButton.JarType.CICADA::lightForState),
                TwilightJarButton.JarType.CICADA
        ));

        assertEquals(TwilightJarButton.JarType.FIREFLY, fireflyJar.getJarType());
        assertEquals(TwilightJarButton.JarType.CICADA, cicadaJar.getJarType());
        assertEquals(25, fireflyJar.getPressTicks());
        assertEquals(25, cicadaJar.getPressTicks());

        BlockState fireflyIdle = fireflyJar.defaultBlockState();
        BlockState fireflyPressed = fireflyIdle.setValue(TwilightJarButton.PRESSED, true);
        assertFalse(fireflyIdle.getValue(TwilightJarButton.WATERLOGGED));
        assertEquals(10, fireflyIdle.getLightEmission());
        assertEquals(15, fireflyPressed.getLightEmission());

        BlockState cicadaIdle = cicadaJar.defaultBlockState();
        BlockState cicadaPressed = cicadaIdle.setValue(TwilightJarButton.PRESSED, true);
        assertFalse(cicadaIdle.getValue(TwilightJarButton.WATERLOGGED));
        assertEquals(0, cicadaIdle.getLightEmission());
        assertEquals(6, cicadaPressed.getLightEmission());

        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(fireflyJar));
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(cicadaJar));
        assertEquals(SoundEvents.AMETHYST_BLOCK_CHIME, fireflyJar.getJarType().resolvePressSound());
        assertEquals(SoundEvents.NOTE_BLOCK_CHIME.value(), cicadaJar.getJarType().resolvePressSound());
        assertEquals(SoundEvents.STONE_BUTTON_CLICK_ON,
                CompatSoundHelper.resolve(
                        ResourceLocation.fromNamespaceAndPath("twilightforest", "nonexistent.sound"),
                        SoundEvents.STONE_BUTTON_CLICK_ON
                ));
        assertFalse(fireflyJar instanceof EntityBlock,
                "Firefly jar button must use zero-BlockEntity client animation framework");
        assertFalse(cicadaJar instanceof EntityBlock,
                "Cicada jar button must use zero-BlockEntity client animation framework");
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(fireflyJar),
                "Firefly jar button must be tracked by ClientButtonAnimationObserver");
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(cicadaJar),
                "Cicada jar button must be tracked by ClientButtonAnimationObserver");
    }

    @Test
    void testZeroBlockEntityArticulatedRendererNonlinearEasingAndAudioRandomization() {
        TwilightForestClientCompat.registerArticulatedRenderers();

        CarminiteReactorButton reactor = constructTestBlock(() -> new CarminiteReactorButton(
                testBlockProperties("carminite_reactor_button_anim"),
                () -> Blocks.REDSTONE_BLOCK
        ));
        TwilightJarButton fireflyJar = constructTestBlock(() -> new TwilightJarButton(
                testBlockProperties("firefly_jar_button_anim"),
                TwilightJarButton.JarType.FIREFLY
        ));

        assertInstanceOf(
                TwilightMechanismArticulatedRenderer.class,
                ClientButtonAnimationRenderer.findArticulatedRenderer(reactor.defaultBlockState()),
                "CarminiteReactorButton should resolve to TwilightMechanismArticulatedRenderer"
        );
        assertInstanceOf(
                TwilightMechanismArticulatedRenderer.class,
                ClientButtonAnimationRenderer.findArticulatedRenderer(fireflyJar.defaultBlockState()),
                "TwilightJarButton should resolve to TwilightMechanismArticulatedRenderer"
        );

        float midRaw = 0.55f;

        // Carminite Reactor pose: energy pulse scale > 1.0 and micro-tremor mid-press
        ClientButtonAnimationManager.AnimationEntry reactorPress = new ClientButtonAnimationManager.AnimationEntry(
                "minecraft:overworld",
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED",
                "PRESSED",
                0.0f,
                1.0f,
                0L,
                ButtonAnimationCategory.ARTICULATED_MECHANISM.profile().pressDurationTicks(),
                0L,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        float reactorEased = EasingCurves.easeOutCubic(midRaw);
        TwilightMechanismArticulatedRenderer.CarminiteReactorKinematicPose reactorMidPose =
                TwilightMechanismArticulatedRenderer.computeCarminiteReactorPose(
                        reactorPress, reactorEased, reactorEased, midRaw
                );
        assertTrue(reactorMidPose.scaleLateral() > 1.0f, "Pressed carminite reactor should pulse outward");
        assertTrue(reactorMidPose.axialOffset() > 0.0f, "Pressed carminite reactor should kick along facing axis");

        // Firefly/Cicada Jar pose: cork compression squash + elastic wiggle on press, non-negative hop on release
        TwilightMechanismArticulatedRenderer.JarKinematicPose jarPressPose =
                TwilightMechanismArticulatedRenderer.computeJarPose(reactorPress, reactorEased, reactorEased, midRaw);
        assertTrue(jarPressPose.scaleY() < 1.0f && jarPressPose.scaleXZ() > 1.0f,
                "Pressed jar should compress vertically and bulge radially");
        assertTrue(Math.abs(jarPressPose.wiggleXDegrees()) > 0.1f,
                "Pressed jar should exhibit elastic spring wiggle");

        ClientButtonAnimationManager.AnimationEntry jarRelease = new ClientButtonAnimationManager.AnimationEntry(
                "minecraft:overworld",
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED",
                "UNPRESSED",
                1.0f,
                0.0f,
                0L,
                ButtonAnimationCategory.ARTICULATED_MECHANISM.profile().releaseDurationTicks(),
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );
        float releaseEased = EasingCurves.easeOutBack(0.45f);
        TwilightMechanismArticulatedRenderer.JarKinematicPose jarReleasePose =
                TwilightMechanismArticulatedRenderer.computeJarPose(
                        jarRelease, 1.0f - releaseEased, releaseEased, 0.45f
                );
        assertTrue(jarReleasePose.verticalOffset() >= 0.0f, "Jar release hop must never sink below floor");

        // Sound pitch randomization stays within safe audible bounds
        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 32; i++) {
            float pitch = CompatSoundHelper.randomPitch(random, 1.0f, 0.14f);
            assertTrue(pitch >= 0.92f && pitch <= 1.08f, "Randomized pitch out of expected spread: " + pitch);
        }
    }
}
//?}
