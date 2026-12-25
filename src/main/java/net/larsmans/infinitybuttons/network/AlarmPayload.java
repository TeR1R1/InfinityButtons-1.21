package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AlarmPayload(BlockPos pos, AlarmEnum alarm) implements CustomPacketPayload {
    public static final Type<AlarmPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "alarm"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlarmPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, AlarmPayload::pos,
            ByteBufCodecs.idMapper(i -> AlarmEnum.values()[i], Enum::ordinal), AlarmPayload::alarm,
            AlarmPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AlarmPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> IBClientPayloadHandler.handleAlarm(payload));
    }
}
