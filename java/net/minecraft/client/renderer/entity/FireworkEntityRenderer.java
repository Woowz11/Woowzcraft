package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.FireworkRocketRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemDisplayContext;

public class FireworkEntityRenderer extends EntityRenderer<FireworkRocketEntity, FireworkRocketRenderState> {
   private final ItemModelResolver itemModelResolver;

   public FireworkEntityRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.itemModelResolver = $$0.getItemModelResolver();
   }

   public void submit(FireworkRocketRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.mulPose($$3.orientation);
      if ($$0.isShotAtAngle) {
         $$1.mulPose(Axis.ZP.rotationDegrees(180.0F));
         $$1.mulPose(Axis.YP.rotationDegrees(180.0F));
         $$1.mulPose(Axis.XP.rotationDegrees(90.0F));
      }

      $$0.item.submit($$1, $$2, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   public FireworkRocketRenderState createRenderState() {
      return new FireworkRocketRenderState();
   }

   public void extractRenderState(FireworkRocketEntity $$0, FireworkRocketRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isShotAtAngle = $$0.isShotAtAngle();
      this.itemModelResolver.updateForNonLiving($$1.item, $$0.getItem(), ItemDisplayContext.GROUND, $$0);
   }
}
