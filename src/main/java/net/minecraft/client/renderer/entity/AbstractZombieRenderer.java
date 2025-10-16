package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

public abstract class AbstractZombieRenderer<T extends Zombie, S extends ZombieRenderState, M extends ZombieModel<S>> extends HumanoidMobRenderer<T, S, M> {
   private static final ResourceLocation ZOMBIE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

   protected AbstractZombieRenderer(EntityRendererProvider.Context $$0, M $$1, M $$2, ArmorModelSet<M> $$3, ArmorModelSet<M> $$4) {
      super($$0, $$1, $$2, 0.5F);
      this.addLayer(new HumanoidArmorLayer<>(this, $$3, $$4, $$0.getEquipmentRenderer()));
   }

   public ResourceLocation getTextureLocation(S $$0) {
      return ZOMBIE_LOCATION;
   }

   public void extractRenderState(T $$0, S $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isAggressive = $$0.isAggressive();
      $$1.isConverting = $$0.isUnderWaterConverting();
   }

   protected boolean isShaking(S $$0) {
      return super.isShaking($$0) || $$0.isConverting;
   }
}
