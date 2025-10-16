package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.PrimedTnt;

public class TntRenderer extends EntityRenderer<PrimedTnt, TntRenderState> {
   public TntRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.shadowRadius = 0.5F;
   }

   public void submit(TntRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.translate(0.0F, 0.5F, 0.0F);
      float $$4 = $$0.fuseRemainingInTicks;
      if ($$0.fuseRemainingInTicks < 10.0F) {
         float $$5 = 1.0F - $$0.fuseRemainingInTicks / 10.0F;
         $$5 = Mth.clamp($$5, 0.0F, 1.0F);
         $$5 *= $$5;
         $$5 *= $$5;
         float $$6 = 1.0F + $$5 * 0.3F;
         $$1.scale($$6, $$6, $$6);
      }

      $$1.mulPose(Axis.YP.rotationDegrees(-90.0F));
      $$1.translate(-0.5F, -0.5F, 0.5F);
      $$1.mulPose(Axis.YP.rotationDegrees(90.0F));
      if ($$0.blockState != null) {
         TntMinecartRenderer.submitWhiteSolidBlock($$0.blockState, $$1, $$2, $$0.lightCoords, (int)$$4 / 5 % 2 == 0, $$0.outlineColor);
      }

      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   public TntRenderState createRenderState() {
      return new TntRenderState();
   }

   public void extractRenderState(PrimedTnt $$0, TntRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.fuseRemainingInTicks = (float)$$0.getFuse() - $$2 + 1.0F;
      $$1.blockState = $$0.getBlockState();
   }
}
