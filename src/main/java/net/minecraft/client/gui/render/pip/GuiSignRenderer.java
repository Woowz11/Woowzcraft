package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.state.pip.GuiSignRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;

public class GuiSignRenderer extends PictureInPictureRenderer<GuiSignRenderState> {
   private final MaterialSet materials;

   public GuiSignRenderer(MultiBufferSource.BufferSource $$0, MaterialSet $$1) {
      super($$0);
      this.materials = $$1;
   }

   @Override
   public Class<GuiSignRenderState> getRenderStateClass() {
      return GuiSignRenderState.class;
   }

   protected void renderToTexture(GuiSignRenderState $$0, PoseStack $$1) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_FLAT);
      $$1.translate(0.0F, -0.75F, 0.0F);
      Material $$2 = Sheets.getSignMaterial($$0.woodType());
      Model.Simple $$3 = $$0.signModel();
      VertexConsumer $$4 = $$2.buffer(this.materials, this.bufferSource, $$3::renderType);
      $$3.renderToBuffer($$1, $$4, 15728880, OverlayTexture.NO_OVERLAY);
   }

   @Override
   protected String getTextureLabel() {
      return "sign";
   }
}
