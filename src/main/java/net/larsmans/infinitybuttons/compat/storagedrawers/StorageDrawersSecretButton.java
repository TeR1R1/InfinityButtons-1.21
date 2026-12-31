package net.larsmans.infinitybuttons.compat.storagedrawers;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class StorageDrawersSecretButton extends AbstractSecretButton {
    private static final VoxelShape FULL_BLOCK = Shapes.block();

    public enum Variant {
        CONTROLLER(
                "storagedrawers_controller_secret_button",
                "controller",
                30,
                false,
                true,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.STONE_BRICKS
        ),
        CONTROLLER_IO(
                "storagedrawers_controller_io_secret_button",
                "controller_io",
                30,
                false,
                true,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.STONE_BRICKS
        ),
        COMPACTING_DRAWER(
                "storagedrawers_compacting_drawer_secret_button",
                "compacting_drawers_3",
                30,
                false,
                true,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                ButtonFeedbackProfiles.SECRET_METAL,
                Blocks.STONE_BRICKS
        ),
        OAK_FULL_DRAWERS_1(
                "storagedrawers_oak_full_drawers_1_secret_button",
                "oak_full_drawers_1",
                25,
                false,
                false,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_FULL_DRAWERS_2(
                "storagedrawers_oak_full_drawers_2_secret_button",
                "oak_full_drawers_2",
                25,
                false,
                false,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        ),
        OAK_FULL_DRAWERS_4(
                "storagedrawers_oak_full_drawers_4_secret_button",
                "oak_full_drawers_4",
                25,
                false,
                false,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                ButtonFeedbackProfiles.SECRET_WOOD,
                Blocks.OAK_PLANKS
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final int pressTicks;
        private final boolean cutout;
        private final boolean mechanical;
        private final SoundEvent pressSound;
        private final SoundEvent releaseSound;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String disguiseTargetPath,
                int pressTicks,
                boolean cutout,
                boolean mechanical,
                SoundEvent pressSound,
                SoundEvent releaseSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.pressTicks = pressTicks;
            this.cutout = cutout;
            this.mechanical = mechanical;
            this.pressSound = pressSound;
            this.releaseSound = releaseSound;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
        }

        public String blockId() {
            return this.blockId;
        }

        public String disguiseTargetPath() {
            return this.disguiseTargetPath;
        }

        public VoxelShape shapeFor(Direction facing) {
            return FULL_BLOCK;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public boolean isCutout() {
            return this.cutout;
        }

        public boolean isMechanical() {
            return this.mechanical;
        }

        public SoundEvent pressSound() {
            return this.pressSound;
        }

        public SoundEvent releaseSound() {
            return this.releaseSound;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }
    }

    private final Variant variant;

    public StorageDrawersSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(
                properties,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                FULL_BLOCK,
                jadeBlockSupplier,
                variant.feedbackProfile()
        );
        this.variant = variant;
    }

    public Variant getVariant() {
        return this.variant;
    }

    public boolean isCutout() {
        return this.variant.isCutout();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.variant.shapeFor(state.getValue(FACING));
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new StorageDrawersSecretButton(
                props,
                this.variant,
                StorageDrawersBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
        ));
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    public Block resolveDustBlock() {
        Block jade = this.getJadeBlock();
        if (jade != null && jade != Blocks.AIR) {
            return jade;
        }
        return this.variant.fallbackDustBlock();
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? this.variant.pressSound() : this.variant.releaseSound();
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        SoundEvent accent = switch (this.variant) {
            case CONTROLLER, CONTROLLER_IO ->
                    pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
            case COMPACTING_DRAWER ->
                    pressed ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT;
            case OAK_FULL_DRAWERS_1, OAK_FULL_DRAWERS_2, OAK_FULL_DRAWERS_4 ->
                    pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        };
        float basePitch = pressed ? 1.1f : 0.92f;
        float pitch = CompatSoundHelper.randomPitch(random, basePitch, 0.06f);
        ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, accent, 0.2f, pitch);
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        if (this.variant.isMechanical() && pressed) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5 + 0.52 * facing.getStepX();
            double y = pos.getY() + 0.5;
            double z = pos.getZ() + 0.5 + 0.52 * facing.getStepZ();
            ButtonFeedbackHelper.spawnParticleBurst(
                    level,
                    ParticleTypes.ELECTRIC_SPARK,
                    x,
                    y,
                    z,
                    4,
                    0.12,
                    0.12,
                    0.12,
                    0.02,
                    ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
            );
        }
    }
}
