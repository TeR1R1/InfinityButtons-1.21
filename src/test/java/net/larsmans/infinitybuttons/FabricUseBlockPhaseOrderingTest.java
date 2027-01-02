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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    private static final Pattern ON_INITIALIZE_DELEGATES_CALLBACK = Pattern.compile(
            "public\\s+void\\s+onInitialize\\s*\\(\\s*\\)\\s*\\{.*?\\bregisterUseBlockCallback\\s*\\(\\s*UseBlockCallback\\.EVENT\\s*\\)\\s*;",
            Pattern.DOTALL
    );
    private static final Pattern REGISTER_USE_BLOCK_CALLBACK_METHOD = Pattern.compile(
            "static\\s+void\\s+registerUseBlockCallback\\s*\\(\\s*Event<UseBlockCallback>\\s+(\\w+)\\s*\\)\\s*\\{(.*?)\\}",
            Pattern.DOTALL
    );
    private static final Pattern DIRECT_DEFAULT_PHASE_REGISTRATION = Pattern.compile(
            "UseBlockCallback\\.EVENT\\s*\\.\\s*register\\s*\\("
    );

    @Test
    void testInfinityButtonsFabricRegistersUseBlockCallbackInPostDefaultPhase() throws IOException {
        Path sourcePath = resolveRepoRoot()
                .resolve("src/main/java/net/larsmans/infinitybuttons/InfinityButtonsFabric.java");
        assertTrue(Files.isRegularFile(sourcePath), "Missing " + sourcePath);

        String source = Files.readString(sourcePath, StandardCharsets.UTF_8);

        assertTrue(ON_INITIALIZE_DELEGATES_CALLBACK.matcher(source).find(),
                "onInitialize must delegate UseBlockCallback.EVENT registration to registerUseBlockCallback(UseBlockCallback.EVENT)");
        assertFalse(DIRECT_DEFAULT_PHASE_REGISTRATION.matcher(source).find(),
                "InfinityButtonsFabric must not register onUseBlock directly on UseBlockCallback.EVENT");

        Matcher methodMatcher = REGISTER_USE_BLOCK_CALLBACK_METHOD.matcher(source);
        assertTrue(methodMatcher.find(),
                "InfinityButtonsFabric must define package-private registerUseBlockCallback(Event<UseBlockCallback>)");
        String eventParam = Pattern.quote(methodMatcher.group(1));
        String methodBody = methodMatcher.group(2);

        Pattern phaseOrderingPattern = Pattern.compile(
                eventParam + "\\s*\\.\\s*addPhaseOrdering\\s*\\(\\s*Event\\.DEFAULT_PHASE\\s*,\\s*CROUCH_CLICK_OVERRIDE_PHASE\\s*\\)"
        );
        Pattern phaseRegisterPattern = Pattern.compile(
                eventParam + "\\s*\\.\\s*register\\s*\\(\\s*CROUCH_CLICK_OVERRIDE_PHASE\\s*,\\s*InfinityButtonsFabric::onUseBlock\\s*\\)"
        );
        Matcher orderingMatcher = phaseOrderingPattern.matcher(methodBody);
        Matcher registerMatcher = phaseRegisterPattern.matcher(methodBody);

        assertTrue(orderingMatcher.find(),
                "registerUseBlockCallback must order CROUCH_CLICK_OVERRIDE_PHASE after Event.DEFAULT_PHASE");
        assertTrue(registerMatcher.find(),
                "registerUseBlockCallback must register InfinityButtonsFabric::onUseBlock in CROUCH_CLICK_OVERRIDE_PHASE");
        assertTrue(orderingMatcher.start() < registerMatcher.start(),
                "addPhaseOrdering(Event.DEFAULT_PHASE, CROUCH_CLICK_OVERRIDE_PHASE) must precede callback registration");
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
