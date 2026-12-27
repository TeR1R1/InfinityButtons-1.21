package net.larsmans.infinitybuttons.compat.chipped;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
//? if >=1.21.4 {
/*import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Interactive Chipped crafting workbench button with BlockEntity-driven smooth
 * nonlinear easing animations, thematic craft particles routed through {@link SableCompat},
 * and layered dynamic sound combos gated by {@link ButtonFeedbackHelper#shouldPlayEnhancedSounds}.
 */
public class ChippedWorkbenchButton extends AbstractHorizontalButton implements EntityBlock, AttachedButtonBlock {

    private static final VoxelShape FULL_BLOCK_SHAPE = Shapes.block();
    private static final VoxelShape PRESSED_WORKBENCH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 15.5, 16.0);

    public static final MapCodec<ChippedWorkbenchButton> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    propertiesCodec(),
                    StringRepresentable.fromEnum(WorkbenchType::values)
                            .fieldOf("workbench")
                            .forGetter(ChippedWorkbenchButton::getWorkbenchType)
            ).apply(instance, ChippedWorkbenchButton::new)
    );

    public enum WorkbenchType implements StringRepresentable {
        ALCHEMY_BENCH(
                "alchemy_bench",
                30,
                MaterialFeedbackType.WOOD,
                SoundEvents.BREWING_STAND_BREW,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.BOTTLE_FILL,
                SoundEvents.GLASS_STEP,
                0.56f,
                0.34f,
                1.18f,
                0.92f,
                1.32f,
                1.08f
        ),
        BOTANIST_WORKBENCH(
                "botanist_workbench",
                24,
                MaterialFeedbackType.WOOD,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.GRASS_PLACE,
                SoundEvents.AZALEA_LEAVES_STEP,
                0.58f,
                0.36f,
                1.14f,
                0.90f,
                1.26f,
                1.02f
        ),
        CARPENTERS_TABLE(
                "carpenters_table",
                24,
                MaterialFeedbackType.WOOD,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.UI_STONECUTTER_TAKE_RESULT,
                SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
                0.60f,
                0.34f,
                1.10f,
                0.88f,
                1.22f,
                0.98f
        ),
        GLASSBLOWER(
                "glassblower",
                30,
                MaterialFeedbackType.FLAME,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.FIRE_EXTINGUISH,
                SoundEvents.GLASS_PLACE,
                0.62f,
                0.32f,
                1.12f,
                0.90f,
                1.44f,
                1.20f
        ),
        LOOM_TABLE(
                "loom_table",
                24,
                MaterialFeedbackType.WOOD,
                SoundEvents.UI_LOOM_TAKE_RESULT,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.UI_LOOM_SELECT_PATTERN,
                SoundEvents.WOOL_STEP,
                0.58f,
                0.36f,
                1.16f,
                0.92f,
                1.28f,
                1.04f
        ),
        MASON_TABLE(
                "mason_table",
                30,
                MaterialFeedbackType.STONE,
                SoundEvents.UI_STONECUTTER_TAKE_RESULT,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.UI_STONECUTTER_SELECT_RECIPE,
                SoundEvents.STONE_PLACE,
                0.62f,
                0.36f,
                1.08f,
                0.86f,
                1.18f,
                0.94f
        ),
        TINKERING_TABLE(
                "tinkering_table",
                25,
                MaterialFeedbackType.METAL,
                SoundEvents.SMITHING_TABLE_USE,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundEvents.LEVER_CLICK,
                SoundEvents.COPPER_STEP,
                0.60f,
                0.38f,
                1.16f,
                0.92f,
                1.36f,
                1.10f
        );

        private final String serializedName;
        private final int pressTicks;
        private final MaterialFeedbackType materialFeedbackType;
        private final SoundEvent primaryPressSound;
        private final SoundEvent primaryReleaseSound;
        private final SoundEvent accentPressSound;
        private final SoundEvent accentReleaseSound;
        private final float soundVolume;
        private final float accentVolume;
        private final float pressPitch;
        private final float releasePitch;
        private final float accentPressPitch;
        private final float accentReleasePitch;

        @SuppressWarnings("checkstyle:ParameterNumber")
        WorkbenchType(
                String serializedName,
                int pressTicks,
                MaterialFeedbackType materialFeedbackType,
                SoundEvent primaryPressSound,
                SoundEvent primaryReleaseSound,
                SoundEvent accentPressSound,
                SoundEvent accentReleaseSound,
                float soundVolume,
                float accentVolume,
                float pressPitch,
                float releasePitch,
                float accentPressPitch,
                float accentReleasePitch
        ) {
            this.serializedName = serializedName;
            this.pressTicks = pressTicks;
            this.materialFeedbackType = materialFeedbackType;
            this.primaryPressSound = primaryPressSound;
            this.primaryReleaseSound = primaryReleaseSound;
            this.accentPressSound = accentPressSound;
            this.accentReleaseSound = accentReleaseSound;
            this.soundVolume = soundVolume;
            this.accentVolume = accentVolume;
            this.pressPitch = pressPitch;
            this.releasePitch = releasePitch;
            this.accentPressPitch = accentPressPitch;
            this.accentReleasePitch = accentReleasePitch;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }

        public String disguiseBlockPath() {
            return this.serializedName;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public MaterialFeedbackType materialFeedbackType() {
            return this.materialFeedbackType;
        }

        public SoundEvent primaryPressSound() {
            return this.primaryPressSound;
        }

        public SoundEvent primaryReleaseSound() {
            return this.primaryReleaseSound;
        }

        public SoundEvent accentPressSound() {
            return this.accentPressSound;
        }

        public SoundEvent accentReleaseSound() {
            return this.accentReleaseSound;
        }

        public float soundVolume() {
            return this.soundVolume;
        }

        public float accentVolume() {
            return this.accentVolume;
        }

        public float pressPitch() {
            return this.pressPitch;
        }

        public float releasePitch() {
            return this.releasePitch;
        }

        public float accentPressPitch() {
            return this.accentPressPitch;
        }

        public float accentReleasePitch() {
            return this.accentReleasePitch;
        }
    }

    private final WorkbenchType workbenchType;
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private volatile Block resolvedJadeBlock;

    public ChippedWorkbenchButton(Properties properties, WorkbenchType workbenchType) {
        this(properties, workbenchType, IBRegistrationHelpers.lazyBlockById(
                ChippedCompat.CHIPPED_MOD_ID,
                workbenchType.disguiseBlockPath()
        ));
    }

    public ChippedWorkbenchButton(
            Properties properties,
            WorkbenchType workbenchType,
            Supplier<Block> jadeBlockSupplier
    ) {
        super(
                properties,
                FULL_BLOCK_SHAPE,
                FULL_BLOCK_SHAPE,
                FULL_BLOCK_SHAPE,
                FULL_BLOCK_SHAPE,
                PRESSED_WORKBENCH_SHAPE,
                PRESSED_WORKBENCH_SHAPE,
                PRESSED_WORKBENCH_SHAPE,
                PRESSED_WORKBENCH_SHAPE
        );
        this.workbenchType = workbenchType;
        this.jadeBlockSupplier = jadeBlockSupplier;
    }

    public WorkbenchType getWorkbenchType() {
        return this.workbenchType;
    }

    @Nullable
    public Block getJadeBlock() {
        Block cached = this.resolvedJadeBlock;
        if (cached != null) {
            return cached;
        }
        if (this.jadeBlockSupplier == null) {
            return null;
        }
        Block resolved = this.jadeBlockSupplier.get();
        if (resolved != null && resolved != Blocks.AIR) {
            this.resolvedJadeBlock = resolved;
            return resolved;
        }
        return null;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChippedWorkbenchBlockEntity(pos, state);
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
        if (blockEntityType == ChippedBlockEntities.WORKBENCH_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<ChippedWorkbenchBlockEntity>) ChippedWorkbenchBlockEntity::clientTick;
            return ticker;
        }
        return null;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public int getPressTicks() {
        return this.workbenchType.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? this.workbenchType.primaryPressSound() : this.workbenchType.primaryReleaseSound();
    }

    public static SoundEvent resolveSoundEvent(String soundId, SoundEvent fallback) {
        ResourceLocation id = ResourceLocation.tryParse(soundId);
        if (id == null) {
            return fallback;
        }
        return BuiltInRegistries.SOUND_EVENT.getOptional(id).orElse(fallback);
    }

    public SoundEvent resolveAccentSound(boolean pressed) {
        return pressed ? this.workbenchType.accentPressSound() : this.workbenchType.accentReleaseSound();
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        MaterialFeedbackType materialType = this.getMaterialFeedbackType();
        float basePitch = pressed ? this.workbenchType.pressPitch() : this.workbenchType.releasePitch();
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                materialType,
                this.getClickSound(pressed),
                this.workbenchType.soundVolume(),
                basePitch,
                pressed
        );

        if (!ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            return;
        }

        RandomSource random = level.getRandom();
        float pitchJitter = materialType.profile().pitchJitter();
        SoundEvent accentSound = resolveAccentSound(pressed);
        float accentBasePitch = pressed
                ? this.workbenchType.accentPressPitch()
                : this.workbenchType.accentReleasePitch();
        float accentPitch = ButtonFeedbackHelper.computeRandomizedPitch(accentBasePitch, pitchJitter * 0.8f, random);
        level.playSound(player, pos, accentSound, SoundSource.BLOCKS,
                this.workbenchType.accentVolume(), accentPitch);
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return this.workbenchType.materialFeedbackType();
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
        this.spawnPressParticles(level, pos);
        level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    private void spawnPressParticles(Level level, BlockPos pos) {
        double cx = pos.getX() + 0.5;
        double topY = pos.getY() + 1.04;
        double cz = pos.getZ() + 0.5;
        if (level instanceof ServerLevel serverLevel) {
            switch (this.workbenchType) {
                case ALCHEMY_BENCH -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.WITCH, cx, topY, cz, 6, 0.24, 0.08, 0.24, 0.02);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, topY, cz, 4, 0.20, 0.06, 0.20, 0.015);
                }
                case BOTANIST_WORKBENCH -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.HAPPY_VILLAGER, cx, topY + 0.05, cz, 6, 0.26, 0.10, 0.26, 0.02);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.COMPOSTER, cx, topY, cz, 4, 0.22, 0.06, 0.22, 0.015);
                }
                case CARPENTERS_TABLE -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CRIT, cx, topY, cz, 6, 0.26, 0.08, 0.26, 0.025);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.POOF, cx, topY, cz, 3, 0.20, 0.04, 0.20, 0.012);
                }
                case GLASSBLOWER -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.FLAME, cx, topY, cz, 6, 0.22, 0.08, 0.22, 0.02);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, topY + 0.04, cz, 5, 0.22, 0.08, 0.22, 0.018);
                }
                case LOOM_TABLE -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.POOF, cx, topY, cz, 5, 0.24, 0.06, 0.24, 0.016);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CLOUD, cx, topY + 0.02, cz, 3, 0.20, 0.05, 0.20, 0.012);
                }
                case MASON_TABLE -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, topY, cz, 6, 0.24, 0.06, 0.24, 0.018);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CRIT, cx, topY + 0.02, cz, 4, 0.22, 0.06, 0.22, 0.022);
                }
                case TINKERING_TABLE -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.ELECTRIC_SPARK, cx, topY + 0.04, cz, 7, 0.24, 0.10, 0.24, 0.03);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CRIT, cx, topY, cz, 4, 0.20, 0.06, 0.20, 0.02);
                }
            }
        } else if (level.isClientSide && ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            RandomSource random = level.getRandom();
            for (int i = 0; i < 4; i++) {
                double angle = (Math.PI * 2.0 * i) / 4.0 + random.nextDouble() * 0.4;
                double px = cx + Math.cos(angle) * 0.22;
                double pz = cz + Math.sin(angle) * 0.22;
                double vx = Math.cos(angle) * 0.016;
                double vz = Math.sin(angle) * 0.016;
                switch (this.workbenchType) {
                    case ALCHEMY_BENCH -> SableCompat.addParticle(level, ParticleTypes.WITCH, px, topY, pz, vx, 0.028, vz);
                    case BOTANIST_WORKBENCH -> SableCompat.addParticle(level, ParticleTypes.HAPPY_VILLAGER, px, topY + 0.05, pz, 0.0, 0.026, 0.0);
                    case CARPENTERS_TABLE -> SableCompat.addParticle(level, ParticleTypes.CRIT, px, topY, pz, vx, 0.024, vz);
                    case GLASSBLOWER -> SableCompat.addParticle(level, ParticleTypes.FLAME, px, topY, pz, vx, 0.026, vz);
                    case LOOM_TABLE -> SableCompat.addParticle(level, ParticleTypes.POOF, px, topY, pz, vx, 0.020, vz);
                    case MASON_TABLE -> SableCompat.addParticle(level, ParticleTypes.SMOKE, px, topY, pz, vx, 0.022, vz);
                    case TINKERING_TABLE -> SableCompat.addParticle(level, ParticleTypes.ELECTRIC_SPARK, px, topY + 0.04, pz, vx, 0.030, vz);
                }
            }
        }
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return Direction.DOWN;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context);
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state;
    }
    //?}

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(PRESSED) && (direction == Direction.UP || state.getValue(FACING) == direction)) {
            return 15;
        }
        return 0;
    }

    @Override
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        super.updateNeighbors(state, level, pos);
        level.updateNeighborsAt(pos.below(), this);
    }
}
