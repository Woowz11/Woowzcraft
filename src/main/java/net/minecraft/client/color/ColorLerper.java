package net.minecraft.client.color;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;

public class ColorLerper {
   public static final DyeColor[] MUSIC_NOTE_COLORS = new DyeColor[]{
      DyeColor.WHITE,
      DyeColor.LIGHT_GRAY,
      DyeColor.LIGHT_BLUE,
      DyeColor.BLUE,
      DyeColor.CYAN,
      DyeColor.GREEN,
      DyeColor.LIME,
      DyeColor.YELLOW,
      DyeColor.ORANGE,
      DyeColor.PINK,
      DyeColor.RED,
      DyeColor.MAGENTA
   };

   public static int getLerpedColor(ColorLerper.Type $$0, float $$1) {
      int $$2 = Mth.floor($$1);
      int $$3 = $$2 / $$0.colorDuration;
      int $$4 = $$0.colors.length;
      int $$5 = $$3 % $$4;
      int $$6 = ($$3 + 1) % $$4;
      float $$7 = ((float)($$2 % $$0.colorDuration) + Mth.frac($$1)) / (float)$$0.colorDuration;
      int $$8 = $$0.getColor($$0.colors[$$5]);
      int $$9 = $$0.getColor($$0.colors[$$6]);
      return ARGB.lerp($$7, $$8, $$9);
   }

   static int getModifiedColor(DyeColor $$0, float $$1) {
      if ($$0 == DyeColor.WHITE) {
         return -1644826;
      } else {
         int $$2 = $$0.getTextureDiffuseColor();
         return ARGB.color(255, Mth.floor((float)ARGB.red($$2) * $$1), Mth.floor((float)ARGB.green($$2) * $$1), Mth.floor((float)ARGB.blue($$2) * $$1));
      }
   }

   public static enum Type {
      SHEEP(25, DyeColor.values(), 0.75F),
      MUSIC_NOTE(30, ColorLerper.MUSIC_NOTE_COLORS, 1.25F);

      final int colorDuration;
      private final Map<DyeColor, Integer> colorByDye;
      final DyeColor[] colors;

      private Type(final int param3, final DyeColor[] param4, final float param5) {
         this.colorDuration = $$0;
         this.colorByDye = Maps.newHashMap((Map)Arrays.stream($$1).collect(Collectors.toMap($$0x -> $$0x, $$1x -> ColorLerper.getModifiedColor($$1x, $$2))));
         this.colors = $$1;
      }

      public final int getColor(DyeColor $$0) {
         return this.colorByDye.get($$0);
      }
   }
}
