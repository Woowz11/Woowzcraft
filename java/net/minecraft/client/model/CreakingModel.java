package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.definitions.CreakingAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.CreakingRenderState;

public class CreakingModel extends EntityModel<CreakingRenderState> {
   private final ModelPart head;
   private final KeyframeAnimation walkAnimation;
   private final KeyframeAnimation attackAnimation;
   private final KeyframeAnimation invulnerableAnimation;
   private final KeyframeAnimation deathAnimation;

   public CreakingModel(ModelPart $$0) {
      super($$0);
      ModelPart $$1 = $$0.getChild("root");
      ModelPart $$2 = $$1.getChild("upper_body");
      this.head = $$2.getChild("head");
      this.walkAnimation = CreakingAnimation.CREAKING_WALK.bake($$1);
      this.attackAnimation = CreakingAnimation.CREAKING_ATTACK.bake($$1);
      this.invulnerableAnimation = CreakingAnimation.CREAKING_INVULNERABLE.bake($$1);
      this.deathAnimation = CreakingAnimation.CREAKING_DEATH.bake($$1);
   }

   private static MeshDefinition createMesh() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
      PartDefinition $$3 = $$2.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.offset(-1.0F, -19.0F, 0.0F));
      $$3.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-3.0F, -10.0F, -3.0F, 6.0F, 10.0F, 6.0F)
            .texOffs(28, 31)
            .addBox(-3.0F, -13.0F, -3.0F, 6.0F, 3.0F, 6.0F)
            .texOffs(12, 40)
            .addBox(3.0F, -13.0F, 0.0F, 9.0F, 14.0F, 0.0F)
            .texOffs(34, 12)
            .addBox(-12.0F, -14.0F, 0.0F, 9.0F, 14.0F, 0.0F),
         PartPose.offset(-3.0F, -11.0F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, -3.0F, -3.0F, 6.0F, 13.0F, 5.0F).texOffs(24, 0).addBox(-6.0F, -4.0F, -3.0F, 6.0F, 7.0F, 5.0F),
         PartPose.offset(0.0F, -7.0F, 1.0F)
      );
      $$3.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(22, 13).addBox(-2.0F, -1.5F, -1.5F, 3.0F, 21.0F, 3.0F).texOffs(46, 0).addBox(-2.0F, 19.5F, -1.5F, 3.0F, 4.0F, 3.0F),
         PartPose.offset(-7.0F, -9.5F, 1.5F)
      );
      $$3.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create()
            .texOffs(30, 40)
            .addBox(0.0F, -1.0F, -1.5F, 3.0F, 16.0F, 3.0F)
            .texOffs(52, 12)
            .addBox(0.0F, -5.0F, -1.5F, 3.0F, 4.0F, 3.0F)
            .texOffs(52, 19)
            .addBox(0.0F, 15.0F, -1.5F, 3.0F, 4.0F, 3.0F),
         PartPose.offset(6.0F, -9.0F, 0.5F)
      );
      $$2.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(42, 40).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F).texOffs(45, 55).addBox(-1.5F, 15.7F, -4.5F, 5.0F, 0.0F, 9.0F),
         PartPose.offset(1.5F, -16.0F, 0.5F)
      );
      $$2.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create()
            .texOffs(0, 34)
            .addBox(-3.0F, -1.5F, -1.5F, 3.0F, 19.0F, 3.0F)
            .texOffs(45, 46)
            .addBox(-5.0F, 17.2F, -4.5F, 5.0F, 0.0F, 9.0F)
            .texOffs(12, 34)
            .addBox(-3.0F, -4.5F, -1.5F, 3.0F, 3.0F, 3.0F),
         PartPose.offset(-1.0F, -17.5F, 0.5F)
      );
      return $$0;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = createMesh();
      return LayerDefinition.create($$0, 64, 64);
   }

   public static LayerDefinition createEyesLayer() {
      MeshDefinition $$0 = createMesh();
      $$0.getRoot().retainExactParts(Set.of("head"));
      return LayerDefinition.create($$0, 64, 64);
   }

   public void setupAnim(CreakingRenderState $$0) {
      super.setupAnim($$0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      if ($$0.canMove) {
         this.walkAnimation.applyWalk($$0.walkAnimationPos, $$0.walkAnimationSpeed, 1.0F, 1.0F);
      }

      this.attackAnimation.apply($$0.attackAnimationState, $$0.ageInTicks);
      this.invulnerableAnimation.apply($$0.invulnerabilityAnimationState, $$0.ageInTicks);
      this.deathAnimation.apply($$0.deathAnimationState, $$0.ageInTicks);
   }
}
