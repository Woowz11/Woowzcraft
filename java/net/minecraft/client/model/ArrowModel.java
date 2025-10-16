package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.util.Mth;

public class ArrowModel extends EntityModel<ArrowRenderState> {
   public ArrowModel(ModelPart $$0) {
      super($$0, RenderType::entityCutout);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild(
         "back",
         CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -2.5F, -2.5F, 0.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F, 0.0F).withScale(0.8F)
      );
      CubeListBuilder $$2 = CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -2.0F, 0.0F, 16.0F, 4.0F, 0.0F, CubeDeformation.NONE, 1.0F, 0.8F);
      $$1.addOrReplaceChild("cross_1", $$2, PartPose.rotation((float) (Math.PI / 4), 0.0F, 0.0F));
      $$1.addOrReplaceChild("cross_2", $$2, PartPose.rotation((float) (Math.PI * 3.0 / 4.0), 0.0F, 0.0F));
      return LayerDefinition.create($$0.transformed($$0x -> $$0x.scaled(0.9F)), 32, 32);
   }

   public void setupAnim(ArrowRenderState $$0) {
      super.setupAnim($$0);
      if ($$0.shake > 0.0F) {
         float $$1 = -Mth.sin($$0.shake * 3.0F) * $$0.shake;
         this.root.zRot += $$1 * (float) (Math.PI / 180.0);
      }
   }
}
