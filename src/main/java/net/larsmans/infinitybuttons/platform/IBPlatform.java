package net.larsmans.infinitybuttons.platform;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Path;

public interface IBPlatform {
    TagKey<Item> WRENCH_TAG = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "tools/wrench")
    );

    boolean isClient();

    Path getConfigDir();

    boolean isModLoaded(String modId);

    boolean canAxeWaxOff(ItemStack stack);

    boolean canAxeScrape(ItemStack stack);

    default boolean isWrench(ItemStack stack) {
        return stack.is(WRENCH_TAG);
    }

    void sendToServer(CustomPacketPayload payload);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
}
