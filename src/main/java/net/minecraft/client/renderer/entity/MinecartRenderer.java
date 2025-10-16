package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.world.entity.vehicle.AbstractMinecart;

public class MinecartRenderer extends AbstractMinecartRenderer<AbstractMinecart, MinecartRenderState> {
   public MinecartRenderer(EntityRendererProvider.Context $$0, ModelLayerLocation $$1) {
      super($$0, $$1);
   }

   public MinecartRenderState createRenderState() {
      return new MinecartRenderState();
   }
}
