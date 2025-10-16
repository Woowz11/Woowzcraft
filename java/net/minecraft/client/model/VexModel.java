package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class VexModel extends EntityModel<VexRenderState> implements ArmedModel<VexRenderState> {
   private final ModelPart body = this.root.getChild("body");
   private final ModelPart rightArm = this.body.getChild("right_arm");
   private final ModelPart leftArm = this.body.getChild("left_arm");
   private final ModelPart rightWing = this.body.getChild("right_wing");
   private final ModelPart leftWing = this.body.getChild("left_wing");
   private final ModelPart head = this.root.getChild("head");

   public VexModel(ModelPart $$0) {
      super($$0.getChild("root"), RenderType::entityTranslucent);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, 0.0F));
      $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 10)
            .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(0, 16)
            .addBox(-1.5F, 1.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.2F)),
         PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(23, 0).addBox(-1.25F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)),
         PartPose.offset(-1.75F, 0.25F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(23, 6).addBox(-0.75F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)),
         PartPose.offset(1.75F, 0.25F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(16, 14).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false),
         PartPose.offset(0.5F, 1.0F, 1.0F)
      );
      $$3.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 0.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-0.5F, 1.0F, 1.0F)
      );
      return LayerDefinition.create($$0, 32, 32);
   }

   public void setupAnim(VexRenderState $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      float $$1 = Mth.cos($$0.ageInTicks * 5.5F * (float) (Math.PI / 180.0)) * 0.1F;
      this.rightArm.zRot = (float) (Math.PI / 5) + $$1;
      this.leftArm.zRot = -((float) (Math.PI / 5) + $$1);
      if ($$0.isCharging) {
         this.body.xRot = 0.0F;
         this.setArmsCharging(!$$0.rightHandItem.isEmpty(), !$$0.leftHandItem.isEmpty(), $$1);
      } else {
         this.body.xRot = (float) (Math.PI / 20);
      }

      this.leftWing.yRot = 1.0995574F + Mth.cos($$0.ageInTicks * 45.836624F * (float) (Math.PI / 180.0)) * (float) (Math.PI / 180.0) * 16.2F;
      this.rightWing.yRot = -this.leftWing.yRot;
      this.leftWing.xRot = 0.47123888F;
      this.leftWing.zRot = -0.47123888F;
      this.rightWing.xRot = 0.47123888F;
      this.rightWing.zRot = 0.47123888F;
   }

   private void setArmsCharging(boolean $$0, boolean $$1, float $$2) {
      if (!$$0 && !$$1) {
         this.rightArm.xRot = -1.2217305F;
         this.rightArm.yRot = (float) (Math.PI / 12);
         this.rightArm.zRot = -0.47123888F - $$2;
         this.leftArm.xRot = -1.2217305F;
         this.leftArm.yRot = (float) (-Math.PI / 12);
         this.leftArm.zRot = 0.47123888F + $$2;
      } else {
         if ($$0) {
            this.rightArm.xRot = (float) (Math.PI * 7.0 / 6.0);
            this.rightArm.yRot = (float) (Math.PI / 12);
            this.rightArm.zRot = -0.47123888F - $$2;
         }

         if ($$1) {
            this.leftArm.xRot = (float) (Math.PI * 7.0 / 6.0);
            this.leftArm.yRot = (float) (-Math.PI / 12);
            this.leftArm.zRot = 0.47123888F + $$2;
         }
      }
   }

   public void translateToHand(VexRenderState $$0, HumanoidArm $$1, PoseStack $$2) {
      boolean $$3 = $$1 == HumanoidArm.RIGHT;
      ModelPart $$4 = $$3 ? this.rightArm : this.leftArm;
      this.root.translateAndRotate($$2);
      this.body.translateAndRotate($$2);
      $$4.translateAndRotate($$2);
      $$2.scale(0.55F, 0.55F, 0.55F);
      this.offsetStackPosition($$2, $$3);
   }

   private void offsetStackPosition(PoseStack $$0, boolean $$1) {
      if ($$1) {
         $$0.translate(0.046875, -0.15625, 0.078125);
      } else {
         $$0.translate(-0.046875, -0.15625, 0.078125);
      }
   }
}
