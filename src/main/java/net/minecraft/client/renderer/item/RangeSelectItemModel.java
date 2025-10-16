package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RangeSelectItemModel implements ItemModel {
   private static final int LINEAR_SEARCH_THRESHOLD = 16;
   private final RangeSelectItemModelProperty property;
   private final float scale;
   private final float[] thresholds;
   private final ItemModel[] models;
   private final ItemModel fallback;

   RangeSelectItemModel(RangeSelectItemModelProperty $$0, float $$1, float[] $$2, ItemModel[] $$3, ItemModel $$4) {
      this.property = $$0;
      this.thresholds = $$2;
      this.models = $$3;
      this.fallback = $$4;
      this.scale = $$1;
   }

   private static int lastIndexLessOrEqual(float[] $$0, float $$1) {
      if ($$0.length < 16) {
         for(int $$2 = 0; $$2 < $$0.length; ++$$2) {
            if ($$0[$$2] > $$1) {
               return $$2 - 1;
            }
         }

         return $$0.length - 1;
      } else {
         int $$3 = Arrays.binarySearch($$0, $$1);
         if ($$3 < 0) {
            int $$4 = ~$$3;
            return $$4 - 1;
         } else {
            return $$3;
         }
      }
   }

   @Override
   public void update(
      ItemStackRenderState $$0, ItemStack $$1, ItemModelResolver $$2, ItemDisplayContext $$3, @Nullable ClientLevel $$4, @Nullable ItemOwner $$5, int $$6
   ) {
      $$0.appendModelIdentityElement(this);
      float $$7 = this.property.get($$1, $$4, $$5, $$6) * this.scale;
      ItemModel $$8;
      if (Float.isNaN($$7)) {
         $$8 = this.fallback;
      } else {
         int $$9 = lastIndexLessOrEqual(this.thresholds, $$7);
         $$8 = $$9 == -1 ? this.fallback : this.models[$$9];
      }

      $$8.update($$0, $$1, $$2, $$3, $$4, $$5, $$6);
   }

   public static record Entry(float threshold, ItemModel.Unbaked model) {
      final float threshold;
      final ItemModel.Unbaked model;
      public static final Codec<RangeSelectItemModel.Entry> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  Codec.FLOAT.fieldOf("threshold").forGetter(RangeSelectItemModel.Entry::threshold),
                  ItemModels.CODEC.fieldOf("model").forGetter(RangeSelectItemModel.Entry::model)
               )
               .apply($$0, RangeSelectItemModel.Entry::new)
      );
      public static final Comparator<RangeSelectItemModel.Entry> BY_THRESHOLD = Comparator.comparingDouble(RangeSelectItemModel.Entry::threshold);
   }

   public static record Unbaked(
      RangeSelectItemModelProperty property, float scale, List<RangeSelectItemModel.Entry> entries, Optional<ItemModel.Unbaked> fallback
   ) implements ItemModel.Unbaked {
      public static final MapCodec<RangeSelectItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  RangeSelectItemModelProperties.MAP_CODEC.forGetter(RangeSelectItemModel.Unbaked::property),
                  Codec.FLOAT.optionalFieldOf("scale", Float.valueOf(1.0F)).forGetter(RangeSelectItemModel.Unbaked::scale),
                  RangeSelectItemModel.Entry.CODEC.listOf().fieldOf("entries").forGetter(RangeSelectItemModel.Unbaked::entries),
                  ItemModels.CODEC.optionalFieldOf("fallback").forGetter(RangeSelectItemModel.Unbaked::fallback)
               )
               .apply($$0, RangeSelectItemModel.Unbaked::new)
      );

      @Override
      public MapCodec<RangeSelectItemModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext $$0) {
         float[] $$1 = new float[this.entries.size()];
         ItemModel[] $$2 = new ItemModel[this.entries.size()];
         List<RangeSelectItemModel.Entry> $$3 = new ArrayList(this.entries);
         $$3.sort(RangeSelectItemModel.Entry.BY_THRESHOLD);

         for(int $$4 = 0; $$4 < $$3.size(); ++$$4) {
            RangeSelectItemModel.Entry $$5 = (RangeSelectItemModel.Entry)$$3.get($$4);
            $$1[$$4] = $$5.threshold;
            $$2[$$4] = $$5.model.bake($$0);
         }

         ItemModel $$6 = (ItemModel)this.fallback.map($$1x -> $$1x.bake($$0)).orElse($$0.missingItemModel());
         return new RangeSelectItemModel(this.property, this.scale, $$1, $$2, $$6);
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         this.fallback.ifPresent($$1 -> $$1.resolveDependencies($$0));
         this.entries.forEach($$1 -> $$1.model.resolveDependencies($$0));
      }
   }
}
