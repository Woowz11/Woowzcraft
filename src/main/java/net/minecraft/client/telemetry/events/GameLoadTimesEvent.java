package net.minecraft.client.telemetry.events;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.TelemetryPropertyMap;
import org.slf4j.Logger;

public class GameLoadTimesEvent {
   public static final GameLoadTimesEvent INSTANCE = new GameLoadTimesEvent(Ticker.systemTicker());
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Ticker timeSource;
   private final Map<TelemetryProperty<GameLoadTimesEvent.Measurement>, Stopwatch> measurements = new HashMap();
   private OptionalLong bootstrapTime = OptionalLong.empty();

   protected GameLoadTimesEvent(Ticker $$0) {
      this.timeSource = $$0;
   }

   public synchronized void beginStep(TelemetryProperty<GameLoadTimesEvent.Measurement> $$0) {
      this.beginStep($$0, $$0x -> Stopwatch.createStarted(this.timeSource));
   }

   public synchronized void beginStep(TelemetryProperty<GameLoadTimesEvent.Measurement> $$0, Stopwatch $$1) {
      this.beginStep($$0, $$1x -> $$1);
   }

   private synchronized void beginStep(
      TelemetryProperty<GameLoadTimesEvent.Measurement> $$0, Function<TelemetryProperty<GameLoadTimesEvent.Measurement>, Stopwatch> $$1
   ) {
      this.measurements.computeIfAbsent($$0, $$1);
   }

   public synchronized void endStep(TelemetryProperty<GameLoadTimesEvent.Measurement> $$0) {
      Stopwatch $$1 = (Stopwatch)this.measurements.get($$0);
      if ($$1 == null) {
         LOGGER.warn("Attempted to end step for {} before starting it", $$0.id());
      } else {
         if ($$1.isRunning()) {
            $$1.stop();
         }
      }
   }

   public void send(TelemetryEventSender $$0) {
      $$0.send(
         TelemetryEventType.GAME_LOAD_TIMES,
         $$0x -> {
            synchronized(this) {
               this.measurements
                  .forEach(
                     ($$1, $$2) -> {
                        if (!$$2.isRunning()) {
                           long $$3 = $$2.elapsed(TimeUnit.MILLISECONDS);
                           $$0x.put($$1, new GameLoadTimesEvent.Measurement((int)$$3));
                        } else {
                           LOGGER.warn(
                              "Measurement {} was discarded since it was still ongoing when the event {} was sent.",
                              $$1.id(),
                              TelemetryEventType.GAME_LOAD_TIMES.id()
                           );
                        }
                     }
                  );
               this.bootstrapTime.ifPresent($$1 -> $$0x.put(TelemetryProperty.LOAD_TIME_BOOTSTRAP_MS, new GameLoadTimesEvent.Measurement((int)$$1)));
               this.measurements.clear();
            }
         }
      );
   }

   public synchronized void setBootstrapTime(long $$0) {
      this.bootstrapTime = OptionalLong.of($$0);
   }

   public static record Measurement(int millis) {
      public static final Codec<GameLoadTimesEvent.Measurement> CODEC = Codec.INT.xmap(GameLoadTimesEvent.Measurement::new, $$0 -> $$0.millis);
   }
}
