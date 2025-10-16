package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EvokerFangsModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EvokerFangsRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.EvokerFangs;

public class EvokerFangsRenderer extends EntityRenderer<EvokerFangs, EvokerFangsRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/evoker_fangs.png");
   private final EvokerFangsModel model;

   public EvokerFangsRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new EvokerFangsModel($$0.bakeLayer(ModelLayers.EVOKER_FANGS));
   }

   public void submit(EvokerFangsRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      float $$4 = $$0.biteProgress;
      if ($$4 != 0.0F) {
         $$1.pushPose();
         $$1.mulPose(Axis.YP.rotationDegrees(90.0F - $$0.yRot));
         $$1.scale(-1.0F, -1.0F, 1.0F);
         $$1.translate(0.0F, -1.501F, 0.0F);
         $$2.submitModel(this.model, $$0, $$1, this.model.renderType(TEXTURE_LOCATION), $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null);
         $$1.popPose();
         super.submit($$0, $$1, $$2, $$3);
      }
   }

   public EvokerFangsRenderState createRenderState() {
      return new EvokerFangsRenderState();
   }

   public void extractRenderState(EvokerFangs $$0, EvokerFangsRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.yRot = $$0.getYRot();
      $$1.biteProgress = $$0.getAnimationProgress($$2);
   }
}
