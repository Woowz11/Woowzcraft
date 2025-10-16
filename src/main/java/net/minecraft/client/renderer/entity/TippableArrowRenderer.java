package net.minecraft.client.renderer.entity;

import net.minecraft.client.renderer.entity.state.TippableArrowRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Arrow;

public class TippableArrowRenderer extends ArrowRenderer<Arrow, TippableArrowRenderState> {
   public static final ResourceLocation NORMAL_ARROW_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");
   public static final ResourceLocation TIPPED_ARROW_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/tipped_arrow.png");

   public TippableArrowRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
   }

   protected ResourceLocation getTextureLocation(TippableArrowRenderState $$0) {
      return $$0.isTipped ? TIPPED_ARROW_LOCATION : NORMAL_ARROW_LOCATION;
   }

   public TippableArrowRenderState createRenderState() {
      return new TippableArrowRenderState();
   }

   public void extractRenderState(Arrow $$0, TippableArrowRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isTipped = $$0.getColor() > 0;
   }
}
