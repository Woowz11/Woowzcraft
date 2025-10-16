package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Unit;

public class BannerModel extends Model<Unit> {
   public static final int BANNER_WIDTH = 20;
   public static final int BANNER_HEIGHT = 40;
   public static final String FLAG = "flag";
   private static final String POLE = "pole";
   private static final String BAR = "bar";

   public BannerModel(ModelPart $$0) {
      super($$0, RenderType::entitySolid);
   }

   public static LayerDefinition createBodyLayer(boolean $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      if ($$0) {
         $$2.addOrReplaceChild("pole", CubeListBuilder.create().texOffs(44, 0).addBox(-1.0F, -42.0F, -1.0F, 2.0F, 42.0F, 2.0F), PartPose.ZERO);
      }

      $$2.addOrReplaceChild(
         "bar", CubeListBuilder.create().texOffs(0, 42).addBox(-10.0F, $$0 ? -44.0F : -20.5F, $$0 ? -1.0F : 9.5F, 20.0F, 2.0F, 2.0F), PartPose.ZERO
      );
      return LayerDefinition.create($$1, 64, 64);
   }
}
