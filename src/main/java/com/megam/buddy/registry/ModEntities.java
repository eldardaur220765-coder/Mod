package com.megam.buddy.registry;

import com.megam.buddy.BuddyMod;
import com.megam.buddy.entity.BuddyEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BuddyMod.MOD_ID);

    public static final RegistryObject<EntityType<BuddyEntity>> BUDDY =
            ENTITY_TYPES.register("buddy", () -> EntityType.Builder
                    .of(BuddyEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build("buddy"));

    private ModEntities() {}
}
