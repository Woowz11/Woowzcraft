package net.minecraft.client.telemetry;

import com.mojang.authlib.minecraft.TelemetryEvent;
import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.serialization.Codec;

public record TelemetryEventInstance(TelemetryEventType type, TelemetryPropertyMap properties) {
   public static final Codec<TelemetryEventInstance> CODEC = TelemetryEventType.CODEC.dispatchStable(TelemetryEventInstance::type, TelemetryEventType::codec);

   public TelemetryEventInstance(TelemetryEventType param1, TelemetryPropertyMap param2) {
      $$1.propertySet().forEach($$1x -> {
         if (!$$0.contains($$1x)) {
            throw new IllegalArgumentException("Property '" + $$1x.id() + "' not expected for event: '" + $$0.id() + "'");
         }
      });
      this.type = $$0;
      this.properties = $$1;
   }

   public TelemetryEvent export(TelemetrySession $$0) {
      return this.type.export($$0, this.properties);
   }
}
