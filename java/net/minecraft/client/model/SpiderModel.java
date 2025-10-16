package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class SpiderModel extends EntityModel<LivingEntityRenderState> {
   private static final String BODY_0 = "body0";
   private static final String BODY_1 = "body1";
   private static final String RIGHT_MIDDLE_FRONT_LEG = "right_middle_front_leg";
   private static final String LEFT_MIDDLE_FRONT_LEG = "left_middle_front_leg";
   private static final String RIGHT_MIDDLE_HIND_LEG = "right_middle_hind_leg";
   private static final String LEFT_MIDDLE_HIND_LEG = "left_middle_hind_leg";
   private final ModelPart head;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightMiddleHindLeg;
   private final ModelPart leftMiddleHindLeg;
   private final ModelPart rightMiddleFrontLeg;
   private final ModelPart leftMiddleFrontLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;

   public SpiderModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.rightHindLeg = $$0.getChild("right_hind_leg");
      this.leftHindLeg = $$0.getChild("left_hind_leg");
      this.rightMiddleHindLeg = $$0.getChild("right_middle_hind_leg");
      this.leftMiddleHindLeg = $$0.getChild("left_middle_hind_leg");
      this.rightMiddleFrontLeg = $$0.getChild("right_middle_front_leg");
      this.leftMiddleFrontLeg = $$0.getChild("left_middle_front_leg");
      this.rightFrontLeg = $$0.getChild("right_front_leg");
      this.leftFrontLeg = $$0.getChild("left_front_leg");
   }

   public static LayerDefinition createSpiderBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      int $$2 = 15;
      $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 4).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 15.0F, -3.0F));
      $$1.addOrReplaceChild("body0", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 15.0F, 0.0F));
      $$1.addOrReplaceChild(
         "body1", CubeListBuilder.create().texOffs(0, 12).addBox(-5.0F, -4.0F, -6.0F, 10.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 15.0F, 9.0F)
      );
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(18, 0).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F);
      CubeListBuilder $$4 = CubeListBuilder.create().texOffs(18, 0).mirror().addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F);
      float $$5 = (float) (Math.PI / 4);
      float $$6 = (float) (Math.PI / 8);
      $$1.addOrReplaceChild("right_hind_leg", $$3, PartPose.offsetAndRotation(-4.0F, 15.0F, 2.0F, 0.0F, (float) (Math.PI / 4), (float) (-Math.PI / 4)));
      $$1.addOrReplaceChild("left_hind_leg", $$4, PartPose.offsetAndRotation(4.0F, 15.0F, 2.0F, 0.0F, (float) (-Math.PI / 4), (float) (Math.PI / 4)));
      $$1.addOrReplaceChild("right_middle_hind_leg", $$3, PartPose.offsetAndRotation(-4.0F, 15.0F, 1.0F, 0.0F, (float) (Math.PI / 8), -0.58119464F));
      $$1.addOrReplaceChild("left_middle_hind_leg", $$4, PartPose.offsetAndRotation(4.0F, 15.0F, 1.0F, 0.0F, (float) (-Math.PI / 8), 0.58119464F));
      $$1.addOrReplaceChild("right_middle_front_leg", $$3, PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, (float) (-Math.PI / 8), -0.58119464F));
      $$1.addOrReplaceChild("left_middle_front_leg", $$4, PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, (float) (Math.PI / 8), 0.58119464F));
      $$1.addOrReplaceChild("right_front_leg", $$3, PartPose.offsetAndRotation(-4.0F, 15.0F, -1.0F, 0.0F, (float) (-Math.PI / 4), (float) (-Math.PI / 4)));
      $$1.addOrReplaceChild("left_front_leg", $$4, PartPose.offsetAndRotation(4.0F, 15.0F, -1.0F, 0.0F, (float) (Math.PI / 4), (float) (Math.PI / 4)));
      return LayerDefinition.create($$0, 64, 32);
   }

   public void setupAnim(LivingEntityRenderState $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      float $$1 = $$0.walkAnimationPos * 0.6662F;
      float $$2 = $$0.walkAnimationSpeed;
      float $$3 = -(Mth.cos($$1 * 2.0F + 0.0F) * 0.4F) * $$2;
      float $$4 = -(Mth.cos($$1 * 2.0F + (float) Math.PI) * 0.4F) * $$2;
      float $$5 = -(Mth.cos($$1 * 2.0F + (float) (Math.PI / 2)) * 0.4F) * $$2;
      float $$6 = -(Mth.cos($$1 * 2.0F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * $$2;
      float $$7 = Math.abs(Mth.sin($$1 + 0.0F) * 0.4F) * $$2;
      float $$8 = Math.abs(Mth.sin($$1 + (float) Math.PI) * 0.4F) * $$2;
      float $$9 = Math.abs(Mth.sin($$1 + (float) (Math.PI / 2)) * 0.4F) * $$2;
      float $$10 = Math.abs(Mth.sin($$1 + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * $$2;
      this.rightHindLeg.yRot += $$3;
      this.leftHindLeg.yRot -= $$3;
      this.rightMiddleHindLeg.yRot += $$4;
      this.leftMiddleHindLeg.yRot -= $$4;
      this.rightMiddleFrontLeg.yRot += $$5;
      this.leftMiddleFrontLeg.yRot -= $$5;
      this.rightFrontLeg.yRot += $$6;
      this.leftFrontLeg.yRot -= $$6;
      this.rightHindLeg.zRot += $$7;
      this.leftHindLeg.zRot -= $$7;
      this.rightMiddleHindLeg.zRot += $$8;
      this.leftMiddleHindLeg.zRot -= $$8;
      this.rightMiddleFrontLeg.zRot += $$9;
      this.leftMiddleFrontLeg.zRot -= $$9;
      this.rightFrontLeg.zRot += $$10;
      this.leftFrontLeg.zRot -= $$10;
   }
}
