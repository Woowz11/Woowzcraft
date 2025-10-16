package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public class HumanoidModel<T extends HumanoidRenderState> extends EntityModel<T> implements ArmedModel<T>, HeadedModel {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F, Set.of("head"));
   public static final float OVERLAY_SCALE = 0.25F;
   public static final float HAT_OVERLAY_SCALE = 0.5F;
   public static final float LEGGINGS_OVERLAY_SCALE = -0.1F;
   private static final float DUCK_WALK_ROTATION = 0.005F;
   private static final float SPYGLASS_ARM_ROT_Y = (float) (Math.PI / 12);
   private static final float SPYGLASS_ARM_ROT_X = 1.9198622F;
   private static final float SPYGLASS_ARM_CROUCH_ROT_X = (float) (Math.PI / 12);
   private static final float HIGHEST_SHIELD_BLOCKING_ANGLE = (float) (-Math.PI * 4.0 / 9.0);
   private static final float LOWEST_SHIELD_BLOCKING_ANGLE = 0.43633232F;
   private static final float HORIZONTAL_SHIELD_MOVEMENT_LIMIT = (float) (Math.PI / 6);
   public static final float TOOT_HORN_XROT_BASE = 1.4835298F;
   public static final float TOOT_HORN_YROT_BASE = (float) (Math.PI / 6);
   public final ModelPart head;
   public final ModelPart hat;
   public final ModelPart body;
   public final ModelPart rightArm;
   public final ModelPart leftArm;
   public final ModelPart rightLeg;
   public final ModelPart leftLeg;

   public HumanoidModel(ModelPart $$0) {
      this($$0, RenderType::entityCutoutNoCull);
   }

   public HumanoidModel(ModelPart $$0, Function<ResourceLocation, RenderType> $$1) {
      super($$0, $$1);
      this.head = $$0.getChild("head");
      this.hat = this.head.getChild("hat");
      this.body = $$0.getChild("body");
      this.rightArm = $$0.getChild("right_arm");
      this.leftArm = $$0.getChild("left_arm");
      this.rightLeg = $$0.getChild("right_leg");
      this.leftLeg = $$0.getChild("left_leg");
   }

   public static MeshDefinition createMesh(CubeDeformation $$0, float $$1) {
      MeshDefinition $$2 = new MeshDefinition();
      PartDefinition $$3 = $$2.getRoot();
      PartDefinition $$4 = $$3.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, $$0), PartPose.offset(0.0F, 0.0F + $$1, 0.0F)
      );
      $$4.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, $$0.extend(0.5F)), PartPose.ZERO);
      $$3.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, $$0), PartPose.offset(0.0F, 0.0F + $$1, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0), PartPose.offset(-5.0F, 2.0F + $$1, 0.0F)
      );
      $$3.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0),
         PartPose.offset(5.0F, 2.0F + $$1, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0), PartPose.offset(-1.9F, 12.0F + $$1, 0.0F)
      );
      $$3.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0),
         PartPose.offset(1.9F, 12.0F + $$1, 0.0F)
      );
      return $$2;
   }

   public static ArmorModelSet<MeshDefinition> createArmorMeshSet(CubeDeformation $$0, CubeDeformation $$1) {
      return createArmorMeshSet(HumanoidModel::createBaseArmorMesh, $$0, $$1);
   }

   protected static ArmorModelSet<MeshDefinition> createArmorMeshSet(Function<CubeDeformation, MeshDefinition> $$0, CubeDeformation $$1, CubeDeformation $$2) {
      MeshDefinition $$3 = (MeshDefinition)$$0.apply($$2);
      $$3.getRoot().retainPartsAndChildren(Set.of("head"));
      MeshDefinition $$4 = (MeshDefinition)$$0.apply($$2);
      $$4.getRoot().retainExactParts(Set.of("body", "left_arm", "right_arm"));
      MeshDefinition $$5 = (MeshDefinition)$$0.apply($$1);
      $$5.getRoot().retainExactParts(Set.of("left_leg", "right_leg", "body"));
      MeshDefinition $$6 = (MeshDefinition)$$0.apply($$2);
      $$6.getRoot().retainExactParts(Set.of("left_leg", "right_leg"));
      return new ArmorModelSet<>($$3, $$4, $$5, $$6);
   }

   private static MeshDefinition createBaseArmorMesh(CubeDeformation $$0) {
      MeshDefinition $$1 = createMesh($$0, 0.0F);
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(-0.1F)),
         PartPose.offset(-1.9F, 12.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(-0.1F)),
         PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      return $$1;
   }

   public void setupAnim(T $$0) {
      super.setupAnim($$0);
      HumanoidModel.ArmPose $$1 = $$0.leftArmPose;
      HumanoidModel.ArmPose $$2 = $$0.rightArmPose;
      float $$3 = $$0.swimAmount;
      boolean $$4 = $$0.isFallFlying;
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      if ($$4) {
         this.head.xRot = (float) (-Math.PI / 4);
      } else if ($$3 > 0.0F) {
         this.head.xRot = Mth.rotLerpRad($$3, this.head.xRot, (float) (-Math.PI / 4));
      }

      float $$5 = $$0.walkAnimationPos;
      float $$6 = $$0.walkAnimationSpeed;
      this.rightArm.xRot = Mth.cos($$5 * 0.6662F + (float) Math.PI) * 2.0F * $$6 * 0.5F / $$0.speedValue;
      this.leftArm.xRot = Mth.cos($$5 * 0.6662F) * 2.0F * $$6 * 0.5F / $$0.speedValue;
      this.rightLeg.xRot = Mth.cos($$5 * 0.6662F) * 1.4F * $$6 / $$0.speedValue;
      this.leftLeg.xRot = Mth.cos($$5 * 0.6662F + (float) Math.PI) * 1.4F * $$6 / $$0.speedValue;
      this.rightLeg.yRot = 0.005F;
      this.leftLeg.yRot = -0.005F;
      this.rightLeg.zRot = 0.005F;
      this.leftLeg.zRot = -0.005F;
      if ($$0.isPassenger) {
         this.rightArm.xRot += (float) (-Math.PI / 5);
         this.leftArm.xRot += (float) (-Math.PI / 5);
         this.rightLeg.xRot = -1.4137167F;
         this.rightLeg.yRot = (float) (Math.PI / 10);
         this.rightLeg.zRot = 0.07853982F;
         this.leftLeg.xRot = -1.4137167F;
         this.leftLeg.yRot = (float) (-Math.PI / 10);
         this.leftLeg.zRot = -0.07853982F;
      }

      boolean $$7 = $$0.mainArm == HumanoidArm.RIGHT;
      if ($$0.isUsingItem) {
         boolean $$8 = $$0.useItemHand == InteractionHand.MAIN_HAND;
         if ($$8 == $$7) {
            this.poseRightArm($$0, $$2);
         } else {
            this.poseLeftArm($$0, $$1);
         }
      } else {
         boolean $$9 = $$7 ? $$1.isTwoHanded() : $$2.isTwoHanded();
         if ($$7 != $$9) {
            this.poseLeftArm($$0, $$1);
            this.poseRightArm($$0, $$2);
         } else {
            this.poseRightArm($$0, $$2);
            this.poseLeftArm($$0, $$1);
         }
      }

      this.setupAttackAnimation($$0, $$0.ageInTicks);
      if ($$0.isCrouching) {
         this.body.xRot = 0.5F;
         this.rightArm.xRot += 0.4F;
         this.leftArm.xRot += 0.4F;
         this.rightLeg.z += 4.0F;
         this.leftLeg.z += 4.0F;
         this.head.y += 4.2F;
         this.body.y += 3.2F;
         this.leftArm.y += 3.2F;
         this.rightArm.y += 3.2F;
      }

      if ($$2 != HumanoidModel.ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.rightArm, $$0.ageInTicks, 1.0F);
      }

      if ($$1 != HumanoidModel.ArmPose.SPYGLASS) {
         AnimationUtils.bobModelPart(this.leftArm, $$0.ageInTicks, -1.0F);
      }

      if ($$3 > 0.0F) {
         float $$10 = $$5 % 26.0F;
         HumanoidArm $$11 = $$0.attackArm;
         float $$12 = $$11 == HumanoidArm.RIGHT && $$0.attackTime > 0.0F ? 0.0F : $$3;
         float $$13 = $$11 == HumanoidArm.LEFT && $$0.attackTime > 0.0F ? 0.0F : $$3;
         if (!$$0.isUsingItem) {
            if ($$10 < 14.0F) {
               this.leftArm.xRot = Mth.rotLerpRad($$13, this.leftArm.xRot, 0.0F);
               this.rightArm.xRot = Mth.lerp($$12, this.rightArm.xRot, 0.0F);
               this.leftArm.yRot = Mth.rotLerpRad($$13, this.leftArm.yRot, (float) Math.PI);
               this.rightArm.yRot = Mth.lerp($$12, this.rightArm.yRot, (float) Math.PI);
               this.leftArm.zRot = Mth.rotLerpRad(
                  $$13, this.leftArm.zRot, (float) Math.PI + 1.8707964F * this.quadraticArmUpdate($$10) / this.quadraticArmUpdate(14.0F)
               );
               this.rightArm.zRot = Mth.lerp(
                  $$12, this.rightArm.zRot, (float) Math.PI - 1.8707964F * this.quadraticArmUpdate($$10) / this.quadraticArmUpdate(14.0F)
               );
            } else if ($$10 >= 14.0F && $$10 < 22.0F) {
               float $$14 = ($$10 - 14.0F) / 8.0F;
               this.leftArm.xRot = Mth.rotLerpRad($$13, this.leftArm.xRot, (float) (Math.PI / 2) * $$14);
               this.rightArm.xRot = Mth.lerp($$12, this.rightArm.xRot, (float) (Math.PI / 2) * $$14);
               this.leftArm.yRot = Mth.rotLerpRad($$13, this.leftArm.yRot, (float) Math.PI);
               this.rightArm.yRot = Mth.lerp($$12, this.rightArm.yRot, (float) Math.PI);
               this.leftArm.zRot = Mth.rotLerpRad($$13, this.leftArm.zRot, 5.012389F - 1.8707964F * $$14);
               this.rightArm.zRot = Mth.lerp($$12, this.rightArm.zRot, 1.2707963F + 1.8707964F * $$14);
            } else if ($$10 >= 22.0F && $$10 < 26.0F) {
               float $$15 = ($$10 - 22.0F) / 4.0F;
               this.leftArm.xRot = Mth.rotLerpRad($$13, this.leftArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * $$15);
               this.rightArm.xRot = Mth.lerp($$12, this.rightArm.xRot, (float) (Math.PI / 2) - (float) (Math.PI / 2) * $$15);
               this.leftArm.yRot = Mth.rotLerpRad($$13, this.leftArm.yRot, (float) Math.PI);
               this.rightArm.yRot = Mth.lerp($$12, this.rightArm.yRot, (float) Math.PI);
               this.leftArm.zRot = Mth.rotLerpRad($$13, this.leftArm.zRot, (float) Math.PI);
               this.rightArm.zRot = Mth.lerp($$12, this.rightArm.zRot, (float) Math.PI);
            }
         }

         float $$16 = 0.3F;
         float $$17 = 0.33333334F;
         this.leftLeg.xRot = Mth.lerp($$3, this.leftLeg.xRot, 0.3F * Mth.cos($$5 * 0.33333334F + (float) Math.PI));
         this.rightLeg.xRot = Mth.lerp($$3, this.rightLeg.xRot, 0.3F * Mth.cos($$5 * 0.33333334F));
      }
   }

   private void poseRightArm(T $$0, HumanoidModel.ArmPose $$1) {
      switch($$1.ordinal()) {
         case 0:
            this.rightArm.yRot = 0.0F;
            break;
         case 1:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) (Math.PI / 10);
            this.rightArm.yRot = 0.0F;
            break;
         case 2:
            this.poseBlockingArm(this.rightArm, true);
            break;
         case 3:
            this.rightArm.yRot = -0.1F + this.head.yRot;
            this.leftArm.yRot = 0.1F + this.head.yRot + 0.4F;
            this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            this.leftArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            break;
         case 4:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) Math.PI;
            this.rightArm.yRot = 0.0F;
            break;
         case 5:
            AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, $$0.maxCrossbowChargeDuration, $$0.ticksUsingItem, true);
            break;
         case 6:
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, true);
            break;
         case 7:
            this.rightArm.xRot = Mth.clamp(this.head.xRot - 1.9198622F - ($$0.isCrouching ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F);
            this.rightArm.yRot = this.head.yRot - (float) (Math.PI / 12);
            break;
         case 8:
            this.rightArm.xRot = Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
            this.rightArm.yRot = this.head.yRot - (float) (Math.PI / 6);
            break;
         case 9:
            this.rightArm.xRot = this.rightArm.xRot * 0.5F - (float) (Math.PI / 5);
            this.rightArm.yRot = 0.0F;
      }
   }

   private void poseLeftArm(T $$0, HumanoidModel.ArmPose $$1) {
      switch($$1.ordinal()) {
         case 0:
            this.leftArm.yRot = 0.0F;
            break;
         case 1:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) (Math.PI / 10);
            this.leftArm.yRot = 0.0F;
            break;
         case 2:
            this.poseBlockingArm(this.leftArm, false);
            break;
         case 3:
            this.rightArm.yRot = -0.1F + this.head.yRot - 0.4F;
            this.leftArm.yRot = 0.1F + this.head.yRot;
            this.rightArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            this.leftArm.xRot = (float) (-Math.PI / 2) + this.head.xRot;
            break;
         case 4:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) Math.PI;
            this.leftArm.yRot = 0.0F;
            break;
         case 5:
            AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, $$0.maxCrossbowChargeDuration, $$0.ticksUsingItem, false);
            break;
         case 6:
            AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, false);
            break;
         case 7:
            this.leftArm.xRot = Mth.clamp(this.head.xRot - 1.9198622F - ($$0.isCrouching ? (float) (Math.PI / 12) : 0.0F), -2.4F, 3.3F);
            this.leftArm.yRot = this.head.yRot + (float) (Math.PI / 12);
            break;
         case 8:
            this.leftArm.xRot = Mth.clamp(this.head.xRot, -1.2F, 1.2F) - 1.4835298F;
            this.leftArm.yRot = this.head.yRot + (float) (Math.PI / 6);
            break;
         case 9:
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - (float) (Math.PI / 5);
            this.leftArm.yRot = 0.0F;
      }
   }

   private void poseBlockingArm(ModelPart $$0, boolean $$1) {
      $$0.xRot = $$0.xRot * 0.5F - 0.9424779F + Mth.clamp(this.head.xRot, (float) (-Math.PI * 4.0 / 9.0), 0.43633232F);
      $$0.yRot = ($$1 ? -30.0F : 30.0F) * (float) (Math.PI / 180.0) + Mth.clamp(this.head.yRot, (float) (-Math.PI / 6), (float) (Math.PI / 6));
   }

   protected void setupAttackAnimation(T $$0, float $$1) {
      float $$2 = $$0.attackTime;
      if (!($$2 <= 0.0F)) {
         HumanoidArm $$3 = $$0.attackArm;
         ModelPart $$4 = this.getArm($$3);
         this.body.yRot = Mth.sin(Mth.sqrt($$2) * (float) (Math.PI * 2)) * 0.2F;
         if ($$3 == HumanoidArm.LEFT) {
            this.body.yRot *= -1.0F;
         }

         float $$6 = $$0.ageScale;
         this.rightArm.z = Mth.sin(this.body.yRot) * 5.0F * $$6;
         this.rightArm.x = -Mth.cos(this.body.yRot) * 5.0F * $$6;
         this.leftArm.z = -Mth.sin(this.body.yRot) * 5.0F * $$6;
         this.leftArm.x = Mth.cos(this.body.yRot) * 5.0F * $$6;
         this.rightArm.yRot += this.body.yRot;
         this.leftArm.yRot += this.body.yRot;
         this.leftArm.xRot += this.body.yRot;
         float $$5 = 1.0F - $$2;
         $$5 *= $$5;
         $$5 *= $$5;
         $$5 = 1.0F - $$5;
         float $$7 = Mth.sin($$5 * (float) Math.PI);
         float $$8 = Mth.sin($$2 * (float) Math.PI) * -(this.head.xRot - 0.7F) * 0.75F;
         $$4.xRot -= $$7 * 1.2F + $$8;
         $$4.yRot += this.body.yRot * 2.0F;
         $$4.zRot += Mth.sin($$2 * (float) Math.PI) * -0.4F;
      }
   }

   private float quadraticArmUpdate(float $$0) {
      return -65.0F * $$0 + $$0 * $$0;
   }

   public void setAllVisible(boolean $$0) {
      this.head.visible = $$0;
      this.hat.visible = $$0;
      this.body.visible = $$0;
      this.rightArm.visible = $$0;
      this.leftArm.visible = $$0;
      this.rightLeg.visible = $$0;
      this.leftLeg.visible = $$0;
   }

   public void translateToHand(HumanoidRenderState $$0, HumanoidArm $$1, PoseStack $$2) {
      this.root.translateAndRotate($$2);
      this.getArm($$1).translateAndRotate($$2);
   }

   protected ModelPart getArm(HumanoidArm $$0) {
      return $$0 == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
   }

   @Override
   public ModelPart getHead() {
      return this.head;
   }

   public static enum ArmPose {
      EMPTY(false),
      ITEM(false),
      BLOCK(false),
      BOW_AND_ARROW(true),
      THROW_SPEAR(false),
      CROSSBOW_CHARGE(true),
      CROSSBOW_HOLD(true),
      SPYGLASS(false),
      TOOT_HORN(false),
      BRUSH(false);

      private final boolean twoHanded;

      private ArmPose(final boolean param3) {
         this.twoHanded = $$0;
      }

      public boolean isTwoHanded() {
         return this.twoHanded;
      }
   }
}
