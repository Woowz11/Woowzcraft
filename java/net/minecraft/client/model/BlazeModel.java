package net.minecraft.client.model;

import java.util.Arrays;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class BlazeModel extends EntityModel<LivingEntityRenderState> {
   private final ModelPart[] upperBodyParts;
   private final ModelPart head;

   public BlazeModel(ModelPart $$0) {
      super($$0);
      this.head = $$0.getChild("head");
      this.upperBodyParts = new ModelPart[12];
      Arrays.setAll(this.upperBodyParts, $$1 -> $$0.getChild(getPartName($$1)));
   }

   private static String getPartName(int $$0) {
      return "part" + $$0;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      float $$2 = 0.0F;
      CubeListBuilder $$3 = CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F);

      for(int $$4 = 0; $$4 < 4; ++$$4) {
         float $$5 = Mth.cos($$2) * 9.0F;
         float $$6 = -2.0F + Mth.cos((float)($$4 * 2) * 0.25F);
         float $$7 = Mth.sin($$2) * 9.0F;
         $$1.addOrReplaceChild(getPartName($$4), $$3, PartPose.offset($$5, $$6, $$7));
         ++$$2;
      }

      $$2 = (float) (Math.PI / 4);

      for(int $$8 = 4; $$8 < 8; ++$$8) {
         float $$9 = Mth.cos($$2) * 7.0F;
         float $$10 = 2.0F + Mth.cos((float)($$8 * 2) * 0.25F);
         float $$11 = Mth.sin($$2) * 7.0F;
         $$1.addOrReplaceChild(getPartName($$8), $$3, PartPose.offset($$9, $$10, $$11));
         ++$$2;
      }

      $$2 = 0.47123894F;

      for(int $$12 = 8; $$12 < 12; ++$$12) {
         float $$13 = Mth.cos($$2) * 5.0F;
         float $$14 = 11.0F + Mth.cos((float)$$12 * 1.5F * 0.5F);
         float $$15 = Mth.sin($$2) * 5.0F;
         $$1.addOrReplaceChild(getPartName($$12), $$3, PartPose.offset($$13, $$14, $$15));
         ++$$2;
      }

      return LayerDefinition.create($$0, 64, 32);
   }

   public void setupAnim(LivingEntityRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.ageInTicks * (float) Math.PI * -0.1F;

      for(int $$2 = 0; $$2 < 4; ++$$2) {
         this.upperBodyParts[$$2].y = -2.0F + Mth.cos(((float)($$2 * 2) + $$0.ageInTicks) * 0.25F);
         this.upperBodyParts[$$2].x = Mth.cos($$1) * 9.0F;
         this.upperBodyParts[$$2].z = Mth.sin($$1) * 9.0F;
         ++$$1;
      }

      $$1 = (float) (Math.PI / 4) + $$0.ageInTicks * (float) Math.PI * 0.03F;

      for(int $$3 = 4; $$3 < 8; ++$$3) {
         this.upperBodyParts[$$3].y = 2.0F + Mth.cos(((float)($$3 * 2) + $$0.ageInTicks) * 0.25F);
         this.upperBodyParts[$$3].x = Mth.cos($$1) * 7.0F;
         this.upperBodyParts[$$3].z = Mth.sin($$1) * 7.0F;
         ++$$1;
      }

      $$1 = 0.47123894F + $$0.ageInTicks * (float) Math.PI * -0.05F;

      for(int $$4 = 8; $$4 < 12; ++$$4) {
         this.upperBodyParts[$$4].y = 11.0F + Mth.cos(((float)$$4 * 1.5F + $$0.ageInTicks) * 0.5F);
         this.upperBodyParts[$$4].x = Mth.cos($$1) * 5.0F;
         this.upperBodyParts[$$4].z = Mth.sin($$1) * 5.0F;
         ++$$1;
      }

      this.head.yRot = $$0.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = $$0.xRot * (float) (Math.PI / 180.0);
   }
}
