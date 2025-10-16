package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class BlindnessFogEnvironment extends MobEffectFogEnvironment {
   @Override
   public Holder<MobEffect> getMobEffect() {
      return MobEffects.BLINDNESS;
   }

   @Override
   public void setupFog(FogData $$0, Entity $$1, BlockPos $$2, ClientLevel $$3, float $$4, DeltaTracker $$5) {
      if ($$1 instanceof LivingEntity $$6) {
         MobEffectInstance $$7 = $$6.getEffect(this.getMobEffect());
         if ($$7 != null) {
            float $$8 = $$7.isInfiniteDuration() ? 5.0F : Mth.lerp(Math.min(1.0F, (float)$$7.getDuration() / 20.0F), $$4, 5.0F);
            $$0.environmentalStart = $$8 * 0.25F;
            $$0.environmentalEnd = $$8;
            $$0.skyEnd = $$8 * 0.8F;
            $$0.cloudEnd = $$8 * 0.8F;
         }
      }
   }

   @Override
   public float getModifiedDarkness(LivingEntity $$0, float $$1, float $$2) {
      MobEffectInstance $$3 = $$0.getEffect(this.getMobEffect());
      if ($$3 != null) {
         if ($$3.endsWithin(19)) {
            $$1 = Math.max((float)$$3.getDuration() / 20.0F, $$1);
         } else {
            $$1 = 1.0F;
         }
      }

      return $$1;
   }
}
