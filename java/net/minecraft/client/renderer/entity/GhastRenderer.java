package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Ghast;

public class GhastRenderer extends MobRenderer<Ghast, GhastRenderState, GhastModel> {
   private static final ResourceLocation GHAST_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/ghast/ghast.png");
   private static final ResourceLocation GHAST_SHOOTING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/ghast/ghast_shooting.png");

   public GhastRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new GhastModel($$0.bakeLayer(ModelLayers.GHAST)), 1.5F);
   }

   public ResourceLocation getTextureLocation(GhastRenderState $$0) {
      return $$0.isCharging ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
   }

   public GhastRenderState createRenderState() {
      return new GhastRenderState();
   }

   public void extractRenderState(Ghast $$0, GhastRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isCharging = $$0.isCharging();
   }
}
