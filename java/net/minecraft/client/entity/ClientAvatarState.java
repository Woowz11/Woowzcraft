package net.minecraft.client.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ClientAvatarState {
   private Vec3 deltaMovementOnPreviousTick = Vec3.ZERO;
   private float walkDist;
   private float walkDistO;
   private double xCloak;
   private double yCloak;
   private double zCloak;
   private double xCloakO;
   private double yCloakO;
   private double zCloakO;
   private float bob;
   private float bobO;

   public void tick(Vec3 $$0, Vec3 $$1) {
      this.walkDistO = this.walkDist;
      this.deltaMovementOnPreviousTick = $$1;
      this.moveCloak($$0);
   }

   public void addWalkDistance(float $$0) {
      this.walkDist += $$0;
   }

   public Vec3 deltaMovementOnPreviousTick() {
      return this.deltaMovementOnPreviousTick;
   }

   private void moveCloak(Vec3 $$0) {
      this.xCloakO = this.xCloak;
      this.yCloakO = this.yCloak;
      this.zCloakO = this.zCloak;
      double $$1 = $$0.x() - this.xCloak;
      double $$2 = $$0.y() - this.yCloak;
      double $$3 = $$0.z() - this.zCloak;
      double $$4 = 10.0;
      if (!($$1 > 10.0) && !($$1 < -10.0)) {
         this.xCloak += $$1 * 0.25;
      } else {
         this.xCloak = $$0.x();
         this.xCloakO = this.xCloak;
      }

      if (!($$2 > 10.0) && !($$2 < -10.0)) {
         this.yCloak += $$2 * 0.25;
      } else {
         this.yCloak = $$0.y();
         this.yCloakO = this.yCloak;
      }

      if (!($$3 > 10.0) && !($$3 < -10.0)) {
         this.zCloak += $$3 * 0.25;
      } else {
         this.zCloak = $$0.z();
         this.zCloakO = this.zCloak;
      }
   }

   public double getInterpolatedCloakX(float $$0) {
      return Mth.lerp((double)$$0, this.xCloakO, this.xCloak);
   }

   public double getInterpolatedCloakY(float $$0) {
      return Mth.lerp((double)$$0, this.yCloakO, this.yCloak);
   }

   public double getInterpolatedCloakZ(float $$0) {
      return Mth.lerp((double)$$0, this.zCloakO, this.zCloak);
   }

   public void updateBob(float $$0) {
      this.bobO = this.bob;
      this.bob += ($$0 - this.bob) * 0.4F;
   }

   public void resetBob() {
      this.bobO = this.bob;
      this.bob = 0.0F;
   }

   public float getInterpolatedBob(float $$0) {
      return Mth.lerp($$0, this.bobO, this.bob);
   }

   public float getBackwardsInterpolatedWalkDistance(float $$0) {
      float $$1 = this.walkDist - this.walkDistO;
      return -(this.walkDist + $$1 * $$0);
   }

   public float getInterpolatedWalkDistance(float $$0) {
      return Mth.lerp($$0, this.walkDistO, this.walkDist);
   }
}
