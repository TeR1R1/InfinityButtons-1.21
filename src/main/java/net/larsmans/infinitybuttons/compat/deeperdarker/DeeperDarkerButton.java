package net.larsmans.infinitybuttons.compat.deeperdarker;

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
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
import net.minecraft.network.chat.Component;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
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
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
//? if <1.21.4 {
import org.joml.Vector3f;
//?}

import java.util.List;
import java.util.Objects;

/**
 * Interactive sculk creature and sonic mechanism buttons for Deeper and Darker compatibility.
 * Supports smooth BER animations, runtime sound resolution with vanilla fallbacks,
 * {@link ButtonFeedbackHelper#shouldPlayEnhancedSounds(LevelAccessor)} gating, and
 * Sable-projected particle feedback.
 */
public class DeeperDarkerButton extends AbstractSmallButton implements HoverTextBlock, EntityBlock {

    public enum Variant {
        SCULK_JAW(
                "sculk_jaw_button",
                MapColor.COLOR_CYAN,
                SoundType.SCULK_CATALYST,
                false,
                false,
                25,
                0,
                6,
                false
        ),
        SCULK_TRANSMITTER(
                "sculk_transmitter_button",
                MapColor.COLOR_CYAN,
                SoundType.SCULK_SHRIEKER,
                true,
                true,
                30,
                4,
                12,
                true
        ),
        POROUS_SCULK_GLEAM(
                "porous_sculk_gleam_button",
                MapColor.COLOR_LIGHT_GREEN,
                SoundType.SHROOMLIGHT,
                false,
                false,
                40,
                6,
                14,
                true
        ),
        ANCIENT_VASE(
                "ancient_vase_button",
                MapColor.TERRACOTTA_GRAY,
                SoundType.DECORATED_POT,
                false,
                false,
                20,
                0,
                4,
                false
        );

