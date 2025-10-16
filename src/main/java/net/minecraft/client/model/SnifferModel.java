package net.minecraft.client.model;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.SnifferAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SnifferRenderState;

public class SnifferModel extends EntityModel<SnifferRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private static final float WALK_ANIMATION_SPEED_MAX = 9.0F;
   private static final float WALK_ANIMATION_SCALE_FACTOR = 100.0F;
   private final ModelPart head;
   private final KeyframeAnimation sniffSearchAnimation;
   private final KeyframeAnimation walkAnimation;
   private final KeyframeAnimation digAnimation;
   private final KeyframeAnimation longSniffAnimation;
   private final KeyframeAnimation standUpAnimation;
   private final KeyframeAnimation happyAnimation;
   private final KeyframeAnimation sniffSniffAnimation;
   private final KeyframeAnimation babyTransform;

   public SnifferModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("bone").getChild("body").getChild("head");
      this.sniffSearchAnimation = SnifferAnimation.SNIFFER_SNIFF_SEARCH.bake($$0);
      this.walkAnimation = SnifferAnimation.SNIFFER_WALK.bake($$0);
      this.digAnimation = SnifferAnimation.SNIFFER_DIG.bake($$0);
      this.longSniffAnimation = SnifferAnimation.SNIFFER_LONGSNIFF.bake($$0);
      this.standUpAnimation = SnifferAnimation.SNIFFER_STAND_UP.bake($$0);
      this.happyAnimation = SnifferAnimation.SNIFFER_HAPPY.bake($$0);
      this.sniffSniffAnimation = SnifferAnimation.SNIFFER_SNIFFSNIFF.bake($$0);
      this.babyTransform = SnifferAnimation.BABY_TRANSFORM.bake($$0);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(62, 68)
            .addBox(-12.5F, -14.0F, -20.0F, 25.0F, 29.0F, 40.0F, new CubeDeformation(0.0F))
            .texOffs(62, 0)
            .addBox(-12.5F, -14.0F, -20.0F, 25.0F, 24.0F, 40.0F, new CubeDeformation(0.5F))
            .texOffs(87, 68)
            .addBox(-12.5F, 12.0F, -20.0F, 25.0F, 0.0F, 40.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "right_front_leg",
         CubeListBuilder.create().texOffs(32, 87).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-7.5F, 10.0F, -15.0F)
      );
      $$2.addOrReplaceChild(
         "right_mid_leg",
         CubeListBuilder.create().texOffs(32, 105).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-7.5F, 10.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "right_hind_leg",
         CubeListBuilder.create().texOffs(32, 123).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-7.5F, 10.0F, 15.0F)
      );
      $$2.addOrReplaceChild(
         "left_front_leg",
         CubeListBuilder.create().texOffs(0, 87).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(7.5F, 10.0F, -15.0F)
      );
      $$2.addOrReplaceChild(
         "left_mid_leg",
         CubeListBuilder.create().texOffs(0, 105).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(7.5F, 10.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "left_hind_leg",
         CubeListBuilder.create().texOffs(0, 123).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(7.5F, 10.0F, 15.0F)
      );
      PartDefinition $$4 = $$3.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(8, 15)
            .addBox(-6.5F, -7.5F, -11.5F, 13.0F, 18.0F, 11.0F, new CubeDeformation(0.0F))
            .texOffs(8, 4)
            .addBox(-6.5F, 7.5F, -11.5F, 13.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 6.5F, -19.48F)
      );
      $$4.addOrReplaceChild(
         "left_ear",
         CubeListBuilder.create().texOffs(2, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 19.0F, 7.0F, new CubeDeformation(0.0F)),
         PartPose.offset(6.51F, -7.5F, -4.51F)
      );
      $$4.addOrReplaceChild(
         "right_ear",
         CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 19.0F, 7.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-6.51F, -7.5F, -4.51F)
      );
      $$4.addOrReplaceChild(
         "nose",
         CubeListBuilder.create().texOffs(10, 45).addBox(-6.5F, -2.0F, -9.0F, 13.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -4.5F, -11.5F)
      );
      $$4.addOrReplaceChild(
         "lower_beak",
         CubeListBuilder.create().texOffs(10, 57).addBox(-6.5F, -7.0F, -8.0F, 13.0F, 12.0F, 9.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 2.5F, -12.5F)
      );
      return LayerDefinition.create($$0, 192, 192);
   }

   public void setupAnim(SnifferRenderState $$0) {
      super.setupAnim($$0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      if ($$0.isSearching) {
         this.sniffSearchAnimation.applyWalk($$0.walkAnimationPos, $$0.walkAnimationSpeed, 9.0F, 100.0F);
      } else {
         this.walkAnimation.applyWalk($$0.walkAnimationPos, $$0.walkAnimationSpeed, 9.0F, 100.0F);
      }

      this.digAnimation.apply($$0.diggingAnimationState, $$0.ageInTicks);
      this.longSniffAnimation.apply($$0.sniffingAnimationState, $$0.ageInTicks);
      this.standUpAnimation.apply($$0.risingAnimationState, $$0.ageInTicks);
      this.happyAnimation.apply($$0.feelingHappyAnimationState, $$0.ageInTicks);
      this.sniffSniffAnimation.apply($$0.scentingAnimationState, $$0.ageInTicks);
      if ($$0.isBaby) {
         this.babyTransform.applyStatic();
      }
   }
}
