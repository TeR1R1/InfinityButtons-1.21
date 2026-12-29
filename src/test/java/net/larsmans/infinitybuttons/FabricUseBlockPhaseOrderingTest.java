package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
*///?}
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
//? if fabric {
/*import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
*///?}

//? if fabric {
/*import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
*///?}
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class FabricUseBlockPhaseOrderingTest {

    @Test
    void testInfinityButtonsFabricRegistersUseBlockCallbackInPostDefaultPhase() throws IOException {
        Path sourcePath = resolveRepoRoot()
                .resolve("src/main/java/net/larsmans/infinitybuttons/InfinityButtonsFabric.java");
        assertTrue(Files.isRegularFile(sourcePath), "Missing " + sourcePath);

        String source = Files.readString(sourcePath, StandardCharsets.UTF_8);

        assertTrue(source.contains("CROUCH_CLICK_OVERRIDE_PHASE"),
                "InfinityButtonsFabric must define CROUCH_CLICK_OVERRIDE_PHASE");
        assertTrue(source.contains("ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, \"crouch_click_override\")"),
                "CROUCH_CLICK_OVERRIDE_PHASE must use infinitybuttons:crouch_click_override ResourceLocation");

        String phaseOrderingCall = "addPhaseOrdering(Event.DEFAULT_PHASE, CROUCH_CLICK_OVERRIDE_PHASE)";
        String phaseRegisterCall = "register(CROUCH_CLICK_OVERRIDE_PHASE, InfinityButtonsFabric::onUseBlock)";
        int orderingIndex = source.indexOf(phaseOrderingCall);
        int registerIndex = source.indexOf(phaseRegisterCall);

        assertTrue(orderingIndex >= 0,
                "InfinityButtonsFabric must order CROUCH_CLICK_OVERRIDE_PHASE after Event.DEFAULT_PHASE");
        assertTrue(registerIndex >= 0,
                "InfinityButtonsFabric must register onUseBlock under CROUCH_CLICK_OVERRIDE_PHASE");
        assertTrue(orderingIndex < registerIndex,
                "addPhaseOrdering(Event.DEFAULT_PHASE, CROUCH_CLICK_OVERRIDE_PHASE) must precede callback registration");
        assertTrue(source.contains("registerUseBlockCallback(UseBlockCallback.EVENT)"),
                "onInitialize must register the callback on UseBlockCallback.EVENT via registerUseBlockCallback");
        assertFalse(source.contains("UseBlockCallback.EVENT.register(InfinityButtonsFabric::onUseBlock)"),
                "InfinityButtonsFabric must not register onUseBlock in Event.DEFAULT_PHASE");
    }

    //? if fabric {
    /*@Test
    void testCrouchClickOverridePhaseIdIsDistinctFromDefaultPhase() {
        ResourceLocation expected = ResourceLocation.fromNamespaceAndPath(
                InfinityButtons.MOD_ID,
                "crouch_click_override"
        );
        assertEquals(expected, InfinityButtonsFabric.CROUCH_CLICK_OVERRIDE_PHASE);
        assertNotEquals(Event.DEFAULT_PHASE, InfinityButtonsFabric.CROUCH_CLICK_OVERRIDE_PHASE);
    }

    @Test
    void testDefaultPhaseFailShortCircuitsBeforeCrouchClickOverrideOnSafeEmergencyAndLetterButtons() {
        SafeEmergencyButton safeEmergencyButton = (SafeEmergencyButton) TestBlockFactory.constructTestBlock(
                InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON::createUnregisteredInstance
        );
        LetterButton letterButton = (LetterButton) TestBlockFactory.constructTestBlock(
                InfinityButtonsBlocks.LETTER_BUTTON::createUnregisteredInstance
        );
        assertTrue(InfinityButtonsUtil.crouchClickOverrides(safeEmergencyButton),
                "SafeEmergencyButton must be covered by crouchClickOverrides");
        assertTrue(InfinityButtonsUtil.crouchClickOverrides(letterButton),
                "LetterButton must be covered by crouchClickOverrides");

        Event<UseBlockCallback> event = createIsolatedUseBlockEvent();
        AtomicInteger defaultPhaseCalls = new AtomicInteger();
        AtomicInteger postDefaultPhaseCalls = new AtomicInteger();

        // Register InfinityButtons BEFORE the simulated claim/protection mod.
        InfinityButtonsFabric.registerUseBlockCallback(event);
        event.register(InfinityButtonsFabric.CROUCH_CLICK_OVERRIDE_PHASE, (player, world, hand, hitResult) -> {
            postDefaultPhaseCalls.incrementAndGet();
            return InteractionResult.PASS;
        });

        // Register the simulated claim/protection mod AFTER InfinityButtons in DEFAULT_PHASE.
        event.register((player, world, hand, hitResult) -> {
            defaultPhaseCalls.incrementAndGet();
            return InteractionResult.FAIL;
        });

        RecordingClientLevel level = RecordingClientLevel.create();
        BlockPos pos = new BlockPos(4, 64, -2);
        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        BlockState initialSafeState = safeEmergencyButton.defaultBlockState();
        level.setBlockState(pos, initialSafeState);
        InteractionResult safeResult = event.invoker().interact(null, level, InteractionHand.MAIN_HAND, hitResult);
        assertEquals(InteractionResult.FAIL, safeResult);
        assertEquals(1, defaultPhaseCalls.get());
        assertEquals(0, postDefaultPhaseCalls.get());
        assertEquals(SEBStateEnum.CLOSED, level.getBlockState(pos).getValue(SafeEmergencyButton.STATE));

        BlockState initialLetterState = letterButton.defaultBlockState();
        level.setBlockState(pos, initialLetterState);
        InteractionResult letterResult = event.invoker().interact(null, level, InteractionHand.MAIN_HAND, hitResult);
        assertEquals(InteractionResult.FAIL, letterResult);
        assertEquals(2, defaultPhaseCalls.get());
        assertEquals(0, postDefaultPhaseCalls.get());
        assertEquals(initialLetterState, level.getBlockState(pos));
    }

    @Test
    void testDefaultPhaseConsumeAndSuccessShortCircuitBeforeCrouchClickOverride() {
        for (InteractionResult terminalResult : List.of(InteractionResult.CONSUME, InteractionResult.SUCCESS)) {
            Event<UseBlockCallback> event = createIsolatedUseBlockEvent();
            AtomicInteger postDefaultCalls = new AtomicInteger();

            InfinityButtonsFabric.registerUseBlockCallback(event);
            event.register(InfinityButtonsFabric.CROUCH_CLICK_OVERRIDE_PHASE, (player, world, hand, hitResult) -> {
                postDefaultCalls.incrementAndGet();
                return InteractionResult.PASS;
            });
            event.register((player, world, hand, hitResult) -> terminalResult);

            BlockPos pos = BlockPos.ZERO;
            BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            InteractionResult actual = event.invoker().interact(null, null, InteractionHand.MAIN_HAND, hitResult);
            assertEquals(terminalResult, actual);
            assertEquals(0, postDefaultCalls.get());
        }
    }

    @Test
    void testDefaultPhasePassRunsBeforeCrouchClickOverridePhase() {
        // Verify pure phase ordering when a post-default listener is registered before a default-phase listener.
        Event<UseBlockCallback> orderingEvent = createIsolatedUseBlockEvent();
        List<String> executionOrder = new ArrayList<>();
        orderingEvent.addPhaseOrdering(Event.DEFAULT_PHASE, InfinityButtonsFabric.CROUCH_CLICK_OVERRIDE_PHASE);
        orderingEvent.register(InfinityButtonsFabric.CROUCH_CLICK_OVERRIDE_PHASE, (player, world, hand, hitResult) -> {
            executionOrder.add("crouch_click_override");
            return InteractionResult.PASS;
        });
        orderingEvent.register((player, world, hand, hitResult) -> {
            executionOrder.add("default");
            return InteractionResult.PASS;
        });

        BlockPos pos = BlockPos.ZERO;
        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        assertEquals(InteractionResult.PASS, orderingEvent.invoker().interact(null, null, InteractionHand.MAIN_HAND, hitResult));
        assertEquals(List.of("default", "crouch_click_override"), executionOrder);

        // Verify InfinityButtonsFabric.registerUseBlockCallback runs DEFAULT_PHASE listener first,
        // then dispatches into InfinityButtonsFabric::onUseBlock when DEFAULT_PHASE returns PASS.
        Event<UseBlockCallback> callbackEvent = createIsolatedUseBlockEvent();
        List<String> callbackOrder = new ArrayList<>();
        InfinityButtonsFabric.registerUseBlockCallback(callbackEvent);
        callbackEvent.register((player, world, hand, hitResultArg) -> {
            callbackOrder.add("default");
            return InteractionResult.PASS;
        });

        assertThrows(NullPointerException.class,
                () -> callbackEvent.invoker().interact(null, null, InteractionHand.MAIN_HAND, hitResult));
        assertEquals(List.of("default"), callbackOrder);
    }

    private static Event<UseBlockCallback> createIsolatedUseBlockEvent() {
        return EventFactory.createArrayBacked(
                UseBlockCallback.class,
                listeners -> (player, world, hand, hitResult) -> {
                    for (UseBlockCallback listener : listeners) {
                        InteractionResult result = listener.interact(player, world, hand, hitResult);
                        if (result != InteractionResult.PASS) {
                            return result;
                        }
                    }
                    return InteractionResult.PASS;
                }
        );
    }
    *///?}

    private static Path resolveRepoRoot() {
        Path current = Path.of("").toAbsolutePath().normalize();
        while (current != null) {
            Path candidate = current.resolve("src/main/java/net/larsmans/infinitybuttons/InfinityButtonsFabric.java");
            if (Files.isRegularFile(candidate)) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }
}
