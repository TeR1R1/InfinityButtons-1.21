package net.larsmans.infinitybuttons.registry;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import java.util.function.Supplier;

public final class RegistryEntry<T> implements Supplier<T> {
    private final ResourceLocation id;
    private final Supplier<? extends T> supplier;
    private final Supplier<? extends T> factory;
    private T boundValue;

    RegistryEntry(ResourceLocation id, Supplier<? extends T> supplier) {
        this(id, supplier, supplier);
    }

    RegistryEntry(ResourceLocation id, Supplier<? extends T> supplier, Supplier<? extends T> factory) {
        this.id = Objects.requireNonNull(id, "id");
        this.supplier = Objects.requireNonNull(supplier, "supplier");
        this.factory = Objects.requireNonNull(factory, "factory");
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public T createUnregisteredInstance() {
        return Objects.requireNonNull(
                this.factory.get(),
                "Factory for " + this.id + " returned null"
        );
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
