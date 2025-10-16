package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.piglin.PiglinArmPose;

public class PiglinModel extends AbstractPiglinModel<PiglinRenderState> {
   public PiglinModel(ModelPart $$0) {
      super($$0);
   }

   public void setupAnim(PiglinRenderState $$0) {
      super.setupAnim($$0);
      float $$1 = (float) (Math.PI / 6);
      float $$2 = $$0.attackTime;
      PiglinArmPose $$3 = $$0.armPose;
      if ($$3 == PiglinArmPose.DANCING) {
         float $$4 = $$0.ageInTicks / 60.0F;
         this.rightEar.zRot = (float) (Math.PI / 6) + (float) (Math.PI / 180.0) * Mth.sin($$4 * 30.0F) * 10.0F;
         this.leftEar.zRot = (float) (-Math.PI / 6) - (float) (Math.PI / 180.0) * Mth.cos($$4 * 30.0F) * 10.0F;
         this.head.x += Mth.sin($$4 * 10.0F);
         this.head.y += Mth.sin($$4 * 40.0F) + 0.4F;
         this.rightArm.zRot = (float) (Math.PI / 180.0) * (70.0F + Mth.cos($$4 * 40.0F) * 10.0F);
         this.leftArm.zRot = this.rightArm.zRot * -1.0F;
         this.rightArm.y += Mth.sin($$4 * 40.0F) * 0.5F - 0.5F;
         this.leftArm.y += Mth.sin($$4 * 40.0F) * 0.5F + 0.5F;
         this.body.y += Mth.sin($$4 * 40.0F) * 0.35F;
      } else if ($$3 == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON && $$2 == 0.0F) {
         this.holdWeaponHigh($$0);
      } else if ($$3 == PiglinArmPose.CROSSBOW_HOLD) {
         AnimationUtils.animateCrossbowHold(this.rightArm, this.leftArm, this.head, $$0.mainArm == HumanoidArm.RIGHT);
      } else if ($$3 == PiglinArmPose.CROSSBOW_CHARGE) {
         AnimationUtils.animateCrossbowCharge(this.rightArm, this.leftArm, $$0.maxCrossbowChageDuration, $$0.ticksUsingItem, $$0.mainArm == HumanoidArm.RIGHT);
      } else if ($$3 == PiglinArmPose.ADMIRING_ITEM) {
         this.head.xRot = 0.5F;
         this.head.yRot = 0.0F;
         if ($$0.mainArm == HumanoidArm.LEFT) {
            this.rightArm.yRot = -0.5F;
            this.rightArm.xRot = -0.9F;
         } else {
            this.leftArm.yRot = 0.5F;
            this.leftArm.xRot = -0.9F;
         }
      }
   }

   protected void setupAttackAnimation(PiglinRenderState $$0, float $$1) {
      float $$2 = $$0.attackTime;
      if ($$2 > 0.0F && $$0.armPose == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON) {
         AnimationUtils.swingWeaponDown(this.rightArm, this.leftArm, $$0.mainArm, $$2, $$0.ageInTicks);
      } else {
         super.setupAttackAnimation($$0, $$1);
      }
   }

   private void holdWeaponHigh(PiglinRenderState $$0) {
      if ($$0.mainArm == HumanoidArm.LEFT) {
         this.leftArm.xRot = -1.8F;
      } else {
         this.rightArm.xRot = -1.8F;
      }
   }

   @Override
   public void setAllVisible(boolean $$0) {
      super.setAllVisible($$0);
      this.leftSleeve.visible = $$0;
      this.rightSleeve.visible = $$0;
      this.leftPants.visible = $$0;
      this.rightPants.visible = $$0;
      this.jacket.visible = $$0;
   }
}
