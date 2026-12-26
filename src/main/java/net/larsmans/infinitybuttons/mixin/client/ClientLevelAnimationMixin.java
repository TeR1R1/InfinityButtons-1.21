package net.larsmans.infinitybuttons.mixin.client;

import net.larsmans.infinitybuttons.client.animation.ClientButtonAnimationObserver;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-only mixin observing block state transitions on {@link ClientLevel} to drive lightweight
 * button animations without introducing any {@code BlockEntity} or server-side overhead.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelAnimationMixin {

    @Inject(method = "sendBlockUpdated", at = @At("TAIL"))
    private void infinitybuttons$onSendBlockUpdated(
            BlockPos pos,
            BlockState oldState,
            BlockState newState,
            int flags,
            CallbackInfo ci
    ) {
        ClientButtonAnimationObserver.onBlockStateChanged((ClientLevel) (Object) this, pos, oldState, newState);
    }
}
