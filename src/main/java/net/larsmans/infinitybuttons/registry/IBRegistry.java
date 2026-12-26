package net.larsmans.infinitybuttons.registry;

import net.minecraft.core.Registry;
//? if fabric {
/*import net.minecraft.core.registries.BuiltInRegistries;
*///?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
//?}

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class IBRegistry<T> {
    private final ResourceKey<Registry<T>> registryKey;
    private final String modId;
    private final List<RegistryEntry<? extends T>> entries = new ArrayList<>();
    //? if neoforge {
    private final DeferredRegister<T> deferredRegister;
    //?} else {
    /*private boolean registered;
    *///?}

    private IBRegistry(ResourceKey<Registry<T>> registryKey, String modId) {
        this.registryKey = registryKey;
        this.modId = modId;
        //? if neoforge {
        this.deferredRegister = DeferredRegister.create(registryKey, modId);
        //?}
    }

    public static <T> IBRegistry<T> create(ResourceKey<Registry<T>> registryKey, String modId) {
        return new IBRegistry<>(registryKey, modId);
    }

    public <R extends T> RegistryEntry<R> register(String name, Supplier<R> supplier) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.modId, name);
        @SuppressWarnings("unchecked")
        ResourceKey<R> key = (ResourceKey<R>) ResourceKey.create(this.registryKey, id);
        //? if neoforge {
        DeferredHolder<T, R> holder = this.deferredRegister.register(name, supplier);
        RegistryEntry<R> entry = new RegistryEntry<>(id, key, holder);
        //?} else {
        /*RegistryEntry<R> entry = new RegistryEntry<>(id, key, supplier);
        *///?}
        this.entries.add(entry);
        return entry;
    }

    public Collection<RegistryEntry<? extends T>> getEntries() {
        return Collections.unmodifiableList(this.entries);
    }

    //? if neoforge {
    public void register(IEventBus modBus) {
        this.deferredRegister.register(modBus);
    }
    //?}
    //? if fabric {
    /*public void register() {
        if (this.registered) {
            return;
        }
        this.registered = true;
        Registry<T> registry = resolveBuiltInRegistry();
        if (registry == null) {
            throw new IllegalStateException("Unknown built-in registry: " + this.registryKey.location());
        }
        for (RegistryEntry<? extends T> entry : this.entries) {
            T value = entry.createAndBind();
            Registry.register(registry, entry.getId(), value);
        }
    }
    *///?}

    //? if fabric && >=1.21.4 {
    /*@SuppressWarnings("unchecked")
    private Registry<T> resolveBuiltInRegistry() {
        return (Registry<T>) BuiltInRegistries.REGISTRY.getValue(this.registryKey.location());
    }
    *///?}
    //? if fabric && <1.21.4 {
    /*@SuppressWarnings("unchecked")
    private Registry<T> resolveBuiltInRegistry() {
        return (Registry<T>) BuiltInRegistries.REGISTRY.get(this.registryKey.location());
    }
    *///?}
}
