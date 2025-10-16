package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;

public class HuskRenderer extends ZombieRenderer {
   private static final ResourceLocation HUSK_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/husk.png");

   public HuskRenderer(EntityRendererProvider.Context $$0) {
      super($$0, ModelLayers.HUSK, ModelLayers.HUSK_BABY, ModelLayers.HUSK_ARMOR, ModelLayers.HUSK_BABY_ARMOR);
   }

   @Override
   public ResourceLocation getTextureLocation(ZombieRenderState $$0) {
      return HUSK_LOCATION;
   }
}
