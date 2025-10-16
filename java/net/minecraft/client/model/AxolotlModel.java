package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.util.Mth;

public class AxolotlModel extends EntityModel<AxolotlRenderState> {
   public static final float SWIMMING_LEG_XROT = 1.8849558F;
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private final ModelPart tail;
   private final ModelPart leftHindLeg;
   private final ModelPart rightHindLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart body;
   private final ModelPart head;
   private final ModelPart topGills;
   private final ModelPart leftGills;
   private final ModelPart rightGills;

   public AxolotlModel(ModelPart $$0) {
      super($$0);
      this.body = $$0.getChild("body");
      this.head = this.body.getChild("head");
      this.rightHindLeg = this.body.getChild("right_hind_leg");
      this.leftHindLeg = this.body.getChild("left_hind_leg");
      this.rightFrontLeg = this.body.getChild("right_front_leg");
      this.leftFrontLeg = this.body.getChild("left_front_leg");
      this.tail = this.body.getChild("tail");
      this.topGills = this.head.getChild("top_gills");
      this.leftGills = this.head.getChild("left_gills");
      this.rightGills = this.head.getChild("right_gills");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 11).addBox(-4.0F, -2.0F, -9.0F, 8.0F, 4.0F, 10.0F).texOffs(2, 17).addBox(0.0F, -3.0F, -8.0F, 0.0F, 5.0F, 9.0F),
         PartPose.offset(0.0F, 20.0F, 5.0F)
      );
      CubeDeformation $$3 = new CubeDeformation(0.001F);
      PartDefinition $$4 = $$2.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 1).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 5.0F, $$3), PartPose.offset(0.0F, 0.0F, -9.0F)
      );
      CubeListBuilder $$5 = CubeListBuilder.create().texOffs(3, 37).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 0.0F, $$3);
      CubeListBuilder $$6 = CubeListBuilder.create().texOffs(0, 40).addBox(-3.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, $$3);
      CubeListBuilder $$7 = CubeListBuilder.create().texOffs(11, 40).addBox(0.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, $$3);
      $$4.addOrReplaceChild("top_gills", $$5, PartPose.offset(0.0F, -3.0F, -1.0F));
      $$4.addOrReplaceChild("left_gills", $$6, PartPose.offset(-4.0F, 0.0F, -1.0F));
      $$4.addOrReplaceChild("right_gills", $$7, PartPose.offset(4.0F, 0.0F, -1.0F));
      CubeListBuilder $$8 = CubeListBuilder.create().texOffs(2, 13).addBox(-1.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, $$3);
      CubeListBuilder $$9 = CubeListBuilder.create().texOffs(2, 13).addBox(-2.0F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, $$3);
      $$2.addOrReplaceChild("right_hind_leg", $$9, PartPose.offset(-3.5F, 1.0F, -1.0F));
      $$2.addOrReplaceChild("left_hind_leg", $$8, PartPose.offset(3.5F, 1.0F, -1.0F));
      $$2.addOrReplaceChild("right_front_leg", $$9, PartPose.offset(-3.5F, 1.0F, -8.0F));
      $$2.addOrReplaceChild("left_front_leg", $$8, PartPose.offset(3.5F, 1.0F, -8.0F));
      $$2.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(2, 19).addBox(0.0F, -3.0F, 0.0F, 0.0F, 5.0F, 12.0F), PartPose.offset(0.0F, 0.0F, 1.0F));
      return LayerDefinition.create($$0, 64, 64);
   }

   public void setupAnim(AxolotlRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.playingDeadFactor;
      float $$2 = $$0.inWaterFactor;
      float $$3 = $$0.onGroundFactor;
      float $$4 = $$0.movingFactor;
      float $$5 = 1.0F - $$4;
      float $$6 = 1.0F - Math.min($$3, $$4);
      this.body.yRot += $$0.yRot * (float) (Math.PI / 180.0);
      this.setupSwimmingAnimation($$0.ageInTicks, $$0.xRot, Math.min($$4, $$2));
      this.setupWaterHoveringAnimation($$0.ageInTicks, Math.min($$5, $$2));
      this.setupGroundCrawlingAnimation($$0.ageInTicks, Math.min($$4, $$3));
      this.setupLayStillOnGroundAnimation($$0.ageInTicks, Math.min($$5, $$3));
      this.setupPlayDeadAnimation($$1);
      this.applyMirrorLegRotations($$6);
   }

   private void setupLayStillOnGroundAnimation(float $$0, float $$1) {
      if (!($$1 <= 1.0E-5F)) {
         float $$2 = $$0 * 0.09F;
         float $$3 = Mth.sin($$2);
         float $$4 = Mth.cos($$2);
         float $$5 = $$3 * $$3 - 2.0F * $$3;
         float $$6 = $$4 * $$4 - 3.0F * $$3;
         this.head.xRot += -0.09F * $$5 * $$1;
         this.head.zRot += -0.2F * $$1;
         this.tail.yRot += (-0.1F + 0.1F * $$5) * $$1;
         float $$7 = (0.6F + 0.05F * $$6) * $$1;
         this.topGills.xRot += $$7;
         this.leftGills.yRot -= $$7;
         this.rightGills.yRot += $$7;
         this.leftHindLeg.xRot += 1.1F * $$1;
         this.leftHindLeg.yRot += 1.0F * $$1;
         this.leftFrontLeg.xRot += 0.8F * $$1;
         this.leftFrontLeg.yRot += 2.3F * $$1;
         this.leftFrontLeg.zRot -= 0.5F * $$1;
      }
   }

   private void setupGroundCrawlingAnimation(float $$0, float $$1) {
      if (!($$1 <= 1.0E-5F)) {
         float $$2 = $$0 * 0.11F;
         float $$3 = Mth.cos($$2);
         float $$4 = ($$3 * $$3 - 2.0F * $$3) / 5.0F;
         float $$5 = 0.7F * $$3;
         float $$6 = 0.09F * $$3 * $$1;
         this.head.yRot += $$6;
         this.tail.yRot += $$6;
         float $$7 = (0.6F - 0.08F * ($$3 * $$3 + 2.0F * Mth.sin($$2))) * $$1;
         this.topGills.xRot += $$7;
         this.leftGills.yRot -= $$7;
         this.rightGills.yRot += $$7;
         float $$8 = 0.9424779F * $$1;
         float $$9 = 1.0995574F * $$1;
         this.leftHindLeg.xRot += $$8;
         this.leftHindLeg.yRot += (1.5F - $$4) * $$1;
         this.leftHindLeg.zRot += -0.1F * $$1;
         this.leftFrontLeg.xRot += $$9;
         this.leftFrontLeg.yRot += ((float) (Math.PI / 2) - $$5) * $$1;
         this.rightHindLeg.xRot += $$8;
         this.rightHindLeg.yRot += (-1.0F - $$4) * $$1;
         this.rightFrontLeg.xRot += $$9;
         this.rightFrontLeg.yRot += ((float) (-Math.PI / 2) - $$5) * $$1;
      }
   }

   private void setupWaterHoveringAnimation(float $$0, float $$1) {
      if (!($$1 <= 1.0E-5F)) {
         float $$2 = $$0 * 0.075F;
         float $$3 = Mth.cos($$2);
         float $$4 = Mth.sin($$2) * 0.15F;
         float $$5 = (-0.15F + 0.075F * $$3) * $$1;
         this.body.xRot += $$5;
         this.body.y -= $$4 * $$1;
         this.head.xRot -= $$5;
         this.topGills.xRot += 0.2F * $$3 * $$1;
         float $$6 = (-0.3F * $$3 - 0.19F) * $$1;
         this.leftGills.yRot += $$6;
         this.rightGills.yRot -= $$6;
         this.leftHindLeg.xRot += ((float) (Math.PI * 3.0 / 4.0) - $$3 * 0.11F) * $$1;
         this.leftHindLeg.yRot += 0.47123894F * $$1;
         this.leftHindLeg.zRot += 1.7278761F * $$1;
         this.leftFrontLeg.xRot += ((float) (Math.PI / 4) - $$3 * 0.2F) * $$1;
         this.leftFrontLeg.yRot += 2.042035F * $$1;
         this.tail.yRot += 0.5F * $$3 * $$1;
      }
   }

   private void setupSwimmingAnimation(float $$0, float $$1, float $$2) {
      if (!($$2 <= 1.0E-5F)) {
         float $$3 = $$0 * 0.33F;
         float $$4 = Mth.sin($$3);
         float $$5 = Mth.cos($$3);
         float $$6 = 0.13F * $$4;
         this.body.xRot += ($$1 * (float) (Math.PI / 180.0) + $$6) * $$2;
         this.head.xRot -= $$6 * 1.8F * $$2;
         this.body.y -= 0.45F * $$5 * $$2;
         this.topGills.xRot += (-0.5F * $$4 - 0.8F) * $$2;
         float $$7 = (0.3F * $$4 + 0.9F) * $$2;
         this.leftGills.yRot += $$7;
         this.rightGills.yRot -= $$7;
         this.tail.yRot += 0.3F * Mth.cos($$3 * 0.9F) * $$2;
         this.leftHindLeg.xRot += 1.8849558F * $$2;
         this.leftHindLeg.yRot += -0.4F * $$4 * $$2;
         this.leftHindLeg.zRot += (float) (Math.PI / 2) * $$2;
         this.leftFrontLeg.xRot += 1.8849558F * $$2;
         this.leftFrontLeg.yRot += (-0.2F * $$5 - 0.1F) * $$2;
         this.leftFrontLeg.zRot += (float) (Math.PI / 2) * $$2;
      }
   }

   private void setupPlayDeadAnimation(float $$0) {
      if (!($$0 <= 1.0E-5F)) {
         this.leftHindLeg.xRot += 1.4137167F * $$0;
         this.leftHindLeg.yRot += 1.0995574F * $$0;
         this.leftHindLeg.zRot += (float) (Math.PI / 4) * $$0;
         this.leftFrontLeg.xRot += (float) (Math.PI / 4) * $$0;
         this.leftFrontLeg.yRot += 2.042035F * $$0;
         this.body.xRot += -0.15F * $$0;
         this.body.zRot += 0.35F * $$0;
      }
   }

   private void applyMirrorLegRotations(float $$0) {
      if (!($$0 <= 1.0E-5F)) {
         this.rightHindLeg.xRot += this.leftHindLeg.xRot * $$0;
         ModelPart var2 = this.rightHindLeg;
         var2.yRot += -this.leftHindLeg.yRot * $$0;
         var2 = this.rightHindLeg;
         var2.zRot += -this.leftHindLeg.zRot * $$0;
         this.rightFrontLeg.xRot += this.leftFrontLeg.xRot * $$0;
         var2 = this.rightFrontLeg;
         var2.yRot += -this.leftFrontLeg.yRot * $$0;
         var2 = this.rightFrontLeg;
         var2.zRot += -this.leftFrontLeg.zRot * $$0;
      }
   }
}
