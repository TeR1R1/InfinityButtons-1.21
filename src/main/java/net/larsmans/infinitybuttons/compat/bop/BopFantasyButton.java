package net.larsmans.infinitybuttons.compat.bop;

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
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
*///?}
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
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
import org.jetbrains.annotations.Nullable;
//? if <1.21.4 {
import org.joml.Vector3f;
//?}

import java.util.List;
import java.util.Objects;

public class BopFantasyButton extends AbstractSmallButton implements HoverTextBlock, EntityBlock {

    public enum Variant {
        GLOWSHROOM(
                "glowshroom_button",
                MapColor.COLOR_CYAN,
                SoundType.SHROOMLIGHT,
                false,
                true,
                false,
                30,
                6,
                14,
                false
        ),
        ROSE_QUARTZ(
                "rose_quartz_button",
                MapColor.COLOR_PINK,
                SoundType.AMETHYST,
                true,
                false,
                true,
                20,
                4,
                12,
                true
        ),
        FLESH(
                "flesh_button",
                MapColor.CRIMSON_NYLIUM,
                SoundType.SLIME_BLOCK,
                false,
                false,
                false,
                50,
                2,
                8,
                false
        ),
        BRIMSTONE_FUMAROLE(
                "brimstone_fumarole_button",
                MapColor.TERRACOTTA_YELLOW,
                SoundType.BASALT,
                true,
                false,
                false,
                15,
                5,
                15,
                false
        );

