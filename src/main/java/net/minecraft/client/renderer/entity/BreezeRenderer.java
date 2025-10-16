package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.BreezeEyesLayer;
import net.minecraft.client.renderer.entity.layers.BreezeWindLayer;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.breeze.Breeze;

public class BreezeRenderer extends MobRenderer<Breeze, BreezeRenderState, BreezeModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze.png");

   public BreezeRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new BreezeModel($$0.bakeLayer(ModelLayers.BREEZE)), 0.5F);
      this.addLayer(new BreezeWindLayer(this, $$0.getModelSet()));
      this.addLayer(new BreezeEyesLayer(this, $$0.getModelSet()));
   }

   public ResourceLocation getTextureLocation(BreezeRenderState $$0) {
      return TEXTURE_LOCATION;
   }

   public BreezeRenderState createRenderState() {
      return new BreezeRenderState();
   }

   public void extractRenderState(Breeze $$0, BreezeRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.idle.copyFrom($$0.idle);
      $$1.shoot.copyFrom($$0.shoot);
      $$1.slide.copyFrom($$0.slide);
      $$1.slideBack.copyFrom($$0.slideBack);
      $$1.inhale.copyFrom($$0.inhale);
      $$1.longJump.copyFrom($$0.longJump);
   }
}
