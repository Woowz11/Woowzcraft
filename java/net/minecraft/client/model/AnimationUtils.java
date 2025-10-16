package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class AnimationUtils {
   public static void animateCrossbowHold(ModelPart $$0, ModelPart $$1, ModelPart $$2, boolean $$3) {
      ModelPart $$4 = $$3 ? $$0 : $$1;
      ModelPart $$5 = $$3 ? $$1 : $$0;
      $$4.yRot = ($$3 ? -0.3F : 0.3F) + $$2.yRot;
      $$5.yRot = ($$3 ? 0.6F : -0.6F) + $$2.yRot;
      $$4.xRot = (float) (-Math.PI / 2) + $$2.xRot + 0.1F;
      $$5.xRot = -1.5F + $$2.xRot;
   }

   public static void animateCrossbowCharge(ModelPart $$0, ModelPart $$1, float $$2, int $$3, boolean $$4) {
      ModelPart $$5 = $$4 ? $$0 : $$1;
      ModelPart $$6 = $$4 ? $$1 : $$0;
      $$5.yRot = $$4 ? -0.8F : 0.8F;
      $$5.xRot = -0.97079635F;
      $$6.xRot = $$5.xRot;
      float $$7 = Mth.clamp((float)$$3, 0.0F, $$2);
      float $$8 = $$7 / $$2;
      $$6.yRot = Mth.lerp($$8, 0.4F, 0.85F) * (float)($$4 ? 1 : -1);
      $$6.xRot = Mth.lerp($$8, $$6.xRot, (float) (-Math.PI / 2));
   }

   public static void swingWeaponDown(ModelPart $$0, ModelPart $$1, HumanoidArm $$2, float $$3, float $$4) {
      float $$5 = Mth.sin($$3 * (float) Math.PI);
      float $$6 = Mth.sin((1.0F - (1.0F - $$3) * (1.0F - $$3)) * (float) Math.PI);
      $$0.zRot = 0.0F;
      $$1.zRot = 0.0F;
      $$0.yRot = (float) (Math.PI / 20);
      $$1.yRot = (float) (-Math.PI / 20);
      if ($$2 == HumanoidArm.RIGHT) {
         $$0.xRot = -1.8849558F + Mth.cos($$4 * 0.09F) * 0.15F;
         $$1.xRot = -0.0F + Mth.cos($$4 * 0.19F) * 0.5F;
         $$0.xRot += $$5 * 2.2F - $$6 * 0.4F;
         $$1.xRot += $$5 * 1.2F - $$6 * 0.4F;
      } else {
         $$0.xRot = -0.0F + Mth.cos($$4 * 0.19F) * 0.5F;
         $$1.xRot = -1.8849558F + Mth.cos($$4 * 0.09F) * 0.15F;
         $$0.xRot += $$5 * 1.2F - $$6 * 0.4F;
         $$1.xRot += $$5 * 2.2F - $$6 * 0.4F;
      }

      bobArms($$0, $$1, $$4);
   }

   public static void bobModelPart(ModelPart $$0, float $$1, float $$2) {
      $$0.zRot += $$2 * (Mth.cos($$1 * 0.09F) * 0.05F + 0.05F);
      $$0.xRot += $$2 * Mth.sin($$1 * 0.067F) * 0.05F;
   }

   public static void bobArms(ModelPart $$0, ModelPart $$1, float $$2) {
      bobModelPart($$0, $$2, 1.0F);
      bobModelPart($$1, $$2, -1.0F);
   }

   public static void animateZombieArms(ModelPart $$0, ModelPart $$1, boolean $$2, float $$3, float $$4) {
      float $$5 = Mth.sin($$3 * (float) Math.PI);
      float $$6 = Mth.sin((1.0F - (1.0F - $$3) * (1.0F - $$3)) * (float) Math.PI);
      $$1.zRot = 0.0F;
      $$0.zRot = 0.0F;
      $$1.yRot = -(0.1F - $$5 * 0.6F);
      $$0.yRot = 0.1F - $$5 * 0.6F;
      float $$7 = (float) -Math.PI / ($$2 ? 1.5F : 2.25F);
      $$1.xRot = $$7;
      $$0.xRot = $$7;
      $$1.xRot += $$5 * 1.2F - $$6 * 0.4F;
      $$0.xRot += $$5 * 1.2F - $$6 * 0.4F;
      bobArms($$1, $$0, $$4);
   }
}
