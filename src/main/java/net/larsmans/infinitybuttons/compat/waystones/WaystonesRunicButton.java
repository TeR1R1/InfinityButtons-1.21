package net.larsmans.infinitybuttons.compat.waystones;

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

public class WaystonesRunicButton extends AbstractSmallButton implements HoverTextBlock, EntityBlock {

    public enum Variant {
        WAYSTONE(
                "waystone_runic_button",
                MapColor.STONE,
                SoundType.STONE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        DEEPSLATE_WAYSTONE(
                "deepslate_waystone_runic_button",
                MapColor.DEEPSLATE,
                SoundType.DEEPSLATE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        BLACKSTONE_WAYSTONE(
                "blackstone_waystone_runic_button",
                MapColor.COLOR_BLACK,
                SoundType.STONE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        END_STONE_WAYSTONE(
                "end_stone_waystone_runic_button",
                MapColor.SAND,
                SoundType.STONE,
                true,
                false,
                false,
                30,
                4,
                13
        ),
        WARP_PLATE_LOCK(
                "warp_plate_lock_button",
                MapColor.STONE,
                SoundType.STONE,
                true,
                false,
                true,
                20,
                4,
                12
        ),
        SHARESTONE(
                "sharestone_resonance_button",
                MapColor.COLOR_PURPLE,
                SoundType.AMETHYST,
                true,
                true,
                false,
                40,
                5,
                14
        ),
        PORTSTONE(
                "portstone_resonance_button",
                MapColor.COLOR_CYAN,
                SoundType.AMETHYST,
                true,
                true,
                false,
                40,
                5,
                14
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

        Variant(
                String blockId,
                MapColor mapColor,
                SoundType soundType,
                boolean requiresTool,
                boolean projectile,
                boolean toggleable,
                int pressTicks,
                int restingLight,
                int pressedLight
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
    }

    static final DustParticleOptions ARCANE_VIOLET_DUST = createDustParticle(0xA96BFF, 0.78f);
    static final DustParticleOptions ARCANE_BRIGHT_DUST = createDustParticle(0xDFC4FF, 0.90f);
    static final DustParticleOptions WARP_CYAN_DUST = createDustParticle(0x4EE8E0, 0.78f);
    static final DustParticleOptions SHARESTONE_AMETHYST_DUST = createDustParticle(0xC66BFF, 0.85f);
    static final DustParticleOptions PORTSTONE_AQUA_DUST = createDustParticle(0x52D8FF, 0.85f);

    private final Variant variant;

    public WaystonesRunicButton(Properties properties, Variant variant) {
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

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaystonesRunicBlockEntity(pos, state);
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
        if (blockEntityType == WaystonesBlockEntities.RUNIC_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<WaystonesRunicBlockEntity>) WaystonesRunicBlockEntity::clientTick;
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
        return simpleCodec(p -> new WaystonesRunicButton(p, this.variant));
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
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE ->
                    pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case WARP_PLATE_LOCK ->
                    pressed ? SoundEvents.LODESTONE_PLACE : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case SHARESTONE, PORTSTONE ->
                    pressed ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.AMETHYST_BLOCK_STEP;
        };
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE, WARP_PLATE_LOCK ->
                    MaterialFeedbackType.STONE;
            case SHARESTONE, PORTSTONE ->
                    MaterialFeedbackType.CRYSTAL;
        };
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        float primaryVolume = switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> 0.55f;
            case WARP_PLATE_LOCK -> pressed ? 0.50f : 0.45f;
            case SHARESTONE, PORTSTONE -> 0.60f;
        };
        float primaryPitch = switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> pressed ? 0.92f : 0.72f;
            case WARP_PLATE_LOCK -> pressed ? 1.18f : 0.82f;
            case SHARESTONE -> pressed ? 1.24f : 0.88f;
            case PORTSTONE -> pressed ? 1.32f : 0.94f;
        };
        level.playSound(player, pos, this.getClickSound(pressed), SoundSource.BLOCKS, primaryVolume, primaryPitch);

        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        switch (this.variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.PORTAL_TRIGGER, 0.22f, 1.48f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.32f, 1.18f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_STEP, 0.24f, 0.86f);
                }
            }
            case WARP_PLATE_LOCK -> {
                ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.ENDER_EYE_LAUNCH, 0.28f, pressed ? 1.35f : 0.85f);
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.36f, 1.26f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, 0.24f, 1.22f);
                }
            }
            case SHARESTONE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.42f, 1.25f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.PORTAL_AMBIENT, 0.28f, 1.42f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.26f, 0.82f);
                }
            }
            case PORTSTONE -> {
                if (pressed) {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.42f, 1.36f);
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.CHORUS_FRUIT_TELEPORT, 0.25f, 1.55f);
                } else {
                    ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.26f, 0.90f);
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
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.PORTAL : ARCANE_VIOLET_DUST,
                        x, y, z,
                        nx * 0.02 + (random.nextDouble() - 0.5) * 0.02,
                        ny * 0.02 + 0.014,
                        nz * 0.02 + (random.nextDouble() - 0.5) * 0.02
                );
            }
            case WARP_PLATE_LOCK -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.ENCHANT : WARP_CYAN_DUST,
                        x, y + (pressed ? 0.1 : 0.0), z,
                        nx * 0.018, ny * 0.018 + 0.012, nz * 0.018
                );
            }
            case SHARESTONE -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.ENCHANT : SHARESTONE_AMETHYST_DUST,
                        x, y + (pressed ? 0.12 : 0.0), z,
                        nx * 0.02, ny * 0.02 + 0.014, nz * 0.02
                );
            }
            case PORTSTONE -> {
                SableCompat.addParticle(
                        level,
                        pressed ? ParticleTypes.REVERSE_PORTAL : PORTSTONE_AQUA_DUST,
                        x, y, z,
                        nx * 0.02, ny * 0.02 + 0.014, nz * 0.02
                );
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
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                spawnBurst(level, ParticleTypes.PORTAL, x, y, z, 14, 0.22, 0.18, 0.22, 0.05);
                spawnBurst(level, ARCANE_BRIGHT_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.025);
            }
            case WARP_PLATE_LOCK -> {
                spawnBurst(level, ParticleTypes.ENCHANT, x, y + 0.12, z, 12, 0.22, 0.18, 0.22, 0.06);
                spawnBurst(level, WARP_CYAN_DUST, x, y, z, 10, 0.20, 0.16, 0.20, 0.025);
            }
            case SHARESTONE -> {
                spawnBurst(level, ParticleTypes.ENCHANT, x, y + 0.14, z, 16, 0.24, 0.20, 0.24, 0.08);
                spawnBurst(level, SHARESTONE_AMETHYST_DUST, x, y, z, 12, 0.22, 0.18, 0.22, 0.03);
            }
            case PORTSTONE -> {
                spawnBurst(level, ParticleTypes.REVERSE_PORTAL, x, y, z, 14, 0.22, 0.18, 0.22, 0.045);
                spawnBurst(level, PORTSTONE_AQUA_DUST, x, y, z, 12, 0.22, 0.18, 0.22, 0.03);
            }
        }
    }

    private void spawnDeactivationShimmer(BlockState state, Level level, BlockPos pos) {
        double[] coords = surfaceCenter(state, pos);
        spawnBurst(level, WARP_CYAN_DUST, coords[0], coords[1], coords[2], 8, 0.18, 0.16, 0.18, 0.02);
        spawnBurst(level, ARCANE_VIOLET_DUST, coords[0], coords[1], coords[2], 5, 0.16, 0.14, 0.16, 0.015);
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
