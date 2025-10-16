package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;

public class IronGolemFlowerLayer extends RenderLayer<IronGolemRenderState, IronGolemModel> {
   private final BlockRenderDispatcher blockRenderer;

   public IronGolemFlowerLayer(RenderLayerParent<IronGolemRenderState, IronGolemModel> $$0, BlockRenderDispatcher $$1) {
      super($$0);
      this.blockRenderer = $$1;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, IronGolemRenderState $$3, float $$4, float $$5) {
      if ($$3.offerFlowerTick != 0) {
         $$0.pushPose();
         ModelPart $$6 = this.getParentModel().getFlowerHoldingArm();
         $$6.translateAndRotate($$0);
         $$0.translate(-1.1875F, 1.0625F, -0.9375F);
         $$0.translate(0.5F, 0.5F, 0.5F);
         float $$7 = 0.5F;
         $$0.scale(0.5F, 0.5F, 0.5F);
         $$0.mulPose(Axis.XP.rotationDegrees(-90.0F));
         $$0.translate(-0.5F, -0.5F, -0.5F);
         $$1.submitBlock($$0, Blocks.POPPY.defaultBlockState(), $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }
}
