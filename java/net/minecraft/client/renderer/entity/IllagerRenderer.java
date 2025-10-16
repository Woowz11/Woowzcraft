package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.item.CrossbowItem;

public abstract class IllagerRenderer<T extends AbstractIllager, S extends IllagerRenderState> extends MobRenderer<T, S, IllagerModel<S>> {
   protected IllagerRenderer(EntityRendererProvider.Context $$0, IllagerModel<S> $$1, float $$2) {
      super($$0, $$1, $$2);
      this.addLayer(new CustomHeadLayer<>(this, $$0.getModelSet(), $$0.getPlayerSkinRenderCache()));
   }

   public void extractRenderState(T $$0, S $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      ArmedEntityRenderState.extractArmedEntityRenderState($$0, $$1, this.itemModelResolver);
      $$1.isRiding = $$0.isPassenger();
      $$1.mainArm = $$0.getMainArm();
      $$1.armPose = $$0.getArmPose();
      $$1.maxCrossbowChargeDuration = $$1.armPose == AbstractIllager.IllagerArmPose.CROSSBOW_CHARGE
         ? CrossbowItem.getChargeDuration($$0.getUseItem(), $$0)
         : 0;
      $$1.ticksUsingItem = $$0.getTicksUsingItem();
      $$1.attackAnim = $$0.getAttackAnim($$2);
      $$1.isAggressive = $$0.isAggressive();
   }
}
