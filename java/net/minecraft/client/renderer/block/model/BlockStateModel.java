package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.WeightedVariants;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockStateModel {
   void collectParts(RandomSource var1, List<BlockModelPart> var2);

   default List<BlockModelPart> collectParts(RandomSource $$0) {
      List<BlockModelPart> $$1 = new ObjectArrayList<>();
      this.collectParts($$0, $$1);
      return $$1;
   }

   TextureAtlasSprite particleIcon();

   public static class SimpleCachedUnbakedRoot implements BlockStateModel.UnbakedRoot {
      final BlockStateModel.Unbaked contents;
      private final ModelBaker.SharedOperationKey<BlockStateModel> bakingKey = new ModelBaker.SharedOperationKey<BlockStateModel>() {
         public BlockStateModel compute(ModelBaker $$0) {
            return SimpleCachedUnbakedRoot.this.contents.bake($$0);
         }
      };

      public SimpleCachedUnbakedRoot(BlockStateModel.Unbaked $$0) {
         this.contents = $$0;
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         this.contents.resolveDependencies($$0);
      }

      @Override
      public BlockStateModel bake(BlockState $$0, ModelBaker $$1) {
         return $$1.compute(this.bakingKey);
      }

      @Override
      public Object visualEqualityGroup(BlockState $$0) {
         return this;
      }
   }

   public interface Unbaked extends ResolvableModel {
      Codec<Weighted<Variant>> ELEMENT_CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(Variant.MAP_CODEC.forGetter(Weighted::value), ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter(Weighted::weight))
               .apply($$0, Weighted::new)
      );
      Codec<WeightedVariants.Unbaked> HARDCODED_WEIGHTED_CODEC = ExtraCodecs.nonEmptyList(ELEMENT_CODEC.listOf())
         .flatComapMap($$0 -> new WeightedVariants.Unbaked(WeightedList.of(Lists.transform($$0, $$0x -> $$0x.map(SingleVariant.Unbaked::new)))), $$0 -> {
            List<Weighted<BlockStateModel.Unbaked>> $$1 = $$0.entries().unwrap();
            List<Weighted<Variant>> $$2 = new ArrayList($$1.size());
   
            for(Weighted<BlockStateModel.Unbaked> $$3 : $$1) {
               Object $$4 = $$3.value();
               if (!($$4 instanceof SingleVariant.Unbaked)) {
                  return DataResult.error(() -> "Only single variants are supported");
               }
   
               SingleVariant.Unbaked $$5 = (SingleVariant.Unbaked)$$4;
               $$2.add(new Weighted<Variant>($$5.variant(), $$3.weight()));
            }
   
            return DataResult.success($$2);
         });
      Codec<BlockStateModel.Unbaked> CODEC = Codec.either(HARDCODED_WEIGHTED_CODEC, SingleVariant.Unbaked.CODEC)
         .flatComapMap($$0 -> $$0.map($$0x -> $$0x, $$0x -> $$0x), $$0 -> {
            Objects.requireNonNull($$0);
            int $$2 = 0;
   
            return switch(SwitchBootstraps.typeSwitch<"typeSwitch",SingleVariant.Unbaked,WeightedVariants.Unbaked>($$0, $$2)) {
               case 0 -> {
                  SingleVariant.Unbaked $$3 = (SingleVariant.Unbaked)$$0;
                  yield DataResult.success(Either.right($$3));
               }
               case 1 -> {
                  WeightedVariants.Unbaked $$4 = (WeightedVariants.Unbaked)$$0;
                  yield DataResult.success(Either.left($$4));
               }
               default -> DataResult.error(() -> "Only a single variant or a list of variants are supported");
            };
         });

      BlockStateModel bake(ModelBaker var1);

      default BlockStateModel.UnbakedRoot asRoot() {
         return new BlockStateModel.SimpleCachedUnbakedRoot(this);
      }
   }

   public interface UnbakedRoot extends ResolvableModel {
      BlockStateModel bake(BlockState var1, ModelBaker var2);

      Object visualEqualityGroup(BlockState var1);
   }
}
