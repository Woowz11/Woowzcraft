package net.minecraft.client.telemetry;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class TelemetryPropertyMap {
   final Map<TelemetryProperty<?>, Object> entries;

   TelemetryPropertyMap(Map<TelemetryProperty<?>, Object> $$0) {
      this.entries = $$0;
   }

   public static TelemetryPropertyMap.Builder builder() {
      return new TelemetryPropertyMap.Builder();
   }

   public static MapCodec<TelemetryPropertyMap> createCodec(final List<TelemetryProperty<?>> $$0) {
      return new MapCodec<TelemetryPropertyMap>() {
         public <T> RecordBuilder<T> encode(TelemetryPropertyMap $$0x, DynamicOps<T> $$1, RecordBuilder<T> $$2) {
            RecordBuilder<T> $$3 = $$2;

            for(TelemetryProperty<?> $$4 : $$0) {
               $$3 = this.encodeProperty($$0, $$3, $$4);
            }

            return $$3;
         }

         private <T, V> RecordBuilder<T> encodeProperty(TelemetryPropertyMap $$0x, RecordBuilder<T> $$1, TelemetryProperty<V> $$2) {
            V $$3 = $$0.get($$2);
            return $$3 != null ? $$1.add($$2.id(), $$3, $$2.codec()) : $$1;
         }

         @Override
         public <T> DataResult<TelemetryPropertyMap> decode(DynamicOps<T> $$0x, MapLike<T> $$1) {
            DataResult<TelemetryPropertyMap.Builder> $$2 = DataResult.success(new TelemetryPropertyMap.Builder());

            for(TelemetryProperty<?> $$3 : $$0) {
               $$2 = this.decodeProperty($$2, $$0, $$1, $$3);
            }

            return $$2.map(TelemetryPropertyMap.Builder::build);
         }

         private <T, V> DataResult<TelemetryPropertyMap.Builder> decodeProperty(
            DataResult<TelemetryPropertyMap.Builder> $$0x, DynamicOps<T> $$1, MapLike<T> $$2, TelemetryProperty<V> $$3
         ) {
            T $$4 = $$2.get($$3.id());
            if ($$4 != null) {
               DataResult<V> $$5 = $$3.codec().parse($$1, $$4);
               return $$0.apply2stable(($$1x, $$2x) -> $$1x.put($$3, (T)$$2x), $$5);
            } else {
               return $$0;
            }
         }

         @Override
         public <T> Stream<T> keys(DynamicOps<T> $$0x) {
            return $$0.stream().map(TelemetryProperty::id).map($$0::createString);
         }
      };
   }

   @Nullable
   public <T> T get(TelemetryProperty<T> $$0) {
      return (T)this.entries.get($$0);
   }

   public String toString() {
      return this.entries.toString();
   }

   public Set<TelemetryProperty<?>> propertySet() {
      return this.entries.keySet();
   }

   public static class Builder {
      private final Map<TelemetryProperty<?>, Object> entries = new Reference2ObjectOpenHashMap<>();

      Builder() {
      }

      public <T> TelemetryPropertyMap.Builder put(TelemetryProperty<T> $$0, T $$1) {
         this.entries.put($$0, $$1);
         return this;
      }

      public <T> TelemetryPropertyMap.Builder putIfNotNull(TelemetryProperty<T> $$0, @Nullable T $$1) {
         if ($$1 != null) {
            this.entries.put($$0, $$1);
         }

         return this;
      }

      public TelemetryPropertyMap.Builder putAll(TelemetryPropertyMap $$0) {
         this.entries.putAll($$0.entries);
         return this;
      }

      public TelemetryPropertyMap build() {
         return new TelemetryPropertyMap(this.entries);
      }
   }
}
