package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;

public class CarriedBlockLayer extends RenderLayer<EndermanRenderState, EndermanModel<EndermanRenderState>> {
   private final BlockRenderDispatcher blockRenderer;

   public CarriedBlockLayer(RenderLayerParent<EndermanRenderState, EndermanModel<EndermanRenderState>> $$0, BlockRenderDispatcher $$1) {
      super($$0);
      this.blockRenderer = $$1;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, EndermanRenderState $$3, float $$4, float $$5) {
      BlockState $$6 = $$3.carriedBlock;
      if ($$6 != null) {
         $$0.pushPose();
         $$0.translate(0.0F, 0.6875F, -0.75F);
         $$0.mulPose(Axis.XP.rotationDegrees(20.0F));
         $$0.mulPose(Axis.YP.rotationDegrees(45.0F));
         $$0.translate(0.25F, 0.1875F, 0.25F);
         float $$7 = 0.5F;
         $$0.scale(-0.5F, -0.5F, 0.5F);
         $$0.mulPose(Axis.YP.rotationDegrees(90.0F));
         $$1.submitBlock($$0, $$6, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }
}
