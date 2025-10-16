package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.IronGolemCrackinessLayer;
import net.minecraft.client.renderer.entity.layers.IronGolemFlowerLayer;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;

public class IronGolemRenderer extends MobRenderer<IronGolem, IronGolemRenderState, IronGolemModel> {
   private static final ResourceLocation GOLEM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/iron_golem/iron_golem.png");

   public IronGolemRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new IronGolemModel($$0.bakeLayer(ModelLayers.IRON_GOLEM)), 0.7F);
      this.addLayer(new IronGolemCrackinessLayer(this));
      this.addLayer(new IronGolemFlowerLayer(this, $$0.getBlockRenderDispatcher()));
   }

   public ResourceLocation getTextureLocation(IronGolemRenderState $$0) {
      return GOLEM_LOCATION;
   }

   public IronGolemRenderState createRenderState() {
      return new IronGolemRenderState();
   }

   public void extractRenderState(IronGolem $$0, IronGolemRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.attackTicksRemaining = (float)$$0.getAttackAnimationTick() > 0.0F ? (float)$$0.getAttackAnimationTick() - $$2 : 0.0F;
      $$1.offerFlowerTick = $$0.getOfferFlowerTick();
      $$1.crackiness = $$0.getCrackiness();
   }

   protected void setupRotations(IronGolemRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2, $$3);
      if (!((double)$$0.walkAnimationSpeed < 0.01)) {
         float $$4 = 13.0F;
         float $$5 = $$0.walkAnimationPos + 6.0F;
         float $$6 = (Math.abs($$5 % 13.0F - 6.5F) - 3.25F) / 3.25F;
         $$1.mulPose(Axis.ZP.rotationDegrees(6.5F * $$6));
      }
   }
}
