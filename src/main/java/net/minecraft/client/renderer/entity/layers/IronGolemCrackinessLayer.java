package net.minecraft.client.renderer.entity.layers;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Crackiness;

public class IronGolemCrackinessLayer extends RenderLayer<IronGolemRenderState, IronGolemModel> {
   private static final Map<Crackiness.Level, ResourceLocation> resourceLocations = ImmutableMap.of(
      Crackiness.Level.LOW,
      ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem_crackiness_low.png"),
      Crackiness.Level.MEDIUM,
      ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem_crackiness_medium.png"),
      Crackiness.Level.HIGH,
      ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem_crackiness_high.png")
   );

   public IronGolemCrackinessLayer(RenderLayerParent<IronGolemRenderState, IronGolemModel> $$0) {
      super($$0);
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, IronGolemRenderState $$3, float $$4, float $$5) {
      if (!$$3.isInvisible) {
         Crackiness.Level $$6 = $$3.crackiness;
         if ($$6 != Crackiness.Level.NONE) {
            ResourceLocation $$7 = (ResourceLocation)resourceLocations.get($$6);
            renderColoredCutoutModel(this.getParentModel(), $$7, $$0, $$1, $$2, $$3, -1, 1);
         }
      }
   }
}
