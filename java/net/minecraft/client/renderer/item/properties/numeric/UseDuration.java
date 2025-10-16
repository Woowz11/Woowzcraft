package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public record UseDuration(boolean remaining) implements RangeSelectItemModelProperty {
   public static final MapCodec<UseDuration> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(Codec.BOOL.optionalFieldOf("remaining", Boolean.valueOf(false)).forGetter(UseDuration::remaining)).apply($$0, UseDuration::new)
   );

   @Override
   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      LivingEntity $$4 = $$2 == null ? null : $$2.asLivingEntity();
      if ($$4 != null && $$4.getUseItem() == $$0) {
         return this.remaining ? (float)$$4.getUseItemRemainingTicks() : (float)useDuration($$0, $$4);
      } else {
         return 0.0F;
      }
   }

   @Override
   public MapCodec<UseDuration> type() {
      return MAP_CODEC;
   }

   public static int useDuration(ItemStack $$0, LivingEntity $$1) {
      return $$0.getUseDuration($$1) - $$1.getUseItemRemainingTicks();
   }
}
