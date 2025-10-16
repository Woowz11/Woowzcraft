package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class GuiEntityRenderer extends PictureInPictureRenderer<GuiEntityRenderState> {
   private final EntityRenderDispatcher entityRenderDispatcher;

   public GuiEntityRenderer(MultiBufferSource.BufferSource $$0, EntityRenderDispatcher $$1) {
      super($$0);
      this.entityRenderDispatcher = $$1;
   }

   @Override
   public Class<GuiEntityRenderState> getRenderStateClass() {
      return GuiEntityRenderState.class;
   }

   protected void renderToTexture(GuiEntityRenderState $$0, PoseStack $$1) {
      Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
      Vector3f $$2 = $$0.translation();
      $$1.translate($$2.x, $$2.y, $$2.z);
      $$1.mulPose($$0.rotation());
      Quaternionf $$3 = $$0.overrideCameraAngle();
      FeatureRenderDispatcher $$4 = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
      CameraRenderState $$5 = new CameraRenderState();
      if ($$3 != null) {
         $$5.orientation = $$3.conjugate(new Quaternionf()).rotateY((float) Math.PI);
      }

      this.entityRenderDispatcher.submit($$0.renderState(), $$5, 0.0, 0.0, 0.0, $$1, $$4.getSubmitNodeStorage());
      $$4.renderAllFeatures();
   }

   @Override
   protected float getTranslateY(int $$0, int $$1) {
      return (float)$$0 / 2.0F;
   }

   @Override
   protected String getTextureLabel() {
      return "entity";
   }
}
