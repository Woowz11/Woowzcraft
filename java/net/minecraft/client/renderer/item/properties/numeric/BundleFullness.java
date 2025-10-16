package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;

public record BundleFullness() implements RangeSelectItemModelProperty {
   public static final MapCodec<BundleFullness> MAP_CODEC = MapCodec.unit(new BundleFullness());

   @Override
   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      return BundleItem.getFullnessDisplay($$0);
   }

   @Override
   public MapCodec<BundleFullness> type() {
      return MAP_CODEC;
   }
}
