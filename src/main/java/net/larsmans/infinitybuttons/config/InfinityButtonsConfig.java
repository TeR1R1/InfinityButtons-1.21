package net.larsmans.infinitybuttons.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

public final class InfinityButtonsConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final String CLIENT_FILE_NAME = "infinitybuttons-client.json";
    public static final String SERVER_FILE_NAME = "infinitybuttons-server.json";

    public static final int MIN_ALARM_SOUND_RANGE = 1;
    public static final int MAX_ALARM_SOUND_RANGE = 32;
    public static final int DEFAULT_ALARM_SOUND_RANGE = 6;
    public static final int ALARM_RANGE_BLOCK_MULTIPLIER = 16;
    public static final int MAX_ALARM_RANGE_BLOCKS = MAX_ALARM_SOUND_RANGE * ALARM_RANGE_BLOCK_MULTIPLIER;

    public static final Set<String> CLIENT_KEYS = Set.of(
            "muteAlarmSound",
            "tooltips",
            "diamondParticles",
            "buttonAnimations",
            "interactionParticles",
            "enhancedButtonSounds"
    );

    public static final Set<String> SERVER_KEYS = Set.of(
            "alarmSoundType",
            "alarmSoundRange",
            "alarmVillagerPanic",
            "forceHideSecretButtons",
            "forceHideTorchButtons",
            "forceHideLanternButtons"
    );

    private static volatile ClientConfig clientConfig = ClientConfig.DEFAULT;
    private static volatile ServerConfig serverConfig = ServerConfig.DEFAULT;
    @Nullable
    private static volatile ServerConfig syncedServerConfig;
    private static volatile boolean clientLoaded;
    private static volatile boolean serverLoaded;

    private InfinityButtonsConfig() {
    }

    public static ClientConfig client() {
        return clientConfig;
    }

    public static ServerConfig server() {
        return serverConfig;
    }

    @Nullable
    public static ServerConfig syncedServer() {
        return syncedServerConfig;
    }

    public static ServerConfig effectiveServer() {
        ServerConfig synced = syncedServerConfig;
        return synced != null ? synced : serverConfig;
    }

    public static boolean isClientLoaded() {
        return clientLoaded;
    }

    public static boolean isServerLoaded() {
        return serverLoaded;
    }

    public static boolean isServerSynced() {
        return syncedServerConfig != null;
    }

    public static void applySyncedServerConfig(ServerConfig config) {
        syncedServerConfig = config != null ? config : ServerConfig.DEFAULT;
    }

    public static void clearSyncedServerConfig() {
        syncedServerConfig = null;
    }

    public static int clampAlarmSoundRange(int value) {
        return Math.max(MIN_ALARM_SOUND_RANGE, Math.min(MAX_ALARM_SOUND_RANGE, value));
    }

    public static int alarmSoundRangeBlocks(int alarmSoundRange) {
        return clampAlarmSoundRange(alarmSoundRange) * ALARM_RANGE_BLOCK_MULTIPLIER;
    }

    public static ClientConfig loadClient(Path configDir) {
        Path file = configDir.resolve(CLIENT_FILE_NAME);
        ClientConfig loaded = loadClientFile(file);
        clientConfig = loaded;
        clientLoaded = true;
        return loaded;
    }

    public static ServerConfig loadServer(Path configDir) {
        Path file = configDir.resolve(SERVER_FILE_NAME);
        ServerConfig loaded = loadServerFile(file);
        serverConfig = loaded;
        serverLoaded = true;
        return loaded;
    }

    public static void saveClient(Path configDir, ClientConfig config) throws IOException {
        writeJsonObject(configDir.resolve(CLIENT_FILE_NAME), toJson(config));
    }

    public static void saveServer(Path configDir, ServerConfig config) throws IOException {
        writeJsonObject(configDir.resolve(SERVER_FILE_NAME), toJson(config));
    }

    public static void resetDefaults() {
        clientConfig = ClientConfig.DEFAULT;
        serverConfig = ServerConfig.DEFAULT;
        syncedServerConfig = null;
        clientLoaded = false;
        serverLoaded = false;
    }

    private static ClientConfig loadClientFile(Path file) {
        if (!Files.exists(file)) {
            try {
                writeJsonObject(file, toJson(ClientConfig.DEFAULT));
            } catch (IOException e) {
                LOGGER.warn("Failed to create default client config at {}", file, e);
            }
            return ClientConfig.DEFAULT;
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) {
                LOGGER.warn("Client config at {} is not a JSON object; using defaults", file);
                return ClientConfig.DEFAULT;
            }
            return fromClientJson(parsed.getAsJsonObject());
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Failed to read client config at {}; using defaults", file, e);
            return ClientConfig.DEFAULT;
        }
    }

    private static ServerConfig loadServerFile(Path file) {
        if (!Files.exists(file)) {
            try {
                writeJsonObject(file, toJson(ServerConfig.DEFAULT));
            } catch (IOException e) {
                LOGGER.warn("Failed to create default server config at {}", file, e);
            }
            return ServerConfig.DEFAULT;
        }
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) {
                LOGGER.warn("Server config at {} is not a JSON object; using defaults", file);
                return ServerConfig.DEFAULT;
            }
            return fromServerJson(parsed.getAsJsonObject());
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Failed to read server config at {}; using defaults", file, e);
            return ServerConfig.DEFAULT;
        }
    }

    private static ClientConfig fromClientJson(JsonObject json) {
        boolean muteAlarmSound = readBoolean(json, "muteAlarmSound", ClientConfig.DEFAULT.muteAlarmSound());
        boolean tooltips = readBoolean(json, "tooltips", ClientConfig.DEFAULT.tooltips());
        boolean diamondParticles = readBoolean(json, "diamondParticles", ClientConfig.DEFAULT.diamondParticles());
        boolean buttonAnimations = readBoolean(json, "buttonAnimations", ClientConfig.DEFAULT.buttonAnimations());
        boolean interactionParticles = readBoolean(json, "interactionParticles", ClientConfig.DEFAULT.interactionParticles());
        boolean enhancedButtonSounds = readBoolean(json, "enhancedButtonSounds", ClientConfig.DEFAULT.enhancedButtonSounds());
        return new ClientConfig(
                muteAlarmSound,
                tooltips,
                diamondParticles,
                buttonAnimations,
                interactionParticles,
                enhancedButtonSounds
        );
    }

    private static ServerConfig fromServerJson(JsonObject json) {
        AlarmEnum alarmSoundType = readAlarmEnum(json, "alarmSoundType", ServerConfig.DEFAULT.alarmSoundType());
        int alarmSoundRange = clampAlarmSoundRange(readInt(json, "alarmSoundRange", ServerConfig.DEFAULT.alarmSoundRange()));
        boolean alarmVillagerPanic = readBoolean(json, "alarmVillagerPanic", ServerConfig.DEFAULT.alarmVillagerPanic());
        boolean forceHideSecretButtons = readBoolean(json, "forceHideSecretButtons", ServerConfig.DEFAULT.forceHideSecretButtons());
        boolean forceHideTorchButtons = readBoolean(json, "forceHideTorchButtons", ServerConfig.DEFAULT.forceHideTorchButtons());
        boolean forceHideLanternButtons = readBoolean(json, "forceHideLanternButtons", ServerConfig.DEFAULT.forceHideLanternButtons());
        return new ServerConfig(
                alarmSoundType,
                alarmSoundRange,
                alarmVillagerPanic,
                forceHideSecretButtons,
                forceHideTorchButtons,
                forceHideLanternButtons
        );
    }

    private static JsonObject toJson(ClientConfig config) {
        JsonObject json = new JsonObject();
        json.addProperty("muteAlarmSound", config.muteAlarmSound());
        json.addProperty("tooltips", config.tooltips());
        json.addProperty("diamondParticles", config.diamondParticles());
        json.addProperty("buttonAnimations", config.buttonAnimations());
        json.addProperty("interactionParticles", config.interactionParticles());
        json.addProperty("enhancedButtonSounds", config.enhancedButtonSounds());
        return json;
    }

    private static JsonObject toJson(ServerConfig config) {
        JsonObject json = new JsonObject();
        json.addProperty("alarmSoundType", config.alarmSoundType().name());
        json.addProperty("alarmSoundRange", config.alarmSoundRange());
        json.addProperty("alarmVillagerPanic", config.alarmVillagerPanic());
        json.addProperty("forceHideSecretButtons", config.forceHideSecretButtons());
        json.addProperty("forceHideTorchButtons", config.forceHideTorchButtons());
        json.addProperty("forceHideLanternButtons", config.forceHideLanternButtons());
        return json;
    }

    private static boolean readBoolean(JsonObject json, String key, boolean defaultValue) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return defaultValue;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean();
            }
        }
        LOGGER.warn("Invalid boolean value for config key '{}'; using default {}", key, defaultValue);
        return defaultValue;
    }

    private static int readInt(JsonObject json, String key, int defaultValue) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return defaultValue;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isNumber()) {
                try {
                    return primitive.getAsInt();
                } catch (NumberFormatException ignored) {
                    // Fall through to warning and default.
                }
            }
        }
        LOGGER.warn("Invalid integer value for config key '{}'; using default {}", key, defaultValue);
        return defaultValue;
    }

    private static AlarmEnum readAlarmEnum(JsonObject json, String key, AlarmEnum defaultValue) {
        JsonElement element = json.get(key);
        if (element == null || element.isJsonNull()) {
            return defaultValue;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString()) {
                String raw = primitive.getAsString().trim();
                try {
                    return AlarmEnum.valueOf(raw.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException ignored) {
                    // Fall through to warning and default.
                }
            }
        }
        LOGGER.warn("Invalid AlarmEnum value for config key '{}'; using default {}", key, defaultValue);
        return defaultValue;
    }

    private static void writeJsonObject(Path file, JsonObject json) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, GSON.toJson(json) + "\n", StandardCharsets.UTF_8);
    }

    public record ClientConfig(
            boolean muteAlarmSound,
            boolean tooltips,
            boolean diamondParticles,
            boolean buttonAnimations,
            boolean interactionParticles,
            boolean enhancedButtonSounds
    ) {
        public static final ClientConfig DEFAULT = new ClientConfig(false, true, true, true, true, true);
    }

    public record ServerConfig(
            AlarmEnum alarmSoundType,
            int alarmSoundRange,
            boolean alarmVillagerPanic,
            boolean forceHideSecretButtons,
            boolean forceHideTorchButtons,
            boolean forceHideLanternButtons
    ) {
        public static final ServerConfig DEFAULT = new ServerConfig(
                AlarmEnum.RANGE,
                DEFAULT_ALARM_SOUND_RANGE,
                true,
                false,
                false,
                false
        );

        public ServerConfig {
            alarmSoundType = alarmSoundType != null ? alarmSoundType : AlarmEnum.RANGE;
            alarmSoundRange = clampAlarmSoundRange(alarmSoundRange);
        }
    }
}
