package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public record ShaderDefines(Map<String, String> values, Set<String> flags) {
   public static final ShaderDefines EMPTY = new ShaderDefines(Map.of(), Set.of());
   public static final Codec<ShaderDefines> CODEC = RecordCodecBuilder.create(
      $$0 -> $$0.group(
               Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("values", Map.of()).forGetter(ShaderDefines::values),
               Codec.STRING.listOf().xmap(Set::copyOf, List::copyOf).optionalFieldOf("flags", Set.of()).forGetter(ShaderDefines::flags)
            )
            .apply($$0, ShaderDefines::new)
   );

   public static ShaderDefines.Builder builder() {
      return new ShaderDefines.Builder();
   }

   public ShaderDefines withOverrides(ShaderDefines $$0) {
      if (this.isEmpty()) {
         return $$0;
      } else if ($$0.isEmpty()) {
         return this;
      } else {
         ImmutableMap.Builder<String, String> $$1 = ImmutableMap.builderWithExpectedSize(this.values.size() + $$0.values.size());
         $$1.putAll(this.values);
         $$1.putAll($$0.values);
         ImmutableSet.Builder<String> $$2 = ImmutableSet.builderWithExpectedSize(this.flags.size() + $$0.flags.size());
         $$2.addAll(this.flags);
         $$2.addAll($$0.flags);
         return new ShaderDefines($$1.buildKeepingLast(), $$2.build());
      }
   }

   public String asSourceDirectives() {
      StringBuilder $$0 = new StringBuilder();

      for(Entry<String, String> $$1 : this.values.entrySet()) {
         String $$2 = (String)$$1.getKey();
         String $$3 = (String)$$1.getValue();
         $$0.append("#define ").append($$2).append(" ").append($$3).append('\n');
      }

      for(String $$4 : this.flags) {
         $$0.append("#define ").append($$4).append('\n');
      }

      return $$0.toString();
   }

   public boolean isEmpty() {
      return this.values.isEmpty() && this.flags.isEmpty();
   }

   public static class Builder {
      private final ImmutableMap.Builder<String, String> values = ImmutableMap.builder();
      private final ImmutableSet.Builder<String> flags = ImmutableSet.builder();

      Builder() {
      }

      public ShaderDefines.Builder define(String $$0, String $$1) {
         if ($$1.isBlank()) {
            throw new IllegalArgumentException("Cannot define empty string");
         } else {
            this.values.put($$0, escapeNewLines($$1));
            return this;
         }
      }

      private static String escapeNewLines(String $$0) {
         return $$0.replaceAll("\n", "\\\\\n");
      }

      public ShaderDefines.Builder define(String $$0, float $$1) {
         this.values.put($$0, String.valueOf($$1));
         return this;
      }

      public ShaderDefines.Builder define(String $$0, int $$1) {
         this.values.put($$0, String.valueOf($$1));
         return this;
      }

      public ShaderDefines.Builder define(String $$0) {
         this.flags.add($$0);
         return this;
      }

      public ShaderDefines build() {
         return new ShaderDefines(this.values.build(), this.flags.build());
      }
   }
}
