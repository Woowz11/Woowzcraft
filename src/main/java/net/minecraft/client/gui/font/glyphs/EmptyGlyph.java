package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.UnbakedGlyph;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.Style;

public class EmptyGlyph implements UnbakedGlyph {
   final GlyphInfo info;

   public EmptyGlyph(float $$0) {
      this.info = GlyphInfo.simple($$0);
   }

   @Override
   public GlyphInfo info() {
      return this.info;
   }

   @Override
   public BakedGlyph bake(UnbakedGlyph.Stitcher $$0) {
      return new BakedGlyph() {
         @Override
         public GlyphInfo info() {
            return EmptyGlyph.this.info;
         }

         @Nullable
         @Override
         public TextRenderable createGlyph(float $$0, float $$1, int $$2, int $$3, Style $$4, float $$5, float $$6) {
            return null;
         }
      };
   }
}
