package net.larsmans.infinitybuttons.compat.exposure;

import com.mojang.serialization.MapCodec;
//? if >=1.21.4 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
*///?}
import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractSmallButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
import net.minecraft.network.chat.Component;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
//? if <1.21.4 {
import org.joml.Vector3f;
//?}

import java.util.List;
import java.util.Objects;

/**
 * Interactive optical-mechanical shutter and darkroom redstone buttons for Exposure compatibility.
 * Supports smooth client-only BER animations, runtime Exposure sound resolution with vanilla
 * fallbacks, {@link ButtonFeedbackHelper#shouldPlayEnhancedSounds(LevelAccessor)} and
 * {@link ButtonFeedbackHelper#areInteractionParticlesEnabled()} gating, and Sable-projected
 * particle/sound feedback.
 */
public class ExposureOpticalButton extends AbstractSmallButton implements HoverTextBlock, EntityBlock {

    public enum Variant {
        CAMERA_SHUTTER(
                "camera_shutter_button",
                MapColor.COLOR_GRAY,
                SoundType.METAL,
                false,
                24,
                0,
                15,
                AttachFace.FLOOR
        ),
        LIGHTROOM_PRINT(
                "lightroom_print_button",
                MapColor.WOOD,
                SoundType.WOOD,
                false,
                35,
                3,
                11,
                AttachFace.FLOOR
        ),
        PHOTOGRAPH_FRAME_SECRET(
                "photograph_frame_secret_button",
                MapColor.WOOD,
                SoundType.WOOD,
                false,
                30,
                0,
                0,
                AttachFace.WALL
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
                case CAMERA_SHUTTER -> true;
                case LIGHTROOM_PRINT -> face == AttachFace.FLOOR;
                case PHOTOGRAPH_FRAME_SECRET -> face == AttachFace.WALL;
            };
        }
    }

    private static final VoxelShape LIGHTROOM_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);
    private static final VoxelShape LIGHTROOM_PRESSED_SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 5.0, 14.0);

    private static final VoxelShape FRAME_NORTH_SHAPE = Block.box(2.0, 2.0, 14.0, 14.0, 14.0, 16.0);
    private static final VoxelShape FRAME_SOUTH_SHAPE = Block.box(2.0, 2.0, 0.0, 14.0, 14.0, 2.0);
    private static final VoxelShape FRAME_WEST_SHAPE = Block.box(14.0, 2.0, 2.0, 16.0, 14.0, 14.0);
    private static final VoxelShape FRAME_EAST_SHAPE = Block.box(0.0, 2.0, 2.0, 2.0, 14.0, 14.0);

    private static final VoxelShape FRAME_NORTH_PRESSED_SHAPE = Block.box(2.0, 2.0, 13.5, 14.0, 14.0, 16.0);
    private static final VoxelShape FRAME_SOUTH_PRESSED_SHAPE = Block.box(2.0, 2.0, 0.0, 14.0, 14.0, 2.5);
    private static final VoxelShape FRAME_WEST_PRESSED_SHAPE = Block.box(13.5, 2.0, 2.0, 16.0, 14.0, 14.0);
    private static final VoxelShape FRAME_EAST_PRESSED_SHAPE = Block.box(0.0, 2.0, 2.0, 2.5, 14.0, 14.0);

    static final DustParticleOptions FLASH_WHITE_DUST = createDustParticle(0xFFF6D6, 0.95f);
    static final DustParticleOptions DARKROOM_RED_DUST = createDustParticle(0xD92B2B, 0.85f);
    static final DustParticleOptions FRAME_MOTE_DUST = createDustParticle(0xE8DEC8, 0.65f);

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
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(variant.mapColor())
                .strength(0.5f)
                .noCollission()
                .noOcclusion()
                .sound(variant.soundType())
                .lightLevel(state -> variant.lightLevel(state.getValue(PRESSED)));
        if (variant.requiresTool()) {
            props.requiresCorrectToolForDrops();
        }
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(
                Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, variant.blockId())
        ));
        *///?}
        return props;
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (this.variant == Variant.CAMERA_SHUTTER) {
            return super.getStateForPlacement(context);
        }
        if (this.variant == Variant.LIGHTROOM_PRINT) {
            BlockState state = this.defaultBlockState()
                    .setValue(FACE, AttachFace.FLOOR)
                    .setValue(FACING, context.getHorizontalDirection().getOpposite());
            return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
        }
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                BlockState state = this.defaultBlockState()
                        .setValue(FACE, AttachFace.WALL)
                        .setValue(FACING, direction.getOpposite());
                if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return this.variant.supportsFace(state.getValue(FACE)) && super.canSurvive(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean pressed = state.getValue(PRESSED);
        return switch (this.variant) {
            case CAMERA_SHUTTER -> super.getShape(state, level, pos, context);
            case LIGHTROOM_PRINT -> pressed ? LIGHTROOM_PRESSED_SHAPE : LIGHTROOM_SHAPE;
            case PHOTOGRAPH_FRAME_SECRET -> switch (state.getValue(FACING)) {
                case SOUTH -> pressed ? FRAME_SOUTH_PRESSED_SHAPE : FRAME_SOUTH_SHAPE;
                case WEST -> pressed ? FRAME_WEST_PRESSED_SHAPE : FRAME_WEST_SHAPE;
                case EAST -> pressed ? FRAME_EAST_PRESSED_SHAPE : FRAME_EAST_SHAPE;
                default -> pressed ? FRAME_NORTH_PRESSED_SHAPE : FRAME_NORTH_SHAPE;
            };
        };
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExposureOpticalBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> blockEntityType
    ) {
        if (!level.isClientSide) {
            return null;
        }
        if (blockEntityType == ExposureBlockEntities.OPTICAL_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<ExposureOpticalBlockEntity>) ExposureOpticalBlockEntity::clientTick;
            return ticker;
        }
        return null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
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
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (state.getValue(PRESSED)) {
            return InteractionResult.CONSUME;
        }
        this.powerOn(state, level, pos);
        this.playClickSound(player, level, pos, true);
        if (level.isClientSide) {
            this.spawnClientPressParticles(state, level, pos);
        } else {
            this.spawnActivationBurst(state, level, pos);
        }
        level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        level.scheduleTick(pos, this, this.getPressTicks());
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case CAMERA_SHUTTER -> pressed
                    ? ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_RELEASE_BUTTON_CLICK,
                            SoundEvents.STONE_BUTTON_CLICK_ON)
                    : ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_SHUTTER_CLOSE,
                            SoundEvents.STONE_BUTTON_CLICK_OFF);
            case LIGHTROOM_PRINT -> ExposureSoundHelper.resolve(
                    ExposureSoundHelper.SOUND_LIGHTROOM_PRINT,
                    pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF);
            case PHOTOGRAPH_FRAME_SECRET -> ExposureSoundHelper.resolve(
                    ExposureSoundHelper.SOUND_PHOTOGRAPH_FRAME_ROTATE,
                    SoundEvents.ITEM_FRAME_ROTATE_ITEM);
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case CAMERA_SHUTTER -> MaterialFeedbackType.METAL;
            case LIGHTROOM_PRINT -> MaterialFeedbackType.WOOD;
            case PHOTOGRAPH_FRAME_SECRET -> MaterialFeedbackType.WOOD;
        };
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        boolean enhanced = ButtonFeedbackHelper.shouldPlayEnhancedSounds(level);
        float primaryVolume = switch (this.variant) {
            case CAMERA_SHUTTER -> pressed ? 0.65f : 0.55f;
            case LIGHTROOM_PRINT -> pressed ? 0.62f : 0.45f;
            case PHOTOGRAPH_FRAME_SECRET -> pressed ? 0.58f : 0.46f;
        };
        float basePitch = switch (this.variant) {
            case CAMERA_SHUTTER -> pressed ? 1.05f : 0.96f;
            case LIGHTROOM_PRINT -> pressed ? 1.02f : 0.84f;
            case PHOTOGRAPH_FRAME_SECRET -> pressed ? 1.08f : 0.92f;
        };
        float primaryPitch = enhanced
                ? ExposureSoundHelper.randomPitch(level.getRandom(), basePitch, 0.12f)
                : basePitch;
        level.playSound(player, pos, this.getClickSound(pressed), SoundSource.BLOCKS, primaryVolume, primaryPitch);

        if (!enhanced) {
            return;
        }

        RandomSource random = level.getRandom();
        switch (this.variant) {
            case CAMERA_SHUTTER -> {
                if (pressed) {
                    SoundEvent shutterOpen = ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_SHUTTER_OPEN,
                            SoundEvents.PISTON_CONTRACT);
                    SoundEvent flashSound = ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_FLASH,
                            SoundEvents.FIREWORK_ROCKET_TWINKLE);
                    level.playSound(player, pos, shutterOpen, SoundSource.BLOCKS,
                            0.50f, ExposureSoundHelper.randomPitch(random, 1.08f, 0.10f));
                    level.playSound(player, pos, flashSound, SoundSource.BLOCKS,
                            0.42f, ExposureSoundHelper.randomPitch(random, 1.15f, 0.12f));
                } else {
                    SoundEvent filmAdvance = ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_FILM_ADVANCE,
                            SoundEvents.DISPENSER_DISPENSE);
                    level.playSound(player, pos, filmAdvance, SoundSource.BLOCKS,
                            0.48f, ExposureSoundHelper.randomPitch(random, 1.02f, 0.10f));
                }
            }
            case LIGHTROOM_PRINT -> {
                if (pressed) {
                    SoundEvent shutterOpen = ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_SHUTTER_OPEN,
                            SoundEvents.LEVER_CLICK);
                    level.playSound(player, pos, shutterOpen, SoundSource.BLOCKS,
                            0.36f, ExposureSoundHelper.randomPitch(random, 0.92f, 0.08f));
                } else {
                    SoundEvent filmAdvance = ExposureSoundHelper.resolve(
                            ExposureSoundHelper.SOUND_FILM_ADVANCE,
                            SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF);
                    level.playSound(player, pos, filmAdvance, SoundSource.BLOCKS,
                            0.34f, ExposureSoundHelper.randomPitch(random, 0.90f, 0.08f));
                }
            }
            case PHOTOGRAPH_FRAME_SECRET -> {
                SoundEvent latchSound = pressed
                        ? SoundEvents.WOODEN_BUTTON_CLICK_ON
                        : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
                level.playSound(player, pos, latchSound, SoundSource.BLOCKS,
                        0.28f, ExposureSoundHelper.randomPitch(random, pressed ? 1.12f : 0.88f, 0.08f));
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        if (!pressed && this.variant != Variant.LIGHTROOM_PRINT) {
            return;
        }
        int chance = pressed ? 2 : 6;
        if (random.nextInt(chance) != 0) {
            return;
        }
        double[] coords = surfacePoint(state, pos, random);
        double[] normal = outwardNormal(state);
        double x = coords[0];
        double y = coords[1];
        double z = coords[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (this.variant) {
            case CAMERA_SHUTTER -> SableCompat.addParticle(
                    level,
                    ParticleTypes.END_ROD,
                    x, y, z,
                    nx * 0.02 + (random.nextDouble() - 0.5) * 0.015,
                    ny * 0.02 + 0.012,
                    nz * 0.02 + (random.nextDouble() - 0.5) * 0.015
            );
            case LIGHTROOM_PRINT -> SableCompat.addParticle(
                    level,
                    DARKROOM_RED_DUST,
                    x, y + 0.16, z,
                    (random.nextDouble() - 0.5) * 0.01,
                    0.012 + random.nextDouble() * 0.01,
                    (random.nextDouble() - 0.5) * 0.01
            );
            case PHOTOGRAPH_FRAME_SECRET -> SableCompat.addParticle(
                    level,
                    FRAME_MOTE_DUST,
                    x, y, z,
                    nx * 0.012,
                    -0.008,
                    nz * 0.012
            );
        }
    }

    void spawnClientPressParticles(BlockState state, Level level, BlockPos pos) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        RandomSource random = level.getRandom();
        double[] coords = surfaceCenter(state, pos);
        double[] normal = outwardNormal(state);
        double cx = coords[0] + normal[0] * 0.06;
        double cy = coords[1] + normal[1] * 0.06;
        double cz = coords[2] + normal[2] * 0.06;

        switch (this.variant) {
            case CAMERA_SHUTTER -> {
                for (int i = 0; i < 6; i++) {
                    SableCompat.addParticle(
                            level,
                            ParticleTypes.END_ROD,
                            cx + (random.nextDouble() - 0.5) * 0.20,
                            cy + (random.nextDouble() - 0.5) * 0.20,
                            cz + (random.nextDouble() - 0.5) * 0.20,
                            normal[0] * 0.06 + (random.nextDouble() - 0.5) * 0.05,
                            normal[1] * 0.06 + (random.nextDouble() - 0.5) * 0.05,
                            normal[2] * 0.06 + (random.nextDouble() - 0.5) * 0.05
                    );
                }
                for (int i = 0; i < 4; i++) {
                    SableCompat.addParticle(
                            level,
                            FLASH_WHITE_DUST,
                            cx + (random.nextDouble() - 0.5) * 0.16,
                            cy + (random.nextDouble() - 0.5) * 0.16,
                            cz + (random.nextDouble() - 0.5) * 0.16,
                            normal[0] * 0.03,
                            normal[1] * 0.03 + 0.01,
                            normal[2] * 0.03
                    );
                }
            }
            case LIGHTROOM_PRINT -> {
                for (int i = 0; i < 6; i++) {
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
            case PHOTOGRAPH_FRAME_SECRET -> {
                for (int i = 0; i < 4; i++) {
                    SableCompat.addParticle(
                            level,
                            FRAME_MOTE_DUST,
                            cx + (random.nextDouble() - 0.5) * 0.28,
                            cy + (random.nextDouble() - 0.5) * 0.28,
                            cz + (random.nextDouble() - 0.5) * 0.28,
                            normal[0] * 0.015,
                            -0.01,
                            normal[2] * 0.015
                    );
                }
            }
        }
    }

    private void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        double[] coords = surfaceCenter(state, pos);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.06;
        double y = coords[1] + normal[1] * 0.06;
        double z = coords[2] + normal[2] * 0.06;

        switch (this.variant) {
            case CAMERA_SHUTTER -> {
                SableCompat.sendParticles(serverLevel, ParticleTypes.END_ROD, x, y, z, 8, 0.16, 0.16, 0.16, 0.05);
                SableCompat.sendParticles(serverLevel, ParticleTypes.ELECTRIC_SPARK, x, y, z, 6, 0.14, 0.14, 0.14, 0.04);
                SableCompat.sendParticles(serverLevel, FLASH_WHITE_DUST, x, y, z, 6, 0.18, 0.18, 0.18, 0.02);
            }
            case LIGHTROOM_PRINT -> {
                SableCompat.sendParticles(serverLevel, DARKROOM_RED_DUST, x, y + 0.18, z, 10, 0.24, 0.10, 0.24, 0.02);
                SableCompat.sendParticles(serverLevel, ParticleTypes.GLOW, x, y + 0.22, z, 4, 0.18, 0.08, 0.18, 0.015);
            }
            case PHOTOGRAPH_FRAME_SECRET ->
                    SableCompat.sendParticles(serverLevel, ParticleTypes.WHITE_ASH, x, y, z, 4, 0.20, 0.20, 0.20, 0.01);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, this.variant.blockId());
        }
    }

    static double[] surfaceCenter(BlockState state, BlockPos pos) {
        AttachFace face = state.getValue(FACE);
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        switch (face) {
            case FLOOR -> y = pos.getY() + 0.20;
            case CEILING -> y = pos.getY() + 0.80;
            case WALL -> {
                switch (facing) {
                    case NORTH -> z = pos.getZ() + 0.82;
                    case SOUTH -> z = pos.getZ() + 0.18;
                    case WEST -> x = pos.getX() + 0.82;
                    case EAST -> x = pos.getX() + 0.18;
                    default -> {
                    }
                }
            }
        }
        return new double[]{x, y, z};
    }

    static double[] outwardNormal(BlockState state) {
        AttachFace face = state.getValue(FACE);
        if (face == AttachFace.FLOOR) {
            return new double[]{0.0, 1.0, 0.0};
        }
        if (face == AttachFace.CEILING) {
            return new double[]{0.0, -1.0, 0.0};
        }
        Direction facing = state.getValue(FACING);
        return new double[]{facing.getStepX(), 0.0, facing.getStepZ()};
    }

    static double[] surfacePoint(BlockState state, BlockPos pos, RandomSource random) {
        double[] center = surfaceCenter(state, pos);
        AttachFace face = state.getValue(FACE);
        double jitterA = (random.nextDouble() - 0.5) * 0.42;
        double jitterB = (random.nextDouble() - 0.5) * 0.42;
        if (face == AttachFace.WALL) {
            Direction facing = state.getValue(FACING);
            if (facing == Direction.NORTH || facing == Direction.SOUTH) {
                center[0] += jitterA;
                center[1] += jitterB;
            } else {
                center[2] += jitterA;
                center[1] += jitterB;
            }
        } else {
            center[0] += jitterA;
            center[2] += jitterB;
        }
        return center;
    }

    private static DustParticleOptions createDustParticle(int rgb, float scale) {
        //? if >=1.21.4 {
        /*return new DustParticleOptions(rgb, scale);
        *///?} else {
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        return new DustParticleOptions(new Vector3f(r, g, b), scale);
        //?}
    }
}
