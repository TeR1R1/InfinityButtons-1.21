package net.larsmans.infinitybuttons.compat.aether;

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
import net.minecraft.world.InteractionResult;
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
 * Celestial fantasy redstone buttons for The Aether compatibility.
 * Supports elastic Blue Aercloud compression, glowing Aether Altar stardust pulses,
 * and toggleable Chest Mimic lid-snap switches with BER animations, runtime Aether sound
 * resolution, {@link ButtonFeedbackHelper#shouldPlayEnhancedSounds(LevelAccessor)} gating,
 * and Sable-projected particles.
 */
public class AetherCelestialButton extends AbstractSmallButton implements HoverTextBlock, EntityBlock {

    public enum Variant {
        BLUE_AERCLOUD(
                "blue_aercloud_button",
                MapColor.COLOR_LIGHT_BLUE,
                SoundType.WOOL,
                false,
                false,
                false,
                true,
                25,
                0,
                4,
                true
        ),
        AETHER_ALTAR(
                "aether_altar_button",
                MapColor.QUARTZ,
                SoundType.STONE,
                true,
                false,
                false,
                false,
                30,
                5,
                15,
                true
        ),
        CHEST_MIMIC(
                "chest_mimic_button",
                MapColor.WOOD,
                SoundType.WOOD,
                false,
                true,
                true,
                false,
                40,
                0,
                2,
                false
        );

        private final String blockId;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final boolean projectile;
        private final boolean toggle;
        private final boolean translucent;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean idleBreathing;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                boolean projectile,
                boolean toggle,
                boolean translucent,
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
            this.toggle = toggle;
            this.translucent = translucent;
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

        public boolean isToggle() {
            return this.toggle;
        }

        public boolean translucent() {
            return this.translucent;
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

    private static final VoxelShape MIMIC_FLOOR_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0);
    private static final VoxelShape MIMIC_CEILING_SHAPE = Block.box(4.0, 12.0, 4.0, 12.0, 16.0, 12.0);
    private static final VoxelShape MIMIC_NORTH_SHAPE = Block.box(4.0, 4.0, 12.0, 12.0, 12.0, 16.0);
    private static final VoxelShape MIMIC_SOUTH_SHAPE = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 4.0);
    private static final VoxelShape MIMIC_WEST_SHAPE = Block.box(12.0, 4.0, 4.0, 16.0, 12.0, 12.0);
    private static final VoxelShape MIMIC_EAST_SHAPE = Block.box(0.0, 4.0, 4.0, 4.0, 12.0, 12.0);

    static final DustParticleOptions AERCLOUD_MIST_DUST = createDustParticle(0x7CCBFF, 0.85f);
    static final DustParticleOptions ALTAR_GOLD_DUST = createDustParticle(0xFFE37A, 0.88f);
    static final DustParticleOptions MIMIC_SPARK_DUST = createDustParticle(0xE8B954, 0.72f);

    private final Variant variant;

    public AetherCelestialButton(Properties properties, Variant variant) {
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

    public boolean isTranslucent() {
        return this.variant.translucent();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (this.variant != Variant.CHEST_MIMIC) {
            return super.getShape(state, level, pos, context);
        }
        AttachFace face = state.getValue(FACE);
        Direction facing = state.getValue(FACING);
        return switch (face) {
            case FLOOR -> MIMIC_FLOOR_SHAPE;
            case CEILING -> MIMIC_CEILING_SHAPE;
            case WALL -> switch (facing) {
                case NORTH -> MIMIC_NORTH_SHAPE;
                case SOUTH -> MIMIC_SOUTH_SHAPE;
                case WEST -> MIMIC_WEST_SHAPE;
                case EAST -> MIMIC_EAST_SHAPE;
                default -> MIMIC_FLOOR_SHAPE;
            };
        };
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AetherCelestialBlockEntity(pos, state);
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
        if (blockEntityType == AetherBlockEntities.CELESTIAL_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<AetherCelestialBlockEntity>) AetherCelestialBlockEntity::clientTick;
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
        return simpleCodec(p -> new AetherCelestialButton(p, this.variant));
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
        if (this.variant.isToggle()) {
            boolean nowPressed = !state.getValue(PRESSED);
            level.setBlock(pos, state.setValue(PRESSED, nowPressed), Block.UPDATE_ALL);
            this.updateNeighbors(state, level, pos);
            this.playClickSound(player, level, pos, nowPressed);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state, this, this.getFeedbackProfile(state), nowPressed, false);
            if (level.isClientSide && nowPressed) {
                this.spawnAdditionalInteractionParticles(level, pos, state, true);
            }
            level.gameEvent(player, nowPressed ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
            //? if >=1.21.4 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide);
            //?}
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        if (!this.variant.isToggle()) {
            level.scheduleTick(pos, this, this.getPressTicks());
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case BLUE_AERCLOUD -> pressed
                    ? AetherSoundHelper.resolve(
                            AetherSoundHelper.SOUND_BLUE_AERCLOUD_BOUNCE,
                            SoundEvents.SLIME_BLOCK_FALL)
                    : SoundEvents.WOOL_PLACE;
            case AETHER_ALTAR -> pressed
                    ? AetherSoundHelper.resolve(
                            AetherSoundHelper.SOUND_ALTAR_CRACKLE,
                            SoundEvents.ENCHANTMENT_TABLE_USE)
                    : SoundEvents.AMETHYST_BLOCK_CHIME;
            case CHEST_MIMIC -> pressed
                    ? AetherSoundHelper.resolve(
                            AetherSoundHelper.SOUND_CHEST_MIMIC_OPEN,
                            SoundEvents.CHEST_OPEN)
                    : SoundEvents.CHEST_CLOSE;
        };
    }

    SoundEvent getBaseClickSound(boolean pressed) {
        return switch (this.variant) {
            case CHEST_MIMIC -> pressed
                    ? SoundEvents.WOODEN_BUTTON_CLICK_ON
                    : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case BLUE_AERCLOUD, AETHER_ALTAR -> pressed
                    ? SoundEvents.STONE_BUTTON_CLICK_ON
                    : SoundEvents.STONE_BUTTON_CLICK_OFF;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case BLUE_AERCLOUD -> MaterialFeedbackType.CRYSTAL;
            case AETHER_ALTAR -> MaterialFeedbackType.CRYSTAL;
            case CHEST_MIMIC -> MaterialFeedbackType.WOOD;
        };
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        if (!ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            level.playSound(
                    player,
                    pos,
                    this.getBaseClickSound(pressed),
                    SoundSource.BLOCKS,
                    ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                    pressed ? ButtonFeedbackHelper.PRESS_BASE_PITCH : ButtonFeedbackHelper.RELEASE_BASE_PITCH
            );
            return;
        }

        this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        float primaryVolume = switch (this.variant) {
            case BLUE_AERCLOUD -> pressed ? 0.68f : 0.44f;
            case AETHER_ALTAR -> pressed ? 0.65f : 0.46f;
            case CHEST_MIMIC -> pressed ? 0.66f : 0.50f;
        };
        float primaryPitch = switch (this.variant) {
            case BLUE_AERCLOUD -> pressed ? 1.12f : 0.88f;
            case AETHER_ALTAR -> pressed ? 1.08f : 0.92f;
            case CHEST_MIMIC -> pressed ? 1.02f : 0.85f;
        };
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, this.getClickSound(pressed), primaryVolume, primaryPitch);

        switch (this.variant) {
            case BLUE_AERCLOUD -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WIND_CHARGE_BURST.value(), 0.28f, 1.38f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WOOL_STEP, 0.28f, 1.15f);
                }
            }
            case AETHER_ALTAR -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.42f, 1.28f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.BEACON_ACTIVATE, 0.24f, 1.45f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.30f, 1.05f);
                }
            }
            case CHEST_MIMIC -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.EVOKER_FANGS_ATTACK, 0.34f, 1.22f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, 0.32f, 0.90f);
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
            case BLUE_AERCLOUD -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.CLOUD : AERCLOUD_MIST_DUST,
                    x, y, z,
                    nx * 0.018 + (random.nextDouble() - 0.5) * 0.014,
                    ny * 0.018 + 0.016,
                    nz * 0.018 + (random.nextDouble() - 0.5) * 0.014
            );
            case AETHER_ALTAR -> SableCompat.addParticle(
                    level,
                    pressed ? ParticleTypes.END_ROD : ALTAR_GOLD_DUST,
                    x, y, z,
                    nx * 0.02 + (random.nextDouble() - 0.5) * 0.016,
                    ny * 0.02 + 0.02,
                    nz * 0.02 + (random.nextDouble() - 0.5) * 0.016
            );
            case CHEST_MIMIC -> {
                if (pressed) {
                    SableCompat.addParticle(
                            level,
                            MIMIC_SPARK_DUST,
                            x, y, z,
                            nx * 0.014,
                            ny * 0.014 + 0.012,
                            nz * 0.014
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
            case BLUE_AERCLOUD -> {
                spawnBurst(level, ParticleTypes.CLOUD, x, y, z, 8, 0.22, 0.16, 0.22, 0.04);
                spawnBurst(level, AERCLOUD_MIST_DUST, x, y, z, 10, 0.20, 0.14, 0.20, 0.025);
            }
            case AETHER_ALTAR -> {
                spawnBurst(level, ParticleTypes.END_ROD, x, y, z, 10, 0.22, 0.20, 0.22, 0.045);
                spawnBurst(level, ParticleTypes.ENCHANT, x, y, z, 12, 0.26, 0.22, 0.26, 0.08);
                spawnBurst(level, ALTAR_GOLD_DUST, x, y, z, 8, 0.18, 0.16, 0.18, 0.03);
            }
            case CHEST_MIMIC -> {
                spawnBurst(level, ParticleTypes.CRIT, x, y, z, 6, 0.18, 0.14, 0.18, 0.05);
                spawnBurst(level, MIMIC_SPARK_DUST, x, y, z, 8, 0.16, 0.14, 0.16, 0.025);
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
