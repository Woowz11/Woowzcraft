package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.LlamaSpitModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LlamaSpitRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.LlamaSpit;

public class LlamaSpitRenderer extends EntityRenderer<LlamaSpit, LlamaSpitRenderState> {
   private static final ResourceLocation LLAMA_SPIT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/llama/spit.png");
   private final LlamaSpitModel model;

   public LlamaSpitRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new LlamaSpitModel($$0.bakeLayer(ModelLayers.LLAMA_SPIT));
   }

   public void submit(LlamaSpitRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.translate(0.0F, 0.15F, 0.0F);
      $$1.mulPose(Axis.YP.rotationDegrees($$0.yRot - 90.0F));
      $$1.mulPose(Axis.ZP.rotationDegrees($$0.xRot));
      $$2.submitModel(this.model, $$0, $$1, this.model.renderType(LLAMA_SPIT_LOCATION), $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null);
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   public LlamaSpitRenderState createRenderState() {
      return new LlamaSpitRenderState();
   }

   public void extractRenderState(LlamaSpit $$0, LlamaSpitRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.xRot = $$0.getXRot($$2);
      $$1.yRot = $$0.getYRot($$2);
   }
}
