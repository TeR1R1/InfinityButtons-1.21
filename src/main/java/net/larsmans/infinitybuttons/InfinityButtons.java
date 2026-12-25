package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.advancement.InfinityButtonsTriggers;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateCompat;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.item.InfinityButtonsItemGroup;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
//? if <1.21.4 {
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
//?}
import net.larsmans.infinitybuttons.particle.InfinityButtonsParticleTypes;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
//? if <1.21.4 {
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
//?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
//? if <1.21.4 {
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
//?}
import net.neoforged.neoforge.common.NeoForge;
//? if <1.21.4 {
import net.neoforged.neoforge.registries.DeferredHolder;
//?}

@Mod(InfinityButtons.MOD_ID)
public class InfinityButtons {
    public static final String MOD_ID = "infinitybuttons";

    public InfinityButtons(IEventBus modBus, ModContainer container) {
        InfinityButtonsBlocks.BLOCKS.register(modBus);
        InfinityButtonsItems.ITEMS.register(modBus);
        if (ModList.get().isLoaded("create")) {
            CreateCompat.register(modBus);
        }
        if (ModList.get().isLoaded("mynethersdelight")) {
            MyNethersDelightCompat.register(modBus);
        }
        InfinityButtonsSounds.SOUNDS.register(modBus);
        InfinityButtonsParticleTypes.PARTICLES.register(modBus);
        InfinityButtonsTriggers.TRIGGERS.register(modBus);
        // Force the creative tab class to load so its tab entry is added to CREATIVE_TABS.
        InfinityButtonsItemGroup.INFINITYBUTTONS.getId();
        InfinityButtonsItems.CREATIVE_TABS.register(modBus);

        //? if <1.21.4 {
        modBus.addListener(this::commonSetup);
        //?}
        NeoForge.EVENT_BUS.register(IBEvents.class);
        container.registerConfig(ModConfig.Type.CLIENT, InfinityButtonsConfig.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.SERVER, InfinityButtonsConfig.SERVER_SPEC);
    }

    //? if <1.21.4 {
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (DeferredHolder<net.minecraft.world.item.Item, ? extends net.minecraft.world.item.Item> holder : InfinityButtonsItems.ITEMS.getEntries()) {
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
            if (ModList.get().isLoaded("create")) {
                CreateCompat.commonSetup();
            }
        });
    }
    //?}
}
