package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.util.Mth;

public class TropicalFishModelA extends EntityModel<TropicalFishRenderState> {
   private final ModelPart tail;

   public TropicalFishModelA(ModelPart $$0) {
      super($$0);
      this.tail = $$0.getChild("tail");
   }

   public static LayerDefinition createBodyLayer(CubeDeformation $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      int $$3 = 22;
      $$2.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.5F, -3.0F, 2.0F, 3.0F, 6.0F, $$0), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      $$2.addOrReplaceChild(
         "tail", CubeListBuilder.create().texOffs(22, -6).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, $$0), PartPose.offset(0.0F, 22.0F, 3.0F)
      );
      $$2.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(2, 16).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, $$0),
         PartPose.offsetAndRotation(-1.0F, 22.5F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      $$2.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(2, 12).addBox(0.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, $$0),
         PartPose.offsetAndRotation(1.0F, 22.5F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      $$2.addOrReplaceChild(
         "top_fin", CubeListBuilder.create().texOffs(10, -5).addBox(0.0F, -3.0F, 0.0F, 0.0F, 3.0F, 6.0F, $$0), PartPose.offset(0.0F, 20.5F, -3.0F)
      );
      return LayerDefinition.create($$1, 32, 32);
   }

   public void setupAnim(TropicalFishRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.isInWater ? 1.0F : 1.5F;
      this.tail.yRot = -$$1 * 0.45F * Mth.sin(0.6F * $$0.ageInTicks);
   }
}
