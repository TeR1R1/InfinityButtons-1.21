package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.gui.LetterButtonGui;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {
    }

    public static void handleOpenLetterScreen(OpenLetterScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return;
            }
            BlockState state = mc.level.getBlockState(payload.pos());
            if (state.getBlock() instanceof LetterButton letterButton) {
                mc.setScreen(new LetterButtonGui(letterButton, state, mc.level, payload.pos()));
            }
        });
    }

    public static void handleAlarm(AlarmPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (InfinityButtonsConfig.CLIENT.muteAlarmSound.get()) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                return;
            }
            if (payload.alarm() == AlarmEnum.GLOBAL) {
                Camera cam = mc.gameRenderer.getMainCamera();
                Vec3 rawCenter = Vec3.atCenterOf(payload.pos());
                Vec3 center = SableCompat.projectOutOfSubLevel(mc.level, rawCenter);
                if (cam.isInitialized()) {
                    float chunkDistance = (float) SableCompat.distanceWithSubLevels(mc.level, cam.getPosition(), rawCenter) / 16.0f;
                    mc.level.playLocalSound(center.x, center.y, center.z, InfinityButtonsSounds.ALARM.get(),
                            SoundSource.BLOCKS, chunkDistance * 1.3f + 20f, 1.0f, false);
                }
            } else {
                mc.level.playSound(mc.player, payload.pos(), InfinityButtonsSounds.ALARM.get(), SoundSource.BLOCKS,
                        InfinityButtonsConfig.SERVER.alarmSoundRange.get().floatValue(), 1);
            }
        });
    }
}
