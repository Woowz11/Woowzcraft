package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SnowGolemHeadLayer;
import net.minecraft.client.renderer.entity.state.SnowGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.SnowGolem;

public class SnowGolemRenderer extends MobRenderer<SnowGolem, SnowGolemRenderState, SnowGolemModel> {
   private static final ResourceLocation SNOW_GOLEM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/snow_golem.png");

   public SnowGolemRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new SnowGolemModel($$0.bakeLayer(ModelLayers.SNOW_GOLEM)), 0.5F);
      this.addLayer(new SnowGolemHeadLayer(this, $$0.getBlockRenderDispatcher()));
   }

   public ResourceLocation getTextureLocation(SnowGolemRenderState $$0) {
      return SNOW_GOLEM_LOCATION;
   }

   public SnowGolemRenderState createRenderState() {
      return new SnowGolemRenderState();
   }

   public void extractRenderState(SnowGolem $$0, SnowGolemRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.hasPumpkin = $$0.hasPumpkin();
   }
}
