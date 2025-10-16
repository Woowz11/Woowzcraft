package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.DolphinModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

public class DolphinCarryingItemLayer extends RenderLayer<DolphinRenderState, DolphinModel> {
   public DolphinCarryingItemLayer(RenderLayerParent<DolphinRenderState, DolphinModel> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, DolphinRenderState $$3, float $$4, float $$5) {
      ItemStackRenderState $$6 = $$3.heldItem;
      if (!$$6.isEmpty()) {
         $$0.pushPose();
         float $$7 = 1.0F;
         float $$8 = -1.0F;
         float $$9 = Mth.abs($$3.xRot) / 60.0F;
         if ($$3.xRot < 0.0F) {
            $$0.translate(0.0F, 1.0F - $$9 * 0.5F, -1.0F + $$9 * 0.5F);
         } else {
            $$0.translate(0.0F, 1.0F + $$9 * 0.8F, -1.0F + $$9 * 0.2F);
         }

         $$6.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }
}
