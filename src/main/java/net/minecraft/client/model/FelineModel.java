package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import net.minecraft.util.Mth;

public class FelineModel<T extends FelineRenderState> extends EntityModel<T> {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 10.0F, 4.0F, Set.of("head"));
   private static final float XO = 0.0F;
   private static final float YO = 16.0F;
   private static final float ZO = -9.0F;
   protected static final float BACK_LEG_Y = 18.0F;
   protected static final float BACK_LEG_Z = 5.0F;
   protected static final float FRONT_LEG_Y = 14.1F;
   private static final float FRONT_LEG_Z = -5.0F;
   private static final String TAIL_1 = "tail1";
   private static final String TAIL_2 = "tail2";
   protected final ModelPart leftHindLeg;
   protected final ModelPart rightHindLeg;
   protected final ModelPart leftFrontLeg;
   protected final ModelPart rightFrontLeg;
   protected final ModelPart tail1;
   protected final ModelPart tail2;
   protected final ModelPart head;
   protected final ModelPart body;

   public FelineModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.body = $$0.getChild("body");
      this.tail1 = $$0.getChild("tail1");
      this.tail2 = $$0.getChild("tail2");
      this.leftHindLeg = $$0.getChild("left_hind_leg");
      this.rightHindLeg = $$0.getChild("right_hind_leg");
      this.leftFrontLeg = $$0.getChild("left_front_leg");
      this.rightFrontLeg = $$0.getChild("right_front_leg");
   }

   public static MeshDefinition createBodyMesh(CubeDeformation $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      CubeDeformation $$3 = new CubeDeformation(-0.02F);
      $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .addBox("main", -2.5F, -2.0F, -3.0F, 5.0F, 4.0F, 5.0F, $$0)
            .addBox("nose", -1.5F, -0.001F, -4.0F, 3, 2, 2, $$0, 0, 24)
            .addBox("ear1", -2.0F, -3.0F, 0.0F, 1, 1, 2, $$0, 0, 10)
            .addBox("ear2", 1.0F, -3.0F, 0.0F, 1, 1, 2, $$0, 6, 10),
         PartPose.offset(0.0F, 15.0F, -9.0F)
      );
      $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(20, 0).addBox(-2.0F, 3.0F, -8.0F, 4.0F, 16.0F, 6.0F, $$0),
         PartPose.offsetAndRotation(0.0F, 12.0F, -10.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "tail1",
         CubeListBuilder.create().texOffs(0, 15).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, $$0),
         PartPose.offsetAndRotation(0.0F, 15.0F, 8.0F, 0.9F, 0.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "tail2", CubeListBuilder.create().texOffs(4, 15).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, $$3), PartPose.offset(0.0F, 20.0F, 14.0F)
      );
      CubeListBuilder $$4 = CubeListBuilder.create().texOffs(8, 13).addBox(-1.0F, 0.0F, 1.0F, 2.0F, 6.0F, 2.0F, $$0);
      $$2.addOrReplaceChild("left_hind_leg", $$4, PartPose.offset(1.1F, 18.0F, 5.0F));
      $$2.addOrReplaceChild("right_hind_leg", $$4, PartPose.offset(-1.1F, 18.0F, 5.0F));
      CubeListBuilder $$5 = CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F, $$0);
      $$2.addOrReplaceChild("left_front_leg", $$5, PartPose.offset(1.2F, 14.1F, -5.0F));
      $$2.addOrReplaceChild("right_front_leg", $$5, PartPose.offset(-1.2F, 14.1F, -5.0F));
      return $$1;
   }

   public void setupAnim(T $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.ageScale;
      if ($$0.isCrouching) {
         this.body.y += 1.0F * $$1;
         this.head.y += 2.0F * $$1;
         this.tail1.y += 1.0F * $$1;
         this.tail2.y += -4.0F * $$1;
         this.tail2.z += 2.0F * $$1;
         this.tail1.xRot = (float) (Math.PI / 2);
         this.tail2.xRot = (float) (Math.PI / 2);
      } else if ($$0.isSprinting) {
         this.tail2.y = this.tail1.y;
         this.tail2.z += 2.0F * $$1;
         this.tail1.xRot = (float) (Math.PI / 2);
         this.tail2.xRot = (float) (Math.PI / 2);
      }

      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      if (!$$0.isSitting) {
         this.body.xRot = (float) (Math.PI / 2);
         float $$2 = $$0.walkAnimationSpeed;
         float $$3 = $$0.walkAnimationPos;
         if ($$0.isSprinting) {
            this.leftHindLeg.xRot = Mth.cos($$3 * 0.6662F) * $$2;
            this.rightHindLeg.xRot = Mth.cos($$3 * 0.6662F + 0.3F) * $$2;
            this.leftFrontLeg.xRot = Mth.cos($$3 * 0.6662F + (float) Math.PI + 0.3F) * $$2;
            this.rightFrontLeg.xRot = Mth.cos($$3 * 0.6662F + (float) Math.PI) * $$2;
            this.tail2.xRot = 1.7278761F + (float) (Math.PI / 10) * Mth.cos($$3) * $$2;
         } else {
            this.leftHindLeg.xRot = Mth.cos($$3 * 0.6662F) * $$2;
            this.rightHindLeg.xRot = Mth.cos($$3 * 0.6662F + (float) Math.PI) * $$2;
            this.leftFrontLeg.xRot = Mth.cos($$3 * 0.6662F + (float) Math.PI) * $$2;
            this.rightFrontLeg.xRot = Mth.cos($$3 * 0.6662F) * $$2;
            if (!$$0.isCrouching) {
               this.tail2.xRot = 1.7278761F + (float) (Math.PI / 4) * Mth.cos($$3) * $$2;
            } else {
               this.tail2.xRot = 1.7278761F + 0.47123894F * Mth.cos($$3) * $$2;
            }
         }
      }

      if ($$0.isSitting) {
         this.body.xRot = (float) (Math.PI / 4);
         this.body.y += -4.0F * $$1;
         this.body.z += 5.0F * $$1;
         this.head.y += -3.3F * $$1;
         this.head.z += 1.0F * $$1;
         this.tail1.y += 8.0F * $$1;
         this.tail1.z += -2.0F * $$1;
         this.tail2.y += 2.0F * $$1;
         this.tail2.z += -0.8F * $$1;
         this.tail1.xRot = 1.7278761F;
         this.tail2.xRot = 2.670354F;
         this.leftFrontLeg.xRot = (float) (-Math.PI / 20);
         this.leftFrontLeg.y += 2.0F * $$1;
         this.leftFrontLeg.z -= 2.0F * $$1;
         this.rightFrontLeg.xRot = (float) (-Math.PI / 20);
         this.rightFrontLeg.y += 2.0F * $$1;
         this.rightFrontLeg.z -= 2.0F * $$1;
         this.leftHindLeg.xRot = (float) (-Math.PI / 2);
         this.leftHindLeg.y += 3.0F * $$1;
         this.leftHindLeg.z -= 4.0F * $$1;
         this.rightHindLeg.xRot = (float) (-Math.PI / 2);
         this.rightHindLeg.y += 3.0F * $$1;
         this.rightHindLeg.z -= 4.0F * $$1;
      }

      if ($$0.lieDownAmount > 0.0F) {
         this.head.zRot = Mth.rotLerp($$0.lieDownAmount, this.head.zRot, -1.2707963F);
         this.head.yRot = Mth.rotLerp($$0.lieDownAmount, this.head.yRot, 1.2707963F);
         this.leftFrontLeg.xRot = -1.2707963F;
         this.rightFrontLeg.xRot = -0.47079635F;
         this.rightFrontLeg.zRot = -0.2F;
         this.rightFrontLeg.x += $$1;
         this.leftHindLeg.xRot = -0.4F;
         this.rightHindLeg.xRot = 0.5F;
         this.rightHindLeg.zRot = -0.5F;
         this.rightHindLeg.x += 0.8F * $$1;
         this.rightHindLeg.y += 2.0F * $$1;
         this.tail1.xRot = Mth.rotLerp($$0.lieDownAmountTail, this.tail1.xRot, 0.8F);
         this.tail2.xRot = Mth.rotLerp($$0.lieDownAmountTail, this.tail2.xRot, -0.4F);
      }

      if ($$0.relaxStateOneAmount > 0.0F) {
         this.head.xRot = Mth.rotLerp($$0.relaxStateOneAmount, this.head.xRot, -0.58177644F);
      }
   }
}
