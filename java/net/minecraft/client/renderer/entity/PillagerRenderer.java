package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Pillager;

public class PillagerRenderer extends IllagerRenderer<Pillager, IllagerRenderState> {
   private static final ResourceLocation PILLAGER = ResourceLocation.withDefaultNamespace("textures/entity/illager/pillager.png");

   public PillagerRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new IllagerModel<>($$0.bakeLayer(ModelLayers.PILLAGER)), 0.5F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   public ResourceLocation getTextureLocation(IllagerRenderState $$0) {
      return PILLAGER;
   }

   public IllagerRenderState createRenderState() {
      return new IllagerRenderState();
   }
}
