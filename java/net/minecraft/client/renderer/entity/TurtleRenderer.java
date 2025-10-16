package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.TurtleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.TurtleRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Turtle;

public class TurtleRenderer extends AgeableMobRenderer<Turtle, TurtleRenderState, TurtleModel> {
   private static final ResourceLocation TURTLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/turtle/big_sea_turtle.png");

   public TurtleRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new TurtleModel($$0.bakeLayer(ModelLayers.TURTLE)), new TurtleModel($$0.bakeLayer(ModelLayers.TURTLE_BABY)), 0.7F);
   }

   protected float getShadowRadius(TurtleRenderState $$0) {
      float $$1 = super.getShadowRadius($$0);
      return $$0.isBaby ? $$1 * 0.83F : $$1;
   }

   public TurtleRenderState createRenderState() {
      return new TurtleRenderState();
   }

   public void extractRenderState(Turtle $$0, TurtleRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isOnLand = !$$0.isInWater() && $$0.onGround();
      $$1.isLayingEgg = $$0.isLayingEgg();
      $$1.hasEgg = !$$0.isBaby() && $$0.hasEgg();
   }

   public ResourceLocation getTextureLocation(TurtleRenderState $$0) {
      return TURTLE_LOCATION;
   }
}
