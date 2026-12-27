package net.larsmans.infinitybuttons.compat.farmersdelight;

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
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Interactive Farmer's Delight kitchenware button with BlockEntity-driven smooth
 * nonlinear easing animations, multi-layered culinary particles (steam/embers/chop puffs),
 * and layered dynamic sound combos with graceful vanilla fallbacks.
 */
public class FarmersDelightKitchenButton extends AbstractHorizontalButton implements EntityBlock, AttachedButtonBlock {

    public static final MapCodec<FarmersDelightKitchenButton> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    propertiesCodec(),
                    StringRepresentable.fromEnum(KitchenUtensilType::values)
                            .fieldOf("utensil")
                            .forGetter(FarmersDelightKitchenButton::getUtensilType)
            ).apply(instance, FarmersDelightKitchenButton::new)
    );

    public enum KitchenUtensilType implements StringRepresentable {
        CUTTING_BOARD(
                "cutting_board",
                20,
                Block.box(1, 0, 1, 15, 2, 15),
                Block.box(1, 0, 1, 15, 3, 15),
                "farmersdelight:block.cabinet.open",
                "farmersdelight:block.cabinet.close",
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF,
                0.58f,
                0.34f,
                1.18f,
                0.92f,
                1.38f,
                1.08f
        ),
        SKILLET(
                "skillet",
                25,
                Block.box(1, 0, 1, 15, 4, 15),
                Block.box(1, 0, 1, 15, 5.5, 15),
                "farmersdelight:item.skillet.attack.weak",
                "farmersdelight:block.skillet.sizzle",
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundEvents.FIRE_EXTINGUISH,
                SoundEvents.LANTERN_PLACE,
                0.62f,
                0.32f,
                1.22f,
                0.96f,
                1.48f,
                1.28f
        ),
        COOKING_POT(
                "cooking_pot",
                30,
                Block.box(2, 0, 2, 14, 12, 14),
                Block.box(2, 0, 2, 14, 13.5, 14),
                "farmersdelight:block.cooking_pot.boil_soup",
                "farmersdelight:block.cooking_pot.boil",
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundEvents.LANTERN_HIT,
                SoundEvents.LANTERN_PLACE,
                0.66f,
                0.40f,
                1.08f,
                0.88f,
                1.42f,
                1.06f
        );

        private final String serializedName;
        private final int pressTicks;
        private final VoxelShape unpressedShape;
        private final VoxelShape pressedShape;
        private final String pressSoundId;
        private final String releaseSoundId;
        private final SoundEvent fallbackPressSound;
        private final SoundEvent fallbackReleaseSound;
        private final SoundEvent accentPressSound;
        private final SoundEvent accentReleaseSound;
        private final float soundVolume;
        private final float accentVolume;
        private final float pressPitch;
        private final float releasePitch;
        private final float accentPressPitch;
        private final float accentReleasePitch;

        @SuppressWarnings("checkstyle:ParameterNumber")
        KitchenUtensilType(
                String serializedName,
                int pressTicks,
                VoxelShape unpressedShape,
                VoxelShape pressedShape,
                String pressSoundId,
                String releaseSoundId,
                SoundEvent fallbackPressSound,
                SoundEvent fallbackReleaseSound,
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
            this.unpressedShape = unpressedShape;
            this.pressedShape = pressedShape;
            this.pressSoundId = pressSoundId;
            this.releaseSoundId = releaseSoundId;
            this.fallbackPressSound = fallbackPressSound;
            this.fallbackReleaseSound = fallbackReleaseSound;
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

        public VoxelShape unpressedShape() {
            return this.unpressedShape;
        }

        public VoxelShape pressedShape() {
            return this.pressedShape;
        }

        public String pressSoundId() {
            return this.pressSoundId;
        }

        public String releaseSoundId() {
            return this.releaseSoundId;
        }

        public SoundEvent fallbackPressSound() {
            return this.fallbackPressSound;
        }

        public SoundEvent fallbackReleaseSound() {
            return this.fallbackReleaseSound;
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

    private final KitchenUtensilType utensilType;
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private volatile Block resolvedJadeBlock;

    public FarmersDelightKitchenButton(Properties properties, KitchenUtensilType utensilType) {
        this(properties, utensilType, IBRegistrationHelpers.lazyBlockById(
                FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID,
                utensilType.disguiseBlockPath()
        ));
    }

    public FarmersDelightKitchenButton(
            Properties properties,
            KitchenUtensilType utensilType,
            Supplier<Block> jadeBlockSupplier
    ) {
        super(
                properties,
                utensilType.unpressedShape(),
                utensilType.unpressedShape(),
                utensilType.unpressedShape(),
                utensilType.unpressedShape(),
                utensilType.pressedShape(),
                utensilType.pressedShape(),
                utensilType.pressedShape(),
                utensilType.pressedShape()
        );
        this.utensilType = utensilType;
        this.jadeBlockSupplier = jadeBlockSupplier;
    }

    public KitchenUtensilType getUtensilType() {
        return this.utensilType;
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
        return new FarmersDelightKitchenBlockEntity(pos, state);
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
        if (blockEntityType == FarmersDelightBlockEntities.KITCHEN_BUTTON.get()) {
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = (BlockEntityTicker<T>)
                    (BlockEntityTicker<FarmersDelightKitchenBlockEntity>) FarmersDelightKitchenBlockEntity::clientTick;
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
        return this.utensilType.pressTicks();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return resolveSoundEvent(
                pressed ? this.utensilType.pressSoundId() : this.utensilType.releaseSoundId(),
                pressed ? this.utensilType.fallbackPressSound() : this.utensilType.fallbackReleaseSound()
        );
    }

    public static SoundEvent resolveSoundEvent(String soundId, SoundEvent fallback) {
        ResourceLocation id = ResourceLocation.tryParse(soundId);
        if (id == null) {
            return fallback;
        }
        return BuiltInRegistries.SOUND_EVENT.getOptional(id).orElse(fallback);
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        MaterialFeedbackType materialType = this.getMaterialFeedbackType();
        float basePitch = pressed ? this.utensilType.pressPitch() : this.utensilType.releasePitch();
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                materialType,
                this.getClickSound(pressed),
                this.utensilType.soundVolume(),
                basePitch,
                pressed
        );

        if (!ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            return;
        }

        RandomSource random = level.getRandom();
        float pitchJitter = materialType.profile().pitchJitter();
        SoundEvent accentSound = resolveAccentSound(pressed);
        float accentBasePitch = pressed ? this.utensilType.accentPressPitch() : this.utensilType.accentReleasePitch();
        float accentPitch = ButtonFeedbackHelper.computeRandomizedPitch(accentBasePitch, pitchJitter * 0.8f, random);
        level.playSound(player, pos, accentSound, SoundSource.BLOCKS,
                this.utensilType.accentVolume(), accentPitch);

        // Extra crisp steam hiss layer when popping open the cooking pot lid
        if (pressed && this.utensilType == KitchenUtensilType.COOKING_POT) {
            float hissPitch = ButtonFeedbackHelper.computeRandomizedPitch(1.62f, pitchJitter, random);
            level.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                    0.18f, hissPitch);
        }
    }

    public SoundEvent resolveAccentSound(boolean pressed) {
        if (pressed && this.utensilType == KitchenUtensilType.SKILLET) {
            return resolveSoundEvent("farmersdelight:block.skillet.sizzle", this.utensilType.accentPressSound());
        }
        return pressed ? this.utensilType.accentPressSound() : this.utensilType.accentReleaseSound();
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return switch (this.utensilType) {
            case CUTTING_BOARD -> MaterialFeedbackType.WOOD;
            case SKILLET -> MaterialFeedbackType.FLAME;
            case COOKING_POT -> MaterialFeedbackType.METAL;
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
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
        double cz = pos.getZ() + 0.5;
        if (level instanceof ServerLevel serverLevel) {
            switch (this.utensilType) {
                case CUTTING_BOARD -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, pos.getY() + 0.14, cz, 5, 0.24, 0.04, 0.24, 0.014);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CRIT, cx, pos.getY() + 0.18, cz, 4, 0.20, 0.06, 0.20, 0.025);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.POOF, cx, pos.getY() + 0.13, cz, 2, 0.18, 0.02, 0.18, 0.01);
                }
                case SKILLET -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMOKE, cx, pos.getY() + 0.34, cz, 8, 0.24, 0.07, 0.24, 0.02);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SMALL_FLAME, cx, pos.getY() + 0.30, cz, 5, 0.20, 0.06, 0.20, 0.018);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.POOF, cx, pos.getY() + 0.32, cz, 3, 0.16, 0.05, 0.16, 0.012);
                }
                case COOKING_POT -> {
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, pos.getY() + 0.88, cz, 5, 0.14, 0.08, 0.14, 0.028);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.CLOUD, cx, pos.getY() + 0.80, cz, 6, 0.20, 0.06, 0.20, 0.022);
                    SableCompat.sendParticles(serverLevel, ParticleTypes.SPLASH, cx, pos.getY() + 0.76, cz, 4, 0.16, 0.05, 0.16, 0.04);
                }
            }
        } else if (level.isClientSide && ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            RandomSource random = level.getRandom();
            switch (this.utensilType) {
                case CUTTING_BOARD -> {
                    for (int i = 0; i < 4; i++) {
                        double angle = (Math.PI * 2.0 * i) / 4.0 + random.nextDouble() * 0.4;
                        SableCompat.addParticle(
                                level,
                                ParticleTypes.SMOKE,
                                cx + Math.cos(angle) * 0.22,
                                pos.getY() + 0.14,
                                cz + Math.sin(angle) * 0.22,
                                Math.cos(angle) * 0.018, 0.022, Math.sin(angle) * 0.018
                        );
                    }
                }
                case SKILLET -> {
                    for (int i = 0; i < 5; i++) {
                        SableCompat.addParticle(
                                level,
                                ParticleTypes.SMOKE,
                                cx + (random.nextDouble() - 0.5) * 0.38,
                                pos.getY() + 0.32,
                                cz + (random.nextDouble() - 0.5) * 0.38,
                                (random.nextDouble() - 0.5) * 0.02, 0.036, (random.nextDouble() - 0.5) * 0.02
                        );
                    }
                    for (int i = 0; i < 2; i++) {
                        SableCompat.addParticle(
                                level,
                                ParticleTypes.SMALL_FLAME,
                                cx + (random.nextDouble() - 0.5) * 0.28,
                                pos.getY() + 0.30,
                                cz + (random.nextDouble() - 0.5) * 0.28,
                                (random.nextDouble() - 0.5) * 0.02, 0.03, (random.nextDouble() - 0.5) * 0.02
                        );
                    }
                }
                case COOKING_POT -> {
                    for (int i = 0; i < 4; i++) {
                        double angle = (Math.PI * 2.0 * i) / 4.0 + random.nextDouble() * 0.5;
                        SableCompat.addParticle(
                                level,
                                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                                cx + Math.cos(angle) * 0.14,
                                pos.getY() + 0.86,
                                cz + Math.sin(angle) * 0.14,
                                Math.cos(angle) * 0.012, 0.048, Math.sin(angle) * 0.012
                        );
                    }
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
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state != null && state.canSurvive(context.getLevel(), context.getClickedPos())) {
            return state;
        }
        return null;
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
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
