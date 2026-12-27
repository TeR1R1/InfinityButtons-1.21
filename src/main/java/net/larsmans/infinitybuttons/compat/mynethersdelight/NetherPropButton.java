package net.larsmans.infinitybuttons.compat.mynethersdelight;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class NetherPropButton extends DecorativePropButton {

    public enum Style implements StringRepresentable {
        BLAZIER(
                "blazier",
                Block.box(1, 0, 1, 15, 2, 15),
                Block.box(0, 0, 1, 16, 16, 15),
                20,
                PropRenderLayer.CUTOUT
        ),
        POTTED_BULLET_PEPPER(
                "potted_bullet_pepper",
                Block.box(5, 0, 5, 11, 6, 11),
                Block.box(5, 0, 5, 11, 5.5, 11),
                15,
                PropRenderLayer.CUTOUT
        );

        public static final StringRepresentable.EnumCodec<Style> CODEC = StringRepresentable.fromEnum(Style::values);

        private final String serializedName;
        private final VoxelShape idleShape;
        private final VoxelShape pressedShape;
        private final int pressTicks;
        private final PropRenderLayer renderLayer;

        Style(String serializedName, VoxelShape idleShape, VoxelShape pressedShape, int pressTicks, PropRenderLayer renderLayer) {
            this.serializedName = serializedName;
            this.idleShape = idleShape;
            this.pressedShape = pressedShape;
            this.pressTicks = pressTicks;
            this.renderLayer = renderLayer;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }

        public VoxelShape getIdleShape() {
            return this.idleShape;
        }

        public VoxelShape getPressedShape() {
            return this.pressedShape;
        }

        public int getPressTicks() {
            return this.pressTicks;
        }

        public PropRenderLayer getRenderLayer() {
            return this.renderLayer;
        }
    }

    public static final MapCodec<NetherPropButton> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Style.CODEC.fieldOf("style").forGetter(NetherPropButton::getStyle)
    ).apply(instance, NetherPropButton::new));

    private final Style style;

    public NetherPropButton(Properties properties, Style style) {
        super(properties, style.idleShape, style.pressedShape, style.pressTicks, style.renderLayer);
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
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    public net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType getMaterialFeedbackType() {
        return net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType.FLAME;
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return switch (this.style) {
            case BLAZIER -> pressed ? SoundEvents.FIRECHARGE_USE : SoundEvents.FIRE_EXTINGUISH;
            case POTTED_BULLET_PEPPER -> pressed ? SoundEvents.DECORATED_POT_HIT : SoundEvents.DECORATED_POT_STEP;
        };
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return switch (this.style) {
            case BLAZIER -> pressed ? 0.35f : 0.22f;
            case POTTED_BULLET_PEPPER -> pressed ? 0.45f : 0.25f;
        };
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return switch (this.style) {
            case BLAZIER -> pressed ? 1.15f : 1.4f;
            case POTTED_BULLET_PEPPER -> pressed ? 1.2f : 1.05f;
        };
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + (this.style == Style.BLAZIER ? 0.45 : 0.5);
        double cz = pos.getZ() + 0.5;
        switch (this.style) {
            case BLAZIER -> {
                spawnPropRing(level, ParticleTypes.FLAME, cx, pos.getY() + 0.25, cz, 0.34, 8, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.FLAME, cx, cy, cz, 8, 0.2, 0.18, 0.2, 0.03);
                SableCompat.sendParticles(level, ParticleTypes.LAVA, cx, cy + 0.12, cz, 3, 0.14, 0.12, 0.14, 0.02);
                SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy + 0.24, cz, 5, 0.16, 0.14, 0.16, 0.015);
            }
            case POTTED_BULLET_PEPPER -> {
                spawnPropRing(level, ParticleTypes.SMALL_FLAME, cx, pos.getY() + 0.42, cz, 0.2, 6, 0.015);
                SableCompat.sendParticles(level, ParticleTypes.SMALL_FLAME, cx, cy, cz, 4, 0.12, 0.12, 0.12, 0.015);
                SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, cy + 0.08, cz, 4, 0.12, 0.1, 0.12, 0.01);
            }
        }
    }

    @Override
    protected void spawnReleaseParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        switch (this.style) {
            case BLAZIER -> {
                SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.55, cz, 6, 0.16, 0.14, 0.16, 0.018);
                SableCompat.sendParticles(level, ParticleTypes.SMALL_FLAME, cx, pos.getY() + 0.35, cz, 3, 0.12, 0.08, 0.12, 0.01);
            }
            case POTTED_BULLET_PEPPER -> SableCompat.sendParticles(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.52, cz, 3, 0.08, 0.08, 0.08, 0.01);
        }
    }
}
