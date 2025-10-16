package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.WindChargeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;

public class WindChargeRenderer extends EntityRenderer<AbstractWindCharge, EntityRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/wind_charge.png");
   private final WindChargeModel model;

   public WindChargeRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new WindChargeModel($$0.bakeLayer(ModelLayers.WIND_CHARGE));
   }

   @Override
   public void submit(EntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$2.submitModel(
         this.model,
         $$0,
         $$1,
         RenderType.breezeWind(TEXTURE_LOCATION, this.xOffset($$0.ageInTicks) % 1.0F, 0.0F),
         $$0.lightCoords,
         OverlayTexture.NO_OVERLAY,
         $$0.outlineColor,
         null
      );
      super.submit($$0, $$1, $$2, $$3);
   }

   protected float xOffset(float $$0) {
      return $$0 * 0.03F;
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }
}
