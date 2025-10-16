package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.CreakingModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.CreakingRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.creaking.Creaking;

public class CreakingRenderer<T extends Creaking> extends MobRenderer<T, CreakingRenderState, CreakingModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creaking/creaking.png");
   private static final ResourceLocation EYES_TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creaking/creaking_eyes.png");

   public CreakingRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new CreakingModel($$0.bakeLayer(ModelLayers.CREAKING)), 0.6F);
      this.addLayer(
         new LivingEntityEmissiveLayer<>(
            this,
            $$0x -> EYES_TEXTURE_LOCATION,
            ($$0x, $$1) -> $$0x.eyesGlowing ? 1.0F : 0.0F,
            new CreakingModel($$0.bakeLayer(ModelLayers.CREAKING_EYES)),
            RenderType::eyes,
            true
         )
      );
   }

   public ResourceLocation getTextureLocation(CreakingRenderState $$0) {
      return TEXTURE_LOCATION;
   }

   public CreakingRenderState createRenderState() {
      return new CreakingRenderState();
   }

   public void extractRenderState(T $$0, CreakingRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.attackAnimationState.copyFrom($$0.attackAnimationState);
      $$1.invulnerabilityAnimationState.copyFrom($$0.invulnerabilityAnimationState);
      $$1.deathAnimationState.copyFrom($$0.deathAnimationState);
      if ($$0.isTearingDown()) {
         $$1.deathTime = 0.0F;
         $$1.hasRedOverlay = false;
         $$1.eyesGlowing = $$0.hasGlowingEyes();
      } else {
         $$1.eyesGlowing = $$0.isActive();
      }

      $$1.canMove = $$0.canMove();
   }
}
