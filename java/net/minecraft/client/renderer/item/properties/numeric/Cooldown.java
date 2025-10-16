package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record Cooldown() implements RangeSelectItemModelProperty {
   public static final MapCodec<Cooldown> MAP_CODEC = MapCodec.unit(new Cooldown());

   @Override
   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      if ($$2 != null) {
         LivingEntity var6 = $$2.asLivingEntity();
         if (var6 instanceof Player $$4) {
            return $$4.getCooldowns().getCooldownPercent($$0, 0.0F);
         }
      }

      return 0.0F;
   }

   @Override
   public MapCodec<Cooldown> type() {
      return MAP_CODEC;
   }
}
