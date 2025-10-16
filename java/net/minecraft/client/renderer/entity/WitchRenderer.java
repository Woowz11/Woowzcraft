package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.WitchModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.WitchItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class WitchRenderer extends MobRenderer<Witch, WitchRenderState, WitchModel> {
   private static final ResourceLocation WITCH_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/witch.png");

   public WitchRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new WitchModel($$0.bakeLayer(ModelLayers.WITCH)), 0.5F);
      this.addLayer(new WitchItemLayer(this));
   }

   public ResourceLocation getTextureLocation(WitchRenderState $$0) {
      return WITCH_LOCATION;
   }

   public WitchRenderState createRenderState() {
      return new WitchRenderState();
   }

   public void extractRenderState(Witch $$0, WitchRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      HoldingEntityRenderState.extractHoldingEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.entityId = $$0.getId();
      ItemStack $$3 = $$0.getMainHandItem();
      $$1.isHoldingItem = !$$3.isEmpty();
      $$1.isHoldingPotion = $$3.is(Items.POTION);
   }
}
