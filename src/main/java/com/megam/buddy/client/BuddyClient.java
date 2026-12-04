package com.megam.buddy.client;

import com.megam.buddy.BuddyMod;
import com.megam.buddy.entity.BuddyEntity;
import com.megam.buddy.registry.ModEntities;

import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BuddyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BuddyClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BUDDY.get(), BuddyRenderer::new);
    }

    private static class BuddyRenderer extends MobRenderer<BuddyEntity, VillagerModel<BuddyEntity>> {
        private static final ResourceLocation TEXTURE =
                new ResourceLocation("minecraft", "textures/entity/villager/villager.png");

        private BuddyRenderer(EntityRendererProvider.Context context) {
            super(context, new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(BuddyEntity entity) {
            return TEXTURE;
        }
    }

    private BuddyClient() {}
}
