package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public abstract class EnergySwirlLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   public EnergySwirlLayer(RenderLayerParent<S, M> $$0) {
      super($$0);
   }

   @Override
   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      if (this.isPowered($$3)) {
         float $$6 = $$3.ageInTicks;
         M $$7 = this.model();
         $$1.order(1)
            .submitModel(
               $$7,
               $$3,
               $$0,
               RenderType.energySwirl(this.getTextureLocation(), this.xOffset($$6) % 1.0F, $$6 * 0.01F % 1.0F),
               $$2,
               OverlayTexture.NO_OVERLAY,
               -8355712,
               null,
               $$3.outlineColor,
               null
            );
      }
   }

   protected abstract boolean isPowered(S var1);

   protected abstract float xOffset(float var1);

   protected abstract ResourceLocation getTextureLocation();

   protected abstract M model();
}
