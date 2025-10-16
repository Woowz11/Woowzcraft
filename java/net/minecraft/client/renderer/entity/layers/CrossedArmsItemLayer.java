package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class CrossedArmsItemLayer<S extends HoldingEntityRenderState, M extends EntityModel<S> & VillagerLikeModel> extends RenderLayer<S, M> {
   public CrossedArmsItemLayer(RenderLayerParent<S, M> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      ItemStackRenderState $$6 = $$3.heldItem;
      if (!$$6.isEmpty()) {
         $$0.pushPose();
         this.applyTranslation($$3, $$0);
         $$6.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }

   protected void applyTranslation(S $$0, PoseStack $$1) {
      this.getParentModel().translateToArms($$0, $$1);
      $$1.mulPose(Axis.XP.rotation(0.75F));
      $$1.scale(1.07F, 1.07F, 1.07F);
      $$1.translate(0.0F, 0.13F, -0.34F);
      $$1.mulPose(Axis.XP.rotation((float) Math.PI));
   }
}
