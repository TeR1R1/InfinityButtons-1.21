package net.larsmans.infinitybuttons.compat.friendsandfoes;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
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
 * Animated oxidized lightning rod buttons for Friends&amp;Foes compatibility.
 * Mirrors copper oxidation timing (exposed, weathered, oxidized), resolves
 * Friends&amp;Foes Copper Golem audio with vanilla fallbacks, and projects
 * electric spark / oxidation scrape particles through {@link SableCompat}.
 */
public class CopperRodButton extends AbstractAnimatedCompatButton {

    public enum Variant {
        EXPOSED(
                "exposed_lightning_rod_button",
                MapColor.TERRACOTTA_LIGHT_GRAY,
                30,
                0.0f,
                1.08f,
                0.14f,
                0.22f,
                0.26f,
                4
        ),
        WEATHERED(
                "weathered_lightning_rod_button",
                MapColor.WARPED_NYLIUM,
                45,
                0.45f,
                0.94f,
                0.10f,
                0.15f,
                0.18f,
                3
        ),
        OXIDIZED(
                "oxidized_lightning_rod_button",
                MapColor.WARPED_NYLIUM,
                60,
                0.85f,
                0.82f,
                0.06f,
                0.09f,
                0.12f,
                2
        );

        private final String blockId;
        private final MapColor mapColor;
        private final int pressTicks;
        private final float oxidationDrag;
        private final float basePitch;
        private final float idleFrequency;
        private final float idleAmplitude;
        private final float idleGlow;
        private final int pressedLight;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                MapColor mapColor,
                int pressTicks,
                float oxidationDrag,
                float basePitch,
                float idleFrequency,
                float idleAmplitude,
                float idleGlow,
                int pressedLight
        ) {
            this.blockId = blockId;
            this.mapColor = mapColor;
            this.pressTicks = pressTicks;
            this.oxidationDrag = oxidationDrag;
            this.basePitch = basePitch;
            this.idleFrequency = idleFrequency;
            this.idleAmplitude = idleAmplitude;
            this.idleGlow = idleGlow;
            this.pressedLight = pressedLight;
        }

        public String blockId() {
            return this.blockId;
        }

        public MapColor mapColor() {
            return this.mapColor;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public float oxidationDrag() {
            return this.oxidationDrag;
        }

        public float basePitch() {
            return this.basePitch;
        }

        public float idleFrequency() {
            return this.idleFrequency;
        }

        public float idleAmplitude() {
            return this.idleAmplitude;
        }

        public float idleGlow() {
            return this.idleGlow;
        }

        public int pressedLight() {
            return this.pressedLight;
        }

        public String tooltipKey() {
            return "infinitybuttons.tooltip." + this.blockId;
        }
    }

