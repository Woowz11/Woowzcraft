package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;

public abstract class RenderLayer<S extends EntityRenderState, M extends EntityModel<? super S>> {
   private final RenderLayerParent<S, M> renderer;

   public RenderLayer(RenderLayerParent<S, M> $$0) {
      this.renderer = $$0;
   }

   protected static <S extends LivingEntityRenderState> void coloredCutoutModelCopyLayerRender(
      Model<? super S> $$0, ResourceLocation $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, S $$5, int $$6, int $$7
   ) {
      if (!$$5.isInvisible) {
         renderColoredCutoutModel($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      }
   }

   protected static <S extends LivingEntityRenderState> void renderColoredCutoutModel(
      Model<? super S> $$0, ResourceLocation $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, S $$5, int $$6, int $$7
   ) {
      $$3.order($$7)
         .submitModel(
            $$0, $$5, $$2, RenderType.entityCutoutNoCull($$1), $$4, LivingEntityRenderer.getOverlayCoords($$5, 0.0F), $$6, null, $$5.outlineColor, null
         );
   }

   public M getParentModel() {
      return this.renderer.getModel();
   }

   public abstract void submit(PoseStack var1, SubmitNodeCollector var2, int var3, S var4, float var5, float var6);
}
