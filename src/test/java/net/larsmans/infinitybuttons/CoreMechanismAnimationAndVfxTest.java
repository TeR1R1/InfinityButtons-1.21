package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.animation.ClientAlarmPulseManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationManager;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationObserver;
import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationRenderer;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.client.animation.SecretButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.client.animation.TorchButtonArticulatedRenderer;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
//? if >=1.21.4 {
/*import net.minecraft.server.level.ParticleStatus;
*///?} else {
import net.minecraft.client.ParticleStatus;
//?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class CoreMechanismAnimationAndVfxTest {

    private static final String OVERWORLD = "minecraft:overworld";
    private static final float EPSILON = 1.0e-4f;

    @AfterEach
    void tearDown() {
        ButtonFeedbackHelper.resetClientParticleCountScaler();
    }

    @Test
    void testAll82CoreMechanismBlocksAreTrackedAndEntityBlocksAreExcluded() {
        int emergencyCount = 0;
        int safeEmergencyCount = 0;
        int torchCount = 0;
        int redstoneTorchCount = 0;
        int lanternCount = 0;
        int secretCount = 0;

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (block instanceof EmergencyButton) {
                emergencyCount++;
                assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(block), () -> "Expected tracked: " + entry.getId());
            } else if (block instanceof SafeEmergencyButton) {
                safeEmergencyCount++;
                assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(block), () -> "Expected tracked: " + entry.getId());
            } else if (block instanceof TorchButton) {
                torchCount++;
                assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(block), () -> "Expected tracked: " + entry.getId());
            } else if (block instanceof RedstoneTorchButton) {
                redstoneTorchCount++;
                assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(block), () -> "Expected tracked: " + entry.getId());
            } else if (block instanceof LanternButton) {
                lanternCount++;
                assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(block), () -> "Expected tracked: " + entry.getId());
            } else if (block instanceof AbstractSecretButton) {
                secretCount++;
                assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(block), () -> "Expected tracked: " + entry.getId());
            }
        }

        assertEquals(17, emergencyCount);
        assertEquals(17, safeEmergencyCount);
        assertEquals(8, torchCount);
        assertEquals(4, redstoneTorchCount);
        assertEquals(4, lanternCount);
        assertEquals(32, secretCount);
        assertEquals(82, emergencyCount + safeEmergencyCount + torchCount + redstoneTorchCount + lanternCount + secretCount);

        // EntityBlock compat mechanisms (BER-driven) must remain excluded to avoid double rendering.
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(null));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(null));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(FarmersDelightKitchenButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(SupplementariesMechanismButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(FaucetButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(CrankButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(HourglassButton.class));
    }

    @Test
    void testSafeEmergencyButtonCoverHingeEasingUsesBackOnOpenAndCubicOnClose() {
        assertEquals(
                EasingCurves.EasingType.EASE_OUT_BACK,
                ClientButtonAnimationObserver.resolveSafeCoverHingeEasing(SEBStateEnum.CLOSED, SEBStateEnum.OPEN)
        );
        assertEquals(
                EasingCurves.EasingType.EASE_OUT_CUBIC,
                ClientButtonAnimationObserver.resolveSafeCoverHingeEasing(SEBStateEnum.OPEN, SEBStateEnum.CLOSED)
        );
    }

    @Test
    void testTorchAndSecretArticulatedRenderersSupportBlocksAndSettleToZero() {
        TorchButtonArticulatedRenderer torchRenderer = assertInstanceOf(
                TorchButtonArticulatedRenderer.class,
                ClientButtonAnimationRenderer.findArticulatedRenderer(InfinityButtonsBlocks.TORCH_BUTTON.get().defaultBlockState())
        );
        assertTrue(torchRenderer.supports(InfinityButtonsBlocks.WALL_TORCH_BUTTON.get().defaultBlockState()));
        assertTrue(torchRenderer.supports(InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState()));
        assertTrue(torchRenderer.supports(InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get().defaultBlockState()));
        assertEquals(
                BlockRenderLayerHelper.RenderLayer.CUTOUT,
                torchRenderer.resolveRenderLayer(InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get().defaultBlockState())
        );

        ClientButtonAnimationManager.AnimationEntry torchEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                "IDLE",
                "ACTIVE",
                0.0f,
                1.0f,
                0L,
                6,
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );
        assertTrue(Math.abs(TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, 0.35f, 0.25f, false)) > 1.0f);
        assertTrue(Math.abs(TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, 0.35f, 0.25f, true)) > 1.0f);
        assertEquals(0.0f, TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, 1.0f, 1.0f, false), EPSILON);
        assertEquals(0.0f, TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, 1.0f, 1.0f, true), EPSILON);

        SecretButtonArticulatedRenderer secretRenderer = assertInstanceOf(
                SecretButtonArticulatedRenderer.class,
                ClientButtonAnimationRenderer.findArticulatedRenderer(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState())
        );
        assertNull(secretRenderer.resolveRenderLayer(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get().defaultBlockState()));
        ClientButtonAnimationManager.AnimationEntry secretEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                "IDLE",
                "PRESSED",
                0.0f,
                1.0f,
                0L,
                5,
                0L,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertTrue(Math.abs(SecretButtonArticulatedRenderer.computeSlideDisplacement(secretEntry, 0.2f)) > 0.01f);
        assertEquals(0.0f, SecretButtonArticulatedRenderer.computeSlideDisplacement(secretEntry, 1.0f), EPSILON);
    }

    @Test
    void testEmergencyAndSafeEmergencyButtonsEmitDynamicLightWhenPressed() {
        int emergencyChecked = 0;
        int safeChecked = 0;

        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (block instanceof EmergencyButton) {
                BlockState idle = block.defaultBlockState().setValue(EmergencyButton.PRESSED, false);
                BlockState pressed = block.defaultBlockState().setValue(EmergencyButton.PRESSED, true);
                assertEquals(0, idle.getLightEmission(), () -> "Idle EmergencyButton should not emit light: " + entry.getId());
                assertEquals(
                        InfinityButtonsBlocks.EMERGENCY_PRESSED_LIGHT_LEVEL,
                        pressed.getLightEmission(),
                        () -> "Pressed EmergencyButton should emit warning light: " + entry.getId()
                );
                emergencyChecked++;
            } else if (block instanceof SafeEmergencyButton) {
                BlockState closed = block.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.CLOSED);
                BlockState open = block.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.OPEN);
                BlockState pressed = block.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.PRESSED);
                assertEquals(0, closed.getLightEmission(), () -> "Closed SafeEmergencyButton should not emit light: " + entry.getId());
                assertEquals(0, open.getLightEmission(), () -> "Open SafeEmergencyButton should not emit light: " + entry.getId());
                assertEquals(
                        InfinityButtonsBlocks.EMERGENCY_PRESSED_LIGHT_LEVEL,
                        pressed.getLightEmission(),
                        () -> "Pressed SafeEmergencyButton should emit warning light: " + entry.getId()
                );
                safeChecked++;
            }
        }

        assertEquals(17, emergencyChecked);
        assertEquals(17, safeChecked);
    }

    @Test
    void testClientAlarmPulseManagerIntensityLifecycleAndBoundedCapacity() {
        ClientAlarmPulseManager manager = new ClientAlarmPulseManager(2, 50L);
        BlockPos posA = new BlockPos(1, 64, 1);
        BlockPos posB = new BlockPos(20, 64, 1);
        BlockPos posC = new BlockPos(21, 64, 1);

        ClientAlarmPulseManager.PulseEntry entry = manager.triggerPulse(OVERWORLD, posA, 100L, 24);
        assertTrue(manager.hasActivePulses(OVERWORLD));
        assertTrue(entry.pulseIntensity(100L, 0.0f) > 0.3f);
        assertTrue(entry.pulseIntensity(106L, 0.0f) > 0.5f);
        assertEquals(0.0f, entry.pulseIntensity(124L, 0.0f), EPSILON);

        manager.triggerPulse(OVERWORLD, posB, 101L, 24);
        manager.triggerPulse(OVERWORLD, posC, 102L, 24);
        assertEquals(2, manager.activeCount(OVERWORLD));
        assertNull(manager.get(OVERWORLD, posA));
        assertNotNull(manager.get(OVERWORLD, posB));
        assertNotNull(manager.get(OVERWORLD, posC));

        // Chunk unload removes chunk (1, 0) entries
        manager.onChunkUnload(OVERWORLD, 1, 0);
        assertEquals(0, manager.activeCount(OVERWORLD));

        // Completion auto-dequeues
        manager.triggerPulse(OVERWORLD, posA, 200L, 10);
        manager.tick(OVERWORLD, 209L);
        assertEquals(1, manager.activeCount(OVERWORLD));
        manager.tick(OVERWORLD, 210L);
        assertEquals(0, manager.activeCount(OVERWORLD));
    }

    @Test
    void testTorchLanternAndSecretButtonsResolveMaterialMatchedInteractionParticles() {
        // Normal vs Soul Torch buttons
        TorchButton normalTorch = (TorchButton) InfinityButtonsBlocks.TORCH_BUTTON.get();
        TorchButton soulTorch = (TorchButton) InfinityButtonsBlocks.SOUL_TORCH_BUTTON.get();
        assertFalse(normalTorch.isSoulTorch());
        assertTrue(soulTorch.isSoulTorch());
        assertEquals(
                ParticleTypes.FLAME,
                ButtonFeedbackHelper.resolveEffectiveParticle(normalTorch.defaultBlockState(), normalTorch.getMaterialFeedbackType(), true)
        );
        assertEquals(
                ParticleTypes.SOUL_FIRE_FLAME,
                ButtonFeedbackHelper.resolveEffectiveParticle(soulTorch.defaultBlockState(), soulTorch.getMaterialFeedbackType(), true)
        );

        // Redstone torch buttons
        RedstoneTorchButton redstoneTorch = (RedstoneTorchButton) InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get();
        assertEquals(
                DustParticleOptions.REDSTONE,
                ButtonFeedbackHelper.resolveEffectiveParticle(redstoneTorch.defaultBlockState(), redstoneTorch.getMaterialFeedbackType(), true)
        );

        // Normal vs Soul Lantern buttons
        LanternButton normalLantern = (LanternButton) InfinityButtonsBlocks.LANTERN_BUTTON.get();
        LanternButton soulLantern = (LanternButton) InfinityButtonsBlocks.SOUL_LANTERN_BUTTON.get();
        assertFalse(normalLantern.isSoulLantern());
        assertTrue(soulLantern.isSoulLantern());
        assertEquals(
                ParticleTypes.FLAME,
                ButtonFeedbackHelper.resolveEffectiveParticle(normalLantern.defaultBlockState(), normalLantern.getMaterialFeedbackType(), true)
        );
        assertEquals(
                ParticleTypes.SOUL_FIRE_FLAME,
                ButtonFeedbackHelper.resolveEffectiveParticle(soulLantern.defaultBlockState(), soulLantern.getMaterialFeedbackType(), true)
        );

        // All 31 secret buttons emit BlockParticleOption matching their disguised block
        int secretChecked = 0;
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            if (entry.get() instanceof AbstractSecretButton secretButton) {
                ParticleOptions pressParticle = ButtonFeedbackHelper.resolveEffectiveParticle(
                        secretButton.defaultBlockState(),
                        ((MaterialFeedbackProvider) secretButton).getMaterialFeedbackType(),
                        true
                );
                BlockParticleOption dustOption = assertInstanceOf(BlockParticleOption.class, pressParticle);
                assertEquals(
                        secretButton.resolveDustBlock(),
                        dustOption.getState().getBlock(),
                        () -> "Secret button dust block mismatch for " + entry.getId()
                );
                secretChecked++;
            }
        }
        assertEquals(32, secretChecked);
    }

    @Test
    void testParticleStatusScalingRespectsAllDecreasedAndMinimal() {
        assertEquals(8, ClientParticleHelper.scaleParticleCount(8, ParticleStatus.ALL));
        assertEquals(4, ClientParticleHelper.scaleParticleCount(8, ParticleStatus.DECREASED));
        assertEquals(1, ClientParticleHelper.scaleParticleCount(1, ParticleStatus.DECREASED));
        assertEquals(0, ClientParticleHelper.scaleParticleCount(8, ParticleStatus.MINIMAL));

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.DECREASED));
        assertEquals(2, ButtonFeedbackHelper.resolveScaledParticleCount(4));
        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.MINIMAL));
        assertEquals(0, ButtonFeedbackHelper.resolveScaledParticleCount(4));
    }
}
