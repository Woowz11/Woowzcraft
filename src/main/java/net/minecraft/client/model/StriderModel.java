package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.StriderRenderState;
import net.minecraft.util.Mth;

public class StriderModel extends EntityModel<StriderRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private static final String RIGHT_BOTTOM_BRISTLE = "right_bottom_bristle";
   private static final String RIGHT_MIDDLE_BRISTLE = "right_middle_bristle";
   private static final String RIGHT_TOP_BRISTLE = "right_top_bristle";
   private static final String LEFT_TOP_BRISTLE = "left_top_bristle";
   private static final String LEFT_MIDDLE_BRISTLE = "left_middle_bristle";
   private static final String LEFT_BOTTOM_BRISTLE = "left_bottom_bristle";
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart body;
   private final ModelPart rightBottomBristle;
   private final ModelPart rightMiddleBristle;
   private final ModelPart rightTopBristle;
   private final ModelPart leftTopBristle;
   private final ModelPart leftMiddleBristle;
   private final ModelPart leftBottomBristle;

   public StriderModel(ModelPart $$0) {
      super($$0);
      this.rightLeg = $$0.getChild("right_leg");
      this.leftLeg = $$0.getChild("left_leg");
      this.body = $$0.getChild("body");
      this.rightBottomBristle = this.body.getChild("right_bottom_bristle");
      this.rightMiddleBristle = this.body.getChild("right_middle_bristle");
      this.rightTopBristle = this.body.getChild("right_top_bristle");
      this.leftTopBristle = this.body.getChild("left_top_bristle");
      this.leftMiddleBristle = this.body.getChild("left_middle_bristle");
      this.leftBottomBristle = this.body.getChild("left_bottom_bristle");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(-4.0F, 8.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(0, 55).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offset(4.0F, 8.0F, 0.0F)
      );
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 14.0F, 16.0F), PartPose.offset(0.0F, 1.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "right_bottom_bristle",
         CubeListBuilder.create().texOffs(16, 65).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F, true),
         PartPose.offsetAndRotation(-8.0F, 4.0F, -8.0F, 0.0F, 0.0F, -1.2217305F)
      );
      $$2.addOrReplaceChild(
         "right_middle_bristle",
         CubeListBuilder.create().texOffs(16, 49).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F, true),
         PartPose.offsetAndRotation(-8.0F, -1.0F, -8.0F, 0.0F, 0.0F, -1.134464F)
      );
      $$2.addOrReplaceChild(
         "right_top_bristle",
         CubeListBuilder.create().texOffs(16, 33).addBox(-12.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F, true),
         PartPose.offsetAndRotation(-8.0F, -5.0F, -8.0F, 0.0F, 0.0F, -0.87266463F)
      );
      $$2.addOrReplaceChild(
         "left_top_bristle",
         CubeListBuilder.create().texOffs(16, 33).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F),
         PartPose.offsetAndRotation(8.0F, -6.0F, -8.0F, 0.0F, 0.0F, 0.87266463F)
      );
      $$2.addOrReplaceChild(
         "left_middle_bristle",
         CubeListBuilder.create().texOffs(16, 49).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F),
         PartPose.offsetAndRotation(8.0F, -2.0F, -8.0F, 0.0F, 0.0F, 1.134464F)
      );
      $$2.addOrReplaceChild(
         "left_bottom_bristle",
         CubeListBuilder.create().texOffs(16, 65).addBox(0.0F, 0.0F, 0.0F, 12.0F, 0.0F, 16.0F),
         PartPose.offsetAndRotation(8.0F, 3.0F, -8.0F, 0.0F, 0.0F, 1.2217305F)
      );
      return LayerDefinition.create($$0, 64, 128);
   }

   public void setupAnim(StriderRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.walkAnimationPos;
      float $$2 = Math.min($$0.walkAnimationSpeed, 0.25F);
      if (!$$0.isRidden) {
         this.body.xRot = $$0.xRot * (float) (Math.PI / 180.0);
         this.body.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      } else {
         this.body.xRot = 0.0F;
         this.body.yRot = 0.0F;
      }

      float $$3 = 1.5F;
      this.body.zRot = 0.1F * Mth.sin($$1 * 1.5F) * 4.0F * $$2;
      this.body.y = 2.0F;
      this.body.y -= 2.0F * Mth.cos($$1 * 1.5F) * 2.0F * $$2;
      this.leftLeg.xRot = Mth.sin($$1 * 1.5F * 0.5F) * 2.0F * $$2;
      this.rightLeg.xRot = Mth.sin($$1 * 1.5F * 0.5F + (float) Math.PI) * 2.0F * $$2;
      this.leftLeg.zRot = (float) (Math.PI / 18) * Mth.cos($$1 * 1.5F * 0.5F) * $$2;
      this.rightLeg.zRot = (float) (Math.PI / 18) * Mth.cos($$1 * 1.5F * 0.5F + (float) Math.PI) * $$2;
      this.leftLeg.y = 8.0F + 2.0F * Mth.sin($$1 * 1.5F * 0.5F + (float) Math.PI) * 2.0F * $$2;
      this.rightLeg.y = 8.0F + 2.0F * Mth.sin($$1 * 1.5F * 0.5F) * 2.0F * $$2;
      this.rightBottomBristle.zRot = -1.2217305F;
      this.rightMiddleBristle.zRot = -1.134464F;
      this.rightTopBristle.zRot = -0.87266463F;
      this.leftTopBristle.zRot = 0.87266463F;
      this.leftMiddleBristle.zRot = 1.134464F;
      this.leftBottomBristle.zRot = 1.2217305F;
      float $$4 = Mth.cos($$1 * 1.5F + (float) Math.PI) * $$2;
      this.rightBottomBristle.zRot += $$4 * 1.3F;
      this.rightMiddleBristle.zRot += $$4 * 1.2F;
      this.rightTopBristle.zRot += $$4 * 0.6F;
      this.leftTopBristle.zRot += $$4 * 0.6F;
      this.leftMiddleBristle.zRot += $$4 * 1.2F;
      this.leftBottomBristle.zRot += $$4 * 1.3F;
      float $$5 = 1.0F;
      float $$6 = 1.0F;
      this.rightBottomBristle.zRot += 0.05F * Mth.sin($$0.ageInTicks * 1.0F * -0.4F);
      this.rightMiddleBristle.zRot += 0.1F * Mth.sin($$0.ageInTicks * 1.0F * 0.2F);
      this.rightTopBristle.zRot += 0.1F * Mth.sin($$0.ageInTicks * 1.0F * 0.4F);
      this.leftTopBristle.zRot += 0.1F * Mth.sin($$0.ageInTicks * 1.0F * 0.4F);
      this.leftMiddleBristle.zRot += 0.1F * Mth.sin($$0.ageInTicks * 1.0F * 0.2F);
      this.leftBottomBristle.zRot += 0.05F * Mth.sin($$0.ageInTicks * 1.0F * -0.4F);
   }
}
