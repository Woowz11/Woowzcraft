package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record ComponentContents<T>(DataComponentType<T> componentType) implements SelectItemModelProperty<T> {
   private static final SelectItemModelProperty.Type<? extends ComponentContents<?>, ?> TYPE = createType();

   private static <T> SelectItemModelProperty.Type<ComponentContents<T>, T> createType() {
      Codec<? extends DataComponentType<?>> $$0 = BuiltInRegistries.DATA_COMPONENT_TYPE
         .byNameCodec()
         .validate($$0x -> $$0x.isTransient() ? DataResult.error(() -> "Component can't be serialized") : DataResult.success($$0x));
      MapCodec<SelectItemModel.UnbakedSwitch<ComponentContents<T>, T>> $$2 = $$0.dispatchMap(
         "component",
         $$0x -> ((ComponentContents)$$0x.property()).componentType,
         $$0x -> SelectItemModelProperty.Type.createCasesFieldCodec($$0x.codecOrThrow())
               .xmap($$1 -> new SelectItemModel.UnbakedSwitch<>(new ComponentContents($$0x), $$1), SelectItemModel.UnbakedSwitch::cases)
      );
      return new SelectItemModelProperty.Type<>($$2);
   }

   public static <T> SelectItemModelProperty.Type<ComponentContents<T>, T> castType() {
      return TYPE;
   }

   @Nullable
   @Override
   public T get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2, int $$3, ItemDisplayContext $$4) {
      return $$0.get(this.componentType);
   }

   @Override
   public SelectItemModelProperty.Type<ComponentContents<T>, T> type() {
      return castType();
   }

   @Override
   public Codec<T> valueCodec() {
      return this.componentType.codecOrThrow();
   }
}
