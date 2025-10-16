package net.minecraft.client.telemetry.events;

import java.time.Duration;
import javax.annotation.Nullable;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.TelemetryPropertyMap;

public class WorldLoadTimesEvent {
   private final boolean newWorld;
   @Nullable
   private final Duration worldLoadDuration;

   public WorldLoadTimesEvent(boolean $$0, @Nullable Duration $$1) {
      this.worldLoadDuration = $$1;
      this.newWorld = $$0;
   }

   public void send(TelemetryEventSender $$0) {
      if (this.worldLoadDuration != null) {
         $$0.send(TelemetryEventType.WORLD_LOAD_TIMES, $$0x -> {
            $$0x.put(TelemetryProperty.WORLD_LOAD_TIME_MS, (int)this.worldLoadDuration.toMillis());
            $$0x.put(TelemetryProperty.NEW_WORLD, this.newWorld);
         });
      }
   }
}
