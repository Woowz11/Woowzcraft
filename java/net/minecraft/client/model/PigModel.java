package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PigModel extends QuadrupedModel<LivingEntityRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(false, 4.0F, 4.0F, Set.of("head"));

   public PigModel(ModelPart $$0) {
      super($$0);
   }

   public static LayerDefinition createBodyLayer(CubeDeformation $$0) {
      return LayerDefinition.create(createBasePigModel($$0), 64, 64);
   }

   protected static MeshDefinition createBasePigModel(CubeDeformation $$0) {
      MeshDefinition $$1 = QuadrupedModel.createBodyMesh(6, true, false, $$0);
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, $$0)
            .texOffs(16, 16)
            .addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 1.0F, $$0),
         PartPose.offset(0.0F, 12.0F, -6.0F)
      );
      return $$1;
   }
}
