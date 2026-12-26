package net.larsmans.infinitybuttons.sounds;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class InfinityButtonsSounds {
    public static final IBRegistry<SoundEvent> SOUNDS = IBRegistry.create(Registries.SOUND_EVENT, InfinityButtons.MOD_ID);

    public static final RegistryEntry<SoundEvent> ALARM = register("alarm");
    public static final RegistryEntry<SoundEvent> STONE_SCRAPE = register("stone_scrape");
    public static final RegistryEntry<SoundEvent> WOOD_SCRAPE = register("wood_scrape");
    public static final RegistryEntry<SoundEvent> DOORBELL = register("doorbell");

    private static RegistryEntry<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
    }
}
