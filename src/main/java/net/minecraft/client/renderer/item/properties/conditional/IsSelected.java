package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record IsSelected() implements ConditionalItemModelProperty {
   public static final MapCodec<IsSelected> MAP_CODEC = MapCodec.unit(new IsSelected());

   @Override
   public boolean get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2, int $$3, ItemDisplayContext $$4) {
      if ($$2 instanceof LocalPlayer $$5 && $$5.getInventory().getSelectedItem() == $$0) {
         return true;
      }

      return false;
   }

   @Override
   public MapCodec<IsSelected> type() {
      return MAP_CODEC;
   }
}
