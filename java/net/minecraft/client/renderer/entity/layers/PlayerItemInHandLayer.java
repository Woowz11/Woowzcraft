package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public class PlayerItemInHandLayer<S extends AvatarRenderState, M extends EntityModel<S> & ArmedModel & HeadedModel> extends ItemInHandLayer<S, M> {
   private static final float X_ROT_MIN = (float) (-Math.PI / 6);
   private static final float X_ROT_MAX = (float) (Math.PI / 2);

   public PlayerItemInHandLayer(RenderLayerParent<S, M> $$0) {
      super($$0);
   }

   protected void submitArmWithItem(S $$0, ItemStackRenderState $$1, HumanoidArm $$2, PoseStack $$3, SubmitNodeCollector $$4, int $$5) {
      if (!$$1.isEmpty()) {
         InteractionHand $$6 = $$2 == $$0.mainArm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         if ($$0.isUsingItem && $$0.useItemHand == $$6 && $$0.attackTime < 1.0E-5F && !$$0.heldOnHead.isEmpty()) {
            this.renderItemHeldToEye($$0, $$2, $$3, $$4, $$5);
         } else {
            super.submitArmWithItem($$0, $$1, $$2, $$3, $$4, $$5);
         }
      }
   }

   private void renderItemHeldToEye(S $$0, HumanoidArm $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4) {
      $$2.pushPose();
      this.getParentModel().root().translateAndRotate($$2);
      ModelPart $$5 = this.getParentModel().getHead();
      float $$6 = $$5.xRot;
      $$5.xRot = Mth.clamp($$5.xRot, (float) (-Math.PI / 6), (float) (Math.PI / 2));
      $$5.translateAndRotate($$2);
      $$5.xRot = $$6;
      CustomHeadLayer.translateToHead($$2, CustomHeadLayer.Transforms.DEFAULT);
      boolean $$7 = $$1 == HumanoidArm.LEFT;
      $$2.translate(($$7 ? -2.5F : 2.5F) / 16.0F, -0.0625F, 0.0F);
      $$0.heldOnHead.submit($$2, $$3, $$4, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
      $$2.popPose();
   }
}
