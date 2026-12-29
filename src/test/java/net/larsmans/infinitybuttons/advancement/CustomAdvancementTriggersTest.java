package net.larsmans.infinitybuttons.advancement;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class CustomAdvancementTriggersTest {

    @Test
    void testEmergencyTriggerCodecAndDispatch() {
        EmergencyTrigger trigger = new EmergencyTrigger();
        assertSame(EmergencyTrigger.TriggerInstance.CODEC, trigger.codec());
        verifyCodecRoundTripAndValidation(
                EmergencyTrigger.TriggerInstance.CODEC,
                EmergencyTrigger.TriggerInstance::player
        );
        verifyTriggerAwardsListener(
                trigger,
                new EmergencyTrigger.TriggerInstance(Optional.empty()),
                trigger::trigger,
                "emergency_criterion"
        );
    }

    @Test
    void testSafetyTriggerCodecAndDispatch() {
        SafetyTrigger trigger = new SafetyTrigger();
        assertSame(SafetyTrigger.TriggerInstance.CODEC, trigger.codec());
        verifyCodecRoundTripAndValidation(
                SafetyTrigger.TriggerInstance.CODEC,
                SafetyTrigger.TriggerInstance::player
        );
        verifyTriggerAwardsListener(
                trigger,
                new SafetyTrigger.TriggerInstance(Optional.empty()),
                trigger::trigger,
                "safety_criterion"
        );
    }

    @Test
    void testWaxOffTriggerCodecAndDispatch() {
        WaxOffTrigger trigger = new WaxOffTrigger();
        assertSame(WaxOffTrigger.TriggerInstance.CODEC, trigger.codec());
        verifyCodecRoundTripAndValidation(
                WaxOffTrigger.TriggerInstance.CODEC,
                WaxOffTrigger.TriggerInstance::player
        );
        verifyTriggerAwardsListener(
                trigger,
                new WaxOffTrigger.TriggerInstance(Optional.empty()),
                trigger::trigger,
                "wax_off_criterion"
        );
    }

    private static <T> void verifyCodecRoundTripAndValidation(
            Codec<T> codec,
            Function<T, Optional<ContextAwarePredicate>> playerGetter
    ) {
        // Empty JSON object {} -> Optional.empty() player predicate
        DataResult<T> emptyDecoded = codec.parse(JsonOps.INSTANCE, new JsonObject());
        T emptyInstance = emptyDecoded.getOrThrow();
        assertTrue(playerGetter.apply(emptyInstance).isEmpty());
        JsonElement emptyEncoded = codec.encodeStart(JsonOps.INSTANCE, emptyInstance).getOrThrow();
        assertEquals(new JsonObject(), emptyEncoded);

        // JSON object with "player" predicate -> round-trips cleanly
        JsonObject withPlayer = new JsonObject();
        withPlayer.add("player", new JsonObject());
        T playerInstance = codec.parse(JsonOps.INSTANCE, withPlayer).getOrThrow();
        assertTrue(playerGetter.apply(playerInstance).isPresent());
        JsonElement encodedWithPlayer = codec.encodeStart(JsonOps.INSTANCE, playerInstance).getOrThrow();
        T reparsed = codec.parse(JsonOps.INSTANCE, encodedWithPlayer).getOrThrow();
        assertTrue(playerGetter.apply(reparsed).isPresent());

        // Invalid field type for "player" is rejected
        JsonObject invalidPlayerType = new JsonObject();
        invalidPlayerType.addProperty("player", 12345);
        assertTrue(codec.parse(JsonOps.INSTANCE, invalidPlayerType).error().isPresent());

        // Non-object root is rejected
        assertTrue(codec.parse(JsonOps.INSTANCE, new JsonPrimitive("invalid")).error().isPresent());
    }

    private static <T extends SimpleCriterionTrigger.SimpleInstance> void verifyTriggerAwardsListener(
            SimpleCriterionTrigger<T> trigger,
            T instance,
            Consumer<ServerPlayer> invoker,
            String criterionName
    ) {
        RecordingPlayerAdvancements advancements = RecordingPlayerAdvancements.create();
        StubServerLevel serverLevel = StubServerLevel.create();
        StubServerPlayer player = StubServerPlayer.create(serverLevel, advancements);

        AdvancementHolder holder = new AdvancementHolder(
                ResourceLocation.fromNamespaceAndPath("infinitybuttons", "test/" + criterionName),
                allocate(Advancement.class)
        );
        CriterionTrigger.Listener<T> listener = new CriterionTrigger.Listener<>(instance, holder, criterionName);

        trigger.addPlayerListener(advancements, listener);
        invoker.accept(player);

        assertEquals(List.of(criterionName), advancements.awardedCriteria);
        assertEquals(List.of(holder), advancements.awardedHolders);
    }

    private static <T> T allocate(Class<T> type) {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafeField.setAccessible(true);
            Object unsafe = theUnsafeField.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return type.cast(allocateInstance.invoke(unsafe, type));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to allocate " + type.getName() + " via Unsafe", e);
        }
    }

    private static void setField(Class<?> owner, Object target, String fieldName, Object value) {
        try {
            Field field = owner.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set field " + owner.getName() + "." + fieldName, e);
        }
    }

    private static final class RecordingPlayerAdvancements extends PlayerAdvancements {
        List<AdvancementHolder> awardedHolders;
        List<String> awardedCriteria;

        private RecordingPlayerAdvancements() {
            super(null, null, null, null, null);
            throw new AssertionError("Use RecordingPlayerAdvancements.create()");
        }

        static RecordingPlayerAdvancements create() {
            RecordingPlayerAdvancements advancements = allocate(RecordingPlayerAdvancements.class);
            advancements.awardedHolders = new ArrayList<>();
            advancements.awardedCriteria = new ArrayList<>();
            return advancements;
        }

        @Override
        public boolean award(AdvancementHolder holder, String criterionKey) {
            this.awardedHolders.add(holder);
            this.awardedCriteria.add(criterionKey);
            return true;
        }
    }

    private static final class StubMinecraftServer extends DedicatedServer {
        private ReloadableServerRegistries.Holder testReloadableRegistries;

        private StubMinecraftServer() {
            super(null, null, null, null, null, null, null, null);
            throw new AssertionError("Use StubMinecraftServer.create()");
        }

        static StubMinecraftServer create() {
            StubMinecraftServer server = allocate(StubMinecraftServer.class);
            server.testReloadableRegistries = new ReloadableServerRegistries.Holder(RegistryAccess.EMPTY);
            return server;
        }

        @Override
        public ReloadableServerRegistries.Holder reloadableRegistries() {
            return this.testReloadableRegistries;
        }
    }

    private static final class StubServerLevel extends ServerLevel {
        private RandomSource testRandom;
        private MinecraftServer testServer;

        private StubServerLevel() {
            super(null, null, null, null, null, null, null, false, 0L, null, false, null);
            throw new AssertionError("Use StubServerLevel.create()");
        }

        static StubServerLevel create() {
            StubServerLevel level = allocate(StubServerLevel.class);
            level.testRandom = RandomSource.create(2026L);
            level.testServer = StubMinecraftServer.create();
            return level;
        }

        @Override
        public RandomSource getRandom() {
            return this.testRandom;
        }

        @Override
        public MinecraftServer getServer() {
            return this.testServer;
        }
    }

    private static final class StubServerPlayer extends ServerPlayer {
        private ServerLevel testServerLevel;
        private PlayerAdvancements testAdvancements;

        private StubServerPlayer() {
            super(null, null, null, null);
            throw new AssertionError("Use StubServerPlayer.create(...)");
        }

        static StubServerPlayer create(ServerLevel level, PlayerAdvancements advancements) {
            StubServerPlayer player = allocate(StubServerPlayer.class);
            setField(Entity.class, player, "level", level);
            setField(Entity.class, player, "position", Vec3.ZERO);
            player.testServerLevel = level;
            player.testAdvancements = advancements;
            return player;
        }

        @Override
        public ServerLevel serverLevel() {
            return this.testServerLevel;
        }

        @Override
        public PlayerAdvancements getAdvancements() {
            return this.testAdvancements;
        }
    }
}
