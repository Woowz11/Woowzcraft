package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.CacheSlot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RegistryContextSwapper;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SelectItemModel<T> implements ItemModel {
   private final SelectItemModelProperty<T> property;
   private final SelectItemModel.ModelSelector<T> models;

   public SelectItemModel(SelectItemModelProperty<T> $$0, SelectItemModel.ModelSelector<T> $$1) {
      this.property = $$0;
      this.models = $$1;
   }

   @Override
   public void update(
      ItemStackRenderState $$0, ItemStack $$1, ItemModelResolver $$2, ItemDisplayContext $$3, @Nullable ClientLevel $$4, @Nullable ItemOwner $$5, int $$6
   ) {
      $$0.appendModelIdentityElement(this);
      T $$7 = this.property.get($$1, $$4, $$5 == null ? null : $$5.asLivingEntity(), $$6, $$3);
      ItemModel $$8 = this.models.get($$7, $$4);
      if ($$8 != null) {
         $$8.update($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      }
   }

   @FunctionalInterface
   public interface ModelSelector<T> {
      @Nullable
      ItemModel get(@Nullable T var1, @Nullable ClientLevel var2);
   }

   public static record SwitchCase<T>(List<T> values, ItemModel.Unbaked model) {
      final List<T> values;
      final ItemModel.Unbaked model;

      public static <T> Codec<SelectItemModel.SwitchCase<T>> codec(Codec<T> $$0) {
         return RecordCodecBuilder.create(
            $$1 -> $$1.group(
                     ExtraCodecs.nonEmptyList(ExtraCodecs.compactListCodec($$0)).fieldOf("when").forGetter(SelectItemModel.SwitchCase::values),
                     ItemModels.CODEC.fieldOf("model").forGetter(SelectItemModel.SwitchCase::model)
                  )
                  .apply($$1, SelectItemModel.SwitchCase::new)
         );
      }
   }

   public static record Unbaked(SelectItemModel.UnbakedSwitch<?, ?> unbakedSwitch, Optional<ItemModel.Unbaked> fallback) implements ItemModel.Unbaked {
      public static final MapCodec<SelectItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  SelectItemModel.UnbakedSwitch.MAP_CODEC.forGetter(SelectItemModel.Unbaked::unbakedSwitch),
                  ItemModels.CODEC.optionalFieldOf("fallback").forGetter(SelectItemModel.Unbaked::fallback)
               )
               .apply($$0, SelectItemModel.Unbaked::new)
      );

      @Override
      public MapCodec<SelectItemModel.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public ItemModel bake(ItemModel.BakingContext $$0) {
         ItemModel $$1 = (ItemModel)this.fallback.map($$1x -> $$1x.bake($$0)).orElse($$0.missingItemModel());
         return this.unbakedSwitch.bake($$0, $$1);
      }

      @Override
      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         this.unbakedSwitch.resolveDependencies($$0);
         this.fallback.ifPresent($$1 -> $$1.resolveDependencies($$0));
      }
   }

   public static record UnbakedSwitch<P extends SelectItemModelProperty<T>, T>(P property, List<SelectItemModel.SwitchCase<T>> cases) {
      public static final MapCodec<SelectItemModel.UnbakedSwitch<?, ?>> MAP_CODEC = SelectItemModelProperties.CODEC
         .dispatchMap("property", $$0 -> $$0.property().type(), SelectItemModelProperty.Type::switchCodec);

      public ItemModel bake(ItemModel.BakingContext $$0, ItemModel $$1) {
         Object2ObjectMap<T, ItemModel> $$2 = new Object2ObjectOpenHashMap<>();

         for(SelectItemModel.SwitchCase<T> $$3 : this.cases) {
            ItemModel.Unbaked $$4 = $$3.model;
            ItemModel $$5 = $$4.bake($$0);

            for(T $$6 : $$3.values) {
               $$2.put($$6, $$5);
            }
         }

         $$2.defaultReturnValue($$1);
         return new SelectItemModel<>(this.property, this.createModelGetter($$2, $$0.contextSwapper()));
      }

      private SelectItemModel.ModelSelector<T> createModelGetter(Object2ObjectMap<T, ItemModel> $$0, @Nullable RegistryContextSwapper $$1) {
         if ($$1 == null) {
            return ($$1x, $$2x) -> $$0.get($$1x);
         } else {
            ItemModel $$2 = $$0.defaultReturnValue();
            CacheSlot<ClientLevel, Object2ObjectMap<T, ItemModel>> $$3 = new CacheSlot<>(
               $$3x -> {
                  Object2ObjectMap<T, ItemModel> $$4 = new Object2ObjectOpenHashMap<>($$0.size());
                  $$4.defaultReturnValue($$2);
                  $$0.forEach(
                     ($$3xx, $$4x) -> $$1.swapTo(this.property.valueCodec(), (T)$$3xx, $$3x.registryAccess()).ifSuccess($$2xxx -> $$4.put((T)$$2xxx, $$4x))
                  );
                  return $$4;
               }
            );
            return ($$3x, $$4) -> {
               if ($$4 == null) {
                  return $$0.get($$3x);
               } else {
                  return $$3x == null ? $$2 : $$3.compute($$4).get($$3x);
               }
            };
         }
      }

      public void resolveDependencies(ResolvableModel.Resolver $$0) {
         for(SelectItemModel.SwitchCase<?> $$1 : this.cases) {
            $$1.model.resolveDependencies($$0);
         }
      }
   }
}
