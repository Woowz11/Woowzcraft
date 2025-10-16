package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.world.entity.HumanoidArm;

public class ArmorStandModel extends ArmorStandArmorModel {
   private static final String RIGHT_BODY_STICK = "right_body_stick";
   private static final String LEFT_BODY_STICK = "left_body_stick";
   private static final String SHOULDER_STICK = "shoulder_stick";
   private static final String BASE_PLATE = "base_plate";
   private final ModelPart rightBodyStick;
   private final ModelPart leftBodyStick;
   private final ModelPart shoulderStick;
   private final ModelPart basePlate;

   public ArmorStandModel(ModelPart $$0) {
      super($$0);
      this.rightBodyStick = $$0.getChild("right_body_stick");
      this.leftBodyStick = $$0.getChild("left_body_stick");
      this.shoulderStick = $$0.getChild("shoulder_stick");
      this.basePlate = $$0.getChild("base_plate");
      this.hat.visible = false;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offset(0.0F, 1.0F, 0.0F));
      $$1.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 26).addBox(-6.0F, 0.0F, -1.5F, 12.0F, 3.0F, 3.0F), PartPose.ZERO);
      $$1.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-5.0F, 2.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(32, 16).mirror().addBox(0.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(5.0F, 2.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(-1.9F, 12.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      $$1.addOrReplaceChild("right_body_stick", CubeListBuilder.create().texOffs(16, 0).addBox(-3.0F, 3.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.ZERO);
      $$1.addOrReplaceChild("left_body_stick", CubeListBuilder.create().texOffs(48, 16).addBox(1.0F, 3.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.ZERO);
      $$1.addOrReplaceChild("shoulder_stick", CubeListBuilder.create().texOffs(0, 48).addBox(-4.0F, 10.0F, -1.0F, 8.0F, 2.0F, 2.0F), PartPose.ZERO);
      $$1.addOrReplaceChild(
         "base_plate", CubeListBuilder.create().texOffs(0, 32).addBox(-6.0F, 11.0F, -6.0F, 12.0F, 1.0F, 12.0F), PartPose.offset(0.0F, 12.0F, 0.0F)
      );
      return LayerDefinition.create($$0, 64, 64);
   }

   @Override
   public void setupAnim(ArmorStandRenderState $$0) {
      super.setupAnim($$0);
      this.basePlate.yRot = (float) (Math.PI / 180.0) * -$$0.yRot;
      this.leftArm.visible = $$0.showArms;
      this.rightArm.visible = $$0.showArms;
      this.basePlate.visible = $$0.showBasePlate;
      this.rightBodyStick.xRot = (float) (Math.PI / 180.0) * $$0.bodyPose.x();
      this.rightBodyStick.yRot = (float) (Math.PI / 180.0) * $$0.bodyPose.y();
      this.rightBodyStick.zRot = (float) (Math.PI / 180.0) * $$0.bodyPose.z();
      this.leftBodyStick.xRot = (float) (Math.PI / 180.0) * $$0.bodyPose.x();
      this.leftBodyStick.yRot = (float) (Math.PI / 180.0) * $$0.bodyPose.y();
      this.leftBodyStick.zRot = (float) (Math.PI / 180.0) * $$0.bodyPose.z();
      this.shoulderStick.xRot = (float) (Math.PI / 180.0) * $$0.bodyPose.x();
      this.shoulderStick.yRot = (float) (Math.PI / 180.0) * $$0.bodyPose.y();
      this.shoulderStick.zRot = (float) (Math.PI / 180.0) * $$0.bodyPose.z();
   }

   public void translateToHand(ArmorStandRenderState $$0, HumanoidArm $$1, PoseStack $$2) {
      ModelPart $$3 = this.getArm($$1);
      boolean $$4 = $$3.visible;
      $$3.visible = true;
      super.translateToHand($$0, $$1, $$2);
      $$3.visible = $$4;
   }
}
