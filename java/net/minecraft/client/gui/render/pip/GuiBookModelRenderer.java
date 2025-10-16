package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.state.pip.GuiBookModelRenderState;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GuiBookModelRenderer extends PictureInPictureRenderer<GuiBookModelRenderState> {
   public GuiBookModelRenderer(MultiBufferSource.BufferSource $$0) {
      super($$0);
   }

   @Override
   public Class<GuiBookModelRenderState> getRenderStateClass() {
      return GuiBookModelRenderState.class;
   }

   protected void renderToTexture(GuiBookModelRenderState $$0, PoseStack $$1) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
      $$1.mulPose(Axis.YP.rotationDegrees(180.0F));
      $$1.mulPose(Axis.XP.rotationDegrees(25.0F));
      float $$2 = $$0.open();
      $$1.translate((1.0F - $$2) * 0.2F, (1.0F - $$2) * 0.1F, (1.0F - $$2) * 0.25F);
      $$1.mulPose(Axis.YP.rotationDegrees(-(1.0F - $$2) * 90.0F - 90.0F));
      $$1.mulPose(Axis.XP.rotationDegrees(180.0F));
      float $$3 = $$0.flip();
      float $$4 = Mth.clamp(Mth.frac($$3 + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
      float $$5 = Mth.clamp(Mth.frac($$3 + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
      BookModel $$6 = $$0.bookModel();
      $$6.setupAnim(new BookModel.State(0.0F, $$4, $$5, $$2));
      ResourceLocation $$7 = $$0.texture();
      VertexConsumer $$8 = this.bufferSource.getBuffer($$6.renderType($$7));
      $$6.renderToBuffer($$1, $$8, 15728880, OverlayTexture.NO_OVERLAY);
   }

   @Override
   protected float getTranslateY(int $$0, int $$1) {
      return (float)(17 * $$1);
   }

   @Override
   protected String getTextureLabel() {
      return "book model";
   }
}
