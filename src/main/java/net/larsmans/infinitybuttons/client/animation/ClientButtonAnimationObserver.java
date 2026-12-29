package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.CarminiteReactorButton;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightJarButton;
//?}
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Pure client-side observer that translates {@link ClientLevel} block state changes into transient
 * {@link ClientButtonAnimationManager} entries without attaching any {@code BlockEntity}.
 */
public final class ClientButtonAnimationObserver {

    public static final int SIMPLE_PRESS_DURATION_TICKS = 5;
    public static final int SIMPLE_RELEASE_DURATION_TICKS = 8;
    public static final int COVER_OPEN_DURATION_TICKS = 9;
    public static final int COVER_CLOSE_DURATION_TICKS = 8;
    public static final int SAFE_PRESS_DURATION_TICKS = 4;
    public static final int SAFE_RELEASE_DURATION_TICKS = 7;
    public static final int LANTERN_SWING_DURATION_TICKS = 14;
    public static final int TORCH_PRESS_DURATION_TICKS = 6;
    public static final int TORCH_RELEASE_DURATION_TICKS = 9;
    public static final int SECRET_PRESS_DURATION_TICKS = ButtonAnimationCategory.SECRET_SLIDE.profile().pressDurationTicks();
    public static final int SECRET_RELEASE_DURATION_TICKS = ButtonAnimationCategory.SECRET_SLIDE.profile().releaseDurationTicks();
    public static final int TROPHY_PRESS_DURATION_TICKS = 7;
    public static final int TROPHY_RELEASE_DURATION_TICKS = 14;
    public static final int PROP_PRESS_DURATION_TICKS = 6;
    public static final int PROP_RELEASE_DURATION_TICKS = 12;

    private ClientButtonAnimationObserver() {
    }

    public static void onBlockStateChanged(
            ClientLevel level,
            BlockPos pos,
            BlockState oldState,
            BlockState newState
    ) {
        if (level == null || pos == null || oldState == null || newState == null || oldState == newState) {
            return;
        }
        if (!InfinityButtonsConfig.client().buttonAnimations()) {
            if (ClientButtonAnimationManager.INSTANCE.activeCount() > 0) {
                ClientButtonAnimationManager.INSTANCE.clearAll();
            }
            if (ClientAlarmPulseManager.INSTANCE.activeCount() > 0) {
                ClientAlarmPulseManager.INSTANCE.clearAll();
            }
            return;
        }

        Block oldBlock = oldState.getBlock();
        Block newBlock = newState.getBlock();
        if (oldBlock != newBlock) {
            if (isTrackedAnimatedBlock(oldBlock)) {
                ClientButtonAnimationManager.INSTANCE.onBlockRemoved(level.dimension(), pos);
                ClientAlarmPulseManager.INSTANCE.onBlockRemoved(level.dimension(), pos);
            }
            return;
        }
        if (!isTrackedAnimatedBlock(newBlock)) {
            return;
        }

        long currentTick = level.getGameTime();
        if (!ClientRenderPipelineCompat.isStaticBlockHidingSupported()) {
            triggerDegradedAlarmPulseIfApplicable(level, pos, newBlock, oldState, newState, currentTick);
            return;
        }
        if (newBlock instanceof SafeEmergencyButton) {
            handleSafeEmergencyButtonTransition(level, pos, oldState, newState, currentTick);
        } else if (newBlock instanceof EmergencyButton) {
            boolean wasPressed = oldState.getValue(AbstractButton.PRESSED);
            boolean isPressed = newState.getValue(AbstractButton.PRESSED);
            handleProfiledButtonTransition(
                    level,
                    pos,
                    ButtonAnimationCategory.EMERGENCY_SAFETY.profile(),
                    wasPressed,
                    isPressed,
                    currentTick
            );
            if (!wasPressed && isPressed) {
                ClientAlarmPulseManager.INSTANCE.triggerPulse(level.dimension(), pos, currentTick);
            }
        } else if (newBlock instanceof LanternButton) {
            handleLanternButtonTransition(level, pos, oldState, newState, currentTick);
        } else if (newBlock instanceof TorchButton) {
            handleTorchTransition(
                    level,
                    pos,
                    oldState.getValue(AbstractHorizontalButton.PRESSED),
                    newState.getValue(AbstractHorizontalButton.PRESSED),
                    currentTick
            );
        } else if (newBlock instanceof RedstoneTorchButton) {
            handleTorchTransition(
                    level,
                    pos,
                    oldState.getValue(RedstoneTorchButton.LIT),
                    newState.getValue(RedstoneTorchButton.LIT),
                    currentTick
            );
        //? if neoforge {
        } else if (newBlock instanceof CarminiteReactorButton || newBlock instanceof TwilightJarButton) {
            handleProfiledButtonTransition(
                    level,
                    pos,
                    ButtonAnimationCategory.ARTICULATED_MECHANISM.profile(),
                    oldState.getValue(AbstractHorizontalButton.PRESSED),
                    newState.getValue(AbstractHorizontalButton.PRESSED),
                    currentTick
            );
        //?}
        } else if (newBlock instanceof AbstractSecretButton) {
            handleSecretButtonTransition(
                    level,
                    pos,
                    oldState.getValue(AbstractHorizontalButton.PRESSED),
                    newState.getValue(AbstractHorizontalButton.PRESSED),
                    currentTick
            );
        } else if (newBlock instanceof AbstractButton) {
            handleProfiledButtonTransition(
                    level,
                    pos,
                    ButtonAnimationCategory.classify(newBlock).profile(),
                    oldState.getValue(AbstractButton.PRESSED),
                    newState.getValue(AbstractButton.PRESSED),
                    currentTick
            );
        } else if (newBlock instanceof TrophyButton) {
            handleTrophyButtonTransition(
                    level,
                    pos,
                    oldState.getValue(AbstractHorizontalButton.PRESSED),
                    newState.getValue(AbstractHorizontalButton.PRESSED),
                    currentTick
            );
        } else if (newBlock instanceof DecorativePropButton) {
            handleDecorativePropTransition(
                    level,
                    pos,
                    oldState.getValue(AbstractHorizontalButton.PRESSED),
                    newState.getValue(AbstractHorizontalButton.PRESSED),
                    currentTick
            );
        } else if (newBlock instanceof AbstractHorizontalButton) {
            handleProfiledButtonTransition(
                    level,
                    pos,
                    ButtonAnimationCategory.classify(newBlock).profile(),
                    oldState.getValue(AbstractHorizontalButton.PRESSED),
                    newState.getValue(AbstractHorizontalButton.PRESSED),
                    currentTick
            );
        }
    }

