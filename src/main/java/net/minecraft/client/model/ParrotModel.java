package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Parrot;

public class ParrotModel extends EntityModel<ParrotRenderState> {
   private static final String FEATHER = "feather";
   private final ModelPart body;
   private final ModelPart tail;
   private final ModelPart leftWing;
   private final ModelPart rightWing;
   private final ModelPart head;
   private final ModelPart leftLeg;
   private final ModelPart rightLeg;

   public ParrotModel(ModelPart $$0) {
      super($$0);
      this.body = $$0.getChild("body");
      this.tail = $$0.getChild("tail");
      this.leftWing = $$0.getChild("left_wing");
      this.rightWing = $$0.getChild("right_wing");
      this.head = $$0.getChild("head");
      this.leftLeg = $$0.getChild("left_leg");
      this.rightLeg = $$0.getChild("right_leg");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(2, 8).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, 16.5F, -3.0F, 0.4937F, 0.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(22, 1).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 4.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 21.07F, 1.16F, 1.015F, 0.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(19, 8).addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F),
         PartPose.offsetAndRotation(1.5F, 16.94F, -2.76F, -0.6981F, (float) -Math.PI, 0.0F)
      );
      $$1.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(19, 8).addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F),
         PartPose.offsetAndRotation(-1.5F, 16.94F, -2.76F, -0.6981F, (float) -Math.PI, 0.0F)
      );
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(2, 2).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 15.69F, -2.76F)
      );
      $$2.addOrReplaceChild(
         "head2", CubeListBuilder.create().texOffs(10, 0).addBox(-1.0F, -0.5F, -2.0F, 2.0F, 1.0F, 4.0F), PartPose.offset(0.0F, -2.0F, -1.0F)
      );
      $$2.addOrReplaceChild(
         "beak1", CubeListBuilder.create().texOffs(11, 7).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, -0.5F, -1.5F)
      );
      $$2.addOrReplaceChild(
         "beak2", CubeListBuilder.create().texOffs(16, 7).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, -1.75F, -2.45F)
      );
      $$2.addOrReplaceChild(
         "feather",
         CubeListBuilder.create().texOffs(2, 18).addBox(0.0F, -4.0F, -2.0F, 0.0F, 5.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -2.15F, 0.15F, -0.2214F, 0.0F, 0.0F)
      );
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(14, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F);
      $$1.addOrReplaceChild("left_leg", $$3, PartPose.offsetAndRotation(1.0F, 22.0F, -1.05F, -0.0299F, 0.0F, 0.0F));
      $$1.addOrReplaceChild("right_leg", $$3, PartPose.offsetAndRotation(-1.0F, 22.0F, -1.05F, -0.0299F, 0.0F, 0.0F));
      return LayerDefinition.create($$0, 32, 32);
   }

   public void setupAnim(ParrotRenderState $$0) {
      super.setupAnim($$0);
      this.prepare($$0.pose);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      switch($$0.pose.ordinal()) {
         case 1:
            this.leftLeg.xRot += Mth.cos($$0.walkAnimationPos * 0.6662F) * 1.4F * $$0.walkAnimationSpeed;
            this.rightLeg.xRot += Mth.cos($$0.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * $$0.walkAnimationSpeed;
         case 0:
         case 4:
         default:
            float $$3 = $$0.flapAngle * 0.3F;
            this.head.y += $$3;
            this.tail.xRot += Mth.cos($$0.walkAnimationPos * 0.6662F) * 0.3F * $$0.walkAnimationSpeed;
            this.tail.y += $$3;
            this.body.y += $$3;
            this.leftWing.zRot = -0.0873F - $$0.flapAngle;
            this.leftWing.y += $$3;
            this.rightWing.zRot = 0.0873F + $$0.flapAngle;
            this.rightWing.y += $$3;
            this.leftLeg.y += $$3;
            this.rightLeg.y += $$3;
         case 2:
            break;
         case 3:
            float $$1 = Mth.cos($$0.ageInTicks);
            float $$2 = Mth.sin($$0.ageInTicks);
            this.head.x += $$1;
            this.head.y += $$2;
            this.head.xRot = 0.0F;
            this.head.yRot = 0.0F;
            this.head.zRot = Mth.sin($$0.ageInTicks) * 0.4F;
            this.body.x += $$1;
            this.body.y += $$2;
            this.leftWing.zRot = -0.0873F - $$0.flapAngle;
            this.leftWing.x += $$1;
            this.leftWing.y += $$2;
            this.rightWing.zRot = 0.0873F + $$0.flapAngle;
            this.rightWing.x += $$1;
            this.rightWing.y += $$2;
            this.tail.x += $$1;
            this.tail.y += $$2;
      }
   }

   private void prepare(ParrotModel.Pose $$0) {
      switch($$0.ordinal()) {
         case 0:
            this.leftLeg.xRot += (float) (Math.PI * 2.0 / 9.0);
            this.rightLeg.xRot += (float) (Math.PI * 2.0 / 9.0);
         case 1:
         case 4:
         default:
            break;
         case 2:
            float $$1 = 1.9F;
            ++this.head.y;
            this.tail.xRot += (float) (Math.PI / 6);
            ++this.tail.y;
            ++this.body.y;
            this.leftWing.zRot = -0.0873F;
            ++this.leftWing.y;
            this.rightWing.zRot = 0.0873F;
            ++this.rightWing.y;
            ++this.leftLeg.y;
            ++this.rightLeg.y;
            ++this.leftLeg.xRot;
            ++this.rightLeg.xRot;
            break;
         case 3:
            this.leftLeg.zRot = (float) (-Math.PI / 9);
            this.rightLeg.zRot = (float) (Math.PI / 9);
      }
   }

   public static ParrotModel.Pose getPose(Parrot $$0) {
      if ($$0.isPartyParrot()) {
         return ParrotModel.Pose.PARTY;
      } else if ($$0.isInSittingPose()) {
         return ParrotModel.Pose.SITTING;
      } else {
         return $$0.isFlying() ? ParrotModel.Pose.FLYING : ParrotModel.Pose.STANDING;
      }
   }

   public static enum Pose {
      FLYING,
      STANDING,
      SITTING,
      PARTY,
      ON_SHOULDER;
   }
}
