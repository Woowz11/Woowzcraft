package net.minecraft.client.renderer.entity;

import java.util.function.UnaryOperator;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.resources.ResourceLocation;

public class RaftRenderer extends AbstractBoatRenderer {
   private final EntityModel<BoatRenderState> model;
   private final ResourceLocation texture;

   public RaftRenderer(EntityRendererProvider.Context $$0, ModelLayerLocation $$1) {
      super($$0);
      this.texture = $$1.model().withPath((UnaryOperator<String>)($$0x -> "textures/entity/" + $$0x + ".png"));
      this.model = new RaftModel($$0.bakeLayer($$1));
   }

   @Override
   protected EntityModel<BoatRenderState> model() {
      return this.model;
   }

   @Override
   protected RenderType renderType() {
      return this.model.renderType(this.texture);
   }
}
