package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.BeeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.BeeRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Bee;

public class BeeRenderer extends AgeableMobRenderer<Bee, BeeRenderState, BeeModel> {
   private static final ResourceLocation ANGRY_BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee_angry.png");
   private static final ResourceLocation ANGRY_NECTAR_BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee_angry_nectar.png");
   private static final ResourceLocation BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee.png");
   private static final ResourceLocation NECTAR_BEE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/bee/bee_nectar.png");

   public BeeRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new BeeModel($$0.bakeLayer(ModelLayers.BEE)), new BeeModel($$0.bakeLayer(ModelLayers.BEE_BABY)), 0.4F);
   }

   public ResourceLocation getTextureLocation(BeeRenderState $$0) {
      if ($$0.isAngry) {
         return $$0.hasNectar ? ANGRY_NECTAR_BEE_TEXTURE : ANGRY_BEE_TEXTURE;
      } else {
         return $$0.hasNectar ? NECTAR_BEE_TEXTURE : BEE_TEXTURE;
      }
   }

   public BeeRenderState createRenderState() {
      return new BeeRenderState();
   }

   public void extractRenderState(Bee $$0, BeeRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.rollAmount = $$0.getRollAmount($$2);
      $$1.hasStinger = !$$0.hasStung();
      $$1.isOnGround = $$0.onGround() && $$0.getDeltaMovement().lengthSqr() < 1.0E-7;
      $$1.isAngry = $$0.isAngry();
      $$1.hasNectar = $$0.hasNectar();
   }
}
