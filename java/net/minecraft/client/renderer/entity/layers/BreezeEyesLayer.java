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

public class BreezeEyesLayer extends RenderLayer<BreezeRenderState, BreezeModel> {
   private static final RenderType BREEZE_EYES = RenderType.breezeEyes(ResourceLocation.withDefaultNamespace("textures/entity/breeze/breeze_eyes.png"));
   private final BreezeModel model;

   public BreezeEyesLayer(RenderLayerParent<BreezeRenderState, BreezeModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new BreezeModel($$1.bakeLayer(ModelLayers.BREEZE_EYES));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, BreezeRenderState $$3, float $$4, float $$5) {
      $$1.order(1).submitModel(this.model, $$3, $$0, BREEZE_EYES, $$2, OverlayTexture.NO_OVERLAY, -1, null, $$3.outlineColor, null);
   }
}
