package net.larsmans.infinitybuttons.network;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.5 {
/*import net.minecraft.world.level.GameType;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class LetterButtonSelectPayloadHandleTest {

    private static final BlockPos TARGET_POS = new BlockPos(10, 64, -12);

    @Test
    void testHandleIgnoresNonServerPlayer() {
        StubServerLevel level = StubServerLevel.create();
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("payload_non_server_player"), false)
        );
        BlockState initial = letterButton.defaultBlockState();
        level.putBlockState(TARGET_POS, initial);

        StubNonServerPlayer player = StubNonServerPlayer.create(level);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.A), player);

        assertEquals(0, level.setBlockCalls);
        assertEquals(initial, level.getBlockState(TARGET_POS));
    }

    @Test
    void testHandleIgnoresUnloadedChunk() {
        StubServerLevel level = StubServerLevel.create();
        level.loaded = false;
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("payload_unloaded"), false)
        );
        BlockState initial = letterButton.defaultBlockState();
        level.putBlockState(TARGET_POS, initial);

        StubServerPlayer player = StubServerPlayer.create(level, false, true, true);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.B), player);

        assertEquals(0, level.setBlockCalls);
        assertEquals(initial, level.getBlockState(TARGET_POS));
    }

    @Test
    void testHandleIgnoresPlayerWithoutEditPermission() {
        StubServerLevel level = StubServerLevel.create();
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("payload_no_edit"), false)
        );
        BlockState initial = letterButton.defaultBlockState();
        level.putBlockState(TARGET_POS, initial);

        StubServerPlayer spectator = StubServerPlayer.create(level, true, true, true);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.C), spectator);
        assertEquals(0, level.setBlockCalls);
        assertEquals(initial, level.getBlockState(TARGET_POS));

        StubServerPlayer adventure = StubServerPlayer.create(level, false, false, true);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.D), adventure);
        assertEquals(0, level.setBlockCalls);
        assertEquals(initial, level.getBlockState(TARGET_POS));
    }

    @Test
    void testHandleIgnoresPlayerOutOfInteractionRange() {
        StubServerLevel level = StubServerLevel.create();
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("payload_out_of_range"), false)
        );
        BlockState initial = letterButton.defaultBlockState();
        level.putBlockState(TARGET_POS, initial);

        StubServerPlayer player = StubServerPlayer.create(level, false, true, false);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.E), player);

        assertEquals(0, level.setBlockCalls);
        assertEquals(initial, level.getBlockState(TARGET_POS));
    }

    @Test
    void testHandleIgnoresWhenLevelMayNotInteract() {
        StubServerLevel level = StubServerLevel.create();
        level.mayInteract = false;
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("payload_no_may_interact"), false)
        );
        BlockState initial = letterButton.defaultBlockState();
        level.putBlockState(TARGET_POS, initial);

        StubServerPlayer player = StubServerPlayer.create(level, false, true, true);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.F), player);

        assertEquals(0, level.setBlockCalls);
        assertEquals(initial, level.getBlockState(TARGET_POS));
    }

    @Test
    void testHandleIgnoresNonLetterButtonBlock() {
        StubServerLevel level = StubServerLevel.create();
        BlockState stone = Blocks.STONE.defaultBlockState();
        level.putBlockState(TARGET_POS, stone);

        StubServerPlayer player = StubServerPlayer.create(level, false, true, true);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.G), player);

        assertEquals(0, level.setBlockCalls);
        assertEquals(stone, level.getBlockState(TARGET_POS));
    }

    @Test
    void testHandleUpdatesLetterButtonCharacterWhenAllChecksPass() {
        StubServerLevel level = StubServerLevel.create();
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("payload_happy_path"), false)
        );
        BlockState initial = letterButton.defaultBlockState();
        level.putBlockState(TARGET_POS, initial);

        StubServerPlayer player = StubServerPlayer.create(level, false, true, true);
        LetterButtonSelectPayload.handle(new LetterButtonSelectPayload(TARGET_POS, LetterButtonEnum.Z), player);

        assertEquals(1, level.setBlockCalls);
        assertEquals(LetterButtonEnum.Z, level.getBlockState(TARGET_POS).getValue(LetterButton.CHARACTER));
        assertTrue(level.neighborUpdates.contains(TARGET_POS));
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

    private static final class StubServerLevel extends ServerLevel {
        boolean loaded;
        boolean mayInteract;
        int setBlockCalls;
        Map<BlockPos, BlockState> blockStates;
        List<BlockPos> neighborUpdates;

        private StubServerLevel() {
            super(null, null, null, null, null, null, null, false, 0L, null, false, null);
            throw new AssertionError("Use StubServerLevel.create()");
        }

        static StubServerLevel create() {
            StubServerLevel level = allocate(StubServerLevel.class);
            level.loaded = true;
            level.mayInteract = true;
            level.setBlockCalls = 0;
            level.blockStates = new HashMap<>();
            level.neighborUpdates = new ArrayList<>();
            return level;
        }

        void putBlockState(BlockPos pos, BlockState state) {
            this.blockStates.put(pos.immutable(), state);
        }

        @Override
        public boolean isLoaded(BlockPos pos) {
            return this.loaded;
        }

        //? if >=1.21.5 {
        /*@Override
        public boolean mayInteract(Entity entity, BlockPos pos) {
            return this.mayInteract;
        }
        *///?} else {
        @Override
        public boolean mayInteract(Player player, BlockPos pos) {
            return this.mayInteract;
        }
        //?}

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return this.blockStates.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public boolean setBlock(BlockPos pos, BlockState state, int flags) {
            this.setBlockCalls++;
            this.blockStates.put(pos.immutable(), state);
            return true;
        }

        @Override
        public void updateNeighborsAt(BlockPos pos, Block block) {
            this.neighborUpdates.add(pos.immutable());
        }
    }

    private static final class StubServerPlayer extends ServerPlayer {
        private boolean spectator;
        private boolean canInteract;
        private Abilities testAbilities;

        private StubServerPlayer() {
            super(null, null, null, null);
            throw new AssertionError("Use StubServerPlayer.create(...)");
        }

        static StubServerPlayer create(Level level, boolean spectator, boolean mayBuild, boolean canInteract) {
            StubServerPlayer player = allocate(StubServerPlayer.class);
            setField(Entity.class, player, "level", level);
            Abilities abilities = new Abilities();
            abilities.mayBuild = mayBuild;
            player.testAbilities = abilities;
            player.spectator = spectator;
            player.canInteract = canInteract;
            return player;
        }

        @Override
        public boolean isSpectator() {
            return this.spectator;
        }

        @Override
        public Abilities getAbilities() {
            return this.testAbilities;
        }

        @Override
        public boolean canInteractWithBlock(BlockPos pos, double distance) {
            return this.canInteract;
        }
    }

    private static final class StubNonServerPlayer extends Player {
        private StubNonServerPlayer() {
            super(null, BlockPos.ZERO, 0.0f, null);
            throw new AssertionError("Use StubNonServerPlayer.create(...)");
        }

        static StubNonServerPlayer create(Level level) {
            StubNonServerPlayer player = allocate(StubNonServerPlayer.class);
            setField(Entity.class, player, "level", level);
            return player;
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
}
