package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.gui.LetterButtonGui;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {
    }

    @FunctionalInterface
    interface LetterScreenOpener {
        void open(LetterButton letterButton, BlockState state, Level level, BlockPos pos);
    }

    public static void handleOpenLetterScreen(OpenLetterScreenPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        handleOpenLetterScreen(
                payload,
                mc.level,
                (letterButton, state, level, pos) -> mc.setScreen(new LetterButtonGui(letterButton, state, level, pos))
        );
    }

    static void handleOpenLetterScreen(
            OpenLetterScreenPayload payload,
            @Nullable Level level,
            LetterScreenOpener screenOpener
    ) {
        if (level == null) {
            return;
        }
        BlockState state = level.getBlockState(payload.pos());
        if (state.getBlock() instanceof LetterButton letterButton) {
            screenOpener.open(letterButton, state, level, payload.pos());
        }
    }

    public static void handleAlarm(AlarmPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        Camera cam = mc.level != null && mc.player != null ? mc.gameRenderer.getMainCamera() : null;
        handleAlarm(
                payload,
                mc.level,
                mc.player != null,
                cam != null && cam.isInitialized(),
                cam != null && cam.isInitialized() ? cam.getPosition() : null,
                InfinityButtonsSounds.ALARM::get
        );
    }

    static void handleAlarm(
            AlarmPayload payload,
            @Nullable ClientLevel level,
            boolean hasPlayer,
            boolean cameraInitialized,
            @Nullable Vec3 cameraPosition,
            Supplier<SoundEvent> alarmSoundSupplier
    ) {
        if (level == null || !hasPlayer) {
            return;
        }
        ClientParticleHelper.triggerAlarmVisualFeedback(level, payload.pos());
        if (InfinityButtonsConfig.client().muteAlarmSound()) {
            return;
        }
        if (payload.alarm() == AlarmEnum.GLOBAL) {
            Vec3 rawCenter = Vec3.atCenterOf(payload.pos());
            if (cameraInitialized && cameraPosition != null) {
                double distance = SableCompat.distanceWithSubLevels(level, cameraPosition, rawCenter);
                SableCompat.playLocalSound(level, rawCenter, alarmSoundSupplier.get(),
                        SoundSource.BLOCKS, computeGlobalAlarmVolume(distance), 1.0f, false);
            }
        } else {
            SableCompat.playLocalSound(level, payload.pos(), alarmSoundSupplier.get(),
                    SoundSource.BLOCKS, (float) InfinityButtonsConfig.effectiveServer().alarmSoundRange(), 1.0f, false);
        }
    }

    static float computeGlobalAlarmVolume(double distanceBlocks) {
        float chunkDistance = (float) distanceBlocks / 16.0f;
        return chunkDistance * 1.3f + 20f;
    }

    public static void handleConfigSync(ConfigSyncPayload payload) {
        InfinityButtonsConfig.applySyncedServerConfig(payload.toServerConfig());
    }
}
