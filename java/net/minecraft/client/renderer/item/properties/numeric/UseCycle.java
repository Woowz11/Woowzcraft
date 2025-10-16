package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public record UseCycle(float period) implements RangeSelectItemModelProperty {
   public static final MapCodec<UseCycle> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("period", 1.0F).forGetter(UseCycle::period)).apply($$0, UseCycle::new)
   );

   @Override
   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      LivingEntity $$4 = $$2 == null ? null : $$2.asLivingEntity();
      return $$4 != null && $$4.getUseItem() == $$0 ? (float)$$4.getUseItemRemainingTicks() % this.period : 0.0F;
   }

   @Override
   public MapCodec<UseCycle> type() {
      return MAP_CODEC;
   }
}
