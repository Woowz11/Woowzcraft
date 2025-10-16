package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.util.Mth;

public class WitchModel extends EntityModel<WitchRenderState> implements HeadedModel, VillagerLikeModel<WitchRenderState> {
   protected final ModelPart nose;
   private final ModelPart head;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;
   private final ModelPart arms;

   public WitchModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.nose = this.head.getChild("nose");
      this.rightLeg = $$0.getChild("right_leg");
      this.leftLeg = $$0.getChild("left_leg");
      this.arms = $$0.getChild("arms");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = VillagerModel.createBodyModel();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.ZERO);
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "hat", CubeListBuilder.create().texOffs(0, 64).addBox(0.0F, 0.0F, 0.0F, 10.0F, 2.0F, 10.0F), PartPose.offset(-5.0F, -10.03125F, -5.0F)
      );
      PartDefinition $$4 = $$3.addOrReplaceChild(
         "hat2",
         CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 7.0F, 4.0F, 7.0F),
         PartPose.offsetAndRotation(1.75F, -4.0F, 2.0F, -0.05235988F, 0.0F, 0.02617994F)
      );
      PartDefinition $$5 = $$4.addOrReplaceChild(
         "hat3",
         CubeListBuilder.create().texOffs(0, 87).addBox(0.0F, 0.0F, 0.0F, 4.0F, 4.0F, 4.0F),
         PartPose.offsetAndRotation(1.75F, -4.0F, 2.0F, -0.10471976F, 0.0F, 0.05235988F)
      );
      $$5.addOrReplaceChild(
         "hat4",
         CubeListBuilder.create().texOffs(0, 95).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.25F)),
         PartPose.offsetAndRotation(1.75F, -2.0F, 2.0F, (float) (-Math.PI / 15), 0.0F, 0.10471976F)
      );
      PartDefinition $$6 = $$2.getChild("nose");
      $$6.addOrReplaceChild(
         "mole",
         CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 3.0F, -6.75F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)),
         PartPose.offset(0.0F, -2.0F, 0.0F)
      );
      return LayerDefinition.create($$0, 64, 128);
   }

   public void setupAnim(WitchRenderState $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.rightLeg.xRot = Mth.cos($$0.walkAnimationPos * 0.6662F) * 1.4F * $$0.walkAnimationSpeed * 0.5F;
      this.leftLeg.xRot = Mth.cos($$0.walkAnimationPos * 0.6662F + (float) Math.PI) * 1.4F * $$0.walkAnimationSpeed * 0.5F;
      float $$1 = 0.01F * (float)($$0.entityId % 10);
      this.nose.xRot = Mth.sin($$0.ageInTicks * $$1) * 4.5F * (float) (Math.PI / 180.0);
      this.nose.zRot = Mth.cos($$0.ageInTicks * $$1) * 2.5F * (float) (Math.PI / 180.0);
      if ($$0.isHoldingItem) {
         this.nose.setPos(0.0F, 1.0F, -1.5F);
         this.nose.xRot = -0.9F;
      }
   }

   public ModelPart getNose() {
      return this.nose;
   }

   @Override
   public ModelPart getHead() {
      return this.head;
   }

   public void translateToArms(WitchRenderState $$0, PoseStack $$1) {
      this.root.translateAndRotate($$1);
      this.arms.translateAndRotate($$1);
   }
}
