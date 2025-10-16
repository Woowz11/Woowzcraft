package net.minecraft.client.renderer.entity.layers;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Markings;

public class HorseMarkingLayer extends RenderLayer<HorseRenderState, HorseModel> {
   private static final ResourceLocation INVISIBLE_TEXTURE = ResourceLocation.withDefaultNamespace("invisible");
   private static final Map<Markings, ResourceLocation> LOCATION_BY_MARKINGS = Maps.newEnumMap(
      Map.of(
         Markings.NONE,
         INVISIBLE_TEXTURE,
         Markings.WHITE,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_white.png"),
         Markings.WHITE_FIELD,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_whitefield.png"),
         Markings.WHITE_DOTS,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_whitedots.png"),
         Markings.BLACK_DOTS,
         ResourceLocation.withDefaultNamespace("textures/entity/horse/horse_markings_blackdots.png")
      )
   );

   public HorseMarkingLayer(RenderLayerParent<HorseRenderState, HorseModel> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, HorseRenderState $$3, float $$4, float $$5) {
      ResourceLocation $$6 = (ResourceLocation)LOCATION_BY_MARKINGS.get($$3.markings);
      if ($$6 != INVISIBLE_TEXTURE && !$$3.isInvisible) {
         $$1.order(1)
            .submitModel(
               this.getParentModel(),
               $$3,
               $$0,
               RenderType.entityTranslucent($$6),
               $$2,
               LivingEntityRenderer.getOverlayCoords($$3, 0.0F),
               -1,
               null,
               $$3.outlineColor,
               null
            );
      }
   }
}
