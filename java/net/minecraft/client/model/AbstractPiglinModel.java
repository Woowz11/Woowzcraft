package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;

public class AbstractPiglinModel<S extends HumanoidRenderState> extends HumanoidModel<S> {
   private static final String LEFT_SLEEVE = "left_sleeve";
   private static final String RIGHT_SLEEVE = "right_sleeve";
   private static final String LEFT_PANTS = "left_pants";
   private static final String RIGHT_PANTS = "right_pants";
   public final ModelPart leftSleeve = this.leftArm.getChild("left_sleeve");
   public final ModelPart rightSleeve = this.rightArm.getChild("right_sleeve");
   public final ModelPart leftPants = this.leftLeg.getChild("left_pants");
   public final ModelPart rightPants = this.rightLeg.getChild("right_pants");
   public final ModelPart jacket = this.body.getChild("jacket");
   public final ModelPart rightEar = this.head.getChild("right_ear");
   public final ModelPart leftEar = this.head.getChild("left_ear");

   public AbstractPiglinModel(ModelPart $$0) {
      super($$0, RenderType::entityTranslucent);
   }

   public static MeshDefinition createMesh(CubeDeformation $$0) {
      MeshDefinition $$1 = PlayerModel.createMesh($$0, false);
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, $$0), PartPose.ZERO);
      PartDefinition $$3 = addHead($$0, $$1);
      $$3.clearChild("hat");
      return $$1;
   }

   public static ArmorModelSet<MeshDefinition> createArmorMeshSet(CubeDeformation $$0, CubeDeformation $$1) {
      return PlayerModel.createArmorMeshSet($$0, $$1).map($$0x -> {
         PartDefinition $$1xx = $$0x.getRoot();
         PartDefinition $$2 = $$1xx.getChild("head");
         $$2.addOrReplaceChild("left_ear", CubeListBuilder.create(), PartPose.ZERO);
         $$2.addOrReplaceChild("right_ear", CubeListBuilder.create(), PartPose.ZERO);
         return $$0x;
      });
   }

   public static PartDefinition addHead(CubeDeformation $$0, MeshDefinition $$1) {
      PartDefinition $$2 = $$1.getRoot();
      PartDefinition $$3 = $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F, $$0)
            .texOffs(31, 1)
            .addBox(-2.0F, -4.0F, -5.0F, 4.0F, 4.0F, 1.0F, $$0)
            .texOffs(2, 4)
            .addBox(2.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F, $$0)
            .texOffs(2, 0)
            .addBox(-3.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F, $$0),
         PartPose.ZERO
      );
      $$3.addOrReplaceChild(
         "left_ear",
         CubeListBuilder.create().texOffs(51, 6).addBox(0.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F, $$0),
         PartPose.offsetAndRotation(4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6))
      );
      $$3.addOrReplaceChild(
         "right_ear",
         CubeListBuilder.create().texOffs(39, 6).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F, $$0),
         PartPose.offsetAndRotation(-4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6))
      );
      return $$3;
   }

   @Override
   public void setupAnim(S $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.walkAnimationPos;
      float $$2 = $$0.walkAnimationSpeed;
      float $$3 = (float) (Math.PI / 6);
      float $$4 = $$0.ageInTicks * 0.1F + $$1 * 0.5F;
      float $$5 = 0.08F + $$2 * 0.4F;
      this.leftEar.zRot = (float) (-Math.PI / 6) - Mth.cos($$4 * 1.2F) * $$5;
      this.rightEar.zRot = (float) (Math.PI / 6) + Mth.cos($$4) * $$5;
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
}
