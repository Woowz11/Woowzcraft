package com.mojang.blaze3d.font;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

public class TrueTypeGlyphProvider implements GlyphProvider {
   @Nullable
   private ByteBuffer fontMemory;
   @Nullable
   private FT_Face face;
   final float oversample;
   private final CodepointMap<TrueTypeGlyphProvider.GlyphEntry> glyphs = new CodepointMap<>(
      $$0x -> new TrueTypeGlyphProvider.GlyphEntry[$$0x], $$0x -> new TrueTypeGlyphProvider.GlyphEntry[$$0x][]
   );

   public TrueTypeGlyphProvider(ByteBuffer $$0, FT_Face $$1, float $$2, float $$3, float $$4, float $$5, String $$6) {
      this.fontMemory = $$0;
      this.face = $$1;
      this.oversample = $$3;
      IntSet $$7 = new IntArraySet();
      $$6.codePoints().forEach($$7::add);
      int $$8 = Math.round($$2 * $$3);
      FreeType.FT_Set_Pixel_Sizes($$1, $$8, $$8);
      float $$9 = $$4 * $$3;
      float $$10 = -$$5 * $$3;

      try (MemoryStack $$11 = MemoryStack.stackPush()) {
         FT_Vector $$12 = FreeTypeUtil.setVector(FT_Vector.malloc($$11), $$9, $$10);
         FreeType.FT_Set_Transform($$1, null, $$12);
         IntBuffer $$13 = $$11.mallocInt(1);
         int $$14 = (int)FreeType.FT_Get_First_Char($$1, $$13);

         while(true) {
            int $$15 = $$13.get(0);
            if ($$15 == 0) {
               return;
            }

            if (!$$7.contains($$14)) {
               this.glyphs.put($$14, new TrueTypeGlyphProvider.GlyphEntry($$15));
            }

            $$14 = (int)FreeType.FT_Get_Next_Char($$1, (long)$$14, $$13);
         }
      }
   }

   @Nullable
   @Override
   public UnbakedGlyph getGlyph(int $$0) {
      TrueTypeGlyphProvider.GlyphEntry $$1 = this.glyphs.get($$0);
      return $$1 != null ? this.getOrLoadGlyphInfo($$0, $$1) : null;
   }

   private UnbakedGlyph getOrLoadGlyphInfo(int $$0, TrueTypeGlyphProvider.GlyphEntry $$1) {
      UnbakedGlyph $$2 = $$1.glyph;
      if ($$2 == null) {
         FT_Face $$3 = this.validateFontOpen();
         synchronized($$3) {
            $$2 = $$1.glyph;
            if ($$2 == null) {
               $$2 = this.loadGlyph($$0, $$3, $$1.index);
               $$1.glyph = $$2;
            }
         }
      }

      return $$2;
   }

   private UnbakedGlyph loadGlyph(int $$0, FT_Face $$1, int $$2) {
      int $$3 = FreeType.FT_Load_Glyph($$1, $$2, 4194312);
      if ($$3 != 0) {
         FreeTypeUtil.assertError($$3, String.format(Locale.ROOT, "Loading glyph U+%06X", $$0));
      }

      FT_GlyphSlot $$4 = $$1.glyph();
      if ($$4 == null) {
         throw new NullPointerException(String.format(Locale.ROOT, "Glyph U+%06X not initialized", $$0));
      } else {
         float $$5 = FreeTypeUtil.x($$4.advance());
         FT_Bitmap $$6 = $$4.bitmap();
         int $$7 = $$4.bitmap_left();
         int $$8 = $$4.bitmap_top();
         int $$9 = $$6.width();
         int $$10 = $$6.rows();
         return (UnbakedGlyph)($$9 > 0 && $$10 > 0
            ? new TrueTypeGlyphProvider.Glyph((float)$$7, (float)$$8, $$9, $$10, $$5, $$2)
            : new EmptyGlyph($$5 / this.oversample));
      }
   }

   FT_Face validateFontOpen() {
      if (this.fontMemory != null && this.face != null) {
         return this.face;
      } else {
         throw new IllegalStateException("Provider already closed");
      }
   }

   @Override
   public void close() {
      if (this.face != null) {
         synchronized(FreeTypeUtil.LIBRARY_LOCK) {
            FreeTypeUtil.checkError(FreeType.FT_Done_Face(this.face), "Deleting face");
         }

         this.face = null;
      }

      MemoryUtil.memFree(this.fontMemory);
      this.fontMemory = null;
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return this.glyphs.keySet();
   }

   class Glyph implements UnbakedGlyph {
      final int width;
      final int height;
      final float bearingX;
      final float bearingY;
      private final GlyphInfo info;
      final int index;

      Glyph(final float param2, final float param3, final int param4, final int param5, final float param6, final int param7) {
         this.width = $$2;
         this.height = $$3;
         this.info = GlyphInfo.simple($$4 / TrueTypeGlyphProvider.this.oversample);
         this.bearingX = $$0 / TrueTypeGlyphProvider.this.oversample;
         this.bearingY = $$1 / TrueTypeGlyphProvider.this.oversample;
         this.index = $$5;
      }

      @Override
      public GlyphInfo info() {
         return this.info;
      }

      @Override
      public BakedGlyph bake(UnbakedGlyph.Stitcher $$0) {
         return $$0.stitch(this.info, new GlyphBitmap() {
            @Override
            public int getPixelWidth() {
               return Glyph.this.width;
            }

            @Override
            public int getPixelHeight() {
               return Glyph.this.height;
            }

            @Override
            public float getOversample() {
               return TrueTypeGlyphProvider.this.oversample;
            }

            @Override
            public float getBearingLeft() {
               return Glyph.this.bearingX;
            }

            @Override
            public float getBearingTop() {
               return Glyph.this.bearingY;
            }

            @Override
            public void upload(int $$0, int $$1, GpuTexture $$2) {
               FT_Face $$3 = TrueTypeGlyphProvider.this.validateFontOpen();

               try (NativeImage $$4 = new NativeImage(NativeImage.Format.LUMINANCE, Glyph.this.width, Glyph.this.height, false)) {
                  if ($$4.copyFromFont($$3, Glyph.this.index)) {
                     RenderSystem.getDevice().createCommandEncoder().writeToTexture($$2, $$4, 0, 0, $$0, $$1, Glyph.this.width, Glyph.this.height, 0, 0);
                  }
               }
            }

            @Override
            public boolean isColored() {
               return false;
            }
         });
      }
   }

   static class GlyphEntry {
      final int index;
      @Nullable
      volatile UnbakedGlyph glyph;

      GlyphEntry(int $$0) {
         this.index = $$0;
      }
   }
}
