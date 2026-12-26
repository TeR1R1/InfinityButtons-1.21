package net.larsmans.infinitybuttons.advancement;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;

public class InfinityButtonsTriggers {
    public static final IBRegistry<CriterionTrigger<?>> TRIGGERS =
            IBRegistry.create(Registries.TRIGGER_TYPE, InfinityButtons.MOD_ID);

    public static final RegistryEntry<SafetyTrigger> SAFETY_TRIGGER =
            TRIGGERS.register("safety_button_head", SafetyTrigger::new);
    public static final RegistryEntry<EmergencyTrigger> EMERGENCY_TRIGGER =
            TRIGGERS.register("emergency_button_press", EmergencyTrigger::new);
    public static final RegistryEntry<WaxOffTrigger> WAX_OFF_TRIGGER =
            TRIGGERS.register("wax_off", WaxOffTrigger::new);
}
