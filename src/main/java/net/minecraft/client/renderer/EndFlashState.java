package net.minecraft.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class EndFlashState {
   public static final int SOUND_DELAY_IN_TICKS = 30;
   private static final int FLASH_INTERVAL_IN_TICKS = 600;
   private static final int MAX_FLASH_OFFSET_IN_TICKS = 200;
   private static final int MIN_FLASH_DURATION_IN_TICKS = 100;
   private static final int MAX_FLASH_DURATION_IN_TICKS = 380;
   private long flashSeed;
   private int offset;
   private int duration;
   private float intensity;
   private float oldIntensity;
   private float xAngle;
   private float yAngle;

   public void tick(long $$0) {
      this.calculateFlashParameters($$0);
      this.oldIntensity = this.intensity;
      this.intensity = this.calculateIntensity($$0);
   }

   private void calculateFlashParameters(long $$0) {
      long $$1 = $$0 / 600L;
      if ($$1 != this.flashSeed) {
         RandomSource $$2 = RandomSource.create($$1);
         $$2.nextFloat();
         this.offset = Mth.randomBetweenInclusive($$2, 0, 200);
         this.duration = Mth.randomBetweenInclusive($$2, 100, Math.min(380, 600 - this.offset));
         this.xAngle = Mth.randomBetween($$2, -60.0F, 10.0F);
         this.yAngle = Mth.randomBetween($$2, -180.0F, 180.0F);
         this.flashSeed = $$1;
      }
   }

   private float calculateIntensity(long $$0) {
      long $$1 = $$0 % 600L;
      return $$1 >= (long)this.offset && $$1 <= (long)(this.offset + this.duration)
         ? Mth.sin((float)($$1 - (long)this.offset) * (float) Math.PI / (float)this.duration)
         : 0.0F;
   }

   public float getXAngle() {
      return this.xAngle;
   }

   public float getYAngle() {
      return this.yAngle;
   }

   public float getIntensity(float $$0) {
      return Mth.lerp($$0, this.oldIntensity, this.intensity);
   }

   public boolean flashStartedThisTick() {
      return this.intensity > 0.0F && this.oldIntensity <= 0.0F;
   }
}
