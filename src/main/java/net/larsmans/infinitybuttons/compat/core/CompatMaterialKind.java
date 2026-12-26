package net.larsmans.infinitybuttons.compat.core;

import net.minecraft.world.level.block.SoundType;

public enum CompatMaterialKind {
    WOOD(SoundType.WOOD, false, 2.0f, 3.0f),
    STONE(SoundType.STONE, true, 1.5f, 6.0f),
    METAL(SoundType.METAL, true, 3.0f, 6.0f);

    private final SoundType defaultSoundType;
    private final boolean requiresCorrectToolForDrops;
    private final float defaultSecretDestroyTime;
    private final float defaultSecretExplosionResistance;

    CompatMaterialKind(
            SoundType defaultSoundType,
            boolean requiresCorrectToolForDrops,
            float defaultSecretDestroyTime,
            float defaultSecretExplosionResistance
    ) {
        this.defaultSoundType = defaultSoundType;
        this.requiresCorrectToolForDrops = requiresCorrectToolForDrops;
        this.defaultSecretDestroyTime = defaultSecretDestroyTime;
        this.defaultSecretExplosionResistance = defaultSecretExplosionResistance;
    }

    public SoundType defaultSoundType() {
        return this.defaultSoundType;
    }

    public boolean requiresCorrectToolForDrops() {
        return this.requiresCorrectToolForDrops;
    }

    public float defaultSecretDestroyTime() {
        return this.defaultSecretDestroyTime;
    }

    public float defaultSecretExplosionResistance() {
        return this.defaultSecretExplosionResistance;
    }
}
