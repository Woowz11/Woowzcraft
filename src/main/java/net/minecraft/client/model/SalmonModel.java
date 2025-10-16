package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SalmonRenderState;
import net.minecraft.util.Mth;

public class SalmonModel extends EntityModel<SalmonRenderState> {
   public static final MeshTransformer SMALL_TRANSFORMER = MeshTransformer.scaling(0.5F);
   public static final MeshTransformer LARGE_TRANSFORMER = MeshTransformer.scaling(1.5F);
   private static final String BODY_FRONT = "body_front";
   private static final String BODY_BACK = "body_back";
   private static final float Z_OFFSET = -7.2F;
   private final ModelPart bodyBack;

   public SalmonModel(ModelPart $$0) {
      super($$0);
      this.bodyBack = $$0.getChild("body_back");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      int $$2 = 20;
      PartDefinition $$3 = $$1.addOrReplaceChild(
         "body_front", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 20.0F, -7.2F)
      );
      PartDefinition $$4 = $$1.addOrReplaceChild(
         "body_back", CubeListBuilder.create().texOffs(0, 13).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 8.0F), PartPose.offset(0.0F, 20.0F, 0.8000002F)
      );
      $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(22, 0).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 20.0F, -7.2F));
      $$4.addOrReplaceChild(
         "back_fin", CubeListBuilder.create().texOffs(20, 10).addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, 8.0F)
      );
      $$3.addOrReplaceChild(
         "top_front_fin", CubeListBuilder.create().texOffs(2, 1).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 3.0F), PartPose.offset(0.0F, -4.5F, 5.0F)
      );
      $$4.addOrReplaceChild(
         "top_back_fin", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 4.0F), PartPose.offset(0.0F, -4.5F, -1.0F)
      );
      $$1.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(-4, 0).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F),
         PartPose.offsetAndRotation(-1.5F, 21.5F, -7.2F, 0.0F, 0.0F, (float) (-Math.PI / 4))
      );
      $$1.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F),
         PartPose.offsetAndRotation(1.5F, 21.5F, -7.2F, 0.0F, 0.0F, (float) (Math.PI / 4))
      );
      return LayerDefinition.create($$0, 32, 32);
   }

   public void setupAnim(SalmonRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = 1.0F;
      float $$2 = 1.0F;
      if (!$$0.isInWater) {
         $$1 = 1.3F;
         $$2 = 1.7F;
      }

      this.bodyBack.yRot = -$$1 * 0.25F * Mth.sin($$2 * 0.6F * $$0.ageInTicks);
   }
}
