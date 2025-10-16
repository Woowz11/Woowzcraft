package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.slf4j.Logger;

public record KeyValueCondition(Map<String, KeyValueCondition.Terms> tests) implements Condition {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final Codec<KeyValueCondition> CODEC = ExtraCodecs.nonEmptyMap(Codec.unboundedMap(Codec.STRING, KeyValueCondition.Terms.CODEC))
      .xmap(KeyValueCondition::new, KeyValueCondition::tests);

   @Override
   public <O, S extends StateHolder<O, S>> Predicate<S> instantiate(StateDefinition<O, S> $$0) {
      List<Predicate<S>> $$1 = new ArrayList(this.tests.size());
      this.tests.forEach(($$2, $$3) -> $$1.add(instantiate($$0, $$2, $$3)));
      return Util.allOf($$1);
   }

   private static <O, S extends StateHolder<O, S>> Predicate<S> instantiate(StateDefinition<O, S> $$0, String $$1, KeyValueCondition.Terms $$2) {
      Property<?> $$3 = $$0.getProperty($$1);
      if ($$3 == null) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "Unknown property '%s' on '%s'", $$1, $$0.getOwner()));
      } else {
         return $$2.instantiate($$0.getOwner(), $$3);
      }
   }

   public static record Term(String value, boolean negated) {
      final String value;
      final boolean negated;
      private static final String NEGATE = "!";

      public Term(String param1, boolean param2) {
         if ($$0.isEmpty()) {
            throw new IllegalArgumentException("Empty term");
         } else {
            this.value = $$0;
            this.negated = $$1;
         }
      }

      public static KeyValueCondition.Term parse(String $$0) {
         return $$0.startsWith("!") ? new KeyValueCondition.Term($$0.substring(1), true) : new KeyValueCondition.Term($$0, false);
      }

      public String toString() {
         return this.negated ? "!" + this.value : this.value;
      }
   }

   public static record Terms(List<KeyValueCondition.Term> entries) {
      private static final char SEPARATOR = '|';
      private static final Joiner JOINER = Joiner.on('|');
      private static final Splitter SPLITTER = Splitter.on('|');
      private static final Codec<String> LEGACY_REPRESENTATION_CODEC = Codec.either(Codec.INT, Codec.BOOL)
         .flatComapMap($$0 -> $$0.map(String::valueOf, String::valueOf), $$0 -> DataResult.error(() -> "This codec can't be used for encoding"));
      public static final Codec<KeyValueCondition.Terms> CODEC = Codec.withAlternative(Codec.STRING, LEGACY_REPRESENTATION_CODEC)
         .comapFlatMap(KeyValueCondition.Terms::parse, KeyValueCondition.Terms::toString);

      public Terms(List<KeyValueCondition.Term> param1) {
         if ($$0.isEmpty()) {
            throw new IllegalArgumentException("Empty value for property");
         } else {
            this.entries = $$0;
         }
      }

      public static DataResult<KeyValueCondition.Terms> parse(String $$0) {
         List<KeyValueCondition.Term> $$1 = SPLITTER.splitToStream($$0).map(KeyValueCondition.Term::parse).toList();
         if ($$1.isEmpty()) {
            return DataResult.error(() -> "Empty value for property");
         } else {
            for(KeyValueCondition.Term $$2 : $$1) {
               if ($$2.value.isEmpty()) {
                  return DataResult.error(() -> "Empty term in value '" + $$0 + "'");
               }
            }

            return DataResult.success(new KeyValueCondition.Terms($$1));
         }
      }

      public String toString() {
         return JOINER.join(this.entries);
      }

      public <O, S extends StateHolder<O, S>, T extends Comparable<T>> Predicate<S> instantiate(O $$0, Property<T> $$1) {
         Predicate<T> $$2 = Util.anyOf(Lists.transform(this.entries, $$2x -> this.instantiate($$0, $$1, $$2x)));
         List<T> $$3 = new ArrayList($$1.getPossibleValues());
         int $$4 = $$3.size();
         $$3.removeIf($$2.negate());
         int $$5 = $$3.size();
         if ($$5 == 0) {
            KeyValueCondition.LOGGER.warn("Condition {} for property {} on {} is always false", this, $$1.getName(), $$0);
            return $$0x -> false;
         } else {
            int $$6 = $$4 - $$5;
            if ($$6 == 0) {
               KeyValueCondition.LOGGER.warn("Condition {} for property {} on {} is always true", this, $$1.getName(), $$0);
               return $$0x -> true;
            } else {
               boolean $$7;
               List<T> $$8;
               if ($$5 <= $$6) {
                  $$7 = false;
                  $$8 = $$3;
               } else {
                  $$7 = true;
                  List<T> $$10 = new ArrayList($$1.getPossibleValues());
                  $$10.removeIf($$2);
                  $$8 = $$10;
               }

               if ($$8.size() == 1) {
                  T $$12 = (T)$$8.getFirst();
                  return $$3x -> {
                     T $$4xx = $$3x.getValue($$1);
                     return $$12.equals($$4xx) ^ $$7;
                  };
               } else {
                  return $$3x -> {
                     T $$4xx = $$3x.getValue($$1);
                     return $$8.contains($$4xx) ^ $$7;
                  };
               }
            }
         }
      }

      private <T extends Comparable<T>> T getValueOrThrow(Object $$0, Property<T> $$1, String $$2) {
         Optional<T> $$3 = $$1.getValue($$2);
         if ($$3.isEmpty()) {
            throw new RuntimeException(String.format(Locale.ROOT, "Unknown value '%s' for property '%s' on '%s' in '%s'", $$2, $$1, $$0, this));
         } else {
            return (T)$$3.get();
         }
      }

      private <T extends Comparable<T>> Predicate<T> instantiate(Object $$0, Property<T> $$1, KeyValueCondition.Term $$2) {
         T $$3 = this.getValueOrThrow($$0, $$1, $$2.value);
         return $$2.negated ? $$1x -> !$$1x.equals($$3) : $$1x -> $$1x.equals($$3);
      }
   }
}
