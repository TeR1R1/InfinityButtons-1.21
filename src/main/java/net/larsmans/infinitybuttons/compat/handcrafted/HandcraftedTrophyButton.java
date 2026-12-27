package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class HandcraftedTrophyButton extends TrophyButton {

    public enum Style implements StringRepresentable {
        BEAR("bear", MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_BEAR),
        BLAZE("blaze", MaterialFeedbackType.FLAME, ButtonFeedbackProfiles.TROPHY_BLAZE),
        FOX("fox", MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_FOX),
        GOAT("goat", MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_GOAT),
        WOLF("wolf", MaterialFeedbackType.WOOD, ButtonFeedbackProfiles.TROPHY_WOLF),
        WITHER_SKELETON("wither_skeleton", MaterialFeedbackType.STONE, ButtonFeedbackProfiles.TROPHY_WITHER_SKELETON);

        public static final StringRepresentable.EnumCodec<Style> CODEC = StringRepresentable.fromEnum(Style::values);
        private final String serializedName;
        private final MaterialFeedbackType materialFeedbackType;
        private final ButtonFeedbackProfile feedbackProfile;

        Style(String serializedName, MaterialFeedbackType materialFeedbackType, ButtonFeedbackProfile feedbackProfile) {
            this.serializedName = serializedName;
            this.materialFeedbackType = materialFeedbackType;
            this.feedbackProfile = feedbackProfile;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }

        public MaterialFeedbackType materialFeedbackType() {
            return this.materialFeedbackType;
        }

        public ButtonFeedbackProfile feedbackProfile() {
            return this.feedbackProfile;
        }
    }

    public static final MapCodec<HandcraftedTrophyButton> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Style.CODEC.optionalFieldOf("style", Style.BEAR).forGetter(HandcraftedTrophyButton::getStyle)
    ).apply(instance, HandcraftedTrophyButton::new));

    private final Style style;

    public HandcraftedTrophyButton(Properties properties) {
        this(properties, Style.BEAR);
    }

    public HandcraftedTrophyButton(Properties properties, Style style) {
        super(
                properties,
                Objects.requireNonNull(style, "style").materialFeedbackType(),
                style.feedbackProfile()
        );
        this.style = style;
    }

    public Style getStyle() {
        return this.style;
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        if (!pressed) {
            return switch (this.style) {
                case BLAZE -> SoundEvents.FIRE_EXTINGUISH;
                case WITHER_SKELETON -> SoundEvents.BONE_BLOCK_STEP;
                case BEAR, FOX, GOAT, WOLF -> SoundEvents.WOOD_STEP;
            };
        }
        return switch (this.style) {
            case BEAR -> SoundEvents.POLAR_BEAR_AMBIENT;
            case BLAZE -> SoundEvents.BLAZE_BURN;
            case FOX -> SoundEvents.FOX_AMBIENT;
            case GOAT -> SoundEvents.GOAT_AMBIENT;
            //? if >=1.21.5 {
            /*case WOLF -> SoundEvents.WOLF_SHAKE;
            *///?} else {
            case WOLF -> SoundEvents.WOLF_AMBIENT;
            //?}
            case WITHER_SKELETON -> SoundEvents.WITHER_SKELETON_AMBIENT;
        };
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        if (!pressed) {
            return 0.18f;
        }
        return this.style == Style.BLAZE ? 0.25f : 0.2f;
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        if (!pressed) {
            return this.style == Style.BLAZE ? 1.4f : 0.9f;
        }
        return switch (this.style) {
            case BEAR -> 0.9f;
            case BLAZE -> 1.25f;
            case FOX -> 1.2f;
            case GOAT -> 1.1f;
            case WOLF -> 1.15f;
            case WITHER_SKELETON -> 0.85f;
        };
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.22;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.22;
        switch (this.style) {
            case BEAR -> {
                spawnTrophyHalo(level, ParticleTypes.CRIT, pos, facing, 0.24, 6, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.CLOUD, cx, cy + 0.05, cz, 3, 0.12, 0.1, 0.12, 0.012);
            }
            case BLAZE -> {
                spawnTrophyHalo(level, ParticleTypes.FLAME, pos, facing, 0.25, 6, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.SMALL_FLAME, cx, cy + 0.08, cz, 5, 0.14, 0.12, 0.14, 0.018);
            }
            case FOX -> {
                spawnTrophyHalo(level, ParticleTypes.ENCHANT, pos, facing, 0.25, 6, 0.04);
                SableCompat.sendParticles(level, ParticleTypes.ENCHANT, cx, cy, cz, 5, 0.16, 0.12, 0.16, 0.04);
            }
            case GOAT -> {
                spawnTrophyHalo(level, ParticleTypes.CLOUD, pos, facing, 0.24, 6, 0.015);
                SableCompat.sendParticles(level, ParticleTypes.CRIT, cx, cy, cz, 4, 0.14, 0.12, 0.14, 0.02);
            }
            case WOLF -> {
                spawnTrophyHalo(level, ParticleTypes.CRIT, pos, facing, 0.24, 6, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.HEART, cx, cy + 0.12, cz, 2, 0.12, 0.08, 0.12, 0.01);
            }
            case WITHER_SKELETON -> {
                spawnTrophyHalo(level, ParticleTypes.SOUL_FIRE_FLAME, pos, facing, 0.24, 6, 0.018);
                SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.015);
            }
        }
    }

    @Override
    protected void spawnReleaseParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.18;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.18;
        switch (this.style) {
            case BLAZE -> SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.01);
            case WITHER_SKELETON -> SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.01);
            case FOX -> SableCompat.sendParticles(level, ParticleTypes.ENCHANT, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.02);
            case BEAR, GOAT, WOLF -> SableCompat.sendParticles(level, ParticleTypes.CLOUD, cx, cy, cz, 2, 0.1, 0.08, 0.1, 0.008);
        }
    }
}
