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
import net.minecraft.world.item.component.MapItemColor;

public record MapColor(int defaultColor) implements ItemTintSource {
   public static final MapCodec<MapColor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(MapColor::defaultColor)).apply($$0, MapColor::new)
   );

   public MapColor() {
      this(MapItemColor.DEFAULT.rgb());
   }

   @Override
   public int calculate(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2) {
      MapItemColor $$3 = $$0.get(DataComponents.MAP_COLOR);
      return $$3 != null ? ARGB.opaque($$3.rgb()) : ARGB.opaque(this.defaultColor);
   }

   @Override
   public MapCodec<MapColor> type() {
      return MAP_CODEC;
   }
}
