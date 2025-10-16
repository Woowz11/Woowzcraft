package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.GlyphStitcher;

public enum SpecialGlyphs implements GlyphInfo {
   WHITE(() -> generate(5, 8, ($$0, $$1) -> -1)),
   MISSING(() -> {
      int $$0 = 5;
      int $$1 = 8;
      return generate(5, 8, ($$0x, $$1x) -> {
         boolean $$2 = $$0x == 0 || $$0x + 1 == 5 || $$1x == 0 || $$1x + 1 == 8;
         return $$2 ? -1 : 0;
      });
   });

   final NativeImage image;

   private static NativeImage generate(int $$0, int $$1, SpecialGlyphs.PixelProvider $$2) {
      NativeImage $$3 = new NativeImage(NativeImage.Format.RGBA, $$0, $$1, false);

      for(int $$4 = 0; $$4 < $$1; ++$$4) {
         for(int $$5 = 0; $$5 < $$0; ++$$5) {
            $$3.setPixel($$5, $$4, $$2.getColor($$5, $$4));
         }
      }

      $$3.untrack();
      return $$3;
   }

   private SpecialGlyphs(final Supplier<NativeImage> param3) {
      this.image = (NativeImage)$$0.get();
   }

   @Override
   public float getAdvance() {
      return (float)(this.image.getWidth() + 1);
   }

   @Nullable
   public BakedSheetGlyph bake(GlyphStitcher $$0) {
      return $$0.stitch(
         this,
         new GlyphBitmap() {
            @Override
            public int getPixelWidth() {
               return SpecialGlyphs.this.image.getWidth();
            }
   
            @Override
            public int getPixelHeight() {
               return SpecialGlyphs.this.image.getHeight();
            }
   
            @Override
            public float getOversample() {
               return 1.0F;
            }
   
            @Override
            public void upload(int $$0, int $$1, GpuTexture $$2) {
               RenderSystem.getDevice()
                  .createCommandEncoder()
                  .writeToTexture(
                     $$2, SpecialGlyphs.this.image, 0, 0, $$0, $$1, SpecialGlyphs.this.image.getWidth(), SpecialGlyphs.this.image.getHeight(), 0, 0
                  );
            }
   
            @Override
            public boolean isColored() {
               return true;
            }
         }
      );
   }

   @FunctionalInterface
   interface PixelProvider {
      int getColor(int var1, int var2);
   }
}
