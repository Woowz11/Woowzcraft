package com.mojang.blaze3d.font;

import it.unimi.dsi.fastutil.ints.IntSet;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.FontOption;

public interface GlyphProvider extends AutoCloseable {
   float BASELINE = 7.0F;

   default void close() {
   }

   @Nullable
   default UnbakedGlyph getGlyph(int $$0) {
      return null;
   }

   IntSet getSupportedGlyphs();

   public static record Conditional(GlyphProvider provider, FontOption.Filter filter) implements AutoCloseable {
      public void close() {
         this.provider.close();
      }
   }
}
