package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public abstract class AbstractHorseRenderer<T extends AbstractHorse, S extends EquineRenderState, M extends EntityModel<? super S>>
   extends AgeableMobRenderer<T, S, M> {
   public AbstractHorseRenderer(EntityRendererProvider.Context $$0, M $$1, M $$2) {
      super($$0, $$1, $$2, 0.75F);
   }

   public void extractRenderState(T $$0, S $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.saddle = $$0.getItemBySlot(EquipmentSlot.SADDLE).copy();
      $$1.isRidden = $$0.isVehicle();
      $$1.eatAnimation = $$0.getEatAnim($$2);
      $$1.standAnimation = $$0.getStandAnim($$2);
      $$1.feedingAnimation = $$0.getMouthAnim($$2);
      $$1.animateTail = $$0.tailCounter > 0;
   }
}
