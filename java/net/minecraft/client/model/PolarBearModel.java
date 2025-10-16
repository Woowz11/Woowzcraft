package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;

public class PolarBearModel extends QuadrupedModel<PolarBearRenderState> {
   private static final float BABY_HEAD_SCALE = 2.25F;
   private static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.0F, 4.0F, 2.25F, 2.0F, 24.0F, Set.of("head"));

   public PolarBearModel(ModelPart $$0) {
      super($$0);
   }

   public static LayerDefinition createBodyLayer(boolean $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-3.5F, -3.0F, -3.0F, 7.0F, 7.0F, 7.0F)
            .texOffs(0, 44)
            .addBox("mouth", -2.5F, 1.0F, -6.0F, 5.0F, 3.0F, 3.0F)
            .texOffs(26, 0)
            .addBox("right_ear", -4.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(26, 0)
            .mirror()
            .addBox("left_ear", 2.5F, -4.0F, -1.0F, 2.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, 10.0F, -16.0F)
      );
      $$2.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 19)
            .addBox(-5.0F, -13.0F, -7.0F, 14.0F, 14.0F, 11.0F)
            .texOffs(39, 0)
            .addBox(-4.0F, -25.0F, -7.0F, 12.0F, 12.0F, 10.0F),
         PartPose.offsetAndRotation(-2.0F, 9.0F, 12.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      int $$3 = 10;
      CubeListBuilder $$4 = CubeListBuilder.create().texOffs(50, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 8.0F);
      $$2.addOrReplaceChild("right_hind_leg", $$4, PartPose.offset(-4.5F, 14.0F, 6.0F));
      $$2.addOrReplaceChild("left_hind_leg", $$4, PartPose.offset(4.5F, 14.0F, 6.0F));
      CubeListBuilder $$5 = CubeListBuilder.create().texOffs(50, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 6.0F);
      $$2.addOrReplaceChild("right_front_leg", $$5, PartPose.offset(-3.5F, 14.0F, -8.0F));
      $$2.addOrReplaceChild("left_front_leg", $$5, PartPose.offset(3.5F, 14.0F, -8.0F));
      return LayerDefinition.create($$1, 128, 64).apply($$0 ? BABY_TRANSFORMER : MeshTransformer.IDENTITY).apply(MeshTransformer.scaling(1.2F));
   }

   public void setupAnim(PolarBearRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.standScale * $$0.standScale;
      float $$2 = $$0.ageScale;
      float $$3 = $$0.isBaby ? 0.44444445F : 1.0F;
      this.body.xRot -= $$1 * (float) Math.PI * 0.35F;
      this.body.y += $$1 * $$2 * 2.0F;
      this.rightFrontLeg.y -= $$1 * $$2 * 20.0F;
      this.rightFrontLeg.z += $$1 * $$2 * 4.0F;
      this.rightFrontLeg.xRot -= $$1 * (float) Math.PI * 0.45F;
      this.leftFrontLeg.y = this.rightFrontLeg.y;
      this.leftFrontLeg.z = this.rightFrontLeg.z;
      this.leftFrontLeg.xRot -= $$1 * (float) Math.PI * 0.45F;
      this.head.y -= $$1 * $$3 * 24.0F;
      this.head.z += $$1 * $$3 * 13.0F;
      this.head.xRot += $$1 * (float) Math.PI * 0.15F;
   }
}
