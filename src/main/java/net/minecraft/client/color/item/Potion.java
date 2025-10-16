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
import net.minecraft.world.item.alchemy.PotionContents;

public record Potion(int defaultColor) implements ItemTintSource {
   public static final MapCodec<Potion> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(Potion::defaultColor)).apply($$0, Potion::new)
   );

   public Potion() {
      this(-13083194);
   }

   @Override
   public int calculate(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2) {
      PotionContents $$3 = $$0.get(DataComponents.POTION_CONTENTS);
      return $$3 != null ? ARGB.opaque($$3.getColorOr(this.defaultColor)) : ARGB.opaque(this.defaultColor);
   }

   @Override
   public MapCodec<Potion> type() {
      return MAP_CODEC;
   }
}
