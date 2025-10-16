package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.LlamaModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.layers.LlamaDecorLayer;
import net.minecraft.client.renderer.entity.state.LlamaRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Llama;

public class LlamaRenderer extends AgeableMobRenderer<Llama, LlamaRenderState, LlamaModel> {
   private static final ResourceLocation CREAMY = ResourceLocation.withDefaultNamespace("textures/entity/llama/creamy.png");
   private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/entity/llama/white.png");
   private static final ResourceLocation BROWN = ResourceLocation.withDefaultNamespace("textures/entity/llama/brown.png");
   private static final ResourceLocation GRAY = ResourceLocation.withDefaultNamespace("textures/entity/llama/gray.png");

   public LlamaRenderer(EntityRendererProvider.Context $$0, ModelLayerLocation $$1, ModelLayerLocation $$2) {
      super($$0, new LlamaModel($$0.bakeLayer($$1)), new LlamaModel($$0.bakeLayer($$2)), 0.7F);
      this.addLayer(new LlamaDecorLayer(this, $$0.getModelSet(), $$0.getEquipmentRenderer()));
   }

   public ResourceLocation getTextureLocation(LlamaRenderState $$0) {
      return switch($$0.variant) {
         case CREAMY -> CREAMY;
         case WHITE -> WHITE;
         case BROWN -> BROWN;
         case GRAY -> GRAY;
         default -> throw new MatchException(null, null);
      };
   }

   public LlamaRenderState createRenderState() {
      return new LlamaRenderState();
   }

   public void extractRenderState(Llama $$0, LlamaRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.variant = $$0.getVariant();
      $$1.hasChest = !$$0.isBaby() && $$0.hasChest();
      $$1.bodyItem = $$0.getBodyArmorItem();
      $$1.isTraderLlama = $$0.isTraderLlama();
   }
}
