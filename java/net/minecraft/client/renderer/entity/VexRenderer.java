package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.VexModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vex;

public class VexRenderer extends MobRenderer<Vex, VexRenderState, VexModel> {
   private static final ResourceLocation VEX_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/vex.png");
   private static final ResourceLocation VEX_CHARGING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/illager/vex_charging.png");

   public VexRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new VexModel($$0.bakeLayer(ModelLayers.VEX)), 0.3F);
      this.addLayer(new ItemInHandLayer<>(this));
   }

   protected int getBlockLightLevel(Vex $$0, BlockPos $$1) {
      return 15;
   }

   public ResourceLocation getTextureLocation(VexRenderState $$0) {
      return $$0.isCharging ? VEX_CHARGING_LOCATION : VEX_LOCATION;
   }

   public VexRenderState createRenderState() {
      return new VexRenderState();
   }

   public void extractRenderState(Vex $$0, VexRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      ArmedEntityRenderState.extractArmedEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.isCharging = $$0.isCharging();
   }
}
