package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;

public record CombinedCondition(CombinedCondition.Operation operation, List<Condition> terms) implements Condition {
   @Override
   public <O, S extends StateHolder<O, S>> Predicate<S> instantiate(StateDefinition<O, S> $$0) {
      return this.operation.apply(Lists.transform(this.terms, $$1 -> $$1.instantiate($$0)));
   }

   public static enum Operation implements StringRepresentable {
      AND("AND") {
         @Override
         public <V> Predicate<V> apply(List<Predicate<V>> $$0) {
            return Util.allOf($$0);
         }
      },
      OR("OR") {
         @Override
         public <V> Predicate<V> apply(List<Predicate<V>> $$0) {
            return Util.anyOf($$0);
         }
      };

      public static final Codec<CombinedCondition.Operation> CODEC = StringRepresentable.fromEnum(CombinedCondition.Operation::values);
      private final String name;

      Operation(final String param3) {
         this.name = $$0;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public abstract <V> Predicate<V> apply(List<Predicate<V>> var1);
   }
}
