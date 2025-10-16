package net.minecraft.client.renderer.entity.layers;

import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;

public class CreeperPowerLayer extends EnergySwirlLayer<CreeperRenderState, CreeperModel> {
   private static final ResourceLocation POWER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
   private final CreeperModel model;

   public CreeperPowerLayer(RenderLayerParent<CreeperRenderState, CreeperModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new CreeperModel($$1.bakeLayer(ModelLayers.CREEPER_ARMOR));
   }

   protected boolean isPowered(CreeperRenderState $$0) {
      return $$0.isPowered;
   }

   @Override
   protected float xOffset(float $$0) {
      return $$0 * 0.01F;
   }

   @Override
   protected ResourceLocation getTextureLocation() {
      return POWER_LOCATION;
   }

   protected CreeperModel model() {
      return this.model;
   }
}
