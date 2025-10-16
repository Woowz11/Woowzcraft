package net.minecraft.client.renderer.block.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.renderer.block.model.multipart.MultiPartModel;
import net.minecraft.client.renderer.block.model.multipart.Selector;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import org.slf4j.Logger;

public record BlockModelDefinition(
   Optional<BlockModelDefinition.SimpleModelSelectors> simpleModels, Optional<BlockModelDefinition.MultiPartDefinition> multiPart
) {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final Codec<BlockModelDefinition> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  BlockModelDefinition.SimpleModelSelectors.CODEC.optionalFieldOf("variants").forGetter(BlockModelDefinition::simpleModels),
                  BlockModelDefinition.MultiPartDefinition.CODEC.optionalFieldOf("multipart").forGetter(BlockModelDefinition::multiPart)
               )
               .apply($$0, BlockModelDefinition::new)
      )
      .validate(
         $$0 -> $$0.simpleModels().isEmpty() && $$0.multiPart().isEmpty()
               ? DataResult.error(() -> "Neither 'variants' nor 'multipart' found")
               : DataResult.success($$0)
      );

   public Map<BlockState, BlockStateModel.UnbakedRoot> instantiate(StateDefinition<Block, BlockState> $$0, Supplier<String> $$1) {
      Map<BlockState, BlockStateModel.UnbakedRoot> $$2 = new IdentityHashMap();
      this.simpleModels.ifPresent($$3 -> $$3.instantiate($$0, $$1, ($$1xx, $$2xx) -> {
            BlockStateModel.UnbakedRoot $$3xx = (BlockStateModel.UnbakedRoot)$$2.put($$1xx, $$2xx);
            if ($$3xx != null) {
               throw new IllegalArgumentException("Overlapping definition on state: " + $$1xx);
            }
         }));
      this.multiPart.ifPresent($$2x -> {
         List<BlockState> $$3 = $$0.getPossibleStates();
         BlockStateModel.UnbakedRoot $$4 = $$2x.instantiate($$0);

         for(BlockState $$5 : $$3) {
            $$2.putIfAbsent($$5, $$4);
         }
      });
      return $$2;
   }

   public static record MultiPartDefinition(List<Selector> selectors) {
      public static final Codec<BlockModelDefinition.MultiPartDefinition> CODEC = ExtraCodecs.nonEmptyList(Selector.CODEC.listOf())
         .xmap(BlockModelDefinition.MultiPartDefinition::new, BlockModelDefinition.MultiPartDefinition::selectors);

      public MultiPartModel.Unbaked instantiate(StateDefinition<Block, BlockState> $$0) {
         Builder<MultiPartModel.Selector<BlockStateModel.Unbaked>> $$1 = ImmutableList.builderWithExpectedSize(this.selectors.size());

         for(Selector $$2 : this.selectors) {
            $$1.add(new MultiPartModel.Selector<BlockStateModel.Unbaked>($$2.instantiate($$0), $$2.variant()));
         }

         return new MultiPartModel.Unbaked($$1.build());
      }
   }

   public static record SimpleModelSelectors(Map<String, BlockStateModel.Unbaked> models) {
      public static final Codec<BlockModelDefinition.SimpleModelSelectors> CODEC = ExtraCodecs.nonEmptyMap(
            Codec.unboundedMap(Codec.STRING, BlockStateModel.Unbaked.CODEC)
         )
         .xmap(BlockModelDefinition.SimpleModelSelectors::new, BlockModelDefinition.SimpleModelSelectors::models);

      public void instantiate(StateDefinition<Block, BlockState> $$0, Supplier<String> $$1, BiConsumer<BlockState, BlockStateModel.UnbakedRoot> $$2) {
         this.models.forEach(($$3, $$4) -> {
            try {
               Predicate<StateHolder<Block, BlockState>> $$5 = VariantSelector.predicate($$0, $$3);
               BlockStateModel.UnbakedRoot $$6 = $$4.asRoot();

               for(BlockState $$7 : $$0.getPossibleStates()) {
                  if ($$5.test($$7)) {
                     $$2.accept($$7, $$6);
                  }
               }
            } catch (Exception var9) {
               BlockModelDefinition.LOGGER.warn("Exception loading blockstate definition: '{}' for variant: '{}': {}", $$1.get(), $$3, var9.getMessage());
            }
         });
      }
   }
}
