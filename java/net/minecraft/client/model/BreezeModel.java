package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.BreezeAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;

public class BreezeModel extends EntityModel<BreezeRenderState> {
   private static final float WIND_TOP_SPEED = 0.6F;
   private static final float WIND_MIDDLE_SPEED = 0.8F;
   private static final float WIND_BOTTOM_SPEED = 1.0F;
   private final ModelPart head;
   private final ModelPart eyes;
   private final ModelPart wind;
   private final ModelPart windTop;
   private final ModelPart windMid;
   private final ModelPart windBottom;
   private final ModelPart rods;
   private final KeyframeAnimation idleAnimation;
   private final KeyframeAnimation shootAnimation;
   private final KeyframeAnimation slideAnimation;
   private final KeyframeAnimation slideBackAnimation;
   private final KeyframeAnimation inhaleAnimation;
   private final KeyframeAnimation jumpAnimation;

   public BreezeModel(ModelPart $$0) {
      super($$0, RenderType::entityTranslucent);
      this.wind = $$0.getChild("wind_body");
      this.windBottom = this.wind.getChild("wind_bottom");
      this.windMid = this.windBottom.getChild("wind_mid");
      this.windTop = this.windMid.getChild("wind_top");
      this.head = $$0.getChild("body").getChild("head");
      this.eyes = this.head.getChild("eyes");
      this.rods = $$0.getChild("body").getChild("rods");
      this.idleAnimation = BreezeAnimation.IDLE.bake($$0);
      this.shootAnimation = BreezeAnimation.SHOOT.bake($$0);
      this.slideAnimation = BreezeAnimation.SLIDE.bake($$0);
      this.slideBackAnimation = BreezeAnimation.SLIDE_BACK.bake($$0);
      this.inhaleAnimation = BreezeAnimation.INHALE.bake($$0);
      this.jumpAnimation = BreezeAnimation.JUMP.bake($$0);
   }

   private static MeshDefinition createBaseMesh() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition $$3 = $$2.addOrReplaceChild("rods", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));
      $$3.addOrReplaceChild(
         "rod_1",
         CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(2.5981F, -3.0F, 1.5F, -2.7489F, -1.0472F, 3.1416F)
      );
      $$3.addOrReplaceChild(
         "rod_2",
         CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-2.5981F, -3.0F, 1.5F, -2.7489F, 1.0472F, 3.1416F)
      );
      $$3.addOrReplaceChild(
         "rod_3",
         CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -3.0F, -3.0F, 0.3927F, 0.0F, 0.0F)
      );
      PartDefinition $$4 = $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(4, 24)
            .addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 4.0F, 0.0F)
      );
      $$4.addOrReplaceChild(
         "eyes",
         CubeListBuilder.create()
            .texOffs(4, 24)
            .addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F, new CubeDeformation(0.0F))
            .texOffs(0, 0)
            .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition $$5 = $$1.addOrReplaceChild("wind_body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition $$6 = $$5.addOrReplaceChild(
         "wind_bottom",
         CubeListBuilder.create().texOffs(1, 83).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition $$7 = $$6.addOrReplaceChild(
         "wind_mid",
         CubeListBuilder.create()
            .texOffs(74, 28)
            .addBox(-6.0F, -6.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.0F))
            .texOffs(78, 32)
            .addBox(-4.0F, -6.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F))
            .texOffs(49, 71)
            .addBox(-2.5F, -6.0F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      $$7.addOrReplaceChild(
         "wind_top",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-9.0F, -8.0F, -9.0F, 18.0F, 8.0F, 18.0F, new CubeDeformation(0.0F))
            .texOffs(6, 6)
            .addBox(-6.0F, -8.0F, -6.0F, 12.0F, 8.0F, 12.0F, new CubeDeformation(0.0F))
            .texOffs(105, 57)
            .addBox(-2.5F, -8.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -6.0F, 0.0F)
      );
      return $$0;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = createBaseMesh();
      $$0.getRoot().retainPartsAndChildren(Set.of("head", "rods"));
      return LayerDefinition.create($$0, 32, 32);
   }

   public static LayerDefinition createWindLayer() {
      MeshDefinition $$0 = createBaseMesh();
      $$0.getRoot().retainPartsAndChildren(Set.of("wind_body"));
      return LayerDefinition.create($$0, 128, 128);
   }

   public static LayerDefinition createEyesLayer() {
      MeshDefinition $$0 = createBaseMesh();
      $$0.getRoot().retainPartsAndChildren(Set.of("eyes"));
      return LayerDefinition.create($$0, 32, 32);
   }

   public void setupAnim(BreezeRenderState $$0) {
      super.setupAnim($$0);
      this.idleAnimation.apply($$0.idle, $$0.ageInTicks);
      this.shootAnimation.apply($$0.shoot, $$0.ageInTicks);
      this.slideAnimation.apply($$0.slide, $$0.ageInTicks);
      this.slideBackAnimation.apply($$0.slideBack, $$0.ageInTicks);
      this.inhaleAnimation.apply($$0.inhale, $$0.ageInTicks);
      this.jumpAnimation.apply($$0.longJump, $$0.ageInTicks);
   }

   public ModelPart head() {
      return this.head;
   }

   public ModelPart eyes() {
      return this.eyes;
   }

   public ModelPart rods() {
      return this.rods;
   }

   public ModelPart wind() {
      return this.wind;
   }
}
