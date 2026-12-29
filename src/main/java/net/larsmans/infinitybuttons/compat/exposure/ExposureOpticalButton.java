package net.larsmans.infinitybuttons.compat.exposure;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Interactive optical-mechanical shutter and darkroom redstone buttons for Exposure compatibility.
 * Supports smooth client-only BER animations, runtime Exposure sound resolution with vanilla
 * fallbacks, {@link ButtonFeedbackHelper#shouldPlayEnhancedSounds(LevelAccessor)} and
 * {@link ButtonFeedbackHelper#areInteractionParticlesEnabled()} gating, and Sable-projected
 * particle/sound feedback.
 */
public class ExposureOpticalButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        LIGHTROOM_PRINT(
                "lightroom_print_button",
                MapColor.WOOD,
                SoundType.WOOD,
                false,
                35,
                3,
                11,
                AttachFace.FLOOR
        );

        private final String blockId;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final AttachFace defaultFace;

        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                int pressTicks,
                int restingLight,
                int pressedLight,
                AttachFace defaultFace
        ) {
            this.blockId = blockId;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.requiresTool = requiresTool;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.defaultFace = defaultFace;
        }

        public String blockId() {
            return this.blockId;
        }

        public MapColor mapColor() {
            return this.mapColor;
        }

        public SoundType soundType() {
            return this.soundType;
        }

        public boolean requiresTool() {
            return this.requiresTool;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public int restingLight() {
            return this.restingLight;
        }

        public int pressedLight() {
            return this.pressedLight;
        }

        public int lightLevel(boolean pressed) {
            return pressed ? this.pressedLight : this.restingLight;
        }

        public AttachFace defaultFace() {
            return this.defaultFace;
        }

        public boolean supportsFace(AttachFace face) {
            return switch (this) {
                case LIGHTROOM_PRINT -> face == AttachFace.FLOOR;
            };
        }
    }

    private static final VoxelShape LIGHTROOM_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);
    private static final VoxelShape LIGHTROOM_PRESSED_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 5.0, 14.0);

    static final double VERTICAL_SURFACE_OFFSET = 0.20;
    static final double WALL_SURFACE_OFFSET = 0.18;
    static final double SURFACE_JITTER = 0.42;

    static final DustParticleOptions DARKROOM_RED_DUST = createDustParticle(0xD92B2B, 0.85f);

    private final Variant variant;

    public ExposureOpticalButton(Properties properties, Variant variant) {
        super(false, true, properties);
        this.variant = Objects.requireNonNull(variant, "variant");
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PRESSED, false)
                .setValue(FACE, variant.defaultFace()));
    }

    public static BlockBehaviour.Properties createProperties(Variant variant) {
        Objects.requireNonNull(variant, "variant");
        return createAnimatedProperties(
                variant.blockId(),
                variant.mapColor(),
                variant.soundType(),
                variant.requiresTool(),
                state -> variant.lightLevel(state.getValue(PRESSED))
        );
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return ExposureBlockEntities.OPTICAL_BUTTON.get();
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.blockId();
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState()
                .setValue(FACE, AttachFace.FLOOR)
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return this.variant.supportsFace(state.getValue(FACE)) && super.canSurvive(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean pressed = state.getValue(PRESSED);
        return pressed ? LIGHTROOM_PRESSED_SHAPE : LIGHTROOM_SHAPE;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExposureOpticalBlockEntity(pos, state);
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new ExposureOpticalButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return CompatSoundHelper.resolve(
                ExposureSoundHelper.SOUND_LIGHTROOM_PRINT,
                pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF);
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.WOOD;
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        if (!ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            return;
        }
        RandomSource random = level.getRandom();
        if (pressed) {
            SoundEvent shutterOpen = CompatSoundHelper.resolve(
                    ExposureSoundHelper.SOUND_SHUTTER_OPEN,
                    SoundEvents.LEVER_CLICK);
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, shutterOpen,
                    0.36f, CompatSoundHelper.randomPitch(random, 0.92f, 0.08f));
        } else {
            SoundEvent filmAdvance = CompatSoundHelper.resolve(
                    ExposureSoundHelper.SOUND_FILM_ADVANCE,
                    SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF);
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, filmAdvance,
                    0.34f, CompatSoundHelper.randomPitch(random, 0.90f, 0.08f));
        }
    }

    @Override
    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        boolean randomizePitch = !level.isClientSide() || ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled();
        float primaryVolume = pressed ? 0.62f : 0.45f;
        float basePitch = pressed ? 1.02f : 0.84f;
        float primaryPitch = randomizePitch
                ? CompatSoundHelper.randomPitch(level.getRandom(), basePitch, 0.12f)
                : basePitch;
        level.playSound(player, pos, this.getClickSound(pressed), SoundSource.BLOCKS, primaryVolume, primaryPitch);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        this.playPrimaryClickSound(player, level, pos, pressed);
        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, this.defaultBlockState(), pressed);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        int chance = pressed ? 2 : 6;
        if (random.nextInt(chance) != 0) {
            return;
        }
        double[] coords = surfacePoint(state, pos, random, VERTICAL_SURFACE_OFFSET, WALL_SURFACE_OFFSET, SURFACE_JITTER);
        double x = coords[0];
        double y = coords[1];
        double z = coords[2];

        SableCompat.addParticle(
                level,
                DARKROOM_RED_DUST,
                x, y + 0.16, z,
                (random.nextDouble() - 0.5) * 0.01,
                0.012 + random.nextDouble() * 0.01,
                (random.nextDouble() - 0.5) * 0.01
        );
    }

    @Override
    protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        this.spawnClientPressParticles(state, level, pos);
    }

    void spawnClientPressParticles(BlockState state, Level level, BlockPos pos) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        RandomSource random = level.getRandom();
        double[] coords = surfaceCenter(state, pos, VERTICAL_SURFACE_OFFSET, WALL_SURFACE_OFFSET);
        double[] normal = outwardNormal(state);
        double cx = coords[0] + normal[0] * 0.06;
        double cy = coords[1] + normal[1] * 0.06;
        double cz = coords[2] + normal[2] * 0.06;

        int dustCount = ButtonFeedbackHelper.resolveScaledParticleCount(6);
        for (int i = 0; i < dustCount; i++) {
            SableCompat.addParticle(
                    level,
                    DARKROOM_RED_DUST,
                    cx + (random.nextDouble() - 0.5) * 0.34,
                    cy + 0.18,
                    cz + (random.nextDouble() - 0.5) * 0.34,
                    (random.nextDouble() - 0.5) * 0.015,
                    0.018 + random.nextDouble() * 0.012,
                    (random.nextDouble() - 0.5) * 0.015
            );
        }
    }
}
