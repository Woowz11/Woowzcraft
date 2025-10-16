package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.OcelotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Ocelot;

public class OcelotRenderer extends AgeableMobRenderer<Ocelot, FelineRenderState, OcelotModel> {
   private static final ResourceLocation CAT_OCELOT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/cat/ocelot.png");

   public OcelotRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new OcelotModel($$0.bakeLayer(ModelLayers.OCELOT)), new OcelotModel($$0.bakeLayer(ModelLayers.OCELOT_BABY)), 0.4F);
   }

   public ResourceLocation getTextureLocation(FelineRenderState $$0) {
      return CAT_OCELOT_LOCATION;
   }

   public FelineRenderState createRenderState() {
      return new FelineRenderState();
   }

   public void extractRenderState(Ocelot $$0, FelineRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isCrouching = $$0.isCrouching();
      $$1.isSprinting = $$0.isSprinting();
   }
}
