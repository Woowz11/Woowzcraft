package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.GiantZombieModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Giant;

public class GiantMobRenderer extends MobRenderer<Giant, ZombieRenderState, HumanoidModel<ZombieRenderState>> {
   private static final ResourceLocation ZOMBIE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

   public GiantMobRenderer(EntityRendererProvider.Context $$0, float $$1) {
      super($$0, new GiantZombieModel($$0.bakeLayer(ModelLayers.GIANT)), 0.5F * $$1);
      this.addLayer(new ItemInHandLayer<>(this));
      this.addLayer(
         new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.GIANT_ARMOR, $$0.getModelSet(), GiantZombieModel::new), $$0.getEquipmentRenderer())
      );
   }

   public ResourceLocation getTextureLocation(ZombieRenderState $$0) {
      return ZOMBIE_LOCATION;
   }

   public ZombieRenderState createRenderState() {
      return new ZombieRenderState();
   }

   public void extractRenderState(Giant $$0, ZombieRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      HumanoidMobRenderer.extractHumanoidRenderState($$0, $$1, $$2, this.itemModelResolver);
   }
}
