package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class SnowGolemModel extends EntityModel<LivingEntityRenderState> {
   private static final String UPPER_BODY = "upper_body";
   private final ModelPart upperBody;
   private final ModelPart head;
   private final ModelPart leftArm;
   private final ModelPart rightArm;

   public SnowGolemModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.leftArm = $$0.getChild("left_arm");
      this.rightArm = $$0.getChild("right_arm");
      this.upperBody = $$0.getChild("upper_body");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      float $$2 = 4.0F;
      CubeDeformation $$3 = new CubeDeformation(-0.5F);
      $$1.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, $$3), PartPose.offset(0.0F, 4.0F, 0.0F)
      );
      CubeListBuilder $$4 = CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, 0.0F, -1.0F, 12.0F, 2.0F, 2.0F, $$3);
      $$1.addOrReplaceChild("left_arm", $$4, PartPose.offsetAndRotation(5.0F, 6.0F, 1.0F, 0.0F, 0.0F, 1.0F));
      $$1.addOrReplaceChild("right_arm", $$4, PartPose.offsetAndRotation(-5.0F, 6.0F, -1.0F, 0.0F, (float) Math.PI, -1.0F));
      $$1.addOrReplaceChild(
         "upper_body", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F, $$3), PartPose.offset(0.0F, 13.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "lower_body", CubeListBuilder.create().texOffs(0, 36).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 12.0F, 12.0F, $$3), PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      return LayerDefinition.create($$0, 64, 64);
   }

   public void setupAnim(LivingEntityRenderState $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.upperBody.yRot = $$0.yRot * (float) (Math.PI / 180.0) * 0.25F;
      float $$1 = Mth.sin(this.upperBody.yRot);
      float $$2 = Mth.cos(this.upperBody.yRot);
      this.leftArm.yRot = this.upperBody.yRot;
      this.rightArm.yRot = this.upperBody.yRot + (float) Math.PI;
      this.leftArm.x = $$2 * 5.0F;
      this.leftArm.z = -$$1 * 5.0F;
      this.rightArm.x = -$$2 * 5.0F;
      this.rightArm.z = $$1 * 5.0F;
   }

   public ModelPart getHead() {
      return this.head;
   }
}
