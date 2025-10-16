package net.minecraft.client.renderer.block.model.multipart;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.lang.runtime.SwitchBootstraps;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;

@FunctionalInterface
public interface Condition {
   Codec<Condition> CODEC = Codec.recursive(
      "condition",
      $$0 -> {
         Codec<CombinedCondition> $$1 = Codec.simpleMap(
               CombinedCondition.Operation.CODEC, $$0.listOf(), StringRepresentable.keys(CombinedCondition.Operation.values())
            )
            .codec()
            .comapFlatMap($$0x -> {
               if ($$0x.size() != 1) {
                  return DataResult.error(() -> "Invalid map size for combiner condition, expected exactly one element");
               } else {
                  Entry<CombinedCondition.Operation, List<Condition>> $$1xx = (Entry)$$0x.entrySet().iterator().next();
                  return DataResult.success(new CombinedCondition((CombinedCondition.Operation)$$1xx.getKey(), (List<Condition>)$$1xx.getValue()));
               }
            }, $$0x -> Map.of($$0x.operation(), $$0x.terms()));
         return Codec.either($$1, KeyValueCondition.CODEC).flatComapMap($$0x -> $$0x.map($$0xx -> $$0xx, $$0xx -> $$0xx), $$0x -> {
            Objects.requireNonNull($$0x);
            int $$2 = 0;
   
            return switch(SwitchBootstraps.typeSwitch<"typeSwitch",CombinedCondition,KeyValueCondition>($$0x, $$2)) {
               case 0 -> {
                  CombinedCondition $$3 = (CombinedCondition)$$0x;
                  yield DataResult.success(Either.left($$3));
               }
               case 1 -> {
                  KeyValueCondition $$4 = (KeyValueCondition)$$0x;
                  yield DataResult.success(Either.right($$4));
               }
               default -> DataResult.error(() -> "Unrecognized condition");
            };
         });
      }
   );

   <O, S extends StateHolder<O, S>> Predicate<S> instantiate(StateDefinition<O, S> var1);
}
