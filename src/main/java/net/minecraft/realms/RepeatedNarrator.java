package net.minecraft.realms;

import com.google.common.util.concurrent.RateLimiter;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.GameNarrator;
import net.minecraft.network.chat.Component;

public class RepeatedNarrator {
   private final float permitsPerSecond;
   private final AtomicReference<RepeatedNarrator.Params> params = new AtomicReference();

   public RepeatedNarrator(Duration $$0) {
      this.permitsPerSecond = 1000.0F / (float)$$0.toMillis();
   }

   public void narrate(GameNarrator $$0, Component $$1) {
      RepeatedNarrator.Params $$2 = (RepeatedNarrator.Params)this.params
         .updateAndGet(
            $$1x -> $$1x != null && $$1.equals($$1x.narration) ? $$1x : new RepeatedNarrator.Params($$1, RateLimiter.create((double)this.permitsPerSecond))
         );
      if ($$2.rateLimiter.tryAcquire(1)) {
         $$0.saySystemNow($$1);
      }
   }

   static class Params {
      final Component narration;
      final RateLimiter rateLimiter;

      Params(Component $$0, RateLimiter $$1) {
         this.narration = $$0;
         this.rateLimiter = $$1;
      }
   }
}
