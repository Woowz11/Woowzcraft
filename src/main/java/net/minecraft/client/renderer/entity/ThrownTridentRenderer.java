package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.projectile.ThrownTrident;

public class ThrownTridentRenderer extends EntityRenderer<ThrownTrident, ThrownTridentRenderState> {
   public static final ResourceLocation TRIDENT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/trident.png");
   private final TridentModel model;

   public ThrownTridentRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new TridentModel($$0.bakeLayer(ModelLayers.TRIDENT));
   }

   public void submit(ThrownTridentRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.mulPose(Axis.YP.rotationDegrees($$0.yRot - 90.0F));
      $$1.mulPose(Axis.ZP.rotationDegrees($$0.xRot + 90.0F));
      List<RenderType> $$4 = ItemRenderer.getFoilRenderTypes(this.model.renderType(TRIDENT_LOCATION), false, $$0.isFoil);

      for(int $$5 = 0; $$5 < $$4.size(); ++$$5) {
         $$2.order($$5)
            .submitModel(
               this.model, Unit.INSTANCE, $$1, (RenderType)$$4.get($$5), $$0.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, $$0.outlineColor, null
            );
      }

      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   public ThrownTridentRenderState createRenderState() {
      return new ThrownTridentRenderState();
   }

   public void extractRenderState(ThrownTrident $$0, ThrownTridentRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.yRot = $$0.getYRot($$2);
      $$1.xRot = $$0.getXRot($$2);
      $$1.isFoil = $$0.isFoil();
   }
}