    private static void triggerDegradedAlarmPulseIfApplicable(
            ClientLevel level,
            BlockPos pos,
            Block block,
            BlockState oldState,
            BlockState newState,
            long currentTick
    ) {
        if (block instanceof SafeEmergencyButton) {
            SEBStateEnum from = oldState.getValue(SafeEmergencyButton.STATE);
            SEBStateEnum to = newState.getValue(SafeEmergencyButton.STATE);
            if (from != to && from != SEBStateEnum.CLOSED && to == SEBStateEnum.PRESSED) {
                ClientAlarmPulseManager.INSTANCE.triggerPulse(level.dimension(), pos, currentTick);
            }
        } else if (block instanceof EmergencyButton) {
            boolean wasPressed = oldState.getValue(AbstractButton.PRESSED);
            boolean isPressed = newState.getValue(AbstractButton.PRESSED);
            if (!wasPressed && isPressed) {
                ClientAlarmPulseManager.INSTANCE.triggerPulse(level.dimension(), pos, currentTick);
            }
        }
    }

    public static boolean isTrackedAnimatedBlock(@Nullable Block block) {
        return block != null
                && !(block instanceof EntityBlock)
                && isTrackedAnimatedBlockType(block.getClass());
    }

    public static boolean isTrackedAnimatedBlockType(@Nullable Class<?> blockClass) {
        if (blockClass == null || EntityBlock.class.isAssignableFrom(blockClass)) {
            return false;
        }
        return AbstractButton.class.isAssignableFrom(blockClass)
                || AbstractHorizontalButton.class.isAssignableFrom(blockClass)
                || SafeEmergencyButton.class.isAssignableFrom(blockClass)
                || LanternButton.class.isAssignableFrom(blockClass)
                || RedstoneTorchButton.class.isAssignableFrom(blockClass);
    }

    public static EasingCurves.EasingType resolveSafeCoverHingeEasing(SEBStateEnum to) {
        boolean opening = to != SEBStateEnum.CLOSED;
        return opening ? EasingCurves.EasingType.EASE_OUT_BACK : EasingCurves.EasingType.EASE_OUT_CUBIC;
    }

