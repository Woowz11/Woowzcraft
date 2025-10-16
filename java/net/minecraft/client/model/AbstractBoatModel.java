package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.util.Mth;

public abstract class AbstractBoatModel extends EntityModel<BoatRenderState> {
   private final ModelPart leftPaddle;
   private final ModelPart rightPaddle;

   public AbstractBoatModel(ModelPart $$0) {
      super($$0);
      this.leftPaddle = $$0.getChild("left_paddle");
      this.rightPaddle = $$0.getChild("right_paddle");
   }

   public void setupAnim(BoatRenderState $$0) {
      super.setupAnim($$0);
      animatePaddle($$0.rowingTimeLeft, 0, this.leftPaddle);
      animatePaddle($$0.rowingTimeRight, 1, this.rightPaddle);
   }

   private static void animatePaddle(float $$0, int $$1, ModelPart $$2) {
      $$2.xRot = Mth.clampedLerp((float) (-Math.PI / 3), (float) (-Math.PI / 12), (Mth.sin(-$$0) + 1.0F) / 2.0F);
      $$2.yRot = Mth.clampedLerp((float) (-Math.PI / 4), (float) (Math.PI / 4), (Mth.sin(-$$0 + 1.0F) + 1.0F) / 2.0F);
      if ($$1 == 1) {
         $$2.yRot = (float) Math.PI - $$2.yRot;
      }
   }
}
