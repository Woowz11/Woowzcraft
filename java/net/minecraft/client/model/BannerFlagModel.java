package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

public class BannerFlagModel extends Model<Float> {
   private final ModelPart flag;

   public BannerFlagModel(ModelPart $$0) {
      super($$0, RenderType::entitySolid);
      this.flag = $$0.getChild("flag");
   }

   public static LayerDefinition createFlagLayer(boolean $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild(
         "flag",
         CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, 0.0F, -2.0F, 20.0F, 40.0F, 1.0F),
         PartPose.offset(0.0F, $$0 ? -44.0F : -20.5F, $$0 ? 0.0F : 10.5F)
      );
      return LayerDefinition.create($$1, 64, 64);
   }

   public void setupAnim(Float $$0) {
      super.setupAnim($$0);
      this.flag.xRot = (-0.0125F + 0.01F * Mth.cos((float) (Math.PI * 2) * $$0)) * (float) Math.PI;
   }
}
