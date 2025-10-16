package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import org.joml.Quaternionf;

public abstract class AbstractBoatRenderer extends EntityRenderer<AbstractBoat, BoatRenderState> {
   public AbstractBoatRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.shadowRadius = 0.8F;
   }

   public void submit(BoatRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.translate(0.0F, 0.375F, 0.0F);
      $$1.mulPose(Axis.YP.rotationDegrees(180.0F - $$0.yRot));
      float $$4 = $$0.hurtTime;
      if ($$4 > 0.0F) {
         $$1.mulPose(Axis.XP.rotationDegrees(Mth.sin($$4) * $$4 * $$0.damageTime / 10.0F * (float)$$0.hurtDir));
      }

      if (!$$0.isUnderWater && !Mth.equal($$0.bubbleAngle, 0.0F)) {
         $$1.mulPose(new Quaternionf().setAngleAxis($$0.bubbleAngle * (float) (Math.PI / 180.0), 1.0F, 0.0F, 1.0F));
      }

      $$1.scale(-1.0F, -1.0F, 1.0F);
      $$1.mulPose(Axis.YP.rotationDegrees(90.0F));
      $$2.submitModel(this.model(), $$0, $$1, this.renderType(), $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null);
      this.submitTypeAdditions($$0, $$1, $$2, $$0.lightCoords);
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   protected void submitTypeAdditions(BoatRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3) {
   }

   protected abstract EntityModel<BoatRenderState> model();

   protected abstract RenderType renderType();

   public BoatRenderState createRenderState() {
      return new BoatRenderState();
   }

   public void extractRenderState(AbstractBoat $$0, BoatRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.yRot = $$0.getYRot($$2);
      $$1.hurtTime = (float)$$0.getHurtTime() - $$2;
      $$1.hurtDir = $$0.getHurtDir();
      $$1.damageTime = Math.max($$0.getDamage() - $$2, 0.0F);
      $$1.bubbleAngle = $$0.getBubbleAngle($$2);
      $$1.isUnderWater = $$0.isUnderWater();
      $$1.rowingTimeLeft = $$0.getRowingTime(0, $$2);
      $$1.rowingTimeRight = $$0.getRowingTime(1, $$2);
   }
}
