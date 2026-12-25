package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LetterButtonSelectPayload(BlockPos pos, LetterButtonEnum character) implements CustomPacketPayload {
    public static final Type<LetterButtonSelectPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "letter_button_block"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LetterButtonSelectPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, LetterButtonSelectPayload::pos,
            IBNetwork.enumCodec(LetterButtonEnum.class), LetterButtonSelectPayload::character,
            LetterButtonSelectPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(LetterButtonSelectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            BlockPos pos = payload.pos();
            Level level = player.level();
            if (!level.isLoaded(pos)
                    || !LetterButton.canEdit(player)
                    || !player.canInteractWithBlock(pos, 1.0)
                    || !level.mayInteract(player, pos)) {
                return;
            }
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof LetterButton letterButton) {
                letterButton.setState(state, level, pos, payload.character());
            }
        });
    }
}
