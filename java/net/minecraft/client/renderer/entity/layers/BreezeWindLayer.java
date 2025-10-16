package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BreezeWindLayer extends RenderLayer<BreezeRenderState, BreezeModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze_wind.png");
   private final BreezeModel model;

   public BreezeWindLayer(RenderLayerParent<BreezeRenderState, BreezeModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new BreezeModel($$1.bakeLayer(ModelLayers.BREEZE_WIND));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, BreezeRenderState $$3, float $$4, float $$5) {
      RenderType $$6 = RenderType.breezeWind(TEXTURE_LOCATION, this.xOffset($$3.ageInTicks) % 1.0F, 0.0F);
      $$1.order(1).submitModel(this.model, $$3, $$0, $$6, $$2, OverlayTexture.NO_OVERLAY, -1, null, $$3.outlineColor, null);
   }

   private float xOffset(float $$0) {
      return $$0 * 0.02F;
   }
}
