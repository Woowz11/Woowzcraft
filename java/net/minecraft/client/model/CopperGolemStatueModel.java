package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;

public class CopperGolemStatueModel extends Model<Direction> {
   public CopperGolemStatueModel(ModelPart $$0) {
      super($$0, RenderType::entityCutoutNoCull);
   }

   public void setupAnim(Direction $$0) {
      this.root.y = 0.0F;
      this.root.yRot = $$0.getOpposite().toYRot() * (float) (Math.PI / 180.0);
      this.root.zRot = (float) Math.PI;
   }
}
