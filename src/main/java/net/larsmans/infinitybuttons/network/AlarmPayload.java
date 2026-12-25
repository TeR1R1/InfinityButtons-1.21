package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AlarmPayload(BlockPos pos, AlarmEnum alarm) implements CustomPacketPayload {
    public static final Type<AlarmPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "alarm"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlarmPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, AlarmPayload::pos,
            IBNetwork.enumCodec(AlarmEnum.class), AlarmPayload::alarm,
            AlarmPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
