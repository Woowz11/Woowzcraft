package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;

public class PlayerModel extends HumanoidModel<AvatarRenderState> {
   protected static final String LEFT_SLEEVE = "left_sleeve";
   protected static final String RIGHT_SLEEVE = "right_sleeve";
   protected static final String LEFT_PANTS = "left_pants";
   protected static final String RIGHT_PANTS = "right_pants";
   private final List<ModelPart> bodyParts;
   public final ModelPart leftSleeve;
   public final ModelPart rightSleeve;
   public final ModelPart leftPants;
   public final ModelPart rightPants;
   public final ModelPart jacket;
   private final boolean slim;

   public PlayerModel(ModelPart $$0, boolean $$1) {
      super($$0, RenderType::entityTranslucent);
      this.slim = $$1;
      this.leftSleeve = this.leftArm.getChild("left_sleeve");
      this.rightSleeve = this.rightArm.getChild("right_sleeve");
      this.leftPants = this.leftLeg.getChild("left_pants");
      this.rightPants = this.rightLeg.getChild("right_pants");
      this.jacket = this.body.getChild("jacket");
      this.bodyParts = List.of(this.head, this.body, this.leftArm, this.rightArm, this.leftLeg, this.rightLeg);
   }

   public static MeshDefinition createMesh(CubeDeformation $$0, boolean $$1) {
      MeshDefinition $$2 = HumanoidModel.createMesh($$0, 0.0F);
      PartDefinition $$3 = $$2.getRoot();
      float $$4 = 0.25F;
      if ($$1) {
         PartDefinition $$5 = $$3.addOrReplaceChild(
            "left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, $$0), PartPose.offset(5.0F, 2.0F, 0.0F)
         );
         PartDefinition $$6 = $$3.addOrReplaceChild(
            "right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, $$0), PartPose.offset(-5.0F, 2.0F, 0.0F)
         );
         $$5.addOrReplaceChild(
            "left_sleeve", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
         );
         $$6.addOrReplaceChild(
            "right_sleeve", CubeListBuilder.create().texOffs(40, 32).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
         );
      } else {
         PartDefinition $$7 = $$3.addOrReplaceChild(
            "left_arm", CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0), PartPose.offset(5.0F, 2.0F, 0.0F)
         );
         PartDefinition $$8 = $$3.getChild("right_arm");
         $$7.addOrReplaceChild(
            "left_sleeve", CubeListBuilder.create().texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
         );
         $$8.addOrReplaceChild(
            "right_sleeve", CubeListBuilder.create().texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
         );
      }

      PartDefinition $$9 = $$3.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0), PartPose.offset(1.9F, 12.0F, 0.0F)
      );
      PartDefinition $$10 = $$3.getChild("right_leg");
      $$9.addOrReplaceChild(
         "left_pants", CubeListBuilder.create().texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
      );
      $$10.addOrReplaceChild(
         "right_pants", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
      );
      PartDefinition $$11 = $$3.getChild("body");
      $$11.addOrReplaceChild(
         "jacket", CubeListBuilder.create().texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, $$0.extend(0.25F)), PartPose.ZERO
      );
      return $$2;
   }

   public static ArmorModelSet<MeshDefinition> createArmorMeshSet(CubeDeformation $$0, CubeDeformation $$1) {
      return HumanoidModel.createArmorMeshSet($$0, $$1).map($$0x -> {
         PartDefinition $$1xx = $$0x.getRoot();
         PartDefinition $$2 = $$1xx.getChild("left_arm");
         PartDefinition $$3 = $$1xx.getChild("right_arm");
         $$2.addOrReplaceChild("left_sleeve", CubeListBuilder.create(), PartPose.ZERO);
         $$3.addOrReplaceChild("right_sleeve", CubeListBuilder.create(), PartPose.ZERO);
         PartDefinition $$4 = $$1xx.getChild("left_leg");
         PartDefinition $$5 = $$1xx.getChild("right_leg");
         $$4.addOrReplaceChild("left_pants", CubeListBuilder.create(), PartPose.ZERO);
         $$5.addOrReplaceChild("right_pants", CubeListBuilder.create(), PartPose.ZERO);
         PartDefinition $$6 = $$1xx.getChild("body");
         $$6.addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
         return $$0x;
      });
   }

   public void setupAnim(AvatarRenderState $$0) {
      boolean $$1 = !$$0.isSpectator;
      this.body.visible = $$1;
      this.rightArm.visible = $$1;
      this.leftArm.visible = $$1;
      this.rightLeg.visible = $$1;
      this.leftLeg.visible = $$1;
      this.hat.visible = $$0.showHat;
      this.jacket.visible = $$0.showJacket;
      this.leftPants.visible = $$0.showLeftPants;
      this.rightPants.visible = $$0.showRightPants;
      this.leftSleeve.visible = $$0.showLeftSleeve;
      this.rightSleeve.visible = $$0.showRightSleeve;
      super.setupAnim($$0);
   }

   @Override
   public void setAllVisible(boolean $$0) {
      super.setAllVisible($$0);
      this.leftSleeve.visible = $$0;
      this.rightSleeve.visible = $$0;
      this.leftPants.visible = $$0;
      this.rightPants.visible = $$0;
      this.jacket.visible = $$0;
   }

   public void translateToHand(AvatarRenderState $$0, HumanoidArm $$1, PoseStack $$2) {
      this.root().translateAndRotate($$2);
      ModelPart $$3 = this.getArm($$1);
      if (this.slim) {
         float $$4 = 0.5F * (float)($$1 == HumanoidArm.RIGHT ? 1 : -1);
         $$3.x += $$4;
         $$3.translateAndRotate($$2);
         $$3.x -= $$4;
      } else {
         $$3.translateAndRotate($$2);
      }
   }

   public ModelPart getRandomBodyPart(RandomSource $$0) {
      return Util.getRandom(this.bodyParts, $$0);
   }
}
