package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

public record Damage(boolean normalize) implements RangeSelectItemModelProperty {
   public static final MapCodec<Damage> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(Codec.BOOL.optionalFieldOf("normalize", Boolean.valueOf(true)).forGetter(Damage::normalize)).apply($$0, Damage::new)
   );

   @Override
   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      float $$4 = (float)$$0.getDamageValue();
      float $$5 = (float)$$0.getMaxDamage();
      return this.normalize ? Mth.clamp($$4 / $$5, 0.0F, 1.0F) : Mth.clamp($$4, 0.0F, $$5);
   }

   @Override
   public MapCodec<Damage> type() {
      return MAP_CODEC;
   }
}
