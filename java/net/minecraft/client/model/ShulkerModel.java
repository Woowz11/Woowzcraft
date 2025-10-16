package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.util.Mth;

public class ShulkerModel extends EntityModel<ShulkerRenderState> {
   public static final String LID = "lid";
   private static final String BASE = "base";
   private final ModelPart lid;
   private final ModelPart head;

   public ShulkerModel(ModelPart $$0) {
      super($$0, RenderType::entityCutoutNoCullZOffset);
      this.lid = $$0.getChild("lid");
      this.head = $$0.getChild("head");
   }

   private static MeshDefinition createShellMesh() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild(
         "lid", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 12.0F, 16.0F), PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "base", CubeListBuilder.create().texOffs(0, 28).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 8.0F, 16.0F), PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      return $$0;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = createShellMesh();
      $$0.getRoot()
         .addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 52).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 12.0F, 0.0F));
      return LayerDefinition.create($$0, 64, 64);
   }

   public static LayerDefinition createBoxLayer() {
      MeshDefinition $$0 = createShellMesh();
      return LayerDefinition.create($$0, 64, 64);
   }

   public void setupAnim(ShulkerRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = (0.5F + $$0.peekAmount) * (float) Math.PI;
      float $$2 = -1.0F + Mth.sin($$1);
      float $$3 = 0.0F;
      if ($$1 > (float) Math.PI) {
         $$3 = Mth.sin($$0.ageInTicks * 0.1F) * 0.7F;
      }

      this.lid.setPos(0.0F, 16.0F + Mth.sin($$1) * 8.0F + $$3, 0.0F);
      if ($$0.peekAmount > 0.3F) {
         this.lid.yRot = $$2 * $$2 * $$2 * $$2 * (float) Math.PI * 0.125F;
      } else {
         this.lid.yRot = 0.0F;
      }

      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = ($$0.yHeadRot - 180.0F - $$0.yBodyRot) * (float) (Math.PI / 180.0);
   }
}
