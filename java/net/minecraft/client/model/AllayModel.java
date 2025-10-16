package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class AllayModel extends EntityModel<AllayRenderState> implements ArmedModel<AllayRenderState> {
   private final ModelPart head = this.root.getChild("head");
   private final ModelPart body = this.root.getChild("body");
   private final ModelPart right_arm = this.body.getChild("right_arm");
   private final ModelPart left_arm = this.body.getChild("left_arm");
   private final ModelPart right_wing = this.body.getChild("right_wing");
   private final ModelPart left_wing = this.body.getChild("left_wing");
   private static final float FLYING_ANIMATION_X_ROT = (float) (Math.PI / 4);
   private static final float MAX_HAND_HOLDING_ITEM_X_ROT_RAD = -1.134464F;
   private static final float MIN_HAND_HOLDING_ITEM_X_ROT_RAD = (float) (-Math.PI / 3);

   public AllayModel(ModelPart $$0) {
      super($$0.getChild("root"), RenderType::entityTranslucent);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 23.5F, 0.0F));
      $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, -3.99F, 0.0F)
      );
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 10)
            .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(0, 16)
            .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.2F)),
         PartPose.offset(0.0F, -4.0F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_arm",
         CubeListBuilder.create().texOffs(23, 0).addBox(-0.75F, -0.5F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(-0.01F)),
         PartPose.offset(-1.75F, 0.5F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "left_arm",
         CubeListBuilder.create().texOffs(23, 6).addBox(-0.25F, -0.5F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(-0.01F)),
         PartPose.offset(1.75F, 0.5F, 0.0F)
      );
      $$3.addOrReplaceChild(
         "right_wing",
         CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 1.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-0.5F, 0.0F, 0.6F)
      );
      $$3.addOrReplaceChild(
         "left_wing",
         CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 1.0F, 0.0F, 0.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.5F, 0.0F, 0.6F)
      );
      return LayerDefinition.create($$0, 32, 32);
   }

   public void setupAnim(AllayRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.walkAnimationSpeed;
      float $$2 = $$0.walkAnimationPos;
      float $$3 = $$0.ageInTicks * 20.0F * (float) (Math.PI / 180.0) + $$2;
      float $$4 = Mth.cos($$3) * (float) Math.PI * 0.15F + $$1;
      float $$5 = $$0.ageInTicks * 9.0F * (float) (Math.PI / 180.0);
      float $$6 = Math.min($$1 / 0.3F, 1.0F);
      float $$7 = 1.0F - $$6;
      float $$8 = $$0.holdingAnimationProgress;
      if ($$0.isDancing) {
         float $$9 = $$0.ageInTicks * 8.0F * (float) (Math.PI / 180.0) + $$1;
         float $$10 = Mth.cos($$9) * 16.0F * (float) (Math.PI / 180.0);
         float $$11 = $$0.spinningProgress;
         float $$12 = Mth.cos($$9) * 14.0F * (float) (Math.PI / 180.0);
         float $$13 = Mth.cos($$9) * 30.0F * (float) (Math.PI / 180.0);
         this.root.yRot = $$0.isSpinning ? (float) (Math.PI * 4) * $$11 : this.root.yRot;
         this.root.zRot = $$10 * (1.0F - $$11);
         this.head.yRot = $$13 * (1.0F - $$11);
         this.head.zRot = $$12 * (1.0F - $$11);
      } else {
         this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
         this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      }

      this.right_wing.xRot = 0.43633232F * (1.0F - $$6);
      this.right_wing.yRot = (float) (-Math.PI / 4) + $$4;
      this.left_wing.xRot = 0.43633232F * (1.0F - $$6);
      this.left_wing.yRot = (float) (Math.PI / 4) - $$4;
      this.body.xRot = $$6 * (float) (Math.PI / 4);
      float $$14 = $$8 * Mth.lerp($$6, (float) (-Math.PI / 3), -1.134464F);
      this.root.y += (float)Math.cos((double)$$5) * 0.25F * $$7;
      this.right_arm.xRot = $$14;
      this.left_arm.xRot = $$14;
      float $$15 = $$7 * (1.0F - $$8);
      float $$16 = 0.43633232F - Mth.cos($$5 + (float) (Math.PI * 3.0 / 2.0)) * (float) Math.PI * 0.075F * $$15;
      this.left_arm.zRot = -$$16;
      this.right_arm.zRot = $$16;
      this.right_arm.yRot = 0.27925268F * $$8;
      this.left_arm.yRot = -0.27925268F * $$8;
   }

   public void translateToHand(AllayRenderState $$0, HumanoidArm $$1, PoseStack $$2) {
      float $$3 = 1.0F;
      float $$4 = 3.0F;
      this.root.translateAndRotate($$2);
      this.body.translateAndRotate($$2);
      $$2.translate(0.0F, 0.0625F, 0.1875F);
      $$2.mulPose(Axis.XP.rotation(this.right_arm.xRot));
      $$2.scale(0.7F, 0.7F, 0.7F);
      $$2.translate(0.0625F, 0.0F, 0.0F);
   }
}
