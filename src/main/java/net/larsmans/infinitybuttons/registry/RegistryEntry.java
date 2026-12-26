package net.larsmans.infinitybuttons.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Supplier;

public final class RegistryEntry<T> implements Supplier<T> {
    private final ResourceLocation id;
    private final ResourceKey<T> key;
    private final Supplier<? extends T> supplier;
    private T boundValue;

    RegistryEntry(ResourceLocation id, ResourceKey<T> key, Supplier<? extends T> supplier) {
        this.id = Objects.requireNonNull(id, "id");
        this.key = Objects.requireNonNull(key, "key");
        this.supplier = Objects.requireNonNull(supplier, "supplier");
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public ResourceKey<T> getKey() {
        return this.key;
    }

    @Override
    public T get() {
        if (this.boundValue != null) {
            return this.boundValue;
        }
        return this.supplier.get();
    }

    //? if fabric {
    /*T createAndBind() {
        if (this.boundValue == null) {
            this.boundValue = Objects.requireNonNull(
                    this.supplier.get(),
                    "Registered value for " + this.id + " must not be null"
            );
        }
        return this.boundValue;
    }
    *///?}
}
