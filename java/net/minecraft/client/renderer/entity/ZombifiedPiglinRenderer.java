package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ZombifiedPiglinModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.ZombifiedPiglinRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.ZombifiedPiglin;

public class ZombifiedPiglinRenderer extends HumanoidMobRenderer<ZombifiedPiglin, ZombifiedPiglinRenderState, ZombifiedPiglinModel> {
   private static final ResourceLocation ZOMBIFIED_PIGLIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png");

   public ZombifiedPiglinRenderer(
      EntityRendererProvider.Context $$0,
      ModelLayerLocation $$1,
      ModelLayerLocation $$2,
      ArmorModelSet<ModelLayerLocation> $$3,
      ArmorModelSet<ModelLayerLocation> $$4
   ) {
      super(
         $$0, new ZombifiedPiglinModel($$0.bakeLayer($$1)), new ZombifiedPiglinModel($$0.bakeLayer($$2)), 0.5F, PiglinRenderer.PIGLIN_CUSTOM_HEAD_TRANSFORMS
      );
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            ArmorModelSet.bake($$3, $$0.getModelSet(), ZombifiedPiglinModel::new),
            ArmorModelSet.bake($$4, $$0.getModelSet(), ZombifiedPiglinModel::new),
            $$0.getEquipmentRenderer()
         )
      );
   }

   public ResourceLocation getTextureLocation(ZombifiedPiglinRenderState $$0) {
      return ZOMBIFIED_PIGLIN_LOCATION;
   }

   public ZombifiedPiglinRenderState createRenderState() {
      return new ZombifiedPiglinRenderState();
   }

   public void extractRenderState(ZombifiedPiglin $$0, ZombifiedPiglinRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isAggressive = $$0.isAggressive();
   }
}
