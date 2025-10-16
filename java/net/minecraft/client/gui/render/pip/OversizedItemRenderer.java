package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.state.GuiItemRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.pip.OversizedItemRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class OversizedItemRenderer extends PictureInPictureRenderer<OversizedItemRenderState> {
   private boolean usedOnThisFrame;
   @Nullable
   private Object modelOnTextureIdentity;

   public OversizedItemRenderer(MultiBufferSource.BufferSource $$0) {
      super($$0);
   }

   public boolean usedOnThisFrame() {
      return this.usedOnThisFrame;
   }

   public void resetUsedOnThisFrame() {
      this.usedOnThisFrame = false;
   }

   public void invalidateTexture() {
      this.modelOnTextureIdentity = null;
   }

   @Override
   public Class<OversizedItemRenderState> getRenderStateClass() {
      return OversizedItemRenderState.class;
   }

   protected void renderToTexture(OversizedItemRenderState $$0, PoseStack $$1) {
      $$1.scale(1.0F, -1.0F, -1.0F);
      GuiItemRenderState $$2 = $$0.guiItemRenderState();
      ScreenRectangle $$3 = $$2.oversizedItemBounds();
      Objects.requireNonNull($$3);
      float $$4 = (float)($$3.left() + $$3.right()) / 2.0F;
      float $$5 = (float)($$3.top() + $$3.bottom()) / 2.0F;
      float $$6 = (float)$$2.x() + 8.0F;
      float $$7 = (float)$$2.y() + 8.0F;
      $$1.translate(($$6 - $$4) / 16.0F, ($$5 - $$7) / 16.0F, 0.0F);
      TrackingItemStackRenderState $$8 = $$2.itemStackRenderState();
      boolean $$9 = !$$8.usesBlockLight();
      if ($$9) {
         Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_FLAT);
      } else {
         Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
      }

      FeatureRenderDispatcher $$10 = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
      SubmitNodeStorage $$11 = $$10.getSubmitNodeStorage();
      $$8.submit($$1, $$11, 15728880, OverlayTexture.NO_OVERLAY, 0);
      $$10.renderAllFeatures();
      this.modelOnTextureIdentity = $$8.getModelIdentity();
   }

   public void blitTexture(OversizedItemRenderState $$0, GuiRenderState $$1) {
      super.blitTexture($$0, $$1);
      this.usedOnThisFrame = true;
   }

   public boolean textureIsReadyToBlit(OversizedItemRenderState $$0) {
      TrackingItemStackRenderState $$1 = $$0.guiItemRenderState().itemStackRenderState();
      return !$$1.isAnimated() && $$1.getModelIdentity().equals(this.modelOnTextureIdentity);
   }

   @Override
   protected float getTranslateY(int $$0, int $$1) {
      return (float)$$0 / 2.0F;
   }

   @Override
   protected String getTextureLabel() {
      return "oversized_item";
   }
}
