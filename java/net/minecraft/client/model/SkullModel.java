package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class SkullModel extends SkullModelBase {
   protected final ModelPart head;

   public SkullModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
   }

   public static MeshDefinition createHeadModel() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      return $$0;
   }

   public static LayerDefinition createHumanoidHeadLayer() {
      MeshDefinition $$0 = createHeadModel();
      PartDefinition $$1 = $$0.getRoot();
      $$1.getChild("head")
         .addOrReplaceChild(
            "hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.ZERO
         );
      return LayerDefinition.create($$0, 64, 64);
   }

   public static LayerDefinition createMobHeadLayer() {
      MeshDefinition $$0 = createHeadModel();
      return LayerDefinition.create($$0, 64, 32);
   }

   public void setupAnim(SkullModelBase.State $$0) {
      super.setupAnim($$0);
      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
   }
}
