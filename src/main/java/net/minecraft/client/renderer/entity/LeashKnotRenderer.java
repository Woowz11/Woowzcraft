package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.LeashKnotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;

public class LeashKnotRenderer extends EntityRenderer<LeashFenceKnotEntity, EntityRenderState> {
   private static final ResourceLocation KNOT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/lead_knot.png");
   private final LeashKnotModel model;

   public LeashKnotRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new LeashKnotModel($$0.bakeLayer(ModelLayers.LEASH_KNOT));
   }

   @Override
   public void submit(EntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.scale(-1.0F, -1.0F, 1.0F);
      $$2.submitModel(this.model, $$0, $$1, this.model.renderType(KNOT_LOCATION), $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null);
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }
}
