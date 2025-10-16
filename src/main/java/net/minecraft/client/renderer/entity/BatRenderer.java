package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ambient.Bat;

public class BatRenderer extends MobRenderer<Bat, BatRenderState, BatModel> {
   private static final ResourceLocation BAT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/bat.png");

   public BatRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new BatModel($$0.bakeLayer(ModelLayers.BAT)), 0.25F);
   }

   public ResourceLocation getTextureLocation(BatRenderState $$0) {
      return BAT_LOCATION;
   }

   public BatRenderState createRenderState() {
      return new BatRenderState();
   }

   public void extractRenderState(Bat $$0, BatRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isResting = $$0.isResting();
      $$1.flyAnimationState.copyFrom($$0.flyAnimationState);
      $$1.restAnimationState.copyFrom($$0.restAnimationState);
   }
}
