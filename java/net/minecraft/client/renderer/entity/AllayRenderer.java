package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.AllayModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.allay.Allay;

public class AllayRenderer extends MobRenderer<Allay, AllayRenderState, AllayModel> {
   private static final ResourceLocation ALLAY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/allay/allay.png");

   public AllayRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new AllayModel($$0.bakeLayer(ModelLayers.ALLAY)), 0.4F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   public ResourceLocation getTextureLocation(AllayRenderState $$0) {
      return ALLAY_TEXTURE;
   }

   public AllayRenderState createRenderState() {
      return new AllayRenderState();
   }

   public void extractRenderState(Allay $$0, AllayRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      ArmedEntityRenderState.extractArmedEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.isDancing = $$0.isDancing();
      $$1.isSpinning = $$0.isSpinning();
      $$1.spinningProgress = $$0.getSpinningProgress($$2);
      $$1.holdingAnimationProgress = $$0.getHoldingItemAnimationProgress($$2);
   }

   protected int getBlockLightLevel(Allay $$0, BlockPos $$1) {
      return 15;
   }
}
