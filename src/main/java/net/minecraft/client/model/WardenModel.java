package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.WardenAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.WardenRenderState;
import net.minecraft.util.Mth;

public class WardenModel extends EntityModel<WardenRenderState> {
   private static final float DEFAULT_ARM_X_Y = 13.0F;
   private static final float DEFAULT_ARM_Z = 1.0F;
   protected final ModelPart bone;
   protected final ModelPart body;
   protected final ModelPart head;
   protected final ModelPart rightTendril;
   protected final ModelPart leftTendril;
   protected final ModelPart leftLeg;
   protected final ModelPart leftArm;
   protected final ModelPart leftRibcage;
   protected final ModelPart rightArm;
   protected final ModelPart rightLeg;
   protected final ModelPart rightRibcage;
   private final KeyframeAnimation attackAnimation;
   private final KeyframeAnimation sonicBoomAnimation;
   private final KeyframeAnimation diggingAnimation;
   private final KeyframeAnimation emergeAnimation;
   private final KeyframeAnimation roarAnimation;
   private final KeyframeAnimation sniffAnimation;

   public WardenModel(ModelPart $$0) {
      super($$0, RenderType::entityCutoutNoCull);
      this.bone = $$0.getChild("bone");
      this.body = this.bone.getChild("body");
      this.head = this.body.getChild("head");
      this.rightLeg = this.bone.getChild("right_leg");
      this.leftLeg = this.bone.getChild("left_leg");
      this.rightArm = this.body.getChild("right_arm");
      this.leftArm = this.body.getChild("left_arm");
      this.rightTendril = this.head.getChild("right_tendril");
      this.leftTendril = this.head.getChild("left_tendril");
      this.rightRibcage = this.body.getChild("right_ribcage");
      this.leftRibcage = this.body.getChild("left_ribcage");
      this.attackAnimation = WardenAnimation.WARDEN_ATTACK.bake($$0);
      this.sonicBoomAnimation = WardenAnimation.WARDEN_SONIC_BOOM.bake($$0);
      this.diggingAnimation = WardenAnimation.WARDEN_DIG.bake($$0);
      this.emergeAnimation = WardenAnimation.WARDEN_EMERGE.bake($$0);
      this.roarAnimation = WardenAnimation.WARDEN_ROAR.bake($$0);
      this.sniffAnimation = WardenAnimation.WARDEN_SNIFF.bake($$0);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -13.0F, -4.0F, 18.0F, 21.0F, 11.0F), PartPose.offset(0.0F, -21.0F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_ribcage", CubeListBuilder.create().texOffs(90, 11).addBox(-2.0F, -11.0F, -0.1F, 9.0F, 21.0F, 0.0F), PartPose.offset(-7.0F, -2.0F, -4.0F)
      );
      $$3.addOrReplaceChild(
         "left_ribcage",
         CubeListBuilder.create().texOffs(90, 11).mirror().addBox(-7.0F, -11.0F, -0.1F, 9.0F, 21.0F, 0.0F).mirror(false),
         PartPose.offset(7.0F, -2.0F, -4.0F)
      );
      PartDefinition $$4 = $$3.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 32).addBox(-8.0F, -16.0F, -5.0F, 16.0F, 16.0F, 10.0F), PartPose.offset(0.0F, -13.0F, 0.0F)
      );
      $$4.addOrReplaceChild(
         "right_tendril", CubeListBuilder.create().texOffs(52, 32).addBox(-16.0F, -13.0F, 0.0F, 16.0F, 16.0F, 0.0F), PartPose.offset(-8.0F, -12.0F, 0.0F)
      );
      $$4.addOrReplaceChild(
         "left_tendril", CubeListBuilder.create().texOffs(58, 0).addBox(0.0F, -13.0F, 0.0F, 16.0F, 16.0F, 0.0F), PartPose.offset(8.0F, -12.0F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(44, 50).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 28.0F, 8.0F), PartPose.offset(-13.0F, -13.0F, 1.0F)
      );
      $$3.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(0, 58).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 28.0F, 8.0F), PartPose.offset(13.0F, -13.0F, 1.0F)
      );
      $$2.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(76, 48).addBox(-3.1F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offset(-5.9F, -13.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(76, 76).addBox(-2.9F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offset(5.9F, -13.0F, 0.0F)
      );
      return LayerDefinition.create($$0, 128, 128);
   }

   public static LayerDefinition createTendrilsLayer() {
      return createBodyLayer().apply($$0 -> {
         $$0.getRoot().retainExactParts(Set.of("left_tendril", "right_tendril"));
         return $$0;
      });
   }

   public static LayerDefinition createHeartLayer() {
      return createBodyLayer().apply($$0 -> {
         $$0.getRoot().retainExactParts(Set.of("body"));
         return $$0;
      });
   }

   public static LayerDefinition createBioluminescentLayer() {
      return createBodyLayer().apply($$0 -> {
         $$0.getRoot().retainExactParts(Set.of("head", "left_arm", "right_arm", "left_leg", "right_leg"));
         return $$0;
      });
   }

   public static LayerDefinition createPulsatingSpotsLayer() {
      return createBodyLayer().apply($$0 -> {
         $$0.getRoot().retainExactParts(Set.of("body", "head", "left_arm", "right_arm", "left_leg", "right_leg"));
         return $$0;
      });
   }

   public void setupAnim(WardenRenderState $$0) {
      super.setupAnim($$0);
      this.animateHeadLookTarget($$0.yRot, $$0.xRot);
      this.animateWalk($$0.walkAnimationPos, $$0.walkAnimationSpeed);
      this.animateIdlePose($$0.ageInTicks);
      this.animateTendrils($$0, $$0.ageInTicks);
      this.attackAnimation.apply($$0.attackAnimationState, $$0.ageInTicks);
      this.sonicBoomAnimation.apply($$0.sonicBoomAnimationState, $$0.ageInTicks);
      this.diggingAnimation.apply($$0.diggingAnimationState, $$0.ageInTicks);
      this.emergeAnimation.apply($$0.emergeAnimationState, $$0.ageInTicks);
      this.roarAnimation.apply($$0.roarAnimationState, $$0.ageInTicks);
      this.sniffAnimation.apply($$0.sniffAnimationState, $$0.ageInTicks);
   }

   private void animateHeadLookTarget(float $$0, float $$1) {
      this.head.xRot = $$1 * (float) (Math.PI / 180.0);
      this.head.yRot = $$0 * (float) (Math.PI / 180.0);
   }

   private void animateIdlePose(float $$0) {
      float $$1 = $$0 * 0.1F;
      float $$2 = Mth.cos($$1);
      float $$3 = Mth.sin($$1);
      this.head.zRot += 0.06F * $$2;
      this.head.xRot += 0.06F * $$3;
      this.body.zRot += 0.025F * $$3;
      this.body.xRot += 0.025F * $$2;
   }

   private void animateWalk(float $$0, float $$1) {
      float $$2 = Math.min(0.5F, 3.0F * $$1);
      float $$3 = $$0 * 0.8662F;
      float $$4 = Mth.cos($$3);
      float $$5 = Mth.sin($$3);
      float $$6 = Math.min(0.35F, $$2);
      this.head.zRot += 0.3F * $$5 * $$2;
      this.head.xRot += 1.2F * Mth.cos($$3 + (float) (Math.PI / 2)) * $$6;
      this.body.zRot = 0.1F * $$5 * $$2;
      this.body.xRot = 1.0F * $$4 * $$6;
      this.leftLeg.xRot = 1.0F * $$4 * $$2;
      this.rightLeg.xRot = 1.0F * Mth.cos($$3 + (float) Math.PI) * $$2;
      this.leftArm.xRot = -(0.8F * $$4 * $$2);
      this.leftArm.zRot = 0.0F;
      this.rightArm.xRot = -(0.8F * $$5 * $$2);
      this.rightArm.zRot = 0.0F;
      this.resetArmPoses();
   }

   private void resetArmPoses() {
      this.leftArm.yRot = 0.0F;
      this.leftArm.z = 1.0F;
      this.leftArm.x = 13.0F;
      this.leftArm.y = -13.0F;
      this.rightArm.yRot = 0.0F;
      this.rightArm.z = 1.0F;
      this.rightArm.x = -13.0F;
      this.rightArm.y = -13.0F;
   }

   private void animateTendrils(WardenRenderState $$0, float $$1) {
      float $$2 = $$0.tendrilAnimation * (float)(Math.cos((double)$$1 * 2.25) * Math.PI * 0.1F);
      this.leftTendril.xRot = $$2;
      this.rightTendril.xRot = -$$2;
   }
}
