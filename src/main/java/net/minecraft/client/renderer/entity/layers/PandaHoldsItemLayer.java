package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PandaModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class PandaHoldsItemLayer extends RenderLayer<PandaRenderState, PandaModel> {
   public PandaHoldsItemLayer(RenderLayerParent<PandaRenderState, PandaModel> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, PandaRenderState $$3, float $$4, float $$5) {
      ItemStackRenderState $$6 = $$3.heldItem;
      if (!$$6.isEmpty() && $$3.isSitting && !$$3.isScared) {
         float $$7 = -0.6F;
         float $$8 = 1.4F;
         if ($$3.isEating) {
            $$7 -= 0.2F * Mth.sin($$3.ageInTicks * 0.6F) + 0.2F;
            $$8 -= 0.09F * Mth.sin($$3.ageInTicks * 0.6F);
         }

         $$0.pushPose();
         $$0.translate(0.1F, $$8, $$7);
         $$6.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }
}
