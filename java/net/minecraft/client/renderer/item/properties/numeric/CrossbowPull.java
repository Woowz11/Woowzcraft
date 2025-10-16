package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

public class CrossbowPull implements RangeSelectItemModelProperty {
   public static final MapCodec<CrossbowPull> MAP_CODEC = MapCodec.unit(new CrossbowPull());

   @Override
   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      LivingEntity $$4 = $$2 == null ? null : $$2.asLivingEntity();
      if ($$4 == null) {
         return 0.0F;
      } else if (CrossbowItem.isCharged($$0)) {
         return 0.0F;
      } else {
         int $$5 = CrossbowItem.getChargeDuration($$0, $$4);
         return (float)UseDuration.useDuration($$0, $$4) / (float)$$5;
      }
   }

   @Override
   public MapCodec<CrossbowPull> type() {
      return MAP_CODEC;
   }
}
