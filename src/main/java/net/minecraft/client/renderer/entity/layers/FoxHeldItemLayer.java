package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class FoxHeldItemLayer extends RenderLayer<FoxRenderState, FoxModel> {
   public FoxHeldItemLayer(RenderLayerParent<FoxRenderState, FoxModel> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, FoxRenderState $$3, float $$4, float $$5) {
      ItemStackRenderState $$6 = $$3.heldItem;
      if (!$$6.isEmpty()) {
         boolean $$7 = $$3.isSleeping;
         boolean $$8 = $$3.isBaby;
         $$0.pushPose();
         $$0.translate(this.getParentModel().head.x / 16.0F, this.getParentModel().head.y / 16.0F, this.getParentModel().head.z / 16.0F);
         if ($$8) {
            float $$9 = 0.75F;
            $$0.scale(0.75F, 0.75F, 0.75F);
         }

         $$0.mulPose(Axis.ZP.rotation($$3.headRollAngle));
         $$0.mulPose(Axis.YP.rotationDegrees($$4));
         $$0.mulPose(Axis.XP.rotationDegrees($$5));
         if ($$3.isBaby) {
            if ($$7) {
               $$0.translate(0.4F, 0.26F, 0.15F);
            } else {
               $$0.translate(0.06F, 0.26F, -0.5F);
            }
         } else if ($$7) {
            $$0.translate(0.46F, 0.26F, 0.22F);
         } else {
            $$0.translate(0.06F, 0.27F, -0.5F);
         }

         $$0.mulPose(Axis.XP.rotationDegrees(90.0F));
         if ($$7) {
            $$0.mulPose(Axis.ZP.rotationDegrees(90.0F));
         }

         $$6.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         $$0.popPose();
      }
   }
}
