package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.HoglinRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

public class HoglinRenderer extends AbstractHoglinRenderer<Hoglin> {
   private static final ResourceLocation HOGLIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/hoglin/hoglin.png");

   public HoglinRenderer(EntityRendererProvider.Context $$0) {
      super($$0, ModelLayers.HOGLIN, ModelLayers.HOGLIN_BABY, 0.7F);
   }

   public ResourceLocation getTextureLocation(HoglinRenderState $$0) {
      return HOGLIN_LOCATION;
   }

   public void extractRenderState(Hoglin $$0, HoglinRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isConverting = $$0.isConverting();
   }

   protected boolean isShaking(HoglinRenderState $$0) {
      return super.isShaking($$0) || $$0.isConverting;
   }
}
