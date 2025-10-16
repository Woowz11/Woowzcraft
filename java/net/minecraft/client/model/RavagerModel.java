package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.util.Mth;

public class RavagerModel extends EntityModel<RavagerRenderState> {
   private final ModelPart head;
   private final ModelPart mouth;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart neck;

   public RavagerModel(ModelPart $$0) {
      super($$0);
      this.neck = $$0.getChild("neck");
      this.head = this.neck.getChild("head");
      this.mouth = this.head.getChild("mouth");
      this.rightHindLeg = $$0.getChild("right_hind_leg");
      this.leftHindLeg = $$0.getChild("left_hind_leg");
      this.rightFrontLeg = $$0.getChild("right_front_leg");
      this.leftFrontLeg = $$0.getChild("left_front_leg");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      int $$2 = 16;
      PartDefinition $$3 = $$1.addOrReplaceChild(
         "neck", CubeListBuilder.create().texOffs(68, 73).addBox(-5.0F, -1.0F, -18.0F, 10.0F, 10.0F, 18.0F), PartPose.offset(0.0F, -7.0F, 5.5F)
      );
      PartDefinition $$4 = $$3.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-8.0F, -20.0F, -14.0F, 16.0F, 20.0F, 16.0F)
            .texOffs(0, 0)
            .addBox(-2.0F, -6.0F, -18.0F, 4.0F, 8.0F, 4.0F),
         PartPose.offset(0.0F, 16.0F, -17.0F)
      );
      $$4.addOrReplaceChild(
         "right_horn",
         CubeListBuilder.create().texOffs(74, 55).addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F),
         PartPose.offsetAndRotation(-10.0F, -14.0F, -8.0F, 1.0995574F, 0.0F, 0.0F)
      );
      $$4.addOrReplaceChild(
         "left_horn",
         CubeListBuilder.create().texOffs(74, 55).mirror().addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F),
         PartPose.offsetAndRotation(8.0F, -14.0F, -8.0F, 1.0995574F, 0.0F, 0.0F)
      );
      $$4.addOrReplaceChild(
         "mouth", CubeListBuilder.create().texOffs(0, 36).addBox(-8.0F, 0.0F, -16.0F, 16.0F, 3.0F, 16.0F), PartPose.offset(0.0F, -2.0F, 2.0F)
      );
      $$1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 55)
            .addBox(-7.0F, -10.0F, -7.0F, 14.0F, 16.0F, 20.0F)
            .texOffs(0, 91)
            .addBox(-6.0F, 6.0F, -7.0F, 12.0F, 13.0F, 18.0F),
         PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(96, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(-8.0F, -13.0F, 18.0F)
      );
      $$1.addOrReplaceChild(
         "left_hind_leg", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(8.0F, -13.0F, 18.0F)
      );
      $$1.addOrReplaceChild(
         "right_front_leg", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(-8.0F, -13.0F, -5.0F)
      );
      $$1.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F),
         PartPose.offset(8.0F, -13.0F, -5.0F)
      );
      return LayerDefinition.create($$0, 128, 128);
   }

   public void setupAnim(RavagerRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.stunnedTicksRemaining;
      float $$2 = $$0.attackTicksRemaining;
      int $$3 = 10;
      if ($$2 > 0.0F) {
         float $$4 = Mth.triangleWave($$2, 10.0F);
         float $$5 = (1.0F + $$4) * 0.5F;
         float $$6 = $$5 * $$5 * $$5 * 12.0F;
         float $$7 = $$6 * Mth.sin(this.neck.xRot);
         this.neck.z = -6.5F + $$6;
         this.neck.y = -7.0F - $$7;
         if ($$2 > 5.0F) {
            this.mouth.xRot = Mth.sin((-4.0F + $$2) / 4.0F) * (float) Math.PI * 0.4F;
         } else {
            this.mouth.xRot = (float) (Math.PI / 20) * Mth.sin((float) Math.PI * $$2 / 10.0F);
         }
      } else {
         float $$8 = -1.0F;
         float $$9 = -1.0F * Mth.sin(this.neck.xRot);
         this.neck.x = 0.0F;
         this.neck.y = -7.0F - $$9;
         this.neck.z = 5.5F;
         boolean $$10 = $$1 > 0.0F;
         this.neck.xRot = $$10 ? 0.21991149F : 0.0F;
         this.mouth.xRot = (float) Math.PI * ($$10 ? 0.05F : 0.01F);
         if ($$10) {
            double $$11 = (double)$$1 / 40.0;
            this.neck.x = (float)Math.sin($$11 * 10.0) * 3.0F;
         } else if ((double)$$0.roarAnimation > 0.0) {
            float $$12 = Mth.sin($$0.roarAnimation * (float) Math.PI * 0.25F);
            this.mouth.xRot = (float) (Math.PI / 2) * $$12;
         }
      }

      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      float $$13 = $$0.walkAnimationPos;
      float $$14 = 0.4F * $$0.walkAnimationSpeed;
      this.rightHindLeg.xRot = Mth.cos($$13 * 0.6662F) * $$14;
      this.leftHindLeg.xRot = Mth.cos($$13 * 0.6662F + (float) Math.PI) * $$14;
      this.rightFrontLeg.xRot = Mth.cos($$13 * 0.6662F + (float) Math.PI) * $$14;
      this.leftFrontLeg.xRot = Mth.cos($$13 * 0.6662F) * $$14;
   }
}
