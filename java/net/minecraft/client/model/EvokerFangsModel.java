package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.util.Mth;

public class EvokerFangsModel extends EntityModel<EvokerFangsRenderState> {
   private static final String BASE = "base";
   private static final String UPPER_JAW = "upper_jaw";
   private static final String LOWER_JAW = "lower_jaw";
   private final ModelPart base;
   private final ModelPart upperJaw;
   private final ModelPart lowerJaw;

   public EvokerFangsModel(ModelPart $$0) {
      super($$0);
      this.base = $$0.getChild("base");
      this.upperJaw = this.base.getChild("upper_jaw");
      this.lowerJaw = this.base.getChild("lower_jaw");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "base", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 10.0F, 12.0F, 10.0F), PartPose.offset(-5.0F, 24.0F, -5.0F)
      );
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(40, 0).addBox(0.0F, 0.0F, 0.0F, 4.0F, 14.0F, 8.0F);
      $$2.addOrReplaceChild("upper_jaw", $$3, PartPose.offsetAndRotation(6.5F, 0.0F, 1.0F, 0.0F, 0.0F, 2.042035F));
      $$2.addOrReplaceChild("lower_jaw", $$3, PartPose.offsetAndRotation(3.5F, 0.0F, 9.0F, 0.0F, (float) Math.PI, 4.2411504F));
      return LayerDefinition.create($$0, 64, 32);
   }

   public void setupAnim(EvokerFangsRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.biteProgress;
      float $$2 = Math.min($$1 * 2.0F, 1.0F);
      $$2 = 1.0F - $$2 * $$2 * $$2;
      this.upperJaw.zRot = (float) Math.PI - $$2 * 0.35F * (float) Math.PI;
      this.lowerJaw.zRot = (float) Math.PI + $$2 * 0.35F * (float) Math.PI;
      this.base.y -= ($$1 + Mth.sin($$1 * 2.7F)) * 7.2F;
      float $$3 = 1.0F;
      if ($$1 > 0.9F) {
         $$3 *= (1.0F - $$1) / 0.1F;
      }

      this.root.y = 24.0F - 20.0F * $$3;
      this.root.xScale = $$3;
      this.root.yScale = $$3;
      this.root.zScale = $$3;
   }
}
