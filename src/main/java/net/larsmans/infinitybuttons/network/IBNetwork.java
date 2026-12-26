package net.larsmans.infinitybuttons.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
//? if fabric {
/*import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
*///?}
//? if neoforge {
import net.larsmans.infinitybuttons.InfinityButtons;
//?}
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
//? if neoforge {
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
//?}

//? if neoforge {
@EventBusSubscriber(modid = InfinityButtons.MOD_ID)
//?}
public class IBNetwork {
    //? if neoforge {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                LetterButtonSelectPayload.TYPE,
                LetterButtonSelectPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> LetterButtonSelectPayload.handle(payload, context.player()))
        );
        registrar.playToClient(
                OpenLetterScreenPayload.TYPE,
                OpenLetterScreenPayload.STREAM_CODEC,
                IBServices.PLATFORM.isClient()
                        ? (payload, context) -> context.enqueueWork(() -> ClientPayloadHandler.handleOpenLetterScreen(payload))
                        : (payload, context) -> {}
        );
        registrar.playToClient(
                AlarmPayload.TYPE,
                AlarmPayload.STREAM_CODEC,
                IBServices.PLATFORM.isClient()
                        ? (payload, context) -> context.enqueueWork(() -> ClientPayloadHandler.handleAlarm(payload))
                        : (payload, context) -> {}
        );
        registrar.playToClient(
                ConfigSyncPayload.TYPE,
                ConfigSyncPayload.STREAM_CODEC,
                IBServices.PLATFORM.isClient()
                        ? (payload, context) -> context.enqueueWork(() -> ClientPayloadHandler.handleConfigSync(payload))
                        : (payload, context) -> {}
        );
    }
    //?}
    //? if fabric {
    /*public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(LetterButtonSelectPayload.TYPE, LetterButtonSelectPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(OpenLetterScreenPayload.TYPE, OpenLetterScreenPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(AlarmPayload.TYPE, AlarmPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(ConfigSyncPayload.TYPE, ConfigSyncPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(LetterButtonSelectPayload.TYPE, (payload, context) ->
                context.server().execute(() -> LetterButtonSelectPayload.handle(payload, context.player()))
        );
    }
    *///?}

    public static void sendConfigSync(ServerPlayer player) {
        IBServices.PLATFORM.sendToPlayer(player, ConfigSyncPayload.fromServerConfig(InfinityButtonsConfig.server()));
    }

    public static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodec(Class<E> enumClass) {
        E[] values = enumClass.getEnumConstants();
        return StreamCodec.of(
                (buf, value) -> ByteBufCodecs.VAR_INT.encode(buf, value.ordinal()),
                buf -> {
                    int ordinal = ByteBufCodecs.VAR_INT.decode(buf);
                    if (ordinal < 0 || ordinal >= values.length) {
                        throw new DecoderException("Invalid " + enumClass.getSimpleName() + " ordinal: " + ordinal);
                    }
                    return values[ordinal];
                }
        );
    }
}
