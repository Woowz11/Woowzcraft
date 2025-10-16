package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.Team;

public record TeamColor(int defaultColor) implements ItemTintSource {
   public static final MapCodec<TeamColor> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(ExtraCodecs.RGB_COLOR_CODEC.fieldOf("default").forGetter(TeamColor::defaultColor)).apply($$0, TeamColor::new)
   );

   @Override
   public int calculate(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2) {
      if ($$2 != null) {
         Team $$3 = $$2.getTeam();
         if ($$3 != null) {
            ChatFormatting $$4 = $$3.getColor();
            if ($$4.getColor() != null) {
               return ARGB.opaque($$4.getColor());
            }
         }
      }

      return ARGB.opaque(this.defaultColor);
   }

   @Override
   public MapCodec<TeamColor> type() {
      return MAP_CODEC;
   }
}
