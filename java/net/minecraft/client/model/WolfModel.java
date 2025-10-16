package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.Mth;

public class WolfModel extends EntityModel<WolfRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(Set.of("head"));
   private static final String REAL_HEAD = "real_head";
   private static final String UPPER_BODY = "upper_body";
   private static final String REAL_TAIL = "real_tail";
   private final ModelPart head;
   private final ModelPart realHead;
   private final ModelPart body;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart tail;
   private final ModelPart realTail;
   private final ModelPart upperBody;
   private static final int LEG_SIZE = 8;

   public WolfModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.realHead = this.head.getChild("real_head");
      this.body = $$0.getChild("body");
      this.upperBody = $$0.getChild("upper_body");
      this.rightHindLeg = $$0.getChild("right_hind_leg");
      this.leftHindLeg = $$0.getChild("left_hind_leg");
      this.rightFrontLeg = $$0.getChild("right_front_leg");
      this.leftFrontLeg = $$0.getChild("left_front_leg");
      this.tail = $$0.getChild("tail");
      this.realTail = this.tail.getChild("real_tail");
   }

   public static MeshDefinition createMeshDefinition(CubeDeformation $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      float $$3 = 13.5F;
      PartDefinition $$4 = $$2.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(-1.0F, 13.5F, -7.0F));
      $$4.addOrReplaceChild(
         "real_head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, $$0)
            .texOffs(16, 14)
            .addBox(-2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, $$0)
            .texOffs(16, 14)
            .addBox(2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, $$0)
            .texOffs(0, 10)
            .addBox(-0.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F, $$0),
         PartPose.ZERO
      );
      $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(18, 14).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, $$0),
         PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "upper_body",
         CubeListBuilder.create().texOffs(21, 0).addBox(-3.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, $$0),
         PartPose.offsetAndRotation(-1.0F, 14.0F, -3.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      CubeListBuilder $$5 = CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, $$0);
      CubeListBuilder $$6 = CubeListBuilder.create().mirror().texOffs(0, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, $$0);
      $$2.addOrReplaceChild("right_hind_leg", $$6, PartPose.offset(-2.5F, 16.0F, 7.0F));
      $$2.addOrReplaceChild("left_hind_leg", $$5, PartPose.offset(0.5F, 16.0F, 7.0F));
      $$2.addOrReplaceChild("right_front_leg", $$6, PartPose.offset(-2.5F, 16.0F, -4.0F));
      $$2.addOrReplaceChild("left_front_leg", $$5, PartPose.offset(0.5F, 16.0F, -4.0F));
      PartDefinition $$7 = $$2.addOrReplaceChild(
         "tail", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 12.0F, 8.0F, (float) (Math.PI / 5), 0.0F, 0.0F)
      );
      $$7.addOrReplaceChild("real_tail", CubeListBuilder.create().texOffs(9, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, $$0), PartPose.ZERO);
      return $$1;
   }

   public void setupAnim(WolfRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.walkAnimationPos;
      float $$2 = $$0.walkAnimationSpeed;
      if ($$0.isAngry) {
         this.tail.yRot = 0.0F;
      } else {
         this.tail.yRot = Mth.cos($$1 * 0.6662F) * 1.4F * $$2;
      }

      if ($$0.isSitting) {
         float $$3 = $$0.ageScale;
         this.upperBody.y += 2.0F * $$3;
         this.upperBody.xRot = (float) (Math.PI * 2.0 / 5.0);
         this.upperBody.yRot = 0.0F;
         this.body.y += 4.0F * $$3;
         this.body.z -= 2.0F * $$3;
         this.body.xRot = (float) (Math.PI / 4);
         this.tail.y += 9.0F * $$3;
         this.tail.z -= 2.0F * $$3;
         this.rightHindLeg.y += 6.7F * $$3;
         this.rightHindLeg.z -= 5.0F * $$3;
         this.rightHindLeg.xRot = (float) (Math.PI * 3.0 / 2.0);
         this.leftHindLeg.y += 6.7F * $$3;
         this.leftHindLeg.z -= 5.0F * $$3;
         this.leftHindLeg.xRot = (float) (Math.PI * 3.0 / 2.0);
         this.rightFrontLeg.xRot = 5.811947F;
         this.rightFrontLeg.x += 0.01F * $$3;
         this.rightFrontLeg.y += 1.0F * $$3;
         this.leftFrontLeg.xRot = 5.811947F;
         this.leftFrontLeg.x -= 0.01F * $$3;
         this.leftFrontLeg.y += 1.0F * $$3;
      } else {
         this.rightHindLeg.xRot = Mth.cos($$1 * 0.6662F) * 1.4F * $$2;
         this.leftHindLeg.xRot = Mth.cos($$1 * 0.6662F + (float) Math.PI) * 1.4F * $$2;
         this.rightFrontLeg.xRot = Mth.cos($$1 * 0.6662F + (float) Math.PI) * 1.4F * $$2;
         this.leftFrontLeg.xRot = Mth.cos($$1 * 0.6662F) * 1.4F * $$2;
      }

      this.realHead.zRot = $$0.headRollAngle + $$0.getBodyRollAngle(0.0F);
      this.upperBody.zRot = $$0.getBodyRollAngle(-0.08F);
      this.body.zRot = $$0.getBodyRollAngle(-0.16F);
      this.realTail.zRot = $$0.getBodyRollAngle(-0.2F);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.tail.xRot = $$0.tailAngle;
   }
}
