package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;

public class ItemInHandLayer<S extends ArmedEntityRenderState, M extends EntityModel<S> & ArmedModel> extends RenderLayer<S, M> {
   public ItemInHandLayer(RenderLayerParent<S, M> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      this.submitArmWithItem($$3, $$3.rightHandItem, HumanoidArm.RIGHT, $$0, $$1, $$2);
      this.submitArmWithItem($$3, $$3.leftHandItem, HumanoidArm.LEFT, $$0, $$1, $$2);
   }

   protected void submitArmWithItem(S $$0, ItemStackRenderState $$1, HumanoidArm $$2, PoseStack $$3, SubmitNodeCollector $$4, int $$5) {
      if (!$$1.isEmpty()) {
         $$3.pushPose();
         this.getParentModel().translateToHand($$0, $$2, $$3);
         $$3.mulPose(Axis.XP.rotationDegrees(-90.0F));
         $$3.mulPose(Axis.YP.rotationDegrees(180.0F));
         boolean $$6 = $$2 == HumanoidArm.LEFT;
         $$3.translate((float)($$6 ? -1 : 1) / 16.0F, 0.125F, -0.625F);
         $$1.submit($$3, $$4, $$5, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
         $$3.popPose();
      }
   }
}
