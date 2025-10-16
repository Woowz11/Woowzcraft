package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

public class LivingEntityEmissiveLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   private final Function<S, ResourceLocation> textureProvider;
   private final LivingEntityEmissiveLayer.AlphaFunction<S> alphaFunction;
   private final M model;
   private final Function<ResourceLocation, RenderType> bufferProvider;
   private final boolean alwaysVisible;

   public LivingEntityEmissiveLayer(
      RenderLayerParent<S, M> $$0,
      Function<S, ResourceLocation> $$1,
      LivingEntityEmissiveLayer.AlphaFunction<S> $$2,
      M $$3,
      Function<ResourceLocation, RenderType> $$4,
      boolean $$5
   ) {
      super($$0);
      this.textureProvider = $$1;
      this.alphaFunction = $$2;
      this.model = $$3;
      this.bufferProvider = $$4;
      this.alwaysVisible = $$5;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      if (!$$3.isInvisible || this.alwaysVisible) {
         float $$6 = this.alphaFunction.apply($$3, $$3.ageInTicks);
         if (!($$6 <= 1.0E-5F)) {
            int $$7 = ARGB.white($$6);
            RenderType $$8 = (RenderType)this.bufferProvider.apply((ResourceLocation)this.textureProvider.apply($$3));
            $$1.order(1).submitModel(this.model, $$3, $$0, $$8, $$2, LivingEntityRenderer.getOverlayCoords($$3, 0.0F), $$7, null, $$3.outlineColor, null);
         }
      }
   }

   public interface AlphaFunction<S extends LivingEntityRenderState> {
      float apply(S var1, float var2);
   }
}
