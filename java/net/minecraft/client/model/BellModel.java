package net.minecraft.client.model;

import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public class BellModel extends Model<BellModel.State> {
   private static final String BELL_BODY = "bell_body";
   private final ModelPart bellBody;

   public BellModel(ModelPart $$0) {
      super($$0, RenderType::entitySolid);
      this.bellBody = $$0.getChild("bell_body");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      PartDefinition $$2 = $$1.addOrReplaceChild(
         "bell_body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offset(8.0F, 12.0F, 8.0F)
      );
      $$2.addOrReplaceChild(
         "bell_base", CubeListBuilder.create().texOffs(0, 13).addBox(4.0F, 4.0F, 4.0F, 8.0F, 2.0F, 8.0F), PartPose.offset(-8.0F, -12.0F, -8.0F)
      );
      return LayerDefinition.create($$0, 32, 32);
   }

   public void setupAnim(BellModel.State $$0) {
      super.setupAnim($$0);
      float $$1 = 0.0F;
      float $$2 = 0.0F;
      if ($$0.shakeDirection != null) {
         float $$3 = Mth.sin($$0.ticks / (float) Math.PI) / (4.0F + $$0.ticks / 3.0F);
         switch($$0.shakeDirection) {
            case NORTH:
               $$1 = -$$3;
               break;
            case SOUTH:
               $$1 = $$3;
               break;
            case EAST:
               $$2 = -$$3;
               break;
            case WEST:
               $$2 = $$3;
         }
      }

      this.bellBody.xRot = $$1;
      this.bellBody.zRot = $$2;
   }

   public static record State(float ticks, @Nullable Direction shakeDirection) {
      final float ticks;
      @Nullable
      final Direction shakeDirection;
   }
}
