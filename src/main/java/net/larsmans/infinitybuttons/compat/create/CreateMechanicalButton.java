package net.larsmans.infinitybuttons.compat.create;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Create-themed mechanical interactive button with distinct kinetic silhouettes,
 * client-ticked {@link CreateMechanicalBlockEntity} nonlinear animations,
 * multi-layered pneumatic/mechanical particles, and layered Create sound effects
 * with tuned vanilla fallbacks.
 */
public class CreateMechanicalButton extends AbstractButton implements HoverTextBlock, EntityBlock {

    public static final MapCodec<CreateMechanicalButton> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            StringRepresentable.fromEnum(MechanismStyle::values).fieldOf("style").forGetter(CreateMechanicalButton::getStyle)
    ).apply(instance, CreateMechanicalButton::new));

    // Shared flanged mounting plate shapes for all attach faces
    private static final VoxelShape BASE_FLOOR = Block.box(3, 0, 3, 13, 2, 13);
    private static final VoxelShape BASE_CEILING = Block.box(3, 14, 3, 13, 16, 13);
    private static final VoxelShape BASE_NORTH = Block.box(3, 3, 14, 13, 13, 16);
    private static final VoxelShape BASE_SOUTH = Block.box(3, 3, 0, 13, 13, 2);
    private static final VoxelShape BASE_EAST = Block.box(0, 3, 3, 2, 13, 13);
    private static final VoxelShape BASE_WEST = Block.box(14, 3, 3, 16, 13, 13);

    // Unpressed raised hub / handwheel / gauge silhouette
    private static final VoxelShape FLOOR_SHAPE = Shapes.or(BASE_FLOOR, Block.box(4, 2, 4, 12, 6, 12));
    private static final VoxelShape FLOOR_PRESSED_SHAPE = Shapes.or(BASE_FLOOR, Block.box(4, 2, 4, 12, 4.5, 12));
    private static final VoxelShape CEILING_SHAPE = Shapes.or(BASE_CEILING, Block.box(4, 10, 4, 12, 14, 12));
    private static final VoxelShape CEILING_PRESSED_SHAPE = Shapes.or(BASE_CEILING, Block.box(4, 11.5, 4, 12, 14, 12));
    private static final VoxelShape NORTH_SHAPE = Shapes.or(BASE_NORTH, Block.box(4, 4, 10, 12, 12, 14));
    private static final VoxelShape NORTH_PRESSED_SHAPE = Shapes.or(BASE_NORTH, Block.box(4, 4, 11.5, 12, 12, 14));
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(BASE_SOUTH, Block.box(4, 4, 2, 12, 12, 6));
    private static final VoxelShape SOUTH_PRESSED_SHAPE = Shapes.or(BASE_SOUTH, Block.box(4, 4, 2, 12, 12, 4.5));
    private static final VoxelShape EAST_SHAPE = Shapes.or(BASE_EAST, Block.box(2, 4, 4, 6, 12, 12));
    private static final VoxelShape EAST_PRESSED_SHAPE = Shapes.or(BASE_EAST, Block.box(2, 4, 4, 4.5, 12, 12));
    private static final VoxelShape WEST_SHAPE = Shapes.or(BASE_WEST, Block.box(10, 4, 4, 14, 12, 12));
    private static final VoxelShape WEST_PRESSED_SHAPE = Shapes.or(BASE_WEST, Block.box(11.5, 4, 4, 14, 12, 12));

    private final MechanismStyle style;

    public CreateMechanicalButton(Properties properties, MechanismStyle style) {
        super(style.isProjectileActivatable(), properties);
        this.style = style;
    }

    @Override
    public MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreateMechanicalBlockEntity(pos, state);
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
        return blockEntityType == CreateBlockEntities.MECHANICAL_BUTTON.get()
                ? (lvl, pos, blockState, be) -> CreateMechanicalBlockEntity.clientTick(
                        lvl, pos, blockState, (CreateMechanicalBlockEntity) be
                )
                : null;
    }

    public MechanismStyle getStyle() {
        return this.style;
    }

    @Override
    public int getPressTicks() {
        return this.style.getPressTicks();
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACE), state.getValue(FACING), state.getValue(PRESSED));
    }

    public static VoxelShape shapeFor(AttachFace face, Direction direction, boolean pressed) {
        return switch (face) {
            case FLOOR -> pressed ? FLOOR_PRESSED_SHAPE : FLOOR_SHAPE;
            case CEILING -> pressed ? CEILING_PRESSED_SHAPE : CEILING_SHAPE;
            case WALL -> switch (direction) {
                case EAST -> pressed ? EAST_PRESSED_SHAPE : EAST_SHAPE;
                case WEST -> pressed ? WEST_PRESSED_SHAPE : WEST_SHAPE;
                case SOUTH -> pressed ? SOUTH_PRESSED_SHAPE : SOUTH_SHAPE;
                default -> pressed ? NORTH_PRESSED_SHAPE : NORTH_SHAPE;
            };
        };
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel) {
            spawnMechanicalParticles(state, level, pos, true);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(PRESSED)) {
            return;
        }
        if (this.projectile) {
            super.tick(state, level, pos, random);
            BlockState afterState = level.getBlockState(pos);
            if (afterState.is(this) && !afterState.getValue(PRESSED)) {
                spawnMechanicalParticles(afterState, level, pos, false);
            }
            return;
        }
        level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        this.playClickSound(null, level, pos, false);
        spawnMechanicalParticles(state, level, pos, false);
        level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
    }

    /**
     * Client-side rising edge callback ({@code pressed: false -> true}) from {@link CreateMechanicalBlockEntity}.
     * Dispatches crisp velocity-vector mechanical bursts along the attach face normal and tangent.
     */
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction outward = getConnectedDirection(state);
        spawnLayeredClientBurst(this.style, outward, level, pos, true);
    }

    /**
     * Client-side per-tick callback while {@code PRESSED == true} for phased steam venting,
     * wheel winding resistance clicks, and subtle kinetic shimmer.
     */
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        RandomSource random = level.getRandom();
        Direction outward = getConnectedDirection(state);

        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            if (this.style == MechanismStyle.BRASS_VALVE && activeTick == 4) {
                SoundEvent ratchet = resolveCreateSound("controller_click", SoundEvents.TRIPWIRE_CLICK_ON);
                playLocalSound(level, pos, ratchet, 0.24f,
                        ButtonFeedbackHelper.computeRandomizedPitch(1.36f, 0.05f, random));
            } else if (this.style == MechanismStyle.COPPER_PRESSURE_VALVE && activeTick == 5) {
                SoundEvent hiss = resolveCreateSound("steam", SoundEvents.LAVA_EXTINGUISH);
                playLocalSound(level, pos, hiss, 0.16f,
                        ButtonFeedbackHelper.computeRandomizedPitch(1.58f, 0.06f, random));
            }
        }

        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }

        switch (this.style) {
            case BRASS_VALVE -> {
                if (activeTick <= 10 && activeTick % 3 == 0) {
                    spawnTangentialRingParticle(outward, level, pos, ParticleTypes.ELECTRIC_SPARK, 0.025, random);
                } else if (activeTick % 7 == 0) {
                    spawnDirectionalClientParticle(outward, level, pos, DustParticleOptions.REDSTONE, 0.015, 0.14, random);
                }
            }
            case COPPER_PRESSURE_VALVE -> {
                if (activeTick % 3 == 0) {
                    spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.CLOUD, 0.045, 0.10, random);
                }
                if (activeTick % 5 == 0) {
                    spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.SMOKE, 0.028, 0.12, random);
                }
            }
            case ANDESITE_MECHANICAL -> {
                if (activeTick <= 6 && activeTick % 2 == 0) {
                    spawnTangentialRingParticle(outward, level, pos, ParticleTypes.CRIT, 0.03, random);
                } else if (activeTick % 6 == 0) {
                    spawnDirectionalClientParticle(outward, level, pos, DustParticleOptions.REDSTONE, 0.018, 0.12, random);
                }
            }
        }
    }

    /**
     * Client-side falling edge callback ({@code pressed: true -> false}) for depressurization jets
     * and mechanical rebound sparks.
     */
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        Direction outward = getConnectedDirection(state);
        spawnLayeredClientBurst(this.style, outward, level, pos, false);
    }

    /**
     * Client-side post-release afterglow ticks for lingering steam wisps and cooling sparks.
     */
    protected void onClientAfterglowTick(Level level, BlockPos pos, BlockState state, int remainingTicks) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        RandomSource random = level.getRandom();
        Direction outward = getConnectedDirection(state);

        if (this.style == MechanismStyle.COPPER_PRESSURE_VALVE) {
            if (remainingTicks % 3 == 0) {
                double jetSpeed = 0.02 + (remainingTicks / 14.0) * 0.04;
                spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.CLOUD, jetSpeed, 0.11, random);
            }
            if (remainingTicks % 4 == 0) {
                spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.SMOKE, 0.022, 0.12, random);
            }
        } else if (this.style == MechanismStyle.BRASS_VALVE && remainingTicks == 8) {
            spawnTangentialRingParticle(outward, level, pos, ParticleTypes.WAX_OFF, 0.018, random);
        } else if (this.style == MechanismStyle.ANDESITE_MECHANICAL && remainingTicks == 10) {
            spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.SMOKE, 0.015, 0.10, random);
        }
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        RandomSource random = level.getRandom();
        boolean enhanced = ButtonFeedbackHelper.shouldPlayEnhancedSounds(level);
        SoundEvent primary = getClickSound(pressed);
        float primaryVolume = this.style.getSoundVolume(pressed);
        float basePitch = this.style.getSoundPitch(pressed);
        float primaryPitch = enhanced
                ? ButtonFeedbackHelper.computeRandomizedPitch(basePitch, 0.05f, random)
                : basePitch;
        level.playSound(pressed ? player : null, pos, primary, SoundSource.BLOCKS, primaryVolume, primaryPitch);

        if (enhanced) {
            SoundEvent accent = resolveCreateSound(
                    this.style.getAccentCreateSoundPath(pressed),
                    this.style.getAccentFallbackSound(pressed)
            );
            float accentVolume = this.style.getAccentVolume(pressed);
            float accentPitch = ButtonFeedbackHelper.computeRandomizedPitch(
                    this.style.getAccentPitch(pressed), 0.06f, random
            );
            level.playSound(pressed ? player : null, pos, accent, SoundSource.BLOCKS, accentVolume, accentPitch);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return resolveCreateSound(this.style.getCreateSoundPath(pressed), this.style.getFallbackSound(pressed));
    }

    private static void playLocalSound(Level level, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        SableCompat.playLocalSound(
                level,
                pos,
                sound,
                SoundSource.BLOCKS,
                volume,
                pitch,
                false
        );
    }

    /**
     * Resolves a Create sound event by registry ID if Create is installed and registered it,
     * otherwise returns a tuned vanilla mechanical sound fallback without touching Create classes.
     */
    public static SoundEvent resolveCreateSound(String createSoundPath, SoundEvent fallback) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateCompat.CREATE_MOD_ID, createSoundPath);
        if (BuiltInRegistries.SOUND_EVENT.containsKey(id)) {
            //? if >=1.21.4 {
            /*SoundEvent found = BuiltInRegistries.SOUND_EVENT.getValue(id);
            *///?} else {
            SoundEvent found = BuiltInRegistries.SOUND_EVENT.get(id);
            //?}
            if (found != null) {
                return found;
            }
        }
        return fallback;
    }

    public void spawnMechanicalParticles(BlockState state, Level level, BlockPos pos, boolean pressed) {
        spawnMechanicalParticlesForStyle(this.style, getConnectedDirection(state), level, pos, pressed);
    }

    public static void spawnMechanicalParticlesForStyle(
            MechanismStyle style,
            Direction outward,
            Level level,
            BlockPos pos,
            boolean pressed
    ) {
        Vec3 origin = particleOrigin(pos, outward);
        if (level instanceof ServerLevel serverLevel) {
            switch (style) {
                case BRASS_VALVE -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z,
                            pressed ? 3 : 2, 0.12, 0.12, 0.12, 0.02);
                    SableCompat.sendParticles(serverLevel, DustParticleOptions.REDSTONE, origin.x, origin.y, origin.z,
                            pressed ? 3 : 2, 0.10, 0.10, 0.10, 0.01);
                }
                case COPPER_PRESSURE_VALVE -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CLOUD, origin.x, origin.y, origin.z,
                            pressed ? 2 : 5, 0.08, 0.08, 0.08, pressed ? 0.02 : 0.045);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, origin.x, origin.y, origin.z,
                            pressed ? 2 : 3, 0.08, 0.08, 0.08, 0.02);
                }
                case ANDESITE_MECHANICAL -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CRIT, origin.x, origin.y, origin.z,
                            pressed ? 3 : 2, 0.10, 0.10, 0.10, 0.03);
                    SableCompat.sendParticles(serverLevel, DustParticleOptions.REDSTONE, origin.x, origin.y, origin.z,
                            pressed ? 2 : 1, 0.10, 0.10, 0.10, 0.01);
                }
            }
        } else if (ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            spawnLayeredClientBurst(style, outward, level, pos, pressed);
        }
    }

    private static void spawnLayeredClientBurst(
            MechanismStyle style,
            Direction outward,
            Level level,
            BlockPos pos,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        switch (style) {
            case BRASS_VALVE -> {
                int sparks = pressed ? 5 : 4;
                for (int i = 0; i < sparks; i++) {
                    spawnTangentialRingParticle(outward, level, pos, ParticleTypes.ELECTRIC_SPARK, 0.038, random);
                }
                spawnTangentialRingParticle(outward, level, pos,
                        pressed ? ParticleTypes.WAX_ON : ParticleTypes.WAX_OFF, 0.024, random);
                for (int i = 0; i < (pressed ? 3 : 2); i++) {
                    spawnDirectionalClientParticle(outward, level, pos, DustParticleOptions.REDSTONE, 0.022, 0.15, random);
                }
            }
            case COPPER_PRESSURE_VALVE -> {
                int clouds = pressed ? 3 : 7;
                double cloudSpeed = pressed ? 0.042 : 0.082;
                for (int i = 0; i < clouds; i++) {
                    spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.CLOUD, cloudSpeed, 0.11, random);
                }
                int smokes = pressed ? 2 : 4;
                for (int i = 0; i < smokes; i++) {
                    spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.SMOKE, 0.035, 0.12, random);
                }
                spawnDirectionalClientParticle(outward, level, pos,
                        pressed ? ParticleTypes.WAX_ON : ParticleTypes.ELECTRIC_SPARK, 0.03, 0.14, random);
            }
            case ANDESITE_MECHANICAL -> {
                int crits = pressed ? 5 : 3;
                for (int i = 0; i < crits; i++) {
                    spawnTangentialRingParticle(outward, level, pos, ParticleTypes.CRIT, 0.045, random);
                }
                for (int i = 0; i < (pressed ? 3 : 2); i++) {
                    spawnDirectionalClientParticle(outward, level, pos, DustParticleOptions.REDSTONE, 0.028, 0.13, random);
                }
                spawnDirectionalClientParticle(outward, level, pos, ParticleTypes.ELECTRIC_SPARK, 0.03, 0.10, random);
            }
        }
    }

    private static void spawnDirectionalClientParticle(
            Direction outward,
            Level level,
            BlockPos pos,
            ParticleOptions particle,
            double speed,
            double spread,
            RandomSource random
    ) {
        Vec3 origin = particleOrigin(pos, outward);
        double ox = (random.nextDouble() - 0.5) * spread * 2.0;
        double oy = (random.nextDouble() - 0.5) * spread * 2.0;
        double oz = (random.nextDouble() - 0.5) * spread * 2.0;
        double jitterX = (random.nextDouble() - 0.5) * 0.015;
        double jitterY = (random.nextDouble() - 0.5) * 0.015;
        double jitterZ = (random.nextDouble() - 0.5) * 0.015;
        SableCompat.addParticle(
                level,
                particle,
                origin.x + ox,
                origin.y + oy,
                origin.z + oz,
                outward.getStepX() * speed + jitterX,
                outward.getStepY() * speed + jitterY,
                outward.getStepZ() * speed + jitterZ
        );
    }

    /**
     * Spawns a particle around a circular rim perpendicular to {@code outward} with a tangential
     * swirl velocity vector, conveying rotational torque and ratchet resistance.
     */
    private static void spawnTangentialRingParticle(
            Direction outward,
            Level level,
            BlockPos pos,
            ParticleOptions particle,
            double tangentialSpeed,
            RandomSource random
    ) {
        Vec3 origin = particleOrigin(pos, outward);
        double angle = random.nextDouble() * Math.PI * 2.0;
        double radius = 0.18 + random.nextDouble() * 0.08;
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        double rx;
        double ry;
        double rz;
        double tx;
        double ty;
        double tz;
        switch (outward.getAxis()) {
            case Y -> {
                rx = cos * radius;
                ry = 0.0;
                rz = sin * radius;
                tx = -sin * tangentialSpeed;
                ty = outward.getStepY() * tangentialSpeed * 0.65;
                tz = cos * tangentialSpeed;
            }
            case Z -> {
                rx = cos * radius;
                ry = sin * radius;
                rz = 0.0;
                tx = -sin * tangentialSpeed;
                ty = cos * tangentialSpeed;
                tz = outward.getStepZ() * tangentialSpeed * 0.65;
            }
            default -> {
                rx = 0.0;
                ry = cos * radius;
                rz = sin * radius;
                tx = outward.getStepX() * tangentialSpeed * 0.65;
                ty = -sin * tangentialSpeed;
                tz = cos * tangentialSpeed;
            }
        }
        SableCompat.addParticle(level, particle, origin.x + rx, origin.y + ry, origin.z + rz, tx, ty, tz);
    }

    public static Vec3 particleOrigin(BlockPos pos, Direction outward) {
        return new Vec3(
                pos.getX() + 0.5 - outward.getStepX() * 0.22,
                pos.getY() + 0.5 - outward.getStepY() * 0.22,
                pos.getZ() + 0.5 - outward.getStepZ() * 0.22
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, this.style.getTooltipKey());
        }
    }

    public enum MechanismStyle implements StringRepresentable {
        BRASS_VALVE(
                "brass_valve",
                "brass_valve_button",
                60,
                false,
                "cranking",
                "wrench_rotate",
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                0.55f,
                0.45f,
                1.12f,
                0.92f,
                "wrench_rotate",
                "crafter_click",
                SoundEvents.LEVER_CLICK,
                SoundEvents.COPPER_BULB_TURN_OFF,
                0.30f,
                0.28f,
                1.42f,
                1.24f
        ),
        COPPER_PRESSURE_VALVE(
                "copper_pressure_valve",
                "copper_pressure_valve_button",
                40,
                false,
                "chiff",
                "steam",
                SoundEvents.PISTON_EXTEND,
                SoundEvents.FIRE_EXTINGUISH,
                0.52f,
                0.44f,
                1.28f,
                1.32f,
                "crafter_click",
                "controller_click",
                SoundEvents.COPPER_TRAPDOOR_OPEN,
                SoundEvents.COPPER_TRAPDOOR_CLOSE,
                0.34f,
                0.36f,
                1.15f,
                1.22f
        ),
        ANDESITE_MECHANICAL(
                "andesite_mechanical",
                "andesite_mechanical_button",
                20,
                true,
                "controller_click",
                "crafter_click",
                SoundEvents.COPPER_BULB_TURN_ON,
                SoundEvents.COPPER_BULB_TURN_OFF,
                0.50f,
                0.45f,
                1.14f,
                0.94f,
                "cranking",
                "wrench_rotate",
                SoundEvents.DISPENSER_DISPENSE,
                SoundEvents.LEVER_CLICK,
                0.28f,
                0.24f,
                1.48f,
                1.32f
        );

        private final String serializedName;
        private final String tooltipKey;
        private final int pressTicks;
        private final boolean projectileActivatable;
        private final String pressCreateSound;
        private final String releaseCreateSound;
        private final SoundEvent pressFallbackSound;
        private final SoundEvent releaseFallbackSound;
        private final float pressVolume;
        private final float releaseVolume;
        private final float pressPitch;
        private final float releasePitch;
        private final String pressAccentCreateSound;
        private final String releaseAccentCreateSound;
        private final SoundEvent pressAccentFallbackSound;
        private final SoundEvent releaseAccentFallbackSound;
        private final float pressAccentVolume;
        private final float releaseAccentVolume;
        private final float pressAccentPitch;
        private final float releaseAccentPitch;

        @SuppressWarnings("checkstyle:ParameterNumber")
        MechanismStyle(
                String serializedName,
                String tooltipKey,
                int pressTicks,
                boolean projectileActivatable,
                String pressCreateSound,
                String releaseCreateSound,
                SoundEvent pressFallbackSound,
                SoundEvent releaseFallbackSound,
                float pressVolume,
                float releaseVolume,
                float pressPitch,
                float releasePitch,
                String pressAccentCreateSound,
                String releaseAccentCreateSound,
                SoundEvent pressAccentFallbackSound,
                SoundEvent releaseAccentFallbackSound,
                float pressAccentVolume,
                float releaseAccentVolume,
                float pressAccentPitch,
                float releaseAccentPitch
        ) {
            this.serializedName = serializedName;
            this.tooltipKey = tooltipKey;
            this.pressTicks = pressTicks;
            this.projectileActivatable = projectileActivatable;
            this.pressCreateSound = pressCreateSound;
            this.releaseCreateSound = releaseCreateSound;
            this.pressFallbackSound = pressFallbackSound;
            this.releaseFallbackSound = releaseFallbackSound;
            this.pressVolume = pressVolume;
            this.releaseVolume = releaseVolume;
            this.pressPitch = pressPitch;
            this.releasePitch = releasePitch;
            this.pressAccentCreateSound = pressAccentCreateSound;
            this.releaseAccentCreateSound = releaseAccentCreateSound;
            this.pressAccentFallbackSound = pressAccentFallbackSound;
            this.releaseAccentFallbackSound = releaseAccentFallbackSound;
            this.pressAccentVolume = pressAccentVolume;
            this.releaseAccentVolume = releaseAccentVolume;
            this.pressAccentPitch = pressAccentPitch;
            this.releaseAccentPitch = releaseAccentPitch;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }

        public String getTooltipKey() {
            return this.tooltipKey;
        }

        public int getPressTicks() {
            return this.pressTicks;
        }

        public boolean isProjectileActivatable() {
            return this.projectileActivatable;
        }

        public String getCreateSoundPath(boolean pressed) {
            return pressed ? this.pressCreateSound : this.releaseCreateSound;
        }

        public SoundEvent getFallbackSound(boolean pressed) {
            return pressed ? this.pressFallbackSound : this.releaseFallbackSound;
        }

        public float getSoundVolume(boolean pressed) {
            return pressed ? this.pressVolume : this.releaseVolume;
        }

        public float getSoundPitch(boolean pressed) {
            return pressed ? this.pressPitch : this.releasePitch;
        }

        public String getAccentCreateSoundPath(boolean pressed) {
            return pressed ? this.pressAccentCreateSound : this.releaseAccentCreateSound;
        }

        public SoundEvent getAccentFallbackSound(boolean pressed) {
            return pressed ? this.pressAccentFallbackSound : this.releaseAccentFallbackSound;
        }

        public float getAccentVolume(boolean pressed) {
            return pressed ? this.pressAccentVolume : this.releaseAccentVolume;
        }

        public float getAccentPitch(boolean pressed) {
            return pressed ? this.pressAccentPitch : this.releaseAccentPitch;
        }
    }
}
