package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vindicator;

public class VindicatorRenderer extends IllagerRenderer<Vindicator, IllagerRenderState> {
   private static final ResourceLocation VINDICATOR = ResourceLocation.withDefaultNamespace("textures/entity/illager/vindicator.png");

   public VindicatorRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new IllagerModel<>($$0.bakeLayer(ModelLayers.VINDICATOR)), 0.5F);
      this.addLayer(new ItemInHandLayer<IllagerRenderState, IllagerModel<IllagerRenderState>>(this, this) {
         public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, IllagerRenderState $$3, float $$4, float $$5) {
            if ($$3.isAggressive) {
               super.submit($$0, $$1, $$2, $$3, $$4, $$5);
            }
         }
      });
   }

   public ResourceLocation getTextureLocation(IllagerRenderState $$0) {
      return VINDICATOR;
   }

   public IllagerRenderState createRenderState() {
      return new IllagerRenderState();
   }
}
