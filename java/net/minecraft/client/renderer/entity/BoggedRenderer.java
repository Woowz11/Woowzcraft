package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BoggedModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.client.renderer.entity.state.BoggedRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Bogged;

public class BoggedRenderer extends AbstractSkeletonRenderer<Bogged, BoggedRenderState> {
   private static final ResourceLocation BOGGED_SKELETON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/bogged.png");
   private static final ResourceLocation BOGGED_OUTER_LAYER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/bogged_overlay.png");

   public BoggedRenderer(EntityRendererProvider.Context $$0) {
      super($$0, ModelLayers.BOGGED_ARMOR, new BoggedModel($$0.bakeLayer(ModelLayers.BOGGED)));
      this.addLayer(new SkeletonClothingLayer<>(this, $$0.getModelSet(), ModelLayers.BOGGED_OUTER_LAYER, BOGGED_OUTER_LAYER_LOCATION));
   }

   public ResourceLocation getTextureLocation(BoggedRenderState $$0) {
      return BOGGED_SKELETON_LOCATION;
   }

   public BoggedRenderState createRenderState() {
      return new BoggedRenderState();
   }

   public void extractRenderState(Bogged $$0, BoggedRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isSheared = $$0.isSheared();
   }
}
