package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArrowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;

public abstract class ArrowRenderer<T extends AbstractArrow, S extends ArrowRenderState> extends EntityRenderer<T, S> {
   private final ArrowModel model;

   public ArrowRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new ArrowModel($$0.bakeLayer(ModelLayers.ARROW));
   }

   public void submit(S $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.mulPose(Axis.YP.rotationDegrees($$0.yRot - 90.0F));
      $$1.mulPose(Axis.ZP.rotationDegrees($$0.xRot));
      $$2.submitModel(
         this.model, $$0, $$1, RenderType.entityCutout(this.getTextureLocation($$0)), $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null
      );
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   protected abstract ResourceLocation getTextureLocation(S var1);

   public void extractRenderState(T $$0, S $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.xRot = $$0.getXRot($$2);
      $$1.yRot = $$0.getYRot($$2);
      $$1.shake = (float)$$0.shakeTime - $$2;
   }
}
