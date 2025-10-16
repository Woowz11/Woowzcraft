package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.item.Items;

public abstract class AbstractSkeletonRenderer<T extends AbstractSkeleton, S extends SkeletonRenderState> extends HumanoidMobRenderer<T, S, SkeletonModel<S>> {
   public AbstractSkeletonRenderer(EntityRendererProvider.Context $$0, ModelLayerLocation $$1, ArmorModelSet<ModelLayerLocation> $$2) {
      this($$0, $$2, new SkeletonModel<>($$0.bakeLayer($$1)));
   }

   public AbstractSkeletonRenderer(EntityRendererProvider.Context $$0, ArmorModelSet<ModelLayerLocation> $$1, SkeletonModel<S> $$2) {
      super($$0, $$2, 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake($$1, $$0.getModelSet(), SkeletonModel::new), $$0.getEquipmentRenderer()));
   }

   public void extractRenderState(T $$0, S $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isAggressive = $$0.isAggressive();
      $$1.isShaking = $$0.isShaking();
      $$1.isHoldingBow = $$0.getMainHandItem().is(Items.BOW);
   }

   protected boolean isShaking(S $$0) {
      return $$0.isShaking;
   }

   protected HumanoidModel.ArmPose getArmPose(AbstractSkeleton $$0, HumanoidArm $$1) {
      return $$0.getMainArm() == $$1 && $$0.isAggressive() && $$0.getMainHandItem().is(Items.BOW)
         ? HumanoidModel.ArmPose.BOW_AND_ARROW
         : HumanoidModel.ArmPose.EMPTY;
   }
}
