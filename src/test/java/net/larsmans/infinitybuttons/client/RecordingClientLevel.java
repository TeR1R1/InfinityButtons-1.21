package net.larsmans.infinitybuttons.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
//? if <1.21.5 {
import net.minecraft.world.entity.player.Player;
//?}
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Pure-JVM recording {@link ClientLevel} test double allocated via {@code sun.misc.Unsafe}
 * without booting a full Minecraft client or adding external mocking dependencies.
 */
public final class RecordingClientLevel extends ClientLevel {

    public record RecordedParticle(
            ParticleOptions particle,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed
    ) {
    }

    public record RecordedBlockEvent(
            BlockPos pos,
            Block block,
            int eventId,
            int eventParam
    ) {
    }

    public record RecordedLocalSound(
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

    public record RecordedSound(
            BlockPos pos,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch
    ) {
    }

    public record RecordedScheduledTick(
            BlockPos pos,
            Block block,
            int delay
    ) {
    }

    private ResourceKey<Level> dimensionKey;
    private long currentGameTime;
    private RandomSource fixedRandom;
    private boolean clientSideFlag;
    private boolean loadedFlag;
    private List<RecordedParticle> recordedParticles;
    private List<RecordedBlockEvent> recordedBlockEvents;
    private List<RecordedLocalSound> recordedLocalSounds;
    private List<RecordedSound> recordedSounds;
    private List<RecordedScheduledTick> recordedScheduledTicks;
    private Map<BlockPos, BlockState> blockStates;

    private RecordingClientLevel() {
        // Never invoked directly; instances are allocated via Unsafe.allocateInstance.
        //? if >=1.21.4 {
        /*super(null, null, null, null, 0, 0, null, false, 0L, 0);
        *///?} else {
        super(null, null, null, null, 0, 0, null, null, false, 0L);
        //?}
        throw new AssertionError("Use RecordingClientLevel.create(...)");
    }

    public static RecordingClientLevel create() {
        return create(Level.OVERWORLD, 100L, 2026L);
    }

    public static RecordingClientLevel create(ResourceKey<Level> dimension, long gameTime, long randomSeed) {
        return create(true, dimension, gameTime, randomSeed);
    }

    public static RecordingClientLevel createServerSide(ResourceKey<Level> dimension, long gameTime, long randomSeed) {
        return create(false, dimension, gameTime, randomSeed);
    }

    public static RecordingClientLevel create(
            boolean clientSide,
            ResourceKey<Level> dimension,
            long gameTime,
            long randomSeed
    ) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            RecordingClientLevel level = (RecordingClientLevel) allocateInstance.invoke(unsafe, RecordingClientLevel.class);
            level.initialize(clientSide, dimension, gameTime, RandomSource.create(randomSeed));
            return level;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate RecordingClientLevel via Unsafe", e);
        }
    }

    private void initialize(
            boolean clientSide,
            ResourceKey<Level> dimension,
            long gameTime,
            RandomSource randomSource
    ) throws ReflectiveOperationException {
        this.clientSideFlag = clientSide;
        this.loadedFlag = true;
        this.dimensionKey = Objects.requireNonNull(dimension, "dimension");
        this.currentGameTime = gameTime;
        this.fixedRandom = Objects.requireNonNull(randomSource, "randomSource");
        this.recordedParticles = new ArrayList<>();
        this.recordedBlockEvents = new ArrayList<>();
        this.recordedLocalSounds = new ArrayList<>();
        this.recordedSounds = new ArrayList<>();
        this.recordedScheduledTicks = new ArrayList<>();
        this.blockStates = new HashMap<>();

        Field isClientSideField = Level.class.getDeclaredField("isClientSide");
        isClientSideField.setAccessible(true);
        isClientSideField.setBoolean(this, clientSide);

        Field randomField = Level.class.getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(this, randomSource);
    }

    public void setGameTime(long gameTime) {
        this.currentGameTime = gameTime;
    }

    public void advanceGameTime(long deltaTicks) {
        this.currentGameTime += deltaTicks;
    }

    public void setDimension(ResourceKey<Level> dimension) {
        this.dimensionKey = Objects.requireNonNull(dimension, "dimension");
    }

    public void setBlockState(BlockPos pos, BlockState state) {
        this.blockStates.put(pos.immutable(), state);
    }

    public void setLoaded(boolean loaded) {
        this.loadedFlag = loaded;
    }

    public void clearRecorded() {
        this.recordedParticles.clear();
        this.recordedBlockEvents.clear();
        this.recordedLocalSounds.clear();
        this.recordedSounds.clear();
        this.recordedScheduledTicks.clear();
    }

    public List<RecordedParticle> particles() {
        return Collections.unmodifiableList(this.recordedParticles);
    }

    public List<RecordedBlockEvent> blockEvents() {
        return Collections.unmodifiableList(this.recordedBlockEvents);
    }

    public List<RecordedLocalSound> localSounds() {
        return Collections.unmodifiableList(this.recordedLocalSounds);
    }

    public List<RecordedSound> sounds() {
        return Collections.unmodifiableList(this.recordedSounds);
    }

    public List<RecordedScheduledTick> scheduledTicks() {
        return Collections.unmodifiableList(this.recordedScheduledTicks);
    }

    public long countParticles(ParticleOptions particle) {
        return this.recordedParticles.stream()
                .filter(entry -> Objects.equals(entry.particle(), particle))
                .count();
    }

    public long countParticleTypes(ParticleType<?> particleType) {
        return this.recordedParticles.stream()
                .filter(entry -> entry.particle().getType() == particleType)
                .count();
    }

    @Override
    public boolean isClientSide() {
        return this.clientSideFlag;
    }

    @Override
    public boolean isLoaded(BlockPos pos) {
        return this.loadedFlag;
    }

    @Override
    public ResourceKey<Level> dimension() {
        return this.dimensionKey;
    }

    @Override
    public long getGameTime() {
        return this.currentGameTime;
    }

    @Override
    public RandomSource getRandom() {
        return this.fixedRandom;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return this.blockStates.getOrDefault(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags) {
        this.blockStates.put(pos.immutable(), state);
        return true;
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
        this.blockStates.put(pos.immutable(), state);
        return true;
    }

    @Override
    public void updateNeighborsAt(BlockPos pos, Block block) {
    }

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay) {
        this.recordedScheduledTicks.add(new RecordedScheduledTick(pos.immutable(), block, delay));
    }

    @Override
    public void gameEvent(@Nullable Entity entity, Holder<GameEvent> gameEvent, BlockPos pos) {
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
        this.recordedSounds.add(new RecordedSound(pos.immutable(), sound, source, volume, pitch));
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
        this.recordedParticles.add(new RecordedParticle(particle, x, y, z, xSpeed, ySpeed, zSpeed));
    }

    @Override
    public void blockEvent(BlockPos pos, Block block, int eventId, int eventParam) {
        this.recordedBlockEvents.add(new RecordedBlockEvent(pos.immutable(), block, eventId, eventParam));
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
        this.recordedLocalSounds.add(new RecordedLocalSound(x, y, z, sound, source, volume, pitch, distanceDelay));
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
        playLocalSound(pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, sound, source, volume, pitch, distanceDelay);
    }

    @Override
    public <T extends Entity> List<T> getEntitiesOfClass(Class<T> entityClass, AABB area, Predicate<? super T> filter) {
        return List.of();
    }

    @Override
    public FeatureFlagSet enabledFeatures() {
        return FeatureFlags.VANILLA_SET;
    }
}
