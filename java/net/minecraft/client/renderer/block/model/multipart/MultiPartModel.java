package net.minecraft.client.renderer.block.model.multipart;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class MultiPartModel implements BlockStateModel {
   private final MultiPartModel.SharedBakedState shared;
   private final BlockState blockState;
   @Nullable
   private List<BlockStateModel> models;

   MultiPartModel(MultiPartModel.SharedBakedState $$0, BlockState $$1) {
      this.shared = $$0;
      this.blockState = $$1;
   }

   @Override
   public TextureAtlasSprite particleIcon() {
      return this.shared.particleIcon;
   }

   @Override
   public void collectParts(RandomSource $$0, List<BlockModelPart> $$1) {
      if (this.models == null) {
         this.models = this.shared.selectModels(this.blockState);
      }

      long $$2 = $$0.nextLong();

      for(BlockStateModel $$3 : this.models) {
         $$0.setSeed($$2);
         $$3.collectParts($$0, $$1);
      }
   }

   public static record Selector<T>(Predicate<BlockState> condition, T model) {
      final Predicate<BlockState> condition;
      final T model;

      public <S> MultiPartModel.Selector<S> with(S $$0) {
         return new MultiPartModel.Selector<>(this.condition, $$0);
      }
   }

   static final class SharedBakedState {
      private final List<MultiPartModel.Selector<BlockStateModel>> selectors;
      final TextureAtlasSprite particleIcon;
      private final Map<BitSet, List<BlockStateModel>> subsets = new ConcurrentHashMap();

      private static BlockStateModel getFirstModel(List<MultiPartModel.Selector<BlockStateModel>> $$0) {
         if ($$0.isEmpty()) {
            throw new IllegalArgumentException("Model must have at least one selector");
         } else {
            return (BlockStateModel)((MultiPartModel.Selector)$$0.getFirst()).model();
         }
      }

      public SharedBakedState(List<MultiPartModel.Selector<BlockStateModel>> $$0) {
         this.selectors = $$0;
         BlockStateModel $$1 = getFirstModel($$0);
         this.particleIcon = $$1.particleIcon();
      }

      public List<BlockStateModel> selectModels(BlockState $$0) {
         BitSet $$1 = new BitSet();

         for(int $$2 = 0; $$2 < this.selectors.size(); ++$$2) {
            if (((MultiPartModel.Selector)this.selectors.get($$2)).condition.test($$0)) {
               $$1.set($$2);
            }
         }

         return (List<BlockStateModel>)this.subsets.computeIfAbsent($$1, $$0x -> {
            Builder<BlockStateModel> $$1xx = ImmutableList.builder();

            for(int $$2xx = 0; $$2xx < this.selectors.size(); ++$$2xx) {
               if ($$0x.get($$2xx)) {
                  $$1xx.add((BlockStateModel)((MultiPartModel.Selector)this.selectors.get($$2xx)).model);
               }
            }

            return $$1xx.build();
         });
      }
   }

   public static class Unbaked implements BlockStateModel.UnbakedRoot {
      final List<MultiPartModel.Selector<BlockStateModel.Unbaked>> selectors;
      private final ModelBaker.SharedOperationKey<MultiPartModel.SharedBakedState> sharedStateKey = new ModelBaker.SharedOperationKey<MultiPartModel.SharedBakedState>(
         
      ) {
         public MultiPartModel.SharedBakedState compute(ModelBaker $$0) {
            Builder<MultiPartModel.Selector<BlockStateModel>> $$1 = ImmutableList.builderWithExpectedSize(Unbaked.this.selectors.size());

            for(MultiPartModel.Selector<BlockStateModel.Unbaked> $$2 : Unbaked.this.selectors) {
               $$1.add($$2.with($$2.model.bake($$0)));
            }

            return new MultiPartModel.SharedBakedState($$1.build());
         }
      };

      public Unbaked(List<MultiPartModel.Selector<BlockStateModel.Unbaked>> $$0) {
         this.selectors = $$0;
      }

      @Override
      public Object visualEqualityGroup(BlockState $$0) {
         IntList $$1 = new IntArrayList();

         for(int $$2 = 0; $$2 < this.selectors.size(); ++$$2) {
            if (((MultiPartModel.Selector)this.selectors.get($$2)).condition.test($$0)) {
               $$1.add($$2);
            }
         }

         record Key(MultiPartModel.Unbaked model, IntList selectors) {
         }

         return new Key(this, $$1);
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         this.selectors.forEach($$1 -> ((BlockStateModel.Unbaked)$$1.model).resolveDependencies($$0));
      }

      @Override
      public BlockStateModel bake(BlockState $$0, ModelBaker $$1) {
         MultiPartModel.SharedBakedState $$2 = $$1.compute(this.sharedStateKey);
         return new MultiPartModel($$2, $$0);
      }
   }
}
