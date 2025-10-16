package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.SpellcasterIllager;

public class EvokerRenderer<T extends SpellcasterIllager> extends IllagerRenderer<T, EvokerRenderState> {
   private static final ResourceLocation EVOKER_ILLAGER = ResourceLocation.withDefaultNamespace("textures/entity/illager/evoker.png");

   public EvokerRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new IllagerModel<>($$0.bakeLayer(ModelLayers.EVOKER)), 0.5F);
      this.addLayer(new ItemInHandLayer<EvokerRenderState, IllagerModel<EvokerRenderState>>(this, this) {
         public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, EvokerRenderState $$3, float $$4, float $$5) {
            if ($$3.isCastingSpell) {
               super.submit($$0, $$1, $$2, $$3, $$4, $$5);
            }
         }
      });
   }

   public ResourceLocation getTextureLocation(EvokerRenderState $$0) {
      return EVOKER_ILLAGER;
   }

   public EvokerRenderState createRenderState() {
      return new EvokerRenderState();
   }

   public void extractRenderState(T $$0, EvokerRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isCastingSpell = $$0.isCastingSpell();
   }
}