    private static void handleProfiledButtonTransition(
            ClientLevel level,
            BlockPos pos,
            ButtonAnimationProfile profile,
            boolean wasPressed,
            boolean isPressed,
            long currentTick
    ) {
        if (wasPressed == isPressed) {
            return;
        }
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                level.dimension(),
                pos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                wasPressed ? "PRESSED" : "UNPRESSED",
                isPressed ? "PRESSED" : "UNPRESSED",
                wasPressed ? 1.0f : 0.0f,
                isPressed ? 1.0f : 0.0f,
                currentTick,
                isPressed ? profile.pressDurationTicks() : profile.releaseDurationTicks(),
                isPressed ? profile.pressEasing() : profile.releaseEasing()
        );
    }

    private static void handleSafeEmergencyButtonTransition(
            ClientLevel level,
            BlockPos pos,
            BlockState oldState,
            BlockState newState,
            long currentTick
    ) {
        SEBStateEnum from = oldState.getValue(SafeEmergencyButton.STATE);
        SEBStateEnum to = newState.getValue(SafeEmergencyButton.STATE);
        if (from == to) {
            return;
        }
        boolean involvesClosed = from == SEBStateEnum.CLOSED || to == SEBStateEnum.CLOSED;
        if (involvesClosed) {
            boolean opening = to != SEBStateEnum.CLOSED;
            ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                    level.dimension(),
                    pos,
                    ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                    from.name(),
                    to.name(),
                    opening ? 0.0f : 1.0f,
                    opening ? 1.0f : 0.0f,
                    currentTick,
                    opening ? COVER_OPEN_DURATION_TICKS : COVER_CLOSE_DURATION_TICKS,
                    resolveSafeCoverHingeEasing(to)
            );
        } else {
            boolean pressing = to == SEBStateEnum.PRESSED;
            ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                    level.dimension(),
                    pos,
                    ClientButtonAnimationManager.AnimationKind.PRESS,
                    from.name(),
                    to.name(),
                    pressing ? 0.0f : 1.0f,
                    pressing ? 1.0f : 0.0f,
                    currentTick,
                    pressing ? SAFE_PRESS_DURATION_TICKS : SAFE_RELEASE_DURATION_TICKS,
                    pressing ? EasingCurves.EasingType.EMERGENCY_SLAM : EasingCurves.EasingType.HEAVY_STONE_SETTLE
            );
            if (pressing) {
                ClientAlarmPulseManager.INSTANCE.triggerPulse(level.dimension(), pos, currentTick);
            }
        }
    }

    private static void handleLanternButtonTransition(
            ClientLevel level,
            BlockPos pos,
            BlockState oldState,
            BlockState newState,
            long currentTick
    ) {
        boolean wasPressed = oldState.getValue(LanternButton.PRESSED);
        boolean isPressed = newState.getValue(LanternButton.PRESSED);
        if (wasPressed == isPressed) {
            return;
        }
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                level.dimension(),
                pos,
                ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                wasPressed ? "PRESSED" : "IDLE",
                isPressed ? "PRESSED" : "IDLE",
                wasPressed ? 1.0f : 0.0f,
                isPressed ? 1.0f : 0.0f,
                currentTick,
                LANTERN_SWING_DURATION_TICKS,
                EasingCurves.EasingType.SPRING
        );
    }

    private static void handleTorchTransition(
            ClientLevel level,
            BlockPos pos,
            boolean wasActive,
            boolean isActive,
            long currentTick
    ) {
        if (wasActive == isActive) {
            return;
        }
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                level.dimension(),
                pos,
                ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                wasActive ? "ACTIVE" : "IDLE",
                isActive ? "ACTIVE" : "IDLE",
                wasActive ? 1.0f : 0.0f,
                isActive ? 1.0f : 0.0f,
                currentTick,
                isActive ? TORCH_PRESS_DURATION_TICKS : TORCH_RELEASE_DURATION_TICKS,
                isActive ? EasingCurves.EasingType.EASE_OUT_BACK : EasingCurves.EasingType.SPRING
        );
    }

    private static void handleSecretButtonTransition(
            ClientLevel level,
            BlockPos pos,
            boolean wasPressed,
            boolean isPressed,
            long currentTick
    ) {
        if (wasPressed == isPressed) {
            return;
        }
        ButtonAnimationProfile secretProfile = ButtonAnimationCategory.SECRET_SLIDE.profile();
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                level.dimension(),
                pos,
                ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                wasPressed ? "PRESSED" : "IDLE",
                isPressed ? "PRESSED" : "IDLE",
                wasPressed ? 1.0f : 0.0f,
                isPressed ? 1.0f : 0.0f,
                currentTick,
                isPressed ? secretProfile.pressDurationTicks() : secretProfile.releaseDurationTicks(),
                isPressed ? secretProfile.pressEasing() : secretProfile.releaseEasing()
        );
    }

    private static void handleTrophyButtonTransition(
            ClientLevel level,
            BlockPos pos,
            boolean wasPressed,
            boolean isPressed,
            long currentTick
    ) {
        if (wasPressed == isPressed) {
            return;
        }
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                level.dimension(),
                pos,
                ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                wasPressed ? "PRESSED" : "IDLE",
                isPressed ? "PRESSED" : "IDLE",
                wasPressed ? 1.0f : 0.0f,
                isPressed ? 1.0f : 0.0f,
                currentTick,
                isPressed ? TROPHY_PRESS_DURATION_TICKS : TROPHY_RELEASE_DURATION_TICKS,
                isPressed ? EasingCurves.EasingType.EASE_OUT_BACK : EasingCurves.EasingType.SPRING
        );
    }

    private static void handleDecorativePropTransition(
            ClientLevel level,
            BlockPos pos,
            boolean wasPressed,
            boolean isPressed,
            long currentTick
    ) {
        if (wasPressed == isPressed) {
            return;
        }
        ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                level.dimension(),
                pos,
                ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                wasPressed ? "PRESSED" : "IDLE",
                isPressed ? "PRESSED" : "IDLE",
                wasPressed ? 1.0f : 0.0f,
                isPressed ? 1.0f : 0.0f,
                currentTick,
                isPressed ? PROP_PRESS_DURATION_TICKS : PROP_RELEASE_DURATION_TICKS,
                isPressed ? EasingCurves.EasingType.EASE_OUT_BACK : EasingCurves.EasingType.SPRING
        );
    }
}
