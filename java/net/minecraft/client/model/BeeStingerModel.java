package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Unit;

public class BeeStingerModel extends Model<Unit> {
   public BeeStingerModel(ModelPart $$0) {
      super($$0, RenderType::entityCutout);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      CubeListBuilder $$2 = CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 0.0F);
      $$1.addOrReplaceChild("cross_1", $$2, PartPose.rotation((float) (Math.PI / 4), 0.0F, 0.0F));
      $$1.addOrReplaceChild("cross_2", $$2, PartPose.rotation((float) (Math.PI * 3.0 / 4.0), 0.0F, 0.0F));
      return LayerDefinition.create($$0, 16, 16);
   }
}