        private final String blockId;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final boolean projectile;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean idleBreathing;

        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                boolean projectile,
                int pressTicks,
                int restingLight,
                int pressedLight,
                boolean idleBreathing
        ) {
            this.blockId = blockId;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.requiresTool = requiresTool;
            this.projectile = projectile;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.idleBreathing = idleBreathing;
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

        public boolean projectile() {
            return this.projectile;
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

        public boolean hasIdleBreathing() {
            return this.idleBreathing;
        }
    }

    private static final VoxelShape VASE_FLOOR_SHAPE = Block.box(4.5, 0.0, 4.5, 11.5, 8.0, 11.5);
    private static final VoxelShape VASE_FLOOR_PRESSED_SHAPE = Block.box(4.5, 0.0, 4.5, 11.5, 7.0, 11.5);
    private static final VoxelShape VASE_CEILING_SHAPE = Block.box(4.5, 8.0, 4.5, 11.5, 16.0, 11.5);
    private static final VoxelShape VASE_CEILING_PRESSED_SHAPE = Block.box(4.5, 9.0, 4.5, 11.5, 16.0, 11.5);
    private static final VoxelShape VASE_NORTH_SHAPE = Block.box(4.5, 4.5, 8.0, 11.5, 11.5, 16.0);
    private static final VoxelShape VASE_NORTH_PRESSED_SHAPE = Block.box(4.5, 4.5, 9.0, 11.5, 11.5, 16.0);
    private static final VoxelShape VASE_SOUTH_SHAPE = Block.box(4.5, 4.5, 0.0, 11.5, 11.5, 8.0);
    private static final VoxelShape VASE_SOUTH_PRESSED_SHAPE = Block.box(4.5, 4.5, 0.0, 11.5, 11.5, 7.0);
    private static final VoxelShape VASE_WEST_SHAPE = Block.box(8.0, 4.5, 4.5, 16.0, 11.5, 11.5);
    private static final VoxelShape VASE_WEST_PRESSED_SHAPE = Block.box(9.0, 4.5, 4.5, 16.0, 11.5, 11.5);
    private static final VoxelShape VASE_EAST_SHAPE = Block.box(0.0, 4.5, 4.5, 8.0, 11.5, 11.5);
    private static final VoxelShape VASE_EAST_PRESSED_SHAPE = Block.box(0.0, 4.5, 4.5, 7.0, 11.5, 11.5);

    static final DustParticleOptions SCULK_CYAN_DUST = createDustParticle(0x16B8B8, 0.78f);
    static final DustParticleOptions SONIC_TEAL_DUST = createDustParticle(0x2BF0E0, 0.92f);
    static final DustParticleOptions GLEAM_LIME_DUST = createDustParticle(0xA4F57A, 0.80f);
    static final DustParticleOptions VASE_SOUL_DUST = createDustParticle(0x36D4D4, 0.72f);

    private final Variant variant;

    public DeeperDarkerButton(Properties properties, Variant variant) {
        super(Objects.requireNonNull(variant, "variant").projectile(), true, properties);
        this.variant = variant;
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.variant != Variant.ANCIENT_VASE) {
            return super.getShape(state, level, pos, context);
        }
        boolean pressed = state.getValue(PRESSED);
        AttachFace face = state.getValue(FACE);
        Direction facing = state.getValue(FACING);
        return switch (face) {
            case FLOOR -> pressed ? VASE_FLOOR_PRESSED_SHAPE : VASE_FLOOR_SHAPE;
            case CEILING -> pressed ? VASE_CEILING_PRESSED_SHAPE : VASE_CEILING_SHAPE;
            case WALL -> switch (facing) {
                case NORTH -> pressed ? VASE_NORTH_PRESSED_SHAPE : VASE_NORTH_SHAPE;
                case SOUTH -> pressed ? VASE_SOUTH_PRESSED_SHAPE : VASE_SOUTH_SHAPE;
                case WEST -> pressed ? VASE_WEST_PRESSED_SHAPE : VASE_WEST_SHAPE;
                case EAST -> pressed ? VASE_EAST_PRESSED_SHAPE : VASE_EAST_SHAPE;
                default -> pressed ? VASE_FLOOR_PRESSED_SHAPE : VASE_FLOOR_SHAPE;
            };
        };
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeeperDarkerBlockEntity(pos, state);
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
        if (blockEntityType == DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<DeeperDarkerBlockEntity>) DeeperDarkerBlockEntity::clientTick;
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
        return simpleCodec(p -> new DeeperDarkerButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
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
            case SCULK_JAW -> pressed
                    ? DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_SNAPPER_BITE,
                            SoundEvents.EVOKER_FANGS_ATTACK)
                    : DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_SCULK_GLEAM_HIT,
                            SoundEvents.SCULK_BLOCK_STEP);
            case SCULK_TRANSMITTER -> pressed
                    ? DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_TRANSMITTER_LINK,
                            SoundEvents.SCULK_CLICKING)
                    : DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_TRANSMITTER_OPEN,
                            SoundEvents.SCULK_CLICKING_STOP);
            case POROUS_SCULK_GLEAM -> pressed
                    ? DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_POROUS_GLEAM_SHEAR,
                            SoundEvents.SHROOMLIGHT_PLACE)
                    : DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_SCULK_GLEAM_HIT,
                            SoundEvents.SHROOMLIGHT_STEP);
            case ANCIENT_VASE -> DeeperDarkerSoundHelper.resolve(
                    DeeperDarkerSoundHelper.SOUND_VASE_HIT,
                    pressed ? SoundEvents.DECORATED_POT_HIT : SoundEvents.DECORATED_POT_STEP);
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case SCULK_JAW -> MaterialFeedbackType.STONE;
            case SCULK_TRANSMITTER -> MaterialFeedbackType.CRYSTAL;
            case POROUS_SCULK_GLEAM -> MaterialFeedbackType.CRYSTAL;
            case ANCIENT_VASE -> MaterialFeedbackType.STONE;
        };
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        float primaryVolume = switch (this.variant) {
            case SCULK_JAW -> pressed ? 0.65f : 0.45f;
            case SCULK_TRANSMITTER -> pressed ? 0.60f : 0.48f;
            case POROUS_SCULK_GLEAM -> 0.55f;
            case ANCIENT_VASE -> pressed ? 0.62f : 0.44f;
        };
        float primaryPitch = switch (this.variant) {
            case SCULK_JAW -> pressed ? 1.05f : 0.80f;
            case SCULK_TRANSMITTER -> pressed ? 1.18f : 0.90f;
            case POROUS_SCULK_GLEAM -> pressed ? 1.12f : 0.85f;
            case ANCIENT_VASE -> pressed ? 0.95f : 0.78f;
        };
        level.playSound(player, pos, this.getClickSound(pressed), SoundSource.BLOCKS, primaryVolume, primaryPitch);

        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        switch (this.variant) {
            case SCULK_JAW -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SCULK_CATALYST_BLOOM, 0.42f, 1.15f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SCULK_CLICKING, 0.35f, 0.75f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SCULK_BLOCK_STEP, 0.30f, 0.85f);
                }
            }
            case SCULK_TRANSMITTER -> {
                if (pressed) {
                    SoundEvent sonicBoom = DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_SONIC_BOOM,
                            SoundEvents.WARDEN_SONIC_BOOM
                    );
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, sonicBoom, 0.32f, 1.35f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.40f, 1.25f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SCULK_CLICKING_STOP, 0.32f, 1.05f);
                }
            }
            case POROUS_SCULK_GLEAM -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.36f, 1.32f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SCULK_CATALYST_BLOOM, 0.34f, 1.20f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SHROOMLIGHT_STEP, 0.28f, 0.92f);
                }
            }
            case ANCIENT_VASE -> {
                if (pressed) {
                    SoundEvent groan = DeeperDarkerSoundHelper.resolve(
                            DeeperDarkerSoundHelper.SOUND_PORTAL_GROAN,
                            SoundEvents.SCULK_CATALYST_BLOOM
                    );
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, groan, 0.26f, 1.35f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SCULK_BLOCK_CHARGE, 0.34f, 1.10f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.DECORATED_POT_STEP, 0.28f, 0.88f);
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        int chance = pressed ? 2 : 5;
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
            case SCULK_JAW -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.SCULK_SOUL : SCULK_CYAN_DUST,
                        x, y, z,
                        nx * 0.018 + (random.nextDouble() - 0.5) * 0.015,
                        ny * 0.018 + 0.014,
                        nz * 0.018 + (random.nextDouble() - 0.5) * 0.015
                );
            }
            case SCULK_TRANSMITTER -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.SCULK_CHARGE_POP : SONIC_TEAL_DUST,
                        x, y, z,
                        nx * 0.025 + (random.nextDouble() - 0.5) * 0.018,
                        ny * 0.025 + 0.016,
                        nz * 0.025 + (random.nextDouble() - 0.5) * 0.018
                );
            }
            case POROUS_SCULK_GLEAM -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.GLOW : GLEAM_LIME_DUST,
                        x, y, z,
                        nx * 0.016 + (random.nextDouble() - 0.5) * 0.016,
                        ny * 0.016 + 0.018,
                        nz * 0.016 + (random.nextDouble() - 0.5) * 0.016
                );
            }
            case ANCIENT_VASE -> {
                if (pressed || random.nextInt(3) == 0) {
                    SableCompat.addParticle(
                            level,
                            ParticleTypes.SCULK_SOUL,
                            x, y + 0.14, z,
                            nx * 0.012,
                            0.022 + random.nextDouble() * 0.01,
                            nz * 0.012
                    );
                }
            }
        }
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!pressed || !level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        this.spawnActivationBurst(state, level, pos);
    }

    private void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.05;
        double y = coords[1] + normal[1] * 0.05;
        double z = coords[2] + normal[2] * 0.05;

        switch (this.variant) {
            case SCULK_JAW -> {
                spawnBurst(level, ParticleTypes.SCULK_SOUL, x, y, z, 6, 0.20, 0.16, 0.20, 0.035);
                spawnBurst(level, ParticleTypes.SCULK_CHARGE_POP, x, y, z, 10, 0.22, 0.18, 0.22, 0.045);
                spawnBurst(level, SCULK_CYAN_DUST, x, y, z, 8, 0.18, 0.14, 0.18, 0.025);
            }
            case SCULK_TRANSMITTER -> {
                if (ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0) {
                    SableCompat.addParticle(level, ParticleTypes.SONIC_BOOM, x, y, z, 0.0, 0.0, 0.0);
                }
                spawnBurst(level, ParticleTypes.SCULK_CHARGE_POP, x, y, z, 12, 0.26, 0.22, 0.26, 0.05);
                spawnBurst(level, SONIC_TEAL_DUST, x, y, z, 10, 0.24, 0.20, 0.24, 0.03);
            }
            case POROUS_SCULK_GLEAM -> {
                spawnBurst(level, ParticleTypes.GLOW, x, y, z, 12, 0.22, 0.18, 0.22, 0.04);
                spawnBurst(level, GLEAM_LIME_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.03);
                spawnBurst(level, ParticleTypes.SCULK_SOUL, x, y, z, 4, 0.16, 0.14, 0.16, 0.025);
            }
            case ANCIENT_VASE -> {
                spawnBurst(level, ParticleTypes.SCULK_SOUL, x, y + 0.18, z, 8, 0.18, 0.16, 0.18, 0.03);
                spawnBurst(level, VASE_SOUL_DUST, x, y + 0.14, z, 8, 0.16, 0.14, 0.16, 0.02);
            }
        }
    }

    private static void spawnBurst(
            Level level,
            ParticleOptions particle,
            double cx,
            double cy,
            double cz,
            int baseCount,
            double dx,
            double dy,
            double dz,
            double speed
    ) {
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(baseCount);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 2.0 * dx;
            double oy = (random.nextDouble() - 0.5) * 2.0 * dy;
            double oz = (random.nextDouble() - 0.5) * 2.0 * dz;
            double vx = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vy = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vz = (random.nextDouble() - 0.5) * 2.0 * speed;
            SableCompat.addParticle(level, particle, cx + ox, cy + oy, cz + oz, vx, vy, vz);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, this.variant.blockId());
        }
    }

    private static double[] surfaceCenter(BlockState state, BlockPos pos) {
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
                    case NORTH -> z = pos.getZ() + 0.80;
                    case SOUTH -> z = pos.getZ() + 0.20;
                    case WEST -> x = pos.getX() + 0.80;
                    case EAST -> x = pos.getX() + 0.20;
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
