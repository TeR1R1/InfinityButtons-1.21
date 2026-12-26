package net.larsmans.infinitybuttons.particle;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

public class InfinityButtonsParticleTypes {
    public static final IBRegistry<ParticleType<?>> PARTICLES =
            IBRegistry.create(Registries.PARTICLE_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<SimpleParticleType> DIAMOND_SPARKLE =
            PARTICLES.register("diamond_sparkle", () -> new SimpleParticleType(false) {
            });
}
