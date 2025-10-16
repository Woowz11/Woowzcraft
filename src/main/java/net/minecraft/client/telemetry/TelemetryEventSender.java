package net.minecraft.client.telemetry;

import java.util.function.Consumer;

@FunctionalInterface
public interface TelemetryEventSender {
   TelemetryEventSender DISABLED = ($$0, $$1) -> {
   };

   default TelemetryEventSender decorate(Consumer<TelemetryPropertyMap.Builder> $$0) {
      return ($$1, $$2) -> this.send($$1, $$2x -> {
            $$2.accept($$2x);
            $$0.accept($$2x);
         });
   }

   void send(TelemetryEventType var1, Consumer<TelemetryPropertyMap.Builder> var2);
}
