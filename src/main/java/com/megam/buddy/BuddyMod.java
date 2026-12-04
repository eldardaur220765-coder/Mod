package com.megam.buddy;

import com.megam.buddy.command.BuddyCommands;
import com.megam.buddy.entity.BuddyEntity;
import com.megam.buddy.registry.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BuddyMod.MOD_ID)
public class BuddyMod {
    public static final String MOD_ID = "buddy";

    public BuddyMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        modBus.addListener(this::createAttributes);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
        MinecraftForge.EVENT_BUS.register(new BuddyChatHandler());
    }

    private void createAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BUDDY.get(), BuddyEntity.createAttributes().build());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        BuddyCommands.register(event.getDispatcher());
    }
}
