package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;

public class SlimeOuterLayer extends RenderLayer<SlimeRenderState, SlimeModel> {
   private final SlimeModel model;

   public SlimeOuterLayer(RenderLayerParent<SlimeRenderState, SlimeModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.model = new SlimeModel($$1.bakeLayer(ModelLayers.SLIME_OUTER));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, SlimeRenderState $$3, float $$4, float $$5) {
      boolean $$6 = $$3.appearsGlowing() && $$3.isInvisible;
      if (!$$3.isInvisible || $$6) {
         int $$7 = LivingEntityRenderer.getOverlayCoords($$3, 0.0F);
         if ($$6) {
            $$1.order(1).submitModel(this.model, $$3, $$0, RenderType.outline(SlimeRenderer.SLIME_LOCATION), $$2, $$7, -1, null, $$3.outlineColor, null);
         } else {
            $$1.order(1)
               .submitModel(this.model, $$3, $$0, RenderType.entityTranslucent(SlimeRenderer.SLIME_LOCATION), $$2, $$7, -1, null, $$3.outlineColor, null);
         }
      }
   }
}
