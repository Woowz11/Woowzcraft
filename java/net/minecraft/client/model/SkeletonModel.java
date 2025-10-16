package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class SkeletonModel<S extends SkeletonRenderState> extends HumanoidModel<S> {
   public SkeletonModel(ModelPart $$0) {
      super($$0);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition $$1 = $$0.getRoot();
      createDefaultSkeletonMesh($$1);
      return LayerDefinition.create($$0, 64, 32);
   }

   protected static void createDefaultSkeletonMesh(PartDefinition $$0) {
      $$0.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      $$0.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      $$0.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-2.0F, 12.0F, 0.0F)
      );
      $$0.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(2.0F, 12.0F, 0.0F)
      );
   }

   public void setupAnim(S $$0) {
      super.setupAnim($$0);
      if ($$0.isAggressive && !$$0.isHoldingBow) {
         float $$1 = $$0.attackTime;
         float $$2 = Mth.sin($$1 * (float) Math.PI);
         float $$3 = Mth.sin((1.0F - (1.0F - $$1) * (1.0F - $$1)) * (float) Math.PI);
         this.rightArm.zRot = 0.0F;
         this.leftArm.zRot = 0.0F;
         this.rightArm.yRot = -(0.1F - $$2 * 0.6F);
         this.leftArm.yRot = 0.1F - $$2 * 0.6F;
         this.rightArm.xRot = (float) (-Math.PI / 2);
         this.leftArm.xRot = (float) (-Math.PI / 2);
         this.rightArm.xRot -= $$2 * 1.2F - $$3 * 0.4F;
         this.leftArm.xRot -= $$2 * 1.2F - $$3 * 0.4F;
         AnimationUtils.bobArms(this.rightArm, this.leftArm, $$0.ageInTicks);
      }
   }

   public void translateToHand(SkeletonRenderState $$0, HumanoidArm $$1, PoseStack $$2) {
      this.root().translateAndRotate($$2);
      float $$3 = $$1 == HumanoidArm.RIGHT ? 1.0F : -1.0F;
      ModelPart $$4 = this.getArm($$1);
      $$4.x += $$3;
      $$4.translateAndRotate($$2);
      $$4.x -= $$3;
   }
}
