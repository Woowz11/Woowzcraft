package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.ResourceLocation;

public class SheepWoolLayer extends RenderLayer<SheepRenderState, SheepModel> {
   private static final ResourceLocation SHEEP_WOOL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep_wool.png");
   private final EntityModel<SheepRenderState> adultModel;
   private final EntityModel<SheepRenderState> babyModel;

   public SheepWoolLayer(RenderLayerParent<SheepRenderState, SheepModel> $$0, EntityModelSet $$1) {
      super($$0);
      this.adultModel = new SheepFurModel($$1.bakeLayer(ModelLayers.SHEEP_WOOL));
      this.babyModel = new SheepFurModel($$1.bakeLayer(ModelLayers.SHEEP_BABY_WOOL));
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, SheepRenderState $$3, float $$4, float $$5) {
      if (!$$3.isSheared) {
         EntityModel<SheepRenderState> $$6 = $$3.isBaby ? this.babyModel : this.adultModel;
         if ($$3.isInvisible) {
            if ($$3.appearsGlowing()) {
               $$1.submitModel(
                  $$6,
                  $$3,
                  $$0,
                  RenderType.outline(SHEEP_WOOL_LOCATION),
                  $$2,
                  LivingEntityRenderer.getOverlayCoords($$3, 0.0F),
                  -16777216,
                  null,
                  $$3.outlineColor,
                  null
               );
            }
         } else {
            coloredCutoutModelCopyLayerRender($$6, SHEEP_WOOL_LOCATION, $$0, $$1, $$2, $$3, $$3.getWoolColor(), 0);
         }
      }
   }
}
