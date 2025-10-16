package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.state.pip.GuiBannerResultRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;

public class GuiBannerResultRenderer extends PictureInPictureRenderer<GuiBannerResultRenderState> {
   private final MaterialSet materials;

   public GuiBannerResultRenderer(MultiBufferSource.BufferSource $$0, MaterialSet $$1) {
      super($$0);
      this.materials = $$1;
   }

   @Override
   public Class<GuiBannerResultRenderState> getRenderStateClass() {
      return GuiBannerResultRenderState.class;
   }

   protected void renderToTexture(GuiBannerResultRenderState $$0, PoseStack $$1) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_FLAT);
      $$1.translate(0.0F, 0.25F, 0.0F);
      FeatureRenderDispatcher $$2 = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
      SubmitNodeStorage $$3 = $$2.getSubmitNodeStorage();
      BannerRenderer.submitPatterns(
         this.materials,
         $$1,
         $$3,
         15728880,
         OverlayTexture.NO_OVERLAY,
         $$0.flag(),
         0.0F,
         ModelBakery.BANNER_BASE,
         true,
         $$0.baseColor(),
         $$0.resultBannerPatterns(),
         false,
         null,
         0
      );
      $$2.renderAllFeatures();
   }

   @Override
   protected String getTextureLabel() {
      return "banner result";
   }
}
