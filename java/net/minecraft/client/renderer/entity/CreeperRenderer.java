package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;

public class CreeperRenderer extends MobRenderer<Creeper, CreeperRenderState, CreeperModel> {
   private static final ResourceLocation CREEPER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");

   public CreeperRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new CreeperModel($$0.bakeLayer(ModelLayers.CREEPER)), 0.5F);
      this.addLayer(new CreeperPowerLayer(this, $$0.getModelSet()));
   }

   protected void scale(CreeperRenderState $$0, PoseStack $$1) {
      float $$2 = $$0.swelling;
      float $$3 = 1.0F + Mth.sin($$2 * 100.0F) * $$2 * 0.01F;
      $$2 = Mth.clamp($$2, 0.0F, 1.0F);
      $$2 *= $$2;
      $$2 *= $$2;
      float $$4 = (1.0F + $$2 * 0.4F) * $$3;
      float $$5 = (1.0F + $$2 * 0.1F) / $$3;
      $$1.scale($$4, $$5, $$4);
   }

   protected float getWhiteOverlayProgress(CreeperRenderState $$0) {
      float $$1 = $$0.swelling;
      return (int)($$1 * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp($$1, 0.5F, 1.0F);
   }

   public ResourceLocation getTextureLocation(CreeperRenderState $$0) {
      return CREEPER_LOCATION;
   }

   public CreeperRenderState createRenderState() {
      return new CreeperRenderState();
   }

   public void extractRenderState(Creeper $$0, CreeperRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.swelling = $$0.getSwelling($$2);
      $$1.isPowered = $$0.isPowered();
   }
}
