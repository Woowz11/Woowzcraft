package net.minecraft.client.renderer.item.properties.select;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multiset.Entry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public interface SelectItemModelProperty<T> {
   @Nullable
   T get(ItemStack var1, @Nullable ClientLevel var2, @Nullable LivingEntity var3, int var4, ItemDisplayContext var5);

   Codec<T> valueCodec();

   SelectItemModelProperty.Type<? extends SelectItemModelProperty<T>, T> type();

   public static record Type<P extends SelectItemModelProperty<T>, T>(MapCodec<SelectItemModel.UnbakedSwitch<P, T>> switchCodec) {
      public static <P extends SelectItemModelProperty<T>, T> SelectItemModelProperty.Type<P, T> create(MapCodec<P> $$0, Codec<T> $$1) {
         MapCodec<SelectItemModel.UnbakedSwitch<P, T>> $$2 = RecordCodecBuilder.mapCodec(
            $$2x -> $$2x.group(
                     $$0.forGetter(SelectItemModel.UnbakedSwitch::property), createCasesFieldCodec($$1).forGetter(SelectItemModel.UnbakedSwitch::cases)
                  )
                  .apply($$2x, SelectItemModel.UnbakedSwitch::new)
         );
         return new SelectItemModelProperty.Type<>($$2);
      }

      public static <T> MapCodec<List<SelectItemModel.SwitchCase<T>>> createCasesFieldCodec(Codec<T> $$0) {
         return SelectItemModel.SwitchCase.codec($$0).listOf().validate(SelectItemModelProperty.Type::validateCases).fieldOf("cases");
      }

      private static <T> DataResult<List<SelectItemModel.SwitchCase<T>>> validateCases(List<SelectItemModel.SwitchCase<T>> $$0) {
         if ($$0.isEmpty()) {
            return DataResult.error(() -> "Empty case list");
         } else {
            Multiset<T> $$1 = HashMultiset.create();

            for(SelectItemModel.SwitchCase<T> $$2 : $$0) {
               $$1.addAll($$2.values());
            }

            return $$1.size() != $$1.entrySet().size()
               ? DataResult.error(
                  () -> "Duplicate case conditions: "
                        + (String)$$1.entrySet()
                           .stream()
                           .filter($$0xx -> $$0xx.getCount() > 1)
                           .map($$0xx -> $$0xx.getElement().toString())
                           .collect(Collectors.joining(", "))
               )
               : DataResult.success($$0);
         }
      }
   }
}
