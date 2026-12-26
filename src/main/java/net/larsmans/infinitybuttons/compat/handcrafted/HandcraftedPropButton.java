package net.larsmans.infinitybuttons.compat.handcrafted;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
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

public class HandcraftedPropButton extends DecorativePropButton {

    public enum Style implements StringRepresentable {
        BERRY_JAM_JAR(
                "berry_jam_jar",
                Block.box(4, 0, 4, 12, 8, 12),
                Block.box(4, 0, 4, 12, 7, 12),
                15,
                PropRenderLayer.TRANSLUCENT
        ),
        GOLDEN_MEDIUM_POT(
                "golden_medium_pot",
                Block.box(3, 0, 3, 13, 12, 13),
                Block.box(3, 0, 3, 13, 11, 13),
                20,
                PropRenderLayer.SOLID
        ),
        TERRACOTTA_MEDIUM_POT(
                "terracotta_medium_pot",
                Block.box(3, 0, 3, 13, 12, 13),
                Block.box(3, 0, 3, 13, 11, 13),
                15,
                PropRenderLayer.SOLID
        ),
        BLUE_GLAZED_MEDIUM_POT(
                "blue_glazed_medium_pot",
                Block.box(3, 0, 3, 13, 12, 13),
                Block.box(3, 0, 3, 13, 11, 13),
                15,
                PropRenderLayer.SOLID
        ),
        TERRACOTTA_CUP(
                "terracotta_cup",
                Block.box(5, 0, 5, 11, 6, 11),
                Block.box(5, 0, 5, 11, 5, 11),
                15,
                PropRenderLayer.SOLID
        ),
        WHITE_PLATE(
                "white_plate",
                Block.box(2, 0, 2, 14, 2, 14),
                Block.box(2, 0, 2, 14, 1, 14),
                12,
                PropRenderLayer.SOLID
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

    public static final MapCodec<HandcraftedPropButton> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            Style.CODEC.fieldOf("style").forGetter(HandcraftedPropButton::getStyle)
    ).apply(instance, HandcraftedPropButton::new));

    private final Style style;

    public HandcraftedPropButton(Properties properties, Style style) {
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
        return switch (this.style) {
            case BERRY_JAM_JAR -> pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            case GOLDEN_MEDIUM_POT, TERRACOTTA_MEDIUM_POT, BLUE_GLAZED_MEDIUM_POT, TERRACOTTA_CUP, WHITE_PLATE ->
                    pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        if (!pressed) {
            return null;
        }
        return switch (this.style) {
            case BERRY_JAM_JAR -> SoundEvents.GLASS_HIT;
            case GOLDEN_MEDIUM_POT -> SoundEvents.AMETHYST_BLOCK_CHIME;
            case TERRACOTTA_MEDIUM_POT -> SoundEvents.DECORATED_POT_HIT;
            case BLUE_GLAZED_MEDIUM_POT -> SoundEvents.DECORATED_POT_INSERT;
            case TERRACOTTA_CUP, WHITE_PLATE -> SoundEvents.DECORATED_POT_STEP;
        };
    }

    @Override
    protected float getAccentSoundVolume(boolean pressed) {
        return this.style == Style.GOLDEN_MEDIUM_POT ? 0.5f : 0.4f;
    }

    @Override
    protected float getAccentSoundPitch(boolean pressed) {
        return switch (this.style) {
            case BERRY_JAM_JAR -> 1.35f;
            case GOLDEN_MEDIUM_POT -> 1.4f;
            case TERRACOTTA_MEDIUM_POT -> 1.0f;
            case BLUE_GLAZED_MEDIUM_POT -> 1.25f;
            case TERRACOTTA_CUP -> 1.3f;
            case WHITE_PLATE -> 1.45f;
        };
    }

    @Override
    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + (this.style == Style.WHITE_PLATE ? 0.2 : 0.55);
        double cz = pos.getZ() + 0.5;
        switch (this.style) {
            case BERRY_JAM_JAR -> level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, cy, cz, 5, 0.16, 0.14, 0.16, 0.02);
            case GOLDEN_MEDIUM_POT -> level.sendParticles(ParticleTypes.WAX_ON, cx, cy + 0.25, cz, 6, 0.2, 0.18, 0.2, 0.02);
            case TERRACOTTA_MEDIUM_POT -> level.sendParticles(ParticleTypes.CLOUD, cx, cy + 0.25, cz, 4, 0.16, 0.12, 0.16, 0.01);
            case BLUE_GLAZED_MEDIUM_POT -> level.sendParticles(ParticleTypes.ENCHANT, cx, cy + 0.25, cz, 7, 0.18, 0.16, 0.18, 0.04);
            case TERRACOTTA_CUP -> level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz, 3, 0.08, 0.08, 0.08, 0.01);
            case WHITE_PLATE -> level.sendParticles(ParticleTypes.CRIT, cx, cy, cz, 4, 0.18, 0.05, 0.18, 0.015);
        }
    }
}
