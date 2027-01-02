package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.network.ConfigSyncPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
//?}
import net.larsmans.infinitybuttons.platform.IBPlatform;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if neoforge {
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
//?}
//? if neoforge && >=1.21.5 {
/*import net.minecraft.util.TriState;
import net.minecraft.world.level.GameType;
*///?}
//? if neoforge && <1.21.5 {
import net.neoforged.neoforge.common.util.TriState;
//?}
//? if neoforge {
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
//?}
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;
//? if neoforge {
import java.lang.reflect.Method;
import java.util.ArrayList;
//?}
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

//? if neoforge {
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
//?}
import static org.junit.jupiter.api.Assertions.assertFalse;
//? if neoforge {
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
//?}
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class IBEventsTest {

    //? if neoforge {
    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }
    //?}

    @Test
    void testShouldBypassCrouchClickOverrideRecognizesDebugStickOnly() {
        withBoundEmptyTags(List.of(Items.DEBUG_STICK, Items.STICK, Items.STONE, Items.AIR), () -> {
            assertTrue(IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.DEBUG_STICK)));
            assertFalse(IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STICK)));
            assertFalse(IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STONE)));
            assertFalse(IBEvents.shouldBypassCrouchClickOverride(ItemStack.EMPTY));
        });
    }

    @Test
    void testShouldBypassCrouchClickOverrideRecognizesWrenchTagAndRestoresTags() {
        withBoundItemTags(
                Map.of(
                        Items.STICK, Set.of(IBPlatform.WRENCH_TAG),
                        Items.STONE, Set.of()
                ),
                () -> {
                    assertTrue(IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STICK)),
                            "Items tagged with c:tools/wrench must bypass crouch click override");
                    assertFalse(IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STONE)),
                            "Untagged items must not bypass crouch click override");
                }
        );

        // Verify previous tags were restored cleanly so subsequent tests are not polluted
        withBoundEmptyTags(List.of(Items.STICK), () ->
                assertFalse(IBEvents.shouldBypassCrouchClickOverride(new ItemStack(Items.STICK)),
                        "Temporary WRENCH_TAG binding must be restored in finally block")
        );
    }

    private static void withBoundEmptyTags(Iterable<Item> items, Runnable action) {
        Map<Item, Set<TagKey<Item>>> emptyBindings = new LinkedHashMap<>();
        for (Item item : items) {
            emptyBindings.put(item, Set.of());
        }
        withBoundItemTags(emptyBindings, action);
    }

    private static void withBoundItemTags(Map<Item, Set<TagKey<Item>>> tagBindings, Runnable action) {
        Map<Holder.Reference<Item>, Object> previousTags = new LinkedHashMap<>();
        try {
            Field tagsField = Holder.Reference.class.getDeclaredField("tags");
            tagsField.setAccessible(true);
            for (Map.Entry<Item, Set<TagKey<Item>>> binding : tagBindings.entrySet()) {
                Holder<Item> holder = BuiltInRegistries.ITEM.wrapAsHolder(binding.getKey());
                if (holder instanceof Holder.Reference<Item> ref) {
                    previousTags.put(ref, tagsField.get(ref));
                    tagsField.set(ref, Set.copyOf(binding.getValue()));
                }
            }
            try {
                action.run();
            } finally {
                for (Map.Entry<Holder.Reference<Item>, Object> entry : previousTags.entrySet()) {
                    tagsField.set(entry.getKey(), entry.getValue());
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to temporarily bind item tags for unit test", e);
        }
    }

    //? if neoforge {
    @Test
    void testOnRightClickBlockRespectsSneakBypassAndOverrideBlocks() {
        withBoundEmptyTags(List.of(Items.DEBUG_STICK, Items.STICK), () -> {
            RecordingClientLevel level = RecordingClientLevel.create();
            BlockPos safePos = new BlockPos(1, 64, 1);
            BlockPos letterPos = new BlockPos(2, 64, 1);
            BlockPos stonePos = new BlockPos(3, 64, 1);

            SafeEmergencyButton safeButton = constructTestBlock(
                    () -> new SafeEmergencyButton(testBlockProperties("events_safe_emergency"))
            );
            LetterButton letterButton = constructTestBlock(
                    () -> new LetterButton(testBlockProperties("events_letter_button"), false)
            );
            level.setBlockState(safePos, safeButton.defaultBlockState());
            level.setBlockState(letterPos, letterButton.defaultBlockState());
            level.setBlockState(stonePos, Blocks.STONE.defaultBlockState());

            // 1. Not sneaking on override block -> unchanged TriState.DEFAULT
            StubPlayer standingPlayer = StubPlayer.create(level, false, new ItemStack(Items.STICK));
            PlayerInteractEvent.RightClickBlock standingEvent = rightClickEvent(standingPlayer, safePos);
            IBEvents.onRightClickBlock(standingEvent);
            assertEquals(TriState.DEFAULT, standingEvent.getUseBlock());
            assertEquals(TriState.DEFAULT, standingEvent.getUseItem());

            // 2. Sneaking with DEBUG_STICK on override block -> bypassed, unchanged TriState.DEFAULT
            StubPlayer debugStickPlayer = StubPlayer.create(level, true, new ItemStack(Items.DEBUG_STICK));
            PlayerInteractEvent.RightClickBlock bypassEvent = rightClickEvent(debugStickPlayer, safePos);
            IBEvents.onRightClickBlock(bypassEvent);
            assertEquals(TriState.DEFAULT, bypassEvent.getUseBlock());
            assertEquals(TriState.DEFAULT, bypassEvent.getUseItem());

            // 3. Sneaking with regular item on non-override block -> unchanged TriState.DEFAULT
            StubPlayer sneakingPlayer = StubPlayer.create(level, true, new ItemStack(Items.STICK));
            PlayerInteractEvent.RightClickBlock stoneEvent = rightClickEvent(sneakingPlayer, stonePos);
            IBEvents.onRightClickBlock(stoneEvent);
            assertEquals(TriState.DEFAULT, stoneEvent.getUseBlock());
            assertEquals(TriState.DEFAULT, stoneEvent.getUseItem());

            // 4. Sneaking with regular item on SafeEmergencyButton -> useBlock=TRUE, useItem=FALSE
            PlayerInteractEvent.RightClickBlock safeEvent = rightClickEvent(sneakingPlayer, safePos);
            IBEvents.onRightClickBlock(safeEvent);
            assertEquals(TriState.TRUE, safeEvent.getUseBlock());
            assertEquals(TriState.FALSE, safeEvent.getUseItem());

            // 5. Sneaking with regular item on LetterButton -> useBlock=TRUE, useItem=FALSE
            PlayerInteractEvent.RightClickBlock letterEvent = rightClickEvent(sneakingPlayer, letterPos);
            IBEvents.onRightClickBlock(letterEvent);
            assertEquals(TriState.TRUE, letterEvent.getUseBlock());
            assertEquals(TriState.FALSE, letterEvent.getUseItem());
        });
    }

    @Test
    void testOnRightClickBlockBypassesWhenSneakingWithWrenchTag() {
        withBoundItemTags(Map.of(Items.STICK, Set.of(IBPlatform.WRENCH_TAG)), () -> {
            RecordingClientLevel level = RecordingClientLevel.create();
            BlockPos safePos = new BlockPos(1, 64, 2);
            BlockPos letterPos = new BlockPos(2, 64, 2);

            SafeEmergencyButton safeButton = constructTestBlock(
                    () -> new SafeEmergencyButton(testBlockProperties("events_wrench_safe_emergency"))
            );
            LetterButton letterButton = constructTestBlock(
                    () -> new LetterButton(testBlockProperties("events_wrench_letter_button"), false)
            );
            level.setBlockState(safePos, safeButton.defaultBlockState());
            level.setBlockState(letterPos, letterButton.defaultBlockState());

            StubPlayer wrenchPlayer = StubPlayer.create(level, true, new ItemStack(Items.STICK));

            PlayerInteractEvent.RightClickBlock safeEvent = rightClickEvent(wrenchPlayer, safePos);
            IBEvents.onRightClickBlock(safeEvent);
            assertEquals(TriState.DEFAULT, safeEvent.getUseBlock());
            assertEquals(TriState.DEFAULT, safeEvent.getUseItem());

            PlayerInteractEvent.RightClickBlock letterEvent = rightClickEvent(wrenchPlayer, letterPos);
            IBEvents.onRightClickBlock(letterEvent);
            assertEquals(TriState.DEFAULT, letterEvent.getUseBlock());
            assertEquals(TriState.DEFAULT, letterEvent.getUseItem());
        });
    }

    @Test
    void testOnPlayerLoggedInSyncsConfigOnlyForServerPlayer() {
        RecordingClientLevel level = RecordingClientLevel.create();

        // Non-ServerPlayer is ignored safely
        StubPlayer nonServerPlayer = StubPlayer.create(level, false, ItemStack.EMPTY);
        IBEvents.onPlayerLoggedIn(new PlayerEvent.PlayerLoggedInEvent(nonServerPlayer));

        // ServerPlayer triggers IBNetwork.sendConfigSync(player)
        RecordingConnection connection = RecordingConnection.create();
        StubServerPlayer serverPlayer = StubServerPlayer.create(level, connection);
        IBEvents.onPlayerLoggedIn(new PlayerEvent.PlayerLoggedInEvent(serverPlayer));

        assertEquals(List.of(ConfigSyncPayload.TYPE), connection.checkedChannels);
        assertEquals(1, connection.sentPackets.size());
        ClientboundCustomPayloadPacket packet = assertInstanceOf(
                ClientboundCustomPayloadPacket.class,
                connection.sentPackets.get(0)
        );
        ConfigSyncPayload payload = assertInstanceOf(ConfigSyncPayload.class, packet.payload());
        assertEquals(AlarmEnum.RANGE, payload.alarmSoundType());
        assertEquals(InfinityButtonsConfig.DEFAULT_ALARM_SOUND_RANGE, payload.alarmSoundRange());
    }

    private static PlayerInteractEvent.RightClickBlock rightClickEvent(Player player, BlockPos pos) {
        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        return new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, pos, hitResult);
    }

    private static <T> T allocate(Class<T> type) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return type.cast(allocateInstance.invoke(unsafe, type));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate " + type.getName() + " via Unsafe", e);
        }
    }

    private static void setField(Class<?> owner, Object target, String fieldName, Object value) {
        try {
            Field field = owner.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set field " + owner.getName() + "." + fieldName, e);
        }
    }

    private static final class StubPlayer extends Player {
        private boolean shiftKeyDown;
        private ItemStack mainHandItem;

        private StubPlayer() {
            super(null, BlockPos.ZERO, 0.0f, null);
            throw new AssertionError("Use StubPlayer.create(...)");
        }

        static StubPlayer create(Level level, boolean shiftKeyDown, ItemStack mainHandItem) {
            StubPlayer player = allocate(StubPlayer.class);
            setField(Entity.class, player, "level", level);
            player.shiftKeyDown = shiftKeyDown;
            player.mainHandItem = mainHandItem;
            return player;
        }

        @Override
        public boolean isShiftKeyDown() {
            return this.shiftKeyDown;
        }

        @Override
        public ItemStack getItemInHand(InteractionHand hand) {
            return this.mainHandItem;
        }

        //? if >=1.21.5 {
        /*@Override
        public GameType gameMode() {
            return GameType.SURVIVAL;
        }
        *///?} else {
        @Override
        public boolean isSpectator() {
            return false;
        }

        @Override
        public boolean isCreative() {
            return false;
        }
        //?}
    }

    private static final class StubServerPlayer extends ServerPlayer {
        private StubServerPlayer() {
            super(null, null, null, null);
            throw new AssertionError("Use StubServerPlayer.create(...)");
        }

        static StubServerPlayer create(Level level, ServerGamePacketListenerImpl connection) {
            StubServerPlayer player = allocate(StubServerPlayer.class);
            setField(Entity.class, player, "level", level);
            player.connection = connection;
            return player;
        }
    }

    private static final class RecordingConnection extends ServerGamePacketListenerImpl {
        List<CustomPacketPayload.Type<?>> checkedChannels;
        List<Packet<?>> sentPackets;

        private RecordingConnection() {
            super(null, null, null, null);
            throw new AssertionError("Use RecordingConnection.create()");
        }

        static RecordingConnection create() {
            RecordingConnection connection = allocate(RecordingConnection.class);
            connection.checkedChannels = new ArrayList<>();
            connection.sentPackets = new ArrayList<>();
            return connection;
        }

        @Override
        public boolean hasChannel(CustomPacketPayload.Type<?> type) {
            this.checkedChannels.add(type);
            return true;
        }

        @Override
        public void send(Packet<?> packet) {
            this.sentPackets.add(packet);
        }
    }
    //?}
}
