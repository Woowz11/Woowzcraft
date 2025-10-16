package net.minecraft.client;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;

public interface DeltaTracker {
   DeltaTracker ZERO = new DeltaTracker.DefaultValue(0.0F);
   DeltaTracker ONE = new DeltaTracker.DefaultValue(1.0F);

   float getGameTimeDeltaTicks();

   float getGameTimeDeltaPartialTick(boolean var1);

   float getRealtimeDeltaTicks();

   public static class DefaultValue implements DeltaTracker {
      private final float value;

      DefaultValue(float $$0) {
         this.value = $$0;
      }

      @Override
      public float getGameTimeDeltaTicks() {
         return this.value;
      }

      @Override
      public float getGameTimeDeltaPartialTick(boolean $$0) {
         return this.value;
      }

      @Override
      public float getRealtimeDeltaTicks() {
         return this.value;
      }
   }

   public static class Timer implements DeltaTracker {
      private float deltaTicks;
      private float deltaTickResidual;
      private float realtimeDeltaTicks;
      private float pausedDeltaTickResidual;
      private long lastMs;
      private long lastUiMs;
      private final float msPerTick;
      private final FloatUnaryOperator targetMsptProvider;
      private boolean paused;
      private boolean frozen;

      public Timer(float $$0, long $$1, FloatUnaryOperator $$2) {
         this.msPerTick = 1000.0F / $$0;
         this.lastUiMs = this.lastMs = $$1;
         this.targetMsptProvider = $$2;
      }

      public int advanceTime(long $$0, boolean $$1) {
         this.advanceRealTime($$0);
         return $$1 ? this.advanceGameTime($$0) : 0;
      }

      private int advanceGameTime(long $$0) {
         this.deltaTicks = (float)($$0 - this.lastMs) / this.targetMsptProvider.apply(this.msPerTick);
         this.lastMs = $$0;
         this.deltaTickResidual += this.deltaTicks;
         int $$1 = (int)this.deltaTickResidual;
         this.deltaTickResidual -= (float)$$1;
         return $$1;
      }

      private void advanceRealTime(long $$0) {
         this.realtimeDeltaTicks = (float)($$0 - this.lastUiMs) / this.msPerTick;
         this.lastUiMs = $$0;
      }

      public void updatePauseState(boolean $$0) {
         if ($$0) {
            this.pause();
         } else {
            this.unPause();
         }
      }

      private void pause() {
         if (!this.paused) {
            this.pausedDeltaTickResidual = this.deltaTickResidual;
         }

         this.paused = true;
      }

      private void unPause() {
         if (this.paused) {
            this.deltaTickResidual = this.pausedDeltaTickResidual;
         }

         this.paused = false;
      }

      public void updateFrozenState(boolean $$0) {
         this.frozen = $$0;
      }

      @Override
      public float getGameTimeDeltaTicks() {
         return this.deltaTicks;
      }

      @Override
      public float getGameTimeDeltaPartialTick(boolean $$0) {
         if (!$$0 && this.frozen) {
            return 1.0F;
         } else {
            return this.paused ? this.pausedDeltaTickResidual : this.deltaTickResidual;
         }
      }

      @Override
      public float getRealtimeDeltaTicks() {
         return this.realtimeDeltaTicks > 7.0F ? 0.5F : this.realtimeDeltaTicks;
      }
   }
}