        private final String blockId;
        private final MapColor mapColor;
        private final SoundType soundType;
        private final boolean requiresTool;
        private final boolean projectile;
        private final boolean toggleable;
        private final int pressTicks;
        private final int restingLight;
        private final int pressedLight;
        private final boolean translucent;

        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                boolean projectile,
                boolean toggleable,
                int pressTicks,
                int restingLight,
                int pressedLight,
                boolean translucent
        ) {
            this.blockId = blockId;
            this.mapColor = mapColor;
            this.soundType = soundType;
            this.requiresTool = requiresTool;
            this.projectile = projectile;
            this.toggleable = toggleable;
            this.pressTicks = pressTicks;
            this.restingLight = restingLight;
            this.pressedLight = pressedLight;
            this.translucent = translucent;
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

        public boolean toggleable() {
            return this.toggleable;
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

        public boolean translucent() {
            return this.translucent;
        }
    }

    static final DustParticleOptions GLOWSHROOM_CYAN_DUST = createDustParticle(0x52F2E8, 0.72f);
    static final DustParticleOptions GLOWSHROOM_BRIGHT_DUST = createDustParticle(0x88FFF6, 0.9f);
    static final DustParticleOptions ROSE_QUARTZ_DUST = createDustParticle(0xF57AB8, 0.85f);
    static final DustParticleOptions ROSE_QUARTZ_PEARL_DUST = createDustParticle(0xFFD6EC, 0.62f);
    static final DustParticleOptions FLESH_BLOOD_DUST = createDustParticle(0xA61C34, 0.9f);
    static final DustParticleOptions FLESH_DEEP_DUST = createDustParticle(0x6E1022, 0.72f);
    static final DustParticleOptions BRIMSTONE_SULFUR_DUST = createDustParticle(0xE8C84A, 0.78f);

    private final Variant variant;

    public BopFantasyButton(Properties properties, Variant variant) {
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

    public boolean isToggleable() {
        return this.variant.toggleable();
    }

    public boolean isProjectileActivatable() {
        return this.variant.projectile();
    }

    public boolean isTranslucent() {
        return this.variant.translucent();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BopFantasyBlockEntity(pos, state);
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
        if (blockEntityType == BopBlockEntities.FANTASY_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<BopFantasyBlockEntity>) BopFantasyBlockEntity::clientTick;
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
        return simpleCodec(p -> new BopFantasyButton(p, this.variant));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (this.variant.toggleable()) {
            boolean nowPressed = !state.getValue(PRESSED);
            if (nowPressed) {
                this.powerOn(state, level, pos);
            } else {
                this.powerOff(state, level, pos);
            }
            this.playClickSound(player, level, pos, nowPressed);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state, this, this.getFeedbackProfile(state), nowPressed, false);
            if (level.isClientSide) {
                this.spawnAdditionalInteractionParticles(level, pos, state, nowPressed);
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
        if (!this.variant.toggleable()) {
            level.scheduleTick(pos, this, this.getPressTicks());
        }
    }

    public void powerOff(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return switch (this.variant) {
            case GLOWSHROOM -> pressed ? SoundEvents.SHROOMLIGHT_PLACE : SoundEvents.SHROOMLIGHT_STEP;
            case ROSE_QUARTZ -> pressed ? SoundEvents.AMETHYST_CLUSTER_HIT : SoundEvents.AMETHYST_BLOCK_CHIME;
            case FLESH -> pressed ? SoundEvents.SLIME_SQUISH : SoundEvents.HONEY_BLOCK_SLIDE;
            case BRIMSTONE_FUMAROLE -> pressed ? SoundEvents.BLAZE_SHOOT : SoundEvents.FIRE_EXTINGUISH;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case GLOWSHROOM -> MaterialFeedbackType.CRYSTAL;
            case ROSE_QUARTZ -> MaterialFeedbackType.CRYSTAL;
            case FLESH -> MaterialFeedbackType.WATER;
            case BRIMSTONE_FUMAROLE -> MaterialFeedbackType.FLAME;
        };
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        float primaryVolume = switch (this.variant) {
            case GLOWSHROOM -> 0.55f;
            case ROSE_QUARTZ -> 0.6f;
            case FLESH -> 0.52f;
            case BRIMSTONE_FUMAROLE -> pressed ? 0.34f : 0.42f;
        };
        float primaryPitch = switch (this.variant) {
            case GLOWSHROOM -> pressed ? 1.15f : 0.85f;
            case ROSE_QUARTZ -> pressed ? 1.25f : 0.85f;
            case FLESH -> pressed ? 0.75f : 0.55f;
            case BRIMSTONE_FUMAROLE -> pressed ? 1.35f : 1.08f;
        };
        level.playSound(player, pos, this.getClickSound(pressed), SoundSource.BLOCKS, primaryVolume, primaryPitch);

        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        switch (this.variant) {
            case GLOWSHROOM -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.34f, 1.38f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AZALEA_LEAVES_STEP, 0.35f, 1.25f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_STEP, 0.22f, 0.95f);
                }
            }
            case ROSE_QUARTZ -> {
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.45f, pressed ? 1.18f : 0.78f);
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.36f, 1.52f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_BREAK, 0.25f, 1.15f);
                }
            }
            case FLESH -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 0.48f, 0.72f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.HONEY_BLOCK_SLIDE, 0.32f, 0.65f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.SLIME_SQUISH_SMALL, 0.35f, 0.68f);
                }
            }
            case BRIMSTONE_FUMAROLE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.LAVA_POP, 0.48f, 0.92f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.FIRE_EXTINGUISH, 0.24f, 1.45f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.BASALT_STEP, 0.35f, 0.82f);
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
        int chance = pressed ? 2 : 4;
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
            case GLOWSHROOM -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.GLOW : ParticleTypes.SPORE_BLOSSOM_AIR,
                        x, y, z,
                        nx * 0.02 + (random.nextDouble() - 0.5) * 0.02,
                        ny * 0.02 + 0.018 + random.nextDouble() * 0.015,
                        nz * 0.02 + (random.nextDouble() - 0.5) * 0.02
                );
                if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(
                            level,
                            pressed ? GLOWSHROOM_BRIGHT_DUST : GLOWSHROOM_CYAN_DUST,
                            x, y, z,
                            nx * 0.012, ny * 0.012 + 0.01, nz * 0.012
                    );
                }
            }
            case ROSE_QUARTZ -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.END_ROD : ROSE_QUARTZ_DUST,
                        x, y, z,
                        nx * 0.018 + (random.nextDouble() - 0.5) * 0.014,
                        ny * 0.018 + 0.012 + random.nextDouble() * 0.012,
                        nz * 0.018 + (random.nextDouble() - 0.5) * 0.014
                );
                if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ROSE_QUARTZ_PEARL_DUST, x, y, z, nx * 0.01, ny * 0.01, nz * 0.01);
                }
            }
            case FLESH -> {
                SableCompat.addParticle(
                        level,
                        pressed && random.nextBoolean() ? ParticleTypes.BUBBLE_POP : FLESH_BLOOD_DUST,
                        x, y, z,
                        nx * 0.012,
                        ny * 0.012 + (pressed ? 0.018 : -0.01),
                        nz * 0.012
                );
                if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, FLESH_DEEP_DUST, x, y, z, nx * 0.008, -0.012, nz * 0.008);
                }
            }
            case BRIMSTONE_FUMAROLE -> {
                SableCompat.addParticle(
                        level,
                        ParticleTypes.SMOKE,
                        x, y, z,
                        nx * 0.028 + (random.nextDouble() - 0.5) * 0.014,
                        ny * 0.028 + 0.025 + random.nextDouble() * 0.016,
                        nz * 0.028 + (random.nextDouble() - 0.5) * 0.014
                );
                if (pressed || random.nextInt(3) == 0) {
                    SableCompat.addParticle(
                            level,
                            pressed ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME,
                            x, y, z,
                            nx * 0.02 + (random.nextDouble() - 0.5) * 0.01,
                            ny * 0.02 + 0.016,
                            nz * 0.02 + (random.nextDouble() - 0.5) * 0.01
                    );
                }
                if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, BRIMSTONE_SULFUR_DUST, x, y, z, nx * 0.015, ny * 0.015 + 0.01, nz * 0.015);
                }
            }
        }
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        if (pressed) {
            this.spawnActivationBurst(state, level, pos);
        } else if (this.variant.toggleable()) {
            this.spawnDeactivationShimmer(state, level, pos);
        }
    }

    private void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos);
        double[] normal = outwardNormal(state);
        double x = coords[0] + normal[0] * 0.04;
        double y = coords[1] + normal[1] * 0.04;
        double z = coords[2] + normal[2] * 0.04;

        switch (this.variant) {
            case GLOWSHROOM -> {
                spawnBurst(level, ParticleTypes.GLOW, x, y, z, 12, 0.22, 0.18, 0.22, 0.045);
                spawnBurst(level, ParticleTypes.SPORE_BLOSSOM_AIR, x, y, z, 8, 0.26, 0.22, 0.26, 0.025);
                spawnBurst(level, GLOWSHROOM_BRIGHT_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.03);
            }
            case ROSE_QUARTZ -> {
                spawnBurst(level, ParticleTypes.END_ROD, x, y, z, 10, 0.20, 0.20, 0.20, 0.055);
                spawnBurst(level, ROSE_QUARTZ_DUST, x, y, z, 12, 0.24, 0.20, 0.24, 0.025);
                spawnBurst(level, ROSE_QUARTZ_PEARL_DUST, x, y, z, 8, 0.18, 0.16, 0.18, 0.03);
            }
            case FLESH -> {
                spawnBurst(level, FLESH_BLOOD_DUST, x, y, z, 12, 0.22, 0.18, 0.22, 0.035);
                spawnBurst(level, FLESH_DEEP_DUST, x, y, z, 8, 0.20, 0.15, 0.20, 0.025);
                spawnBurst(level, ParticleTypes.CRIMSON_SPORE, x, y, z, 7, 0.24, 0.18, 0.24, 0.022);
                spawnBurst(level, ParticleTypes.BUBBLE_POP, x, y, z, 6, 0.16, 0.14, 0.16, 0.035);
            }
            case BRIMSTONE_FUMAROLE -> {
                spawnBurst(level, ParticleTypes.FLAME, x, y, z, 10, 0.18, 0.15, 0.18, 0.05);
                spawnBurst(level, ParticleTypes.SMALL_FLAME, x, y, z, 8, 0.20, 0.16, 0.20, 0.04);
                spawnBurst(level, ParticleTypes.LARGE_SMOKE, x, y, z, 6, 0.16, 0.20, 0.16, 0.035);
                spawnBurst(level, ParticleTypes.LAVA, x, y, z, 4, 0.12, 0.12, 0.12, 0.025);
                spawnBurst(level, BRIMSTONE_SULFUR_DUST, x, y, z, 8, 0.20, 0.16, 0.20, 0.03);
            }
        }
    }

    private void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos);
        spawnBurst(level, ROSE_QUARTZ_PEARL_DUST, coords[0], coords[1], coords[2], 7, 0.18, 0.16, 0.18, 0.02);
        spawnBurst(level, ROSE_QUARTZ_DUST, coords[0], coords[1], coords[2], 5, 0.16, 0.14, 0.16, 0.015);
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
            case FLOOR -> y = pos.getY() + 0.18;
            case CEILING -> y = pos.getY() + 0.82;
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
        double jitterA = (random.nextDouble() - 0.5) * 0.45;
        double jitterB = (random.nextDouble() - 0.5) * 0.45;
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
