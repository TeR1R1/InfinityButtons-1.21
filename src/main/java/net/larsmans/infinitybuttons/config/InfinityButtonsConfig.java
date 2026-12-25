package net.larsmans.infinitybuttons.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class InfinityButtonsConfig {
    public static final Client CLIENT;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Server SERVER;
    public static final ModConfigSpec SERVER_SPEC;

    static {
        Pair<Client, ModConfigSpec> clientPair = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = clientPair.getLeft();
        CLIENT_SPEC = clientPair.getRight();

        Pair<Server, ModConfigSpec> serverPair = new ModConfigSpec.Builder().configure(Server::new);
        SERVER = serverPair.getLeft();
        SERVER_SPEC = serverPair.getRight();
    }

    private InfinityButtonsConfig() {
    }

    public static final class Client {
        public final ModConfigSpec.BooleanValue muteAlarmSound;
        public final ModConfigSpec.BooleanValue tooltips;
        public final ModConfigSpec.BooleanValue diamondParticles;

        private Client(ModConfigSpec.Builder builder) {
            this.muteAlarmSound = builder
                    .comment("Mute the emergency button alarm sound")
                    .define("muteAlarmSound", false);
            this.tooltips = builder
                    .comment("Show extra item tooltips")
                    .define("tooltips", true);
            this.diamondParticles = builder
                    .comment("Spawn sparkle particles on diamond buttons")
                    .define("diamondParticles", true);
        }
    }

    public static final class Server {
        public final ModConfigSpec.EnumValue<AlarmEnum> alarmSoundType;
        public final ModConfigSpec.IntValue alarmSoundRange;
        public final ModConfigSpec.BooleanValue alarmVillagerPanic;
        public final ModConfigSpec.BooleanValue forceHideSecretButtons;
        public final ModConfigSpec.BooleanValue forceHideTorchButtons;
        public final ModConfigSpec.BooleanValue forceHideLanternButtons;

        private Server(ModConfigSpec.Builder builder) {
            this.alarmSoundType = builder
                    .comment("How far the emergency alarm is heard")
                    .defineEnum("alarmSoundType", AlarmEnum.RANGE);
            this.alarmSoundRange = builder
                    .comment("Chunk-like range used when alarmSoundType is RANGE")
                    .defineInRange("alarmSoundRange", 6, 1, 32);
            this.alarmVillagerPanic = builder
                    .comment("Make villagers panic when an emergency button is pressed")
                    .define("alarmVillagerPanic", true);
            this.forceHideSecretButtons = builder
                    .comment("Force Jade to disguise secret buttons for all players on this server")
                    .define("forceHideSecretButtons", false);
            this.forceHideTorchButtons = builder
                    .comment("Force Jade to disguise torch buttons and levers for all players on this server")
                    .define("forceHideTorchButtons", false);
            this.forceHideLanternButtons = builder
                    .comment("Force Jade to disguise lantern buttons and levers for all players on this server")
                    .define("forceHideLanternButtons", false);
        }
    }
}
