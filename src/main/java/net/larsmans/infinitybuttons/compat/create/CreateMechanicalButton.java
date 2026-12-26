package net.larsmans.infinitybuttons.compat.create;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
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
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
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
 * visual press/rotation states, pneumatic/mechanical particles, and soft-compatible
 * Create sound effects with vanilla fallbacks.
 */
public class CreateMechanicalButton extends AbstractButton implements HoverTextBlock {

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

    public MechanismStyle getStyle() {
        return this.style;
    }

    @Override
    public int getPressTicks() {
        return this.style.getPressTicks();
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
        spawnMechanicalParticles(state, level, pos, true);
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

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(PRESSED)) {
            return;
        }
        if (this.style == MechanismStyle.COPPER_PRESSURE_VALVE) {
            if (random.nextInt(2) == 0) {
                spawnClientParticle(state, level, pos, ParticleTypes.CLOUD, 0.03, random);
            }
            if (random.nextInt(3) == 0) {
                spawnClientParticle(state, level, pos, ParticleTypes.SMOKE, 0.02, random);
            }
        } else if (this.style == MechanismStyle.BRASS_VALVE) {
            if (random.nextInt(3) == 0) {
                spawnClientParticle(state, level, pos, DustParticleOptions.REDSTONE, 0.015, random);
            }
        } else if (random.nextInt(3) == 0) {
            spawnClientParticle(state, level, pos, DustParticleOptions.REDSTONE, 0.02, random);
        }
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        SoundEvent sound = getClickSound(pressed);
        float volume = this.style.getSoundVolume(pressed);
        float pitch = this.style.getSoundPitch(pressed);
        level.playSound(pressed ? player : null, pos, sound, SoundSource.BLOCKS, volume, pitch);
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return resolveCreateSound(this.style.getCreateSoundPath(pressed), this.style.getFallbackSound(pressed));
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
        double vx = outward.getStepX() * (pressed ? 0.04 : 0.06);
        double vy = outward.getStepY() * (pressed ? 0.04 : 0.06);
        double vz = outward.getStepZ() * (pressed ? 0.04 : 0.06);

        if (level instanceof ServerLevel serverLevel) {
            switch (style) {
                case BRASS_VALVE -> {
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z,
                            pressed ? 4 : 3, 0.12, 0.12, 0.12, 0.02);
                    serverLevel.sendParticles(DustParticleOptions.REDSTONE, origin.x, origin.y, origin.z,
                            pressed ? 4 : 2, 0.1, 0.1, 0.1, 0.01);
                }
                case COPPER_PRESSURE_VALVE -> {
                    serverLevel.sendParticles(ParticleTypes.CLOUD, origin.x, origin.y, origin.z,
                            pressed ? 3 : 6, 0.08, 0.08, 0.08, pressed ? 0.02 : 0.04);
                    serverLevel.sendParticles(ParticleTypes.SMOKE, origin.x, origin.y, origin.z,
                            pressed ? 2 : 4, 0.08, 0.08, 0.08, 0.02);
                }
                case ANDESITE_MECHANICAL -> {
                    serverLevel.sendParticles(ParticleTypes.CRIT, origin.x, origin.y, origin.z,
                            pressed ? 4 : 2, 0.1, 0.1, 0.1, 0.03);
                    serverLevel.sendParticles(DustParticleOptions.REDSTONE, origin.x, origin.y, origin.z,
                            pressed ? 3 : 2, 0.1, 0.1, 0.1, 0.01);
                }
            }
        } else {
            RandomSource random = level.getRandom();
            ParticleOptions primary = switch (style) {
                case BRASS_VALVE -> ParticleTypes.ELECTRIC_SPARK;
                case COPPER_PRESSURE_VALVE -> ParticleTypes.CLOUD;
                case ANDESITE_MECHANICAL -> ParticleTypes.CRIT;
            };
            int count = (style == MechanismStyle.COPPER_PRESSURE_VALVE && !pressed) ? 5 : 3;
            for (int i = 0; i < count; i++) {
                double ox = (random.nextDouble() - 0.5) * 0.2;
                double oy = (random.nextDouble() - 0.5) * 0.2;
                double oz = (random.nextDouble() - 0.5) * 0.2;
                level.addParticle(primary, origin.x + ox, origin.y + oy, origin.z + oz, vx, vy, vz);
            }
        }
    }

    private static void spawnClientParticle(
            BlockState state,
            Level level,
            BlockPos pos,
            ParticleOptions particle,
            double speed,
            RandomSource random
    ) {
        Direction outward = getConnectedDirection(state);
        Vec3 origin = particleOrigin(pos, outward);
        double ox = (random.nextDouble() - 0.5) * 0.22;
        double oy = (random.nextDouble() - 0.5) * 0.22;
        double oz = (random.nextDouble() - 0.5) * 0.22;
        level.addParticle(
                particle,
                origin.x + ox,
                origin.y + oy,
                origin.z + oz,
                outward.getStepX() * speed,
                outward.getStepY() * speed,
                outward.getStepZ() * speed
        );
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
                1.15f,
                0.9f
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
                0.5f,
                0.4f,
                1.3f,
                1.35f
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
                0.5f,
                0.45f,
                1.1f,
                0.9f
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
                float releasePitch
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
    }
}
