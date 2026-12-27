package net.larsmans.infinitybuttons;

//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

public final class TestBlockFactory {

    private TestBlockFactory() {
    }

    public static <T extends Block> T constructTestBlock(Supplier<T> factory) {
        return constructOnRegistry(BuiltInRegistries.BLOCK, factory);
    }

    public static <T extends BlockEntity> BlockEntityType<T> constructTestBlockEntityType(Block... validBlocks) {
        return constructOnRegistry(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                () -> IBRegistrationHelpers.createBlockEntityType((pos, state) -> null, validBlocks)
        );
    }

    private static <T> T constructOnRegistry(Registry<?> registry, Supplier<T> factory) {
        if (!(registry instanceof MappedRegistry<?> mappedRegistry)) {
            return factory.get();
        }
        try {
            Field frozenField = MappedRegistry.class.getDeclaredField("frozen");
            frozenField.setAccessible(true);
            boolean wasFrozen = frozenField.getBoolean(mappedRegistry);
            if (!wasFrozen) {
                return factory.get();
            }
            Field intrusiveField = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            intrusiveField.setAccessible(true);
            frozenField.setBoolean(mappedRegistry, false);
            try {
                T entry = factory.get();
                Object holders = intrusiveField.get(mappedRegistry);
                if (holders instanceof Map<?, ?> holderMap) {
                    holderMap.remove(entry);
                }
                return entry;
            } finally {
                frozenField.setBoolean(mappedRegistry, true);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to construct test entry on frozen registry", e);
        }
    }

    public static BlockBehaviour.Properties testBlockProperties(String name) {
        return withTestId(BlockBehaviour.Properties.of(), name);
    }

    public static BlockBehaviour.Properties withTestId(BlockBehaviour.Properties props, String name) {
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }
}
