package net.minecraft.client.renderer.block.model.multipart;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;

public record Selector(Optional<Condition> condition, BlockStateModel.Unbaked variant) {
   public static final Codec<Selector> CODEC = RecordCodecBuilder.create(
      $$0 -> $$0.group(
               Condition.CODEC.optionalFieldOf("when").forGetter(Selector::condition),
               BlockStateModel.Unbaked.CODEC.fieldOf("apply").forGetter(Selector::variant)
            )
            .apply($$0, Selector::new)
   );

   public <O, S extends StateHolder<O, S>> Predicate<S> instantiate(StateDefinition<O, S> $$0) {
      return (Predicate<S>)this.condition.map($$1 -> $$1.instantiate($$0)).orElse((Predicate)$$0x -> true);
   }
}
