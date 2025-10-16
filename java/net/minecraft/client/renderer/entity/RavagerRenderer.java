package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.RavagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Ravager;

public class RavagerRenderer extends MobRenderer<Ravager, RavagerRenderState, RavagerModel> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/ravager.png");

   public RavagerRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new RavagerModel($$0.bakeLayer(ModelLayers.RAVAGER)), 1.1F);
   }

   public ResourceLocation getTextureLocation(RavagerRenderState $$0) {
      return TEXTURE_LOCATION;
   }

   public RavagerRenderState createRenderState() {
      return new RavagerRenderState();
   }

   public void extractRenderState(Ravager $$0, RavagerRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.stunnedTicksRemaining = (float)$$0.getStunnedTick() > 0.0F ? (float)$$0.getStunnedTick() - $$2 : 0.0F;
      $$1.attackTicksRemaining = (float)$$0.getAttackTick() > 0.0F ? (float)$$0.getAttackTick() - $$2 : 0.0F;
      if ($$0.getRoarTick() > 0) {
         $$1.roarAnimation = ((float)(20 - $$0.getRoarTick()) + $$2) / 20.0F;
      } else {
         $$1.roarAnimation = 0.0F;
      }
   }
}
