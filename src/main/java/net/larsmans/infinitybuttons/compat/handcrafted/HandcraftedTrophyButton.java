package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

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
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.22;
        double cy = pos.getY() + 0.55;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.22;
        switch (this.style) {
            case BEAR -> {
                spawnTrophyHalo(level, ParticleTypes.CRIT, pos, facing, 0.24, 6, 0.02);
                level.sendParticles(ParticleTypes.CLOUD, cx, cy + 0.05, cz, 3, 0.12, 0.1, 0.12, 0.012);
            }
            case BLAZE -> {
                spawnTrophyHalo(level, ParticleTypes.FLAME, pos, facing, 0.25, 6, 0.02);
                level.sendParticles(ParticleTypes.SMALL_FLAME, cx, cy + 0.08, cz, 5, 0.14, 0.12, 0.14, 0.018);
            }
            case FOX -> {
                spawnTrophyHalo(level, ParticleTypes.ENCHANT, pos, facing, 0.25, 6, 0.04);
                level.sendParticles(ParticleTypes.ENCHANT, cx, cy, cz, 5, 0.16, 0.12, 0.16, 0.04);
            }
            case GOAT -> {
                spawnTrophyHalo(level, ParticleTypes.CLOUD, pos, facing, 0.24, 6, 0.015);
                level.sendParticles(ParticleTypes.CRIT, cx, cy, cz, 4, 0.14, 0.12, 0.14, 0.02);
            }
            case WOLF -> {
                spawnTrophyHalo(level, ParticleTypes.CRIT, pos, facing, 0.24, 6, 0.02);
                level.sendParticles(ParticleTypes.HEART, cx, cy + 0.12, cz, 2, 0.12, 0.08, 0.12, 0.01);
            }
            case WITHER_SKELETON -> {
                spawnTrophyHalo(level, ParticleTypes.SOUL_FIRE_FLAME, pos, facing, 0.24, 6, 0.018);
                level.sendParticles(ParticleTypes.SMOKE, cx, cy, cz, 6, 0.16, 0.14, 0.16, 0.015);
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
            case BLAZE -> level.sendParticles(ParticleTypes.SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.01);
            case WITHER_SKELETON -> level.sendParticles(ParticleTypes.SMOKE, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.01);
            case FOX -> level.sendParticles(ParticleTypes.ENCHANT, cx, cy, cz, 3, 0.1, 0.08, 0.1, 0.02);
            case BEAR, GOAT, WOLF -> level.sendParticles(ParticleTypes.CLOUD, cx, cy, cz, 2, 0.1, 0.08, 0.1, 0.008);
        }
    }
}
