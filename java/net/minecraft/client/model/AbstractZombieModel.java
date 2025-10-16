package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;

public abstract class AbstractZombieModel<S extends ZombieRenderState> extends HumanoidModel<S> {
   protected AbstractZombieModel(ModelPart $$0) {
      super($$0);
   }

   public void setupAnim(S $$0) {
      super.setupAnim($$0);
      float $$1 = $$0.attackTime;
      AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, $$0.isAggressive, $$1, $$0.ageInTicks);
   }
}
