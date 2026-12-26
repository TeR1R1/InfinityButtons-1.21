package net.larsmans.infinitybuttons.gametest;

//? if neoforge && >=1.21.5 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.function.Consumer;

final class GameTestRegistrarSupport {
    static final ResourceLocation EMPTY_STRUCTURE =
            ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, "empty");
    static final int DEFAULT_MAX_TICKS = 100;

    private GameTestRegistrarSupport() {
    }

    static TestEntry test(String name, Consumer<GameTestHelper> function) {
        return new TestEntry(name, function);
    }

    static void registerTestFunctions(RegisterEvent event, List<TestEntry> tests) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            for (TestEntry entry : tests) {
                helper.register(entry.key(), entry.function());
            }
        });
    }

    static void registerGameTests(
            RegisterGameTestsEvent event,
            String environmentName,
            int maxTicks,
            List<TestEntry> tests
    ) {
        Holder<TestEnvironmentDefinition> environment = event.registerEnvironment(
                ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, environmentName)
        );
        for (TestEntry entry : tests) {
            ResourceKey<Consumer<GameTestHelper>> functionKey = entry.key();
            TestData<Holder<TestEnvironmentDefinition>> testData =
                    new TestData<>(environment, EMPTY_STRUCTURE, maxTicks, 0, true);
            event.registerTest(functionKey.location(), new FunctionGameTestInstance(functionKey, testData));
        }
    }

    record TestEntry(String name, Consumer<GameTestHelper> function) {
        ResourceKey<Consumer<GameTestHelper>> key() {
            return ResourceKey.create(
                    Registries.TEST_FUNCTION,
                    ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)
            );
        }
    }
}
*///?} else {
final class GameTestRegistrarSupport {
    private GameTestRegistrarSupport() {
    }
}
//?}
