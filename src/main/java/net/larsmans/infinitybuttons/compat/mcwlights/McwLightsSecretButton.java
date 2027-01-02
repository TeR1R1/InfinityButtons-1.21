package net.larsmans.infinitybuttons.compat.mcwlights;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class McwLightsSecretButton extends AbstractSecretButton {

    private static final VoxelShape WHITE_LAMP_SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape CEILING_LIGHT_SHAPE = Block.box(2.0, 12.0, 2.0, 14.0, 16.0, 14.0);
    private static final VoxelShape LAVA_LAMP_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 15.0, 11.0);
    private static final VoxelShape BELL_LANTERN_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0);
    private static final VoxelShape FESTIVE_LANTERN_SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 13.0, 12.0);
    private static final VoxelShape FRAMED_TORCH_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 14.0, 11.0);
    private static final VoxelShape GOLDEN_CANDLE_HOLDER_SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 11.0, 11.0);

    public enum Variant {
        WHITE_LAMP(
                "mcwlights_white_lamp_secret_button",
                "white_lamp",
                WHITE_LAMP_SHAPE,
                30,
                0,
                15,
                false,
                ButtonFeedbackProfiles.LAMP,
                Blocks.REDSTONE_LAMP
        ),
        CEILING_LIGHT(
                "mcwlights_ceiling_light_secret_button",
                "white_ceiling_light",
                CEILING_LIGHT_SHAPE,
                30,
                0,
                15,
                false,
                ButtonFeedbackProfiles.LAMP,
                Blocks.REDSTONE_LAMP
        ),
        LAVA_LAMP(
                "mcwlights_lava_lamp_button",
                "lava_lamp",
                LAVA_LAMP_SHAPE,
                30,
                7,
                14,
                false,
                ButtonFeedbackProfiles.LAMP,
                Blocks.GLOWSTONE
        ),
        BELL_LANTERN(
                "mcwlights_bell_lantern_button",
                "bell_lantern",
                BELL_LANTERN_SHAPE,
                25,
                8,
                15,
                false,
                ButtonFeedbackProfiles.LAMP,
                Blocks.LANTERN
        ),
        FESTIVE_LANTERN(
                "mcwlights_festive_lantern_button",
                "festive_lantern",
                FESTIVE_LANTERN_SHAPE,
                25,
                8,
                15,
                false,
                ButtonFeedbackProfiles.LAMP,
                Blocks.LANTERN
        ),
        FRAMED_TORCH(
                "mcwlights_framed_torch_button",
                "framed_torch",
                FRAMED_TORCH_SHAPE,
                30,
                10,
                15,
                true,
                ButtonFeedbackProfiles.LAMP,
                Blocks.TORCH
        ),
        GOLDEN_CANDLE_HOLDER(
                "mcwlights_golden_candle_holder_button",
                "golden_candle_holder",
                GOLDEN_CANDLE_HOLDER_SHAPE,
                25,
                8,
                14,
                true,
                ButtonFeedbackProfiles.LAMP,
                Blocks.GOLD_BLOCK
        );

        private final String blockId;
        private final String disguiseTargetPath;
        private final VoxelShape shape;
        private final int pressTicks;
        private final int unpressedLightLevel;
        private final int pressedLightLevel;
        private final boolean torchIgnitePressSound;
        private final ButtonFeedbackProfile feedbackProfile;
        private final Block fallbackDustBlock;

        @SuppressWarnings("checkstyle:ParameterNumber")
        Variant(
                String blockId,
                String disguiseTargetPath,
                VoxelShape shape,
                int pressTicks,
                int unpressedLightLevel,
                int pressedLightLevel,
                boolean torchIgnitePressSound,
                ButtonFeedbackProfile feedbackProfile,
                Block fallbackDustBlock
        ) {
            this.blockId = blockId;
            this.disguiseTargetPath = disguiseTargetPath;
            this.shape = shape;
            this.pressTicks = pressTicks;
            this.unpressedLightLevel = unpressedLightLevel;
            this.pressedLightLevel = pressedLightLevel;
            this.torchIgnitePressSound = torchIgnitePressSound;
            this.feedbackProfile = feedbackProfile;
            this.fallbackDustBlock = fallbackDustBlock;
        }

        public String blockId() {
            return this.blockId;
        }

        public String disguiseTargetPath() {
            return this.disguiseTargetPath;
        }

        public VoxelShape shape() {
            return this.shape;
        }

        public int pressTicks() {
            return this.pressTicks;
        }

        public int unpressedLightLevel() {
            return this.unpressedLightLevel;
        }

        public int pressedLightLevel() {
            return this.pressedLightLevel;
        }

        public int lightLevel(boolean pressed) {
            return pressed ? this.pressedLightLevel : this.unpressedLightLevel;
        }

        public boolean usesTorchIgnitePressSound() {
            return this.torchIgnitePressSound;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }

        public Block fallbackDustBlock() {
            return this.fallbackDustBlock;
        }
    }

    private final Variant variant;

    public McwLightsSecretButton(Properties properties, Variant variant, Supplier<Block> jadeBlockSupplier) {
        super(
                properties,
                variant.shape(),
                variant.shape(),
                variant.shape(),
                variant.shape(),
                variant.shape(),
                jadeBlockSupplier,
                variant.feedbackProfile()
        );
        this.variant = variant;
    }

    public Variant getVariant() {
        return this.variant;
    }

    @Override
    protected boolean isClickableFace(BlockState state, Direction hitFace) {
        return true;
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new McwLightsSecretButton(
                props,
                this.variant,
                McwLightsBlocks.FACTORY.lazyModBlock(this.variant.disguiseTargetPath())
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
        if (pressed && this.variant.usesTorchIgnitePressSound()) {
            return McwLightsSoundHelper.resolve(
                    McwLightsSoundHelper.SOUND_TORCH_ON,
                    SoundEvents.FLINTANDSTEEL_USE
            );
        }
        return McwLightsSoundHelper.resolve(
                McwLightsSoundHelper.SOUND_LIGHT_SWITCH,
                pressed ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF
        );
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!level.isClientSide) {
            return;
        }
        ParticleOptions particle = this.variant.usesTorchIgnitePressSound()
                ? (pressed ? ParticleTypes.FLAME : ParticleTypes.SMOKE)
                : (pressed ? ParticleTypes.GLOW : ParticleTypes.ELECTRIC_SPARK);
        double anchorY = this.variant == Variant.CEILING_LIGHT ? pos.getY() + 0.72 : pos.getY() + 0.65;
        ButtonFeedbackHelper.spawnParticleBurst(
                level,
                particle,
                pos.getX() + 0.5,
                anchorY,
                pos.getZ() + 0.5,
                pressed ? 4 : 2,
                0.2,
                0.15,
                0.2,
                0.02,
                ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
        );
    }
}
