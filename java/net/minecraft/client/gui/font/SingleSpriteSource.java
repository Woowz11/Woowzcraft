package net.minecraft.client.gui.font;

import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.util.RandomSource;

public record SingleSpriteSource(BakedGlyph glyph) implements GlyphSource {
   @Override
   public BakedGlyph getGlyph(int $$0) {
      return this.glyph;
   }

   @Override
   public BakedGlyph getRandomGlyph(RandomSource $$0, int $$1) {
      return this.glyph;
   }
}
