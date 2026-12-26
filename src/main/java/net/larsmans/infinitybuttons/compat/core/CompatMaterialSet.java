package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class CompatMaterialSet {
    private final String sourceModId;
    private final String materialName;
    private final CompatMaterialKind kind;
    private final RegistryEntry<Block> button;
    private final RegistryEntry<Block> largeButton;
    private final RegistryEntry<Block> secretButton;
    private final RegistryEntry<Item> buttonItem;
    private final RegistryEntry<Item> largeButtonItem;
    private final RegistryEntry<Item> secretButtonItem;

    public CompatMaterialSet(
            String sourceModId,
            String materialName,
            CompatMaterialKind kind,
            RegistryEntry<Block> button,
            RegistryEntry<Block> largeButton,
            RegistryEntry<Block> secretButton,
            RegistryEntry<Item> buttonItem,
            RegistryEntry<Item> largeButtonItem,
            RegistryEntry<Item> secretButtonItem
    ) {
        this.sourceModId = Objects.requireNonNull(sourceModId, "sourceModId");
        this.materialName = Objects.requireNonNull(materialName, "materialName");
        this.kind = Objects.requireNonNull(kind, "kind");
        this.button = button;
        this.largeButton = largeButton;
        this.secretButton = secretButton;
        this.buttonItem = buttonItem;
        this.largeButtonItem = largeButtonItem;
        this.secretButtonItem = secretButtonItem;
    }

    public String sourceModId() {
        return this.sourceModId;
    }

    public String materialName() {
        return this.materialName;
    }

    public CompatMaterialKind kind() {
        return this.kind;
    }

    public Optional<RegistryEntry<Block>> button() {
        return Optional.ofNullable(this.button);
    }

    public Optional<RegistryEntry<Block>> largeButton() {
        return Optional.ofNullable(this.largeButton);
    }

    public Optional<RegistryEntry<Block>> secretButton() {
        return Optional.ofNullable(this.secretButton);
    }

    public Optional<RegistryEntry<Item>> buttonItem() {
        return Optional.ofNullable(this.buttonItem);
    }

    public Optional<RegistryEntry<Item>> largeButtonItem() {
        return Optional.ofNullable(this.largeButtonItem);
    }

    public Optional<RegistryEntry<Item>> secretButtonItem() {
        return Optional.ofNullable(this.secretButtonItem);
    }

    public List<RegistryEntry<Block>> blockEntries() {
        List<RegistryEntry<Block>> result = new ArrayList<>(3);
        if (this.button != null) {
            result.add(this.button);
        }
        if (this.largeButton != null) {
            result.add(this.largeButton);
        }
        if (this.secretButton != null) {
            result.add(this.secretButton);
        }
        return Collections.unmodifiableList(result);
    }

    public List<RegistryEntry<Item>> itemEntries() {
        List<RegistryEntry<Item>> result = new ArrayList<>(3);
        if (this.buttonItem != null) {
            result.add(this.buttonItem);
        }
        if (this.largeButtonItem != null) {
            result.add(this.largeButtonItem);
        }
        if (this.secretButtonItem != null) {
            result.add(this.secretButtonItem);
        }
        return Collections.unmodifiableList(result);
    }

    public boolean isEmpty() {
        return this.button == null && this.largeButton == null && this.secretButton == null;
    }
}
