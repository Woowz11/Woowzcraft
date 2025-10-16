package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.item.CrossbowItem;

public class PiglinRenderer extends HumanoidMobRenderer<AbstractPiglin, PiglinRenderState, PiglinModel> {
   private static final ResourceLocation PIGLIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin.png");
   private static final ResourceLocation PIGLIN_BRUTE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin_brute.png");
   public static final CustomHeadLayer.Transforms PIGLIN_CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(0.0F, 0.0F, 1.0019531F);

   public PiglinRenderer(
      EntityRendererProvider.Context $$0,
      ModelLayerLocation $$1,
      ModelLayerLocation $$2,
      ArmorModelSet<ModelLayerLocation> $$3,
      ArmorModelSet<ModelLayerLocation> $$4
   ) {
      super($$0, new PiglinModel($$0.bakeLayer($$1)), new PiglinModel($$0.bakeLayer($$2)), 0.5F, PIGLIN_CUSTOM_HEAD_TRANSFORMS);
      this.addLayer(
         new HumanoidArmorLayer<>(
            this,
            ArmorModelSet.bake($$3, $$0.getModelSet(), PiglinModel::new),
            ArmorModelSet.bake($$4, $$0.getModelSet(), PiglinModel::new),
            $$0.getEquipmentRenderer()
         )
      );
   }

   public ResourceLocation getTextureLocation(PiglinRenderState $$0) {
      return $$0.isBrute ? PIGLIN_BRUTE_LOCATION : PIGLIN_LOCATION;
   }

   public PiglinRenderState createRenderState() {
      return new PiglinRenderState();
   }

   public void extractRenderState(AbstractPiglin $$0, PiglinRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isBrute = $$0.getType() == EntityType.PIGLIN_BRUTE;
      $$1.armPose = $$0.getArmPose();
      $$1.maxCrossbowChageDuration = (float)CrossbowItem.getChargeDuration($$0.getUseItem(), $$0);
      $$1.isConverting = $$0.isConverting();
   }

   protected boolean isShaking(PiglinRenderState $$0) {
      return super.isShaking($$0) || $$0.isConverting;
   }
}
