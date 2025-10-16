package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class PlayerEarsModel extends PlayerModel {
   public PlayerEarsModel(ModelPart $$0) {
      super($$0, false);
   }

   public static LayerDefinition createEarsLayer() {
      MeshDefinition $$0 = PlayerModel.createMesh(CubeDeformation.NONE, false);
      PartDefinition $$1 = $$0.getRoot().clearRecursively();
      PartDefinition $$2 = $$1.getChild("head");
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -6.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(1.0F));
      $$2.addOrReplaceChild("left_ear", $$3, PartPose.offset(-6.0F, -6.0F, 0.0F));
      $$2.addOrReplaceChild("right_ear", $$3, PartPose.offset(6.0F, -6.0F, 0.0F));
      return LayerDefinition.create($$0, 64, 64);
   }
}
