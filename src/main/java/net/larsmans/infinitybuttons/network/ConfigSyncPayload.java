package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ConfigSyncPayload(
        AlarmEnum alarmSoundType,
        int alarmSoundRange,
        boolean alarmVillagerPanic,
        boolean forceHideSecretButtons,
        boolean forceHideTorchButtons,
        boolean forceHideLanternButtons
) implements CustomPacketPayload {

    public static final Type<ConfigSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigSyncPayload> STREAM_CODEC = StreamCodec.composite(
            IBNetwork.enumCodec(AlarmEnum.class), ConfigSyncPayload::alarmSoundType,
            ByteBufCodecs.VAR_INT, ConfigSyncPayload::alarmSoundRange,
            ByteBufCodecs.BOOL, ConfigSyncPayload::alarmVillagerPanic,
            ByteBufCodecs.BOOL, ConfigSyncPayload::forceHideSecretButtons,
            ByteBufCodecs.BOOL, ConfigSyncPayload::forceHideTorchButtons,
            ByteBufCodecs.BOOL, ConfigSyncPayload::forceHideLanternButtons,
            ConfigSyncPayload::new
    );

    public ConfigSyncPayload {
        alarmSoundType = alarmSoundType != null ? alarmSoundType : AlarmEnum.RANGE;
        alarmSoundRange = InfinityButtonsConfig.clampAlarmSoundRange(alarmSoundRange);
    }

    public static ConfigSyncPayload fromServerConfig(InfinityButtonsConfig.ServerConfig config) {
        return new ConfigSyncPayload(
                config.alarmSoundType(),
                config.alarmSoundRange(),
                config.alarmVillagerPanic(),
                config.forceHideSecretButtons(),
                config.forceHideTorchButtons(),
                config.forceHideLanternButtons()
        );
    }

    public InfinityButtonsConfig.ServerConfig toServerConfig() {
        return new InfinityButtonsConfig.ServerConfig(
                alarmSoundType,
                alarmSoundRange,
                alarmVillagerPanic,
                forceHideSecretButtons,
                forceHideTorchButtons,
                forceHideLanternButtons
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
