package net.larsmans.infinitybuttons;

//? if neoforge {
import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.compat.core.CompatModuleRegistrar;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.item.InfinityButtonsItemGroup;
//?}
//? if neoforge || <1.21.4 {
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.platform.IBServices;
//?}
//? if <1.21.4 {
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesItems;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
//?}
//? if neoforge {
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
//?}
//? if <1.21.4 {
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
//?}
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
//?}
//? if neoforge && <1.21.4 {
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.top.TopCompat;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
//?}
//? if neoforge {
import java.nio.file.Path;
//?}

//? if neoforge {
@Mod(InfinityButtons.MOD_ID)
//?}
public class InfinityButtons {
    public static final String MOD_ID = "infinitybuttons";

    //? if neoforge {
    public InfinityButtons(IEventBus modBus) {
        InfinityButtonsBlocks.BLOCKS.register(modBus);
        InfinityButtonsItems.ITEMS.register(modBus);
        CompatModuleRegistrar.registerAll(modBus);
        InfinityButtonsSounds.SOUNDS.register(modBus);
        InfinityButtonsParticleTypes.PARTICLES.register(modBus);
        InfinityButtonsTriggers.TRIGGERS.register(modBus);
        // Force the creative tab class to load so its tab entry is added to CREATIVE_TABS.
        InfinityButtonsItemGroup.INFINITYBUTTONS.getId();
        InfinityButtonsItems.CREATIVE_TABS.register(modBus);

        //? if <1.21.4 {
        modBus.addListener(this::commonSetup);
        modBus.addListener(TopCompat::enqueueImc);
        //?}
        NeoForge.EVENT_BUS.register(IBEvents.class);

        Path configDir = IBServices.PLATFORM.getConfigDir();
        if (IBServices.PLATFORM.isClient()) {
            InfinityButtonsConfig.loadClient(configDir);
        }
        InfinityButtonsConfig.loadServer(configDir);
    }
    //?}

    //? if neoforge && <1.21.4 {
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            registerDispenserBehaviors();
            if (IBServices.PLATFORM.isModLoaded(CreateCompat.CREATE_MOD_ID)) {
                CreateCompat.commonSetup();
            }
        });
    }
    //?}

    public static void registerDispenserBehaviors() {
        //? if <1.21.4 {
        registerSafeEmergencyDispenserBehaviors(InfinityButtonsItems.ITEMS);
        if (IBServices.PLATFORM.isModLoaded(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID)) {
            registerSafeEmergencyDispenserBehaviors(FriendsAndFoesItems.ITEMS);
        }
        //?}
    }

    //? if <1.21.4 {
    private static void registerSafeEmergencyDispenserBehaviors(IBRegistry<Item> items) {
        for (RegistryEntry<? extends Item> holder : items.getEntries()) {
            if (holder.get() instanceof SafeEmergencyButtonItem item) {
                DispenserBlock.registerBehavior(item, new OptionalDispenseItemBehavior() {
                    @Override
                    protected ItemStack execute(BlockSource source, ItemStack stack) {
                        this.setSuccess(ArmorItem.dispenseArmor(source, stack));
                        return stack;
                    }
                });
            }
        }
    }
    //?}
}