    private static final VoxelShape FLOOR_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 6.0, 12.0);
    private static final VoxelShape FLOOR_PRESSED_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0);
    private static final VoxelShape CEILING_SHAPE = Block.box(4.0, 10.0, 4.0, 12.0, 16.0, 12.0);
    private static final VoxelShape CEILING_PRESSED_SHAPE = Block.box(4.0, 12.0, 4.0, 12.0, 16.0, 12.0);
    private static final VoxelShape NORTH_SHAPE = Block.box(4.0, 4.0, 10.0, 12.0, 12.0, 16.0);
    private static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(4.0, 4.0, 12.0, 12.0, 12.0, 16.0);
    private static final VoxelShape SOUTH_SHAPE = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 6.0);
    private static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 4.0);
    private static final VoxelShape WEST_SHAPE = Block.box(10.0, 4.0, 4.0, 16.0, 12.0, 12.0);
    private static final VoxelShape WEST_PRESSED_SHAPE = Block.box(12.0, 4.0, 4.0, 16.0, 12.0, 12.0);
    private static final VoxelShape EAST_SHAPE = Block.box(0.0, 4.0, 4.0, 6.0, 12.0, 12.0);
    private static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0.0, 4.0, 4.0, 4.0, 12.0, 12.0);

    private final Variant variant;

    public CopperRodButton(Variant variant) {
        this(variant, createVariantProperties(variant));
    }

    public CopperRodButton(Variant variant, BlockBehaviour.Properties properties) {
        super(false, true, properties);
        this.variant = Objects.requireNonNull(variant, "variant");
    }

    public static BlockBehaviour.Properties createVariantProperties(Variant variant) {
        Objects.requireNonNull(variant, "variant");
        return createAnimatedProperties(
                variant.blockId(),
                variant.mapColor(),
                SoundType.COPPER,
                true,
                state -> state.hasProperty(PRESSED) && state.getValue(PRESSED) ? variant.pressedLight() : 0
        );
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new CopperRodButton(this.variant, props));
    }

    @Override
    protected BlockEntityType<? extends AbstractAnimatedCompatBlockEntity> getAnimatedBlockEntityType() {
        return FriendsAndFoesBlockEntities.COPPER_ROD_BUTTON.get();
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CopperRodBlockEntity(pos, state);
    }

    @Override
    protected String getTooltipKey() {
        return this.variant.tooltipKey();
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed
                ? FriendsAndFoesSoundHelper.copperGolemSpinSound()
                : FriendsAndFoesSoundHelper.copperGolemOxidationSound();
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        SoundEvent primary = this.getClickSound(pressed);
        float pitch = pressed ? this.variant.basePitch() : Math.max(0.55f, this.variant.basePitch() - 0.14f);
        ButtonFeedbackHelper.playClickSound(player, level, pos, this.getMaterialFeedbackType(), primary, pitch, pressed);
        if (pressed && ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            SoundEvent secondary = this.variant == Variant.EXPOSED
                    ? FriendsAndFoesSoundHelper.copperGolemRepairSound()
                    : FriendsAndFoesSoundHelper.copperGolemOxidationSound();
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, secondary, 0.35f, pitch + 0.12f, 0.08f);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean pressed = state.getValue(PRESSED);
        AttachFace face = state.getValue(FACE);
        Direction facing = state.getValue(FACING);
        return switch (face) {
            case FLOOR -> pressed ? FLOOR_PRESSED_SHAPE : FLOOR_SHAPE;
            case CEILING -> pressed ? CEILING_PRESSED_SHAPE : CEILING_SHAPE;
            case WALL -> switch (facing) {
                case EAST -> pressed ? EAST_PRESSED_SHAPE : EAST_SHAPE;
                case WEST -> pressed ? WEST_PRESSED_SHAPE : WEST_SHAPE;
                case SOUTH -> pressed ? SOUTH_PRESSED_SHAPE : SOUTH_SHAPE;
                default -> pressed ? NORTH_PRESSED_SHAPE : NORTH_SHAPE;
            };
        };
    }

    @Override
    protected void spawnActivationBurst(BlockState state, Level level, BlockPos pos) {
        RandomSource random = level.getRandom();
        Direction outward = getConnectedDirection(state);
        int sparkCount = ButtonFeedbackHelper.resolveScaledParticleCount(this.variant == Variant.EXPOSED ? 5 : 3);
        for (int i = 0; i < sparkCount; i++) {
            double x = pos.getX() + 0.5 + outward.getStepX() * 0.25 + (random.nextDouble() - 0.5) * 0.35;
            double y = pos.getY() + 0.5 + outward.getStepY() * 0.25 + (random.nextDouble() - 0.5) * 0.35;
            double z = pos.getZ() + 0.5 + outward.getStepZ() * 0.25 + (random.nextDouble() - 0.5) * 0.35;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.ELECTRIC_SPARK,
                    x,
                    y,
                    z,
                    outward.getStepX() * 0.05 + (random.nextDouble() - 0.5) * 0.06,
                    outward.getStepY() * 0.05 + (random.nextDouble() - 0.5) * 0.06,
                    outward.getStepZ() * 0.05 + (random.nextDouble() - 0.5) * 0.06
            );
        }
        if (this.variant != Variant.EXPOSED) {
            int scrapeCount = ButtonFeedbackHelper.resolveScaledParticleCount(2);
            for (int i = 0; i < scrapeCount; i++) {
                double x = pos.getX() + 0.5 + outward.getStepX() * 0.2 + (random.nextDouble() - 0.5) * 0.3;
                double y = pos.getY() + 0.5 + outward.getStepY() * 0.2 + (random.nextDouble() - 0.5) * 0.3;
                double z = pos.getZ() + 0.5 + outward.getStepZ() * 0.2 + (random.nextDouble() - 0.5) * 0.3;
                SableCompat.addParticle(
                        level,
                        ParticleTypes.SCRAPE,
                        x,
                        y,
                        z,
                        0.0,
                        0.02,
                        0.0
                );
            }
        }
    }
}
