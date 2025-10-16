package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.util.Mth;

public abstract class AbstractEquineModel<T extends EquineRenderState> extends EntityModel<T> {
   private static final float DEG_125 = 2.1816616F;
   private static final float DEG_60 = (float) (Math.PI / 3);
   private static final float DEG_45 = (float) (Math.PI / 4);
   private static final float DEG_30 = (float) (Math.PI / 6);
   private static final float DEG_15 = (float) (Math.PI / 12);
   protected static final String HEAD_PARTS = "head_parts";
   protected static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.2F, 1.36F, 2.7272F, 2.0F, 20.0F, Set.of("head_parts"));
   protected final ModelPart body;
   protected final ModelPart headParts;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart tail;

   public AbstractEquineModel(ModelPart $$0) {
      super($$0);
      this.body = $$0.getChild("body");
      this.headParts = $$0.getChild("head_parts");
      this.rightHindLeg = $$0.getChild("right_hind_leg");
      this.leftHindLeg = $$0.getChild("left_hind_leg");
      this.rightFrontLeg = $$0.getChild("right_front_leg");
      this.leftFrontLeg = $$0.getChild("left_front_leg");
      this.tail = this.body.getChild("tail");
   }

   public static MeshDefinition createBodyMesh(CubeDeformation $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 32).addBox(-5.0F, -8.0F, -17.0F, 10.0F, 10.0F, 22.0F, new CubeDeformation(0.05F)),
         PartPose.offset(0.0F, 11.0F, 5.0F)
      );
      PartDefinition $$4 = $$2.addOrReplaceChild(
         "head_parts",
         CubeListBuilder.create().texOffs(0, 35).addBox(-2.05F, -6.0F, -2.0F, 4.0F, 12.0F, 7.0F),
         PartPose.offsetAndRotation(0.0F, 4.0F, -12.0F, (float) (Math.PI / 6), 0.0F, 0.0F)
      );
      PartDefinition $$5 = $$4.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -11.0F, -2.0F, 6.0F, 5.0F, 7.0F, $$0), PartPose.ZERO
      );
      $$4.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(56, 36).addBox(-1.0F, -11.0F, 5.01F, 2.0F, 16.0F, 2.0F, $$0), PartPose.ZERO);
      $$4.addOrReplaceChild("upper_mouth", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, -11.0F, -7.0F, 4.0F, 5.0F, 5.0F, $$0), PartPose.ZERO);
      $$2.addOrReplaceChild(
         "left_hind_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, $$0),
         PartPose.offset(4.0F, 14.0F, 7.0F)
      );
      $$2.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, $$0), PartPose.offset(-4.0F, 14.0F, 7.0F)
      );
      $$2.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, $$0),
         PartPose.offset(4.0F, 14.0F, -10.0F)
      );
      $$2.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, $$0),
         PartPose.offset(-4.0F, 14.0F, -10.0F)
      );
      $$3.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(42, 36).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 4.0F, $$0),
         PartPose.offsetAndRotation(0.0F, -5.0F, 2.0F, (float) (Math.PI / 6), 0.0F, 0.0F)
      );
      $$5.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(19, 16).addBox(0.55F, -13.0F, 4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.001F)), PartPose.ZERO
      );
      $$5.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(19, 16).addBox(-2.55F, -13.0F, 4.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.001F)), PartPose.ZERO
      );
      return $$1;
   }

   public static MeshDefinition createBabyMesh(CubeDeformation $$0) {
      return BABY_TRANSFORMER.apply(createFullScaleBabyMesh($$0));
   }

   protected static MeshDefinition createFullScaleBabyMesh(CubeDeformation $$0) {
      MeshDefinition $$1 = createBodyMesh($$0);
      PartDefinition $$2 = $$1.getRoot();
      CubeDeformation $$3 = $$0.extend(0.0F, 5.5F, 0.0F);
      $$2.addOrReplaceChild(
         "left_hind_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, $$3),
         PartPose.offset(4.0F, 14.0F, 7.0F)
      );
      $$2.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.0F, 4.0F, 11.0F, 4.0F, $$3), PartPose.offset(-4.0F, 14.0F, 7.0F)
      );
      $$2.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(48, 21).mirror().addBox(-3.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, $$3),
         PartPose.offset(4.0F, 14.0F, -10.0F)
      );
      $$2.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().texOffs(48, 21).addBox(-1.0F, -1.01F, -1.9F, 4.0F, 11.0F, 4.0F, $$3),
         PartPose.offset(-4.0F, 14.0F, -10.0F)
      );
      return $$1;
   }

   public void setupAnim(T $$0) {
      super.setupAnim($$0);
      float $$1 = Mth.clamp($$0.yRot, -20.0F, 20.0F);
      float $$2 = $$0.xRot * (float) (Math.PI / 180.0);
      float $$3 = $$0.walkAnimationSpeed;
      float $$4 = $$0.walkAnimationPos;
      if ($$3 > 0.2F) {
         $$2 += Mth.cos($$4 * 0.8F) * 0.15F * $$3;
      }

      float $$5 = $$0.eatAnimation;
      float $$6 = $$0.standAnimation;
      float $$7 = 1.0F - $$6;
      float $$8 = $$0.feedingAnimation;
      boolean $$9 = $$0.animateTail;
      this.headParts.xRot = (float) (Math.PI / 6) + $$2;
      this.headParts.yRot = $$1 * (float) (Math.PI / 180.0);
      float $$10 = $$0.isInWater ? 0.2F : 1.0F;
      float $$11 = Mth.cos($$10 * $$4 * 0.6662F + (float) Math.PI);
      float $$12 = $$11 * 0.8F * $$3;
      float $$13 = (1.0F - Math.max($$6, $$5)) * ((float) (Math.PI / 6) + $$2 + $$8 * Mth.sin($$0.ageInTicks) * 0.05F);
      this.headParts.xRot = $$6 * ((float) (Math.PI / 12) + $$2) + $$5 * (2.1816616F + Mth.sin($$0.ageInTicks) * 0.05F) + $$13;
      this.headParts.yRot = $$6 * $$1 * (float) (Math.PI / 180.0) + (1.0F - Math.max($$6, $$5)) * this.headParts.yRot;
      float $$14 = $$0.ageScale;
      this.headParts.y += Mth.lerp($$5, Mth.lerp($$6, 0.0F, -8.0F * $$14), 7.0F * $$14);
      this.headParts.z = Mth.lerp($$6, this.headParts.z, -4.0F * $$14);
      this.body.xRot = $$6 * (float) (-Math.PI / 4) + $$7 * this.body.xRot;
      float $$15 = (float) (Math.PI / 12) * $$6;
      float $$16 = Mth.cos($$0.ageInTicks * 0.6F + (float) Math.PI);
      this.leftFrontLeg.y -= 12.0F * $$14 * $$6;
      this.leftFrontLeg.z += 4.0F * $$14 * $$6;
      this.rightFrontLeg.y = this.leftFrontLeg.y;
      this.rightFrontLeg.z = this.leftFrontLeg.z;
      float $$17 = ((float) (-Math.PI / 3) + $$16) * $$6 + $$12 * $$7;
      float $$18 = ((float) (-Math.PI / 3) - $$16) * $$6 - $$12 * $$7;
      this.leftHindLeg.xRot = $$15 - $$11 * 0.5F * $$3 * $$7;
      this.rightHindLeg.xRot = $$15 + $$11 * 0.5F * $$3 * $$7;
      this.leftFrontLeg.xRot = $$17;
      this.rightFrontLeg.xRot = $$18;
      this.tail.xRot = (float) (Math.PI / 6) + $$3 * 0.75F;
      this.tail.y += $$3 * $$14;
      this.tail.z += $$3 * 2.0F * $$14;
      if ($$9) {
         this.tail.yRot = Mth.cos($$0.ageInTicks * 0.7F);
      } else {
         this.tail.yRot = 0.0F;
      }
   }
}
