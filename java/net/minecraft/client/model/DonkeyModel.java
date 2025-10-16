package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.DonkeyRenderState;

public class DonkeyModel extends AbstractEquineModel<DonkeyRenderState> {
   public static final float DONKEY_SCALE = 0.87F;
   public static final float MULE_SCALE = 0.92F;
   private static final MeshTransformer DONKEY_TRANSFORMER = $$0 -> {
      modifyMesh($$0.getRoot());
      return $$0;
   };
   private final ModelPart leftChest = this.body.getChild("left_chest");
   private final ModelPart rightChest = this.body.getChild("right_chest");

   public DonkeyModel(ModelPart $$0) {
      super($$0);
   }

   public static LayerDefinition createBodyLayer(float $$0) {
      return LayerDefinition.create(AbstractEquineModel.createBodyMesh(CubeDeformation.NONE), 64, 64)
         .apply(DONKEY_TRANSFORMER)
         .apply(MeshTransformer.scaling($$0));
   }

   public static LayerDefinition createBabyLayer(float $$0) {
      return LayerDefinition.create(AbstractEquineModel.createFullScaleBabyMesh(CubeDeformation.NONE), 64, 64)
         .apply(DONKEY_TRANSFORMER)
         .apply(BABY_TRANSFORMER)
         .apply(MeshTransformer.scaling($$0));
   }

   public static LayerDefinition createSaddleLayer(float $$0, boolean $$1) {
      return EquineSaddleModel.createFullScaleSaddleLayer($$1)
         .apply(DONKEY_TRANSFORMER)
         .apply($$1 ? AbstractEquineModel.BABY_TRANSFORMER : MeshTransformer.IDENTITY)
         .apply(MeshTransformer.scaling($$0));
   }

   private static void modifyMesh(PartDefinition $$0) {
      PartDefinition $$1 = $$0.getChild("body");
      CubeListBuilder $$2 = CubeListBuilder.create().texOffs(26, 21).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 3.0F);
      $$1.addOrReplaceChild("left_chest", $$2, PartPose.offsetAndRotation(6.0F, -8.0F, 0.0F, 0.0F, (float) (-Math.PI / 2), 0.0F));
      $$1.addOrReplaceChild("right_chest", $$2, PartPose.offsetAndRotation(-6.0F, -8.0F, 0.0F, 0.0F, (float) (Math.PI / 2), 0.0F));
      PartDefinition $$3 = $$0.getChild("head_parts").getChild("head");
      CubeListBuilder $$4 = CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F);
      $$3.addOrReplaceChild("left_ear", $$4, PartPose.offsetAndRotation(1.25F, -10.0F, 4.0F, (float) (Math.PI / 12), 0.0F, (float) (Math.PI / 12)));
      $$3.addOrReplaceChild("right_ear", $$4, PartPose.offsetAndRotation(-1.25F, -10.0F, 4.0F, (float) (Math.PI / 12), 0.0F, (float) (-Math.PI / 12)));
   }

   public void setupAnim(DonkeyRenderState $$0) {
      super.setupAnim($$0);
      this.leftChest.visible = $$0.hasChest;
      this.rightChest.visible = $$0.hasChest;
   }
}
