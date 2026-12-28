package net.larsmans.infinitybuttons.compat.core;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
//? if <1.21.5 {
import net.minecraft.world.entity.player.Player;
//?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AbstractAnimatedCompatButtonTest {

    private static final double EPSILON = 1.0e-6;
    private static final float FLOAT_EPSILON = 1.0e-4f;

    @BeforeEach
    void setUp() {
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testDefaultMetadataAndTickerRouting() {
        TestCompatButton button = constructTestBlock(() -> new TestCompatButton(false, "test_animated_button"));
        BlockEntityType<TestCompatBlockEntity> matchingType = constructTestBlockEntityType(button);
        BlockEntityType<TestCompatBlockEntity> otherType = constructTestBlockEntityType(Blocks.STONE);
        button.setBlockEntityType(matchingType);

        BlockState state = button.defaultBlockState();
        assertFalse(button.isToggleable());
        assertEquals(RenderShape.INVISIBLE, button.getRenderShape(state));
        assertFalse(button.shouldPlayDefaultSecondarySoundOnBlockEvent(state));

        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 42L);

        assertNull(button.getTicker(serverLevel, state, matchingType),
                "Server-side level must never receive a client ticker");
        assertNull(button.getTicker(clientLevel, state, otherType),
                "Mismatched BlockEntityType must return null ticker");

        BlockEntityTicker<TestCompatBlockEntity> ticker = button.getTicker(clientLevel, state, matchingType);
        assertNotNull(ticker, "Matching BlockEntityType on client level must return a ticker");

        BlockPos pos = new BlockPos(1, 64, 2);
        TestCompatBlockEntity be = new TestCompatBlockEntity(matchingType, pos, state);
        BlockState pressed = state.setValue(AbstractButton.PRESSED, true);
        ticker.tick(clientLevel, pos, pressed, be);
        assertTrue(be.isPressedState(), "Returned ticker must invoke AbstractAnimatedCompatBlockEntity.clientTick");
    }

    @Test
    void testToggleableUseWithoutItemPowerOnAndPowerOff() {
        TestCompatButton button = constructTestBlock(() -> new TestCompatButton(true, "test_toggle_compat_button"));
        BlockPos pos = new BlockPos(4, 65, -3);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        InteractiveTestLevel clientLevel = InteractiveTestLevel.create(true, 100L);
        clientLevel.setBlock(pos, unpressed, Block.UPDATE_ALL);

        InteractionResult activateResult = button.useWithoutItem(unpressed, clientLevel, pos, null, hitResult);
        assertEquals(InteractionResult.SUCCESS, activateResult);
        assertTrue(clientLevel.getBlockState(pos).getValue(AbstractButton.PRESSED));
        assertEquals(0, clientLevel.scheduledTicks().size(), "Toggleable button must not schedule auto-release tick");
        assertEquals(1, button.activationBurstCalls());
        assertEquals(0, button.deactivationShimmerCalls());
        assertTrue(clientLevel.gameEvents().contains(GameEvent.BLOCK_ACTIVATE));

        BlockState pressed = clientLevel.getBlockState(pos);
        InteractionResult deactivateResult = button.useWithoutItem(pressed, clientLevel, pos, null, hitResult);
        assertEquals(InteractionResult.SUCCESS, deactivateResult);
        assertFalse(clientLevel.getBlockState(pos).getValue(AbstractButton.PRESSED));
        assertEquals(1, button.activationBurstCalls());
        assertEquals(1, button.deactivationShimmerCalls());
        assertTrue(clientLevel.gameEvents().contains(GameEvent.BLOCK_DEACTIVATE));

        // Server-side toggleable interaction
        InteractiveTestLevel serverLevel = InteractiveTestLevel.create(false, 200L);
        serverLevel.setBlock(pos, unpressed, Block.UPDATE_ALL);
        InteractionResult serverResult = button.useWithoutItem(unpressed, serverLevel, pos, null, hitResult);
        //? if >=1.21.4 {
        /*assertEquals(InteractionResult.SUCCESS, serverResult);
        *///?} else {
        assertEquals(InteractionResult.CONSUME, serverResult);
        //?}
        assertTrue(serverLevel.getBlockState(pos).getValue(AbstractButton.PRESSED));
        assertEquals(1, button.activationBurstCalls(), "Server side must not invoke client activation burst");
    }

    @Test
    void testNonToggleablePowerOnSchedulesTickAndPowerOffClearsPressed() {
        TestCompatButton button = constructTestBlock(() -> new TestCompatButton(false, "test_momentary_compat_button"));
        BlockPos pos = new BlockPos(7, 64, 9);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        InteractiveTestLevel level = InteractiveTestLevel.create(false, 100L);
        level.setBlock(pos, unpressed, Block.UPDATE_ALL);

        button.powerOn(unpressed, level, pos);
        assertTrue(level.getBlockState(pos).getValue(AbstractButton.PRESSED));
        assertEquals(1, level.scheduledTicks().size(), "Non-toggleable button must schedule release tick");
        assertEquals(button.getPressTicks(), level.scheduledTicks().get(0).delay());
        assertTrue(level.neighborUpdates().size() >= 2);

        BlockState pressed = level.getBlockState(pos);
        button.powerOff(pressed, level, pos);
        assertFalse(level.getBlockState(pos).getValue(AbstractButton.PRESSED));
    }

    @Test
    void testSpawnAdditionalInteractionParticlesGating(@TempDir Path tempDir) throws IOException {
        TestCompatButton toggleButton = constructTestBlock(() -> new TestCompatButton(true, "test_particle_toggle"));
        TestCompatButton momentaryButton = constructTestBlock(() -> new TestCompatButton(false, "test_particle_momentary"));
        BlockPos pos = new BlockPos(0, 64, 0);
        BlockState toggleState = toggleButton.defaultBlockState();
        BlockState momentaryState = momentaryButton.defaultBlockState();
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 12L);

        // Server side never spawns
        toggleButton.spawnAdditionalInteractionParticles(serverLevel, pos, toggleState, true);
        toggleButton.spawnAdditionalInteractionParticles(serverLevel, pos, toggleState, false);
        assertEquals(0, toggleButton.activationBurstCalls());
        assertEquals(0, toggleButton.deactivationShimmerCalls());

        // Client side with interactionParticles enabled
        toggleButton.spawnAdditionalInteractionParticles(clientLevel, pos, toggleState, true);
        toggleButton.spawnAdditionalInteractionParticles(clientLevel, pos, toggleState, false);
        assertEquals(1, toggleButton.activationBurstCalls());
        assertEquals(1, toggleButton.deactivationShimmerCalls());

        // Non-toggleable button only triggers activation burst on press, not deactivation shimmer
        momentaryButton.spawnAdditionalInteractionParticles(clientLevel, pos, momentaryState, true);
        momentaryButton.spawnAdditionalInteractionParticles(clientLevel, pos, momentaryState, false);
        assertEquals(1, momentaryButton.activationBurstCalls());
        assertEquals(0, momentaryButton.deactivationShimmerCalls());

        // Config interactionParticles = false suppresses all bursts and shimmers
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        toggleButton.spawnAdditionalInteractionParticles(clientLevel, pos, toggleState, true);
        toggleButton.spawnAdditionalInteractionParticles(clientLevel, pos, toggleState, false);
        assertEquals(1, toggleButton.activationBurstCalls());
        assertEquals(1, toggleButton.deactivationShimmerCalls());
    }

    @Test
    void testSurfaceCenterAndOutwardNormalForAllFacesAndFacings() {
        TestCompatButton button = constructTestBlock(() -> new TestCompatButton(false, "test_geom_button"));
        BlockPos pos = new BlockPos(10, 64, -5);
        Direction[] horizontals = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

        for (Direction facing : horizontals) {
            BlockState floorState = button.defaultBlockState()
                    .setValue(AbstractButton.FACE, AttachFace.FLOOR)
                    .setValue(AbstractButton.FACING, facing);
            double[] floorCenter = AbstractAnimatedCompatButton.surfaceCenter(floorState, pos);
            assertEquals(10.5, floorCenter[0], EPSILON);
            assertEquals(64.18, floorCenter[1], EPSILON);
            assertEquals(-4.5, floorCenter[2], EPSILON);
            double[] floorNormal = AbstractAnimatedCompatButton.outwardNormal(floorState);
            assertEquals(0.0, floorNormal[0], EPSILON);
            assertEquals(1.0, floorNormal[1], EPSILON);
            assertEquals(0.0, floorNormal[2], EPSILON);

            BlockState ceilingState = button.defaultBlockState()
                    .setValue(AbstractButton.FACE, AttachFace.CEILING)
                    .setValue(AbstractButton.FACING, facing);
            double[] ceilingCenter = AbstractAnimatedCompatButton.surfaceCenter(ceilingState, pos, 0.25, 0.30);
            assertEquals(10.5, ceilingCenter[0], EPSILON);
            assertEquals(64.75, ceilingCenter[1], EPSILON);
            assertEquals(-4.5, ceilingCenter[2], EPSILON);
            double[] ceilingNormal = AbstractAnimatedCompatButton.outwardNormal(ceilingState);
            assertEquals(0.0, ceilingNormal[0], EPSILON);
            assertEquals(-1.0, ceilingNormal[1], EPSILON);
            assertEquals(0.0, ceilingNormal[2], EPSILON);

            BlockState wallState = button.defaultBlockState()
                    .setValue(AbstractButton.FACE, AttachFace.WALL)
                    .setValue(AbstractButton.FACING, facing);
            double[] wallCenter = AbstractAnimatedCompatButton.surfaceCenter(wallState, pos, 0.25, 0.20);
            double expectedX = switch (facing) {
                case WEST -> 10.8;
                case EAST -> 10.2;
                default -> 10.5;
            };
            double expectedZ = switch (facing) {
                case NORTH -> -4.2;
                case SOUTH -> -4.8;
                default -> -4.5;
            };
            assertEquals(expectedX, wallCenter[0], EPSILON);
            assertEquals(64.5, wallCenter[1], EPSILON);
            assertEquals(expectedZ, wallCenter[2], EPSILON);

            double[] wallNormal = AbstractAnimatedCompatButton.outwardNormal(wallState);
            assertEquals(facing.getStepX(), wallNormal[0], EPSILON);
            assertEquals(0.0, wallNormal[1], EPSILON);
            assertEquals(facing.getStepZ(), wallNormal[2], EPSILON);
        }
    }

    @Test
    void testSurfacePointStaysWithinTangentJitterBounds() {
        TestCompatButton button = constructTestBlock(() -> new TestCompatButton(false, "test_surface_point_button"));
        BlockPos pos = new BlockPos(3, 70, 8);
        RandomSource random = RandomSource.create(12345L);
        double verticalOffset = 0.22;
        double wallOffset = 0.16;
        double jitterSpan = 0.40;
        double halfJitter = jitterSpan * 0.5;

        for (AttachFace face : AttachFace.values()) {
            for (Direction facing : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
                BlockState state = button.defaultBlockState()
                        .setValue(AbstractButton.FACE, face)
                        .setValue(AbstractButton.FACING, facing);
                double[] center = AbstractAnimatedCompatButton.surfaceCenter(state, pos, verticalOffset, wallOffset);
                for (int i = 0; i < 20; i++) {
                    double[] point = AbstractAnimatedCompatButton.surfacePoint(
                            state, pos, random, verticalOffset, wallOffset, jitterSpan
                    );
                    if (face == AttachFace.WALL) {
                        if (facing == Direction.NORTH || facing == Direction.SOUTH) {
                            assertTrue(Math.abs(point[0] - center[0]) <= halfJitter + EPSILON);
                            assertTrue(Math.abs(point[1] - center[1]) <= halfJitter + EPSILON);
                            assertEquals(center[2], point[2], EPSILON);
                        } else {
                            assertEquals(center[0], point[0], EPSILON);
                            assertTrue(Math.abs(point[1] - center[1]) <= halfJitter + EPSILON);
                            assertTrue(Math.abs(point[2] - center[2]) <= halfJitter + EPSILON);
                        }
                    } else {
                        assertTrue(Math.abs(point[0] - center[0]) <= halfJitter + EPSILON);
                        assertEquals(center[1], point[1], EPSILON);
                        assertTrue(Math.abs(point[2] - center[2]) <= halfJitter + EPSILON);
                    }
                }
            }
        }
    }

    @Test
    void testCreateDustParticleAndSpawnBurst() {
        DustParticleOptions dust = AbstractAnimatedCompatButton.createDustParticle(0x3366CC, 0.85f);
        assertEquals(0.85f, dust.getScale(), FLOAT_EPSILON);
        Vector3f color = dust.getColor();
        assertEquals(0x33 / 255.0f, color.x(), FLOAT_EPSILON);
        assertEquals(0x66 / 255.0f, color.y(), FLOAT_EPSILON);
        assertEquals(0xCC / 255.0f, color.z(), FLOAT_EPSILON);

        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 50L, 99L);
        AbstractAnimatedCompatButton.spawnBurst(level, ParticleTypes.END_ROD, 1.5, 64.2, 2.5, 6, 0.1, 0.1, 0.1, 0.02);
        assertEquals(6, level.countParticles(ParticleTypes.END_ROD));
    }

    private static final class TestCompatButton extends AbstractAnimatedCompatButton {

        private final boolean toggleable;
        private BlockEntityType<TestCompatBlockEntity> blockEntityType;
        private int activationBurstCalls;
        private int deactivationShimmerCalls;

        TestCompatButton(boolean toggleable, String id) {
            super(
                    false,
                    false,
                    createAnimatedProperties(id, MapColor.STONE, SoundType.STONE, false, s -> 0)
            );
            this.toggleable = toggleable;
        }

        void setBlockEntityType(BlockEntityType<TestCompatBlockEntity> blockEntityType) {
            this.blockEntityType = blockEntityType;
        }

        int activationBurstCalls() {
            return this.activationBurstCalls;
        }

        int deactivationShimmerCalls() {
            return this.deactivationShimmerCalls;
        }

        @Override
        protected MapCodec<? extends AbstractButton> codec() {
            return simpleCodec(p -> new TestCompatButton(this.toggleable, "test_compat_codec"));
        }

        @Override
        public int getPressTicks() {
            return 25;
        }

        @Override
        protected SoundEvent getClickSound(boolean pressed) {
            return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        }

        @Override
        public MaterialFeedbackType getMaterialFeedbackType() {
            return MaterialFeedbackType.STONE;
        }

        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new TestCompatBlockEntity(this.blockEntityType, pos, state);
        }

        @Override
        protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
            return this.blockEntityType;
        }

        @Override
        protected String getTooltipKey() {
            return "test_compat_button";
        }

        @Override
        public boolean isToggleable() {
            return this.toggleable;
        }

        @Override
        protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
            this.activationBurstCalls++;
        }

        @Override
        protected void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
            this.deactivationShimmerCalls++;
        }
    }

    private static final class TestCompatBlockEntity extends AbstractAnimatedCompatBlockEntity {
        TestCompatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state, AbstractButton.PRESSED, 10, 0.0f);
        }

        @Override
        protected float getPressSpeed(BlockState state) {
            return 0.5f;
        }

        @Override
        protected float getReleaseSpeed(BlockState state) {
            return 0.25f;
        }
    }

    private record ScheduledTickRecord(BlockPos pos, Block block, int delay) {
    }

    private static final class InteractiveTestLevel extends ClientLevel {

        private boolean clientSideFlag;
        private long gameTime;
        private RandomSource fixedRandom;
        private Map<BlockPos, BlockState> blocks;
        private List<ScheduledTickRecord> scheduledTicks;
        private List<BlockPos> neighborUpdates;
        private List<Holder<GameEvent>> gameEvents;
        private List<ParticleOptions> particles;

        private InteractiveTestLevel() {
            //? if >=1.21.4 {
            /*super(null, null, null, null, 0, 0, null, false, 0L, 0);
            *///?} else {
            super(null, null, null, null, 0, 0, null, null, false, 0L);
            //?}
            throw new AssertionError("Use InteractiveTestLevel.create(...)");
        }

        static InteractiveTestLevel create(boolean clientSide, long gameTime) {
            try {
                Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
                theUnsafeField.setAccessible(true);
                Object unsafe = theUnsafeField.get(null);
                Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
                InteractiveTestLevel level = (InteractiveTestLevel) allocateInstance.invoke(
                        unsafe, InteractiveTestLevel.class
                );
                level.clientSideFlag = clientSide;
                level.gameTime = gameTime;
                level.fixedRandom = RandomSource.create(77L);
                level.blocks = new HashMap<>();
                level.scheduledTicks = new ArrayList<>();
                level.neighborUpdates = new ArrayList<>();
                level.gameEvents = new ArrayList<>();
                level.particles = new ArrayList<>();

                Field isClientSideField = Level.class.getDeclaredField("isClientSide");
                isClientSideField.setAccessible(true);
                isClientSideField.setBoolean(level, clientSide);

                Field randomField = Level.class.getDeclaredField("random");
                randomField.setAccessible(true);
                randomField.set(level, level.fixedRandom);
                return level;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to allocate InteractiveTestLevel via Unsafe", e);
            }
        }

        List<ScheduledTickRecord> scheduledTicks() {
            return this.scheduledTicks;
        }

        List<BlockPos> neighborUpdates() {
            return this.neighborUpdates;
        }

        List<Holder<GameEvent>> gameEvents() {
            return this.gameEvents;
        }

        @Override
        public boolean isClientSide() {
            return this.clientSideFlag;
        }

        @Override
        public ResourceKey<Level> dimension() {
            return Level.OVERWORLD;
        }

        @Override
        public long getGameTime() {
            return this.gameTime;
        }

        @Override
        public RandomSource getRandom() {
            return this.fixedRandom;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return this.blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
            this.blocks.put(pos.immutable(), state);
            return true;
        }

        @Override
        public void updateNeighborsAt(BlockPos pos, Block block) {
            this.neighborUpdates.add(pos.immutable());
        }

        @Override
        public void scheduleTick(BlockPos pos, Block block, int delay) {
            this.scheduledTicks.add(new ScheduledTickRecord(pos.immutable(), block, delay));
        }

        @Override
        public void gameEvent(@Nullable Entity entity, Holder<GameEvent> gameEvent, BlockPos pos) {
            this.gameEvents.add(gameEvent);
        }

        @Override
        public void playSound(
                //? if >=1.21.5 {
                /*@Nullable Entity player,
                *///?} else {
                @Nullable Player player,
                //?}
                BlockPos pos,
                SoundEvent sound,
                SoundSource source,
                float volume,
                float pitch
        ) {
        }

        @Override
        public void playLocalSound(
                double x,
                double y,
                double z,
                SoundEvent sound,
                SoundSource source,
                float volume,
                float pitch,
                boolean distanceDelay
        ) {
        }

        @Override
        public void playLocalSound(
                BlockPos pos,
                SoundEvent sound,
                SoundSource source,
                float volume,
                float pitch,
                boolean distanceDelay
        ) {
        }

        @Override
        public void addParticle(
                ParticleOptions particle,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed
        ) {
            this.particles.add(particle);
        }
    }
}
