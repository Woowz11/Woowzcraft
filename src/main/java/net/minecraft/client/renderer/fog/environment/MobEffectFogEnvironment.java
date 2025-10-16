package net.minecraft.client.renderer.fog.environment;

import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;

public abstract class MobEffectFogEnvironment extends FogEnvironment {
   public abstract Holder<MobEffect> getMobEffect();

   @Override
   public boolean providesColor() {
      return false;
   }

   @Override
   public boolean modifiesDarkness() {
      return true;
   }

   @Override
   public boolean isApplicable(@Nullable FogType $$0, Entity $$1) {
      if ($$1 instanceof LivingEntity $$2 && $$2.hasEffect(this.getMobEffect())) {
         return true;
      }

      return false;
   }
}
