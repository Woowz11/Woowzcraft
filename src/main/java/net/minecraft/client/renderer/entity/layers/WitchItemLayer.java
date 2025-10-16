package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.WitchModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.WitchRenderState;

public class WitchItemLayer extends CrossedArmsItemLayer<WitchRenderState, WitchModel> {
   public WitchItemLayer(RenderLayerParent<WitchRenderState, WitchModel> $$0) {
      super($$0);
   }

   protected void applyTranslation(WitchRenderState $$0, PoseStack $$1) {
      if ($$0.isHoldingPotion) {
         this.getParentModel().root().translateAndRotate($$1);
         this.getParentModel().translateToHead($$1);
         this.getParentModel().getNose().translateAndRotate($$1);
         $$1.translate(0.0625F, 0.25F, 0.0F);
         $$1.mulPose(Axis.ZP.rotationDegrees(180.0F));
         $$1.mulPose(Axis.XP.rotationDegrees(140.0F));
         $$1.mulPose(Axis.ZP.rotationDegrees(10.0F));
         $$1.mulPose(Axis.XP.rotationDegrees(180.0F));
      } else {
         super.applyTranslation($$0, $$1);
      }
   }
}
