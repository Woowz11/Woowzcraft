package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;

public class BoatRenderer extends AbstractBoatRenderer {
   private final Model.Simple waterPatchModel;
   private final ResourceLocation texture;
   private final EntityModel<BoatRenderState> model;

   public BoatRenderer(EntityRendererProvider.Context $$0, ModelLayerLocation $$1) {
      super($$0);
      this.texture = $$1.model().withPath((UnaryOperator<String>)($$0x -> "textures/entity/" + $$0x + ".png"));
      this.waterPatchModel = new Model.Simple($$0.bakeLayer(ModelLayers.BOAT_WATER_PATCH), $$0x -> RenderType.waterMask());
      this.model = new BoatModel($$0.bakeLayer($$1));
   }

   @Override
   protected EntityModel<BoatRenderState> model() {
      return this.model;
   }

   @Override
   protected RenderType renderType() {
      return this.model.renderType(this.texture);
   }

   @Override
   protected void submitTypeAdditions(BoatRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3) {
      if (!$$0.isUnderWater) {
         $$2.submitModel(
            this.waterPatchModel, Unit.INSTANCE, $$1, this.waterPatchModel.renderType(this.texture), $$3, OverlayTexture.NO_OVERLAY, $$0.outlineColor, null
         );
      }
   }
}
