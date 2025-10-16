package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

public record CustomModelDataSource(int index, int defaultColor) implements ItemTintSource {
   public static final MapCodec<CustomModelDataSource> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("index", 0).forGetter(CustomModelDataSource::index),
               ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(CustomModelDataSource::defaultColor)
            )
            .apply($$0, CustomModelDataSource::new)
   );

   @Override
   public int calculate(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2) {
      CustomModelData $$3 = $$0.get(DataComponents.CUSTOM_MODEL_DATA);
      if ($$3 != null) {
         Integer $$4 = $$3.getColor(this.index);
         if ($$4 != null) {
            return ARGB.opaque($$4);
         }
      }

      return ARGB.opaque(this.defaultColor);
   }

   @Override
   public MapCodec<CustomModelDataSource> type() {
      return MAP_CODEC;
   }
}
