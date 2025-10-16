package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.FrogRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.frog.Frog;

public class FrogRenderer extends MobRenderer<Frog, FrogRenderState, FrogModel> {
   public FrogRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new FrogModel($$0.bakeLayer(ModelLayers.FROG)), 0.3F);
   }

   public ResourceLocation getTextureLocation(FrogRenderState $$0) {
      return $$0.texture;
   }

   public FrogRenderState createRenderState() {
      return new FrogRenderState();
   }

   public void extractRenderState(Frog $$0, FrogRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isSwimming = $$0.isInWater();
      $$1.jumpAnimationState.copyFrom($$0.jumpAnimationState);
      $$1.croakAnimationState.copyFrom($$0.croakAnimationState);
      $$1.tongueAnimationState.copyFrom($$0.tongueAnimationState);
      $$1.swimIdleAnimationState.copyFrom($$0.swimIdleAnimationState);
      $$1.texture = $$0.getVariant().value().assetInfo().texturePath();
   }
}
