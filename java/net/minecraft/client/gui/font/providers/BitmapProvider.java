package net.minecraft.client.gui.font.providers;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

public class BitmapProvider implements GlyphProvider {
   static final Logger LOGGER = LogUtils.getLogger();
   private final NativeImage image;
   private final CodepointMap<BitmapProvider.Glyph> glyphs;

   BitmapProvider(NativeImage $$0, CodepointMap<BitmapProvider.Glyph> $$1) {
      this.image = $$0;
      this.glyphs = $$1;
   }

   @Override
   public void close() {
      this.image.close();
   }

   @Nullable
   @Override
   public UnbakedGlyph getGlyph(int $$0) {
      return this.glyphs.get($$0);
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return IntSets.unmodifiable(this.glyphs.keySet());
   }

   public static record Definition(ResourceLocation file, int height, int ascent, int[][] codepointGrid) implements GlyphProviderDefinition {
      private static final Codec<int[][]> CODEPOINT_GRID_CODEC = Codec.STRING.listOf().<int[][]>xmap($$0 -> {
         int $$1 = $$0.size();
         int[][] $$2 = new int[$$1][];

         for(int $$3 = 0; $$3 < $$1; ++$$3) {
            $$2[$$3] = ((String)$$0.get($$3)).codePoints().toArray();
         }

         return $$2;
      }, $$0 -> {
         List<String> $$1 = new ArrayList($$0.length);

         for(int[] $$2 : $$0) {
            $$1.add(new String($$2, 0, $$2.length));
         }

         return $$1;
      }).validate(BitmapProvider.Definition::validateDimensions);
      public static final MapCodec<BitmapProvider.Definition> CODEC = RecordCodecBuilder.<BitmapProvider.Definition>mapCodec(
            $$0 -> $$0.group(
                     ResourceLocation.CODEC.fieldOf("file").forGetter(BitmapProvider.Definition::file),
                     Codec.INT.optionalFieldOf("height", Integer.valueOf(8)).forGetter(BitmapProvider.Definition::height),
                     Codec.INT.fieldOf("ascent").forGetter(BitmapProvider.Definition::ascent),
                     CODEPOINT_GRID_CODEC.fieldOf("chars").forGetter(BitmapProvider.Definition::codepointGrid)
                  )
                  .apply($$0, BitmapProvider.Definition::new)
         )
         .validate(BitmapProvider.Definition::validate);

      private static DataResult<int[][]> validateDimensions(int[][] $$0) {
         int $$1 = $$0.length;
         if ($$1 == 0) {
            return DataResult.error(() -> "Expected to find data in codepoint grid");
         } else {
            int[] $$2 = $$0[0];
            int $$3 = $$2.length;
            if ($$3 == 0) {
               return DataResult.error(() -> "Expected to find data in codepoint grid");
            } else {
               for(int $$4 = 1; $$4 < $$1; ++$$4) {
                  int[] $$5 = $$0[$$4];
                  if ($$5.length != $$3) {
                     return DataResult.error(
                        () -> "Lines in codepoint grid have to be the same length (found: "
                              + $$5.length
                              + " codepoints, expected: "
                              + $$3
                              + "), pad with \\u0000"
                     );
                  }
               }

               return DataResult.success($$0);
            }
         }
      }

      private static DataResult<BitmapProvider.Definition> validate(BitmapProvider.Definition $$0) {
         return $$0.ascent > $$0.height ? DataResult.error(() -> "Ascent " + $$0.ascent + " higher than height " + $$0.height) : DataResult.success($$0);
      }

      @Override
      public GlyphProviderType type() {
         return GlyphProviderType.BITMAP;
      }

      @Override
      public Either<GlyphProviderDefinition.Loader, GlyphProviderDefinition.Reference> unpack() {
         return Either.left(this::load);
      }

      private GlyphProvider load(ResourceManager $$0) throws IOException {
         ResourceLocation $$1 = this.file.withPrefix("textures/");
         InputStream $$2 = $$0.open($$1);

         BitmapProvider var22;
         try {
            NativeImage $$3 = NativeImage.read(NativeImage.Format.RGBA, $$2);
            int $$4 = $$3.getWidth();
            int $$5 = $$3.getHeight();
            int $$6 = $$4 / this.codepointGrid[0].length;
            int $$7 = $$5 / this.codepointGrid.length;
            float $$8 = (float)this.height / (float)$$7;
            CodepointMap<BitmapProvider.Glyph> $$9 = new CodepointMap<>($$0x -> new BitmapProvider.Glyph[$$0x], $$0x -> new BitmapProvider.Glyph[$$0x][]);

            for(int $$10 = 0; $$10 < this.codepointGrid.length; ++$$10) {
               int $$11 = 0;

               for(int $$12 : this.codepointGrid[$$10]) {
                  int $$13 = $$11++;
                  if ($$12 != 0) {
                     int $$14 = this.getActualGlyphWidth($$3, $$6, $$7, $$13, $$10);
                     BitmapProvider.Glyph $$15 = $$9.put(
                        $$12, new BitmapProvider.Glyph($$8, $$3, $$13 * $$6, $$10 * $$7, $$6, $$7, (int)(0.5 + (double)((float)$$14 * $$8)) + 1, this.ascent)
                     );
                     if ($$15 != null) {
                        BitmapProvider.LOGGER.warn("Codepoint '{}' declared multiple times in {}", Integer.toHexString($$12), $$1);
                     }
                  }
               }
            }

            var22 = new BitmapProvider($$3, $$9);
         } catch (Throwable var21) {
            if ($$2 != null) {
               try {
                  $$2.close();
               } catch (Throwable var20) {
                  var21.addSuppressed(var20);
               }
            }

            throw var21;
         }

         if ($$2 != null) {
            $$2.close();
         }

         return var22;
      }

      private int getActualGlyphWidth(NativeImage $$0, int $$1, int $$2, int $$3, int $$4) {
         int $$5;
         for($$5 = $$1 - 1; $$5 >= 0; --$$5) {
            int $$6 = $$3 * $$1 + $$5;

            for(int $$7 = 0; $$7 < $$2; ++$$7) {
               int $$8 = $$4 * $$2 + $$7;
               if ($$0.getLuminanceOrAlpha($$6, $$8) != 0) {
                  return $$5 + 1;
               }
            }
         }

         return $$5 + 1;
      }
   }

   static record Glyph(float scale, NativeImage image, int offsetX, int offsetY, int width, int height, int advance, int ascent) implements UnbakedGlyph {
      final float scale;
      final NativeImage image;
      final int offsetX;
      final int offsetY;
      final int width;
      final int height;
      final int ascent;

      @Override
      public GlyphInfo info() {
         return GlyphInfo.simple((float)this.advance);
      }

      @Override
      public BakedGlyph bake(UnbakedGlyph.Stitcher $$0) {
         return $$0.stitch(
            this.info(),
            new GlyphBitmap() {
               @Override
               public float getOversample() {
                  return 1.0F / Glyph.this.scale;
               }
   
               @Override
               public int getPixelWidth() {
                  return Glyph.this.width;
               }
   
               @Override
               public int getPixelHeight() {
                  return Glyph.this.height;
               }
   
               @Override
               public float getBearingTop() {
                  return (float)Glyph.this.ascent;
               }
   
               @Override
               public void upload(int $$0, int $$1, GpuTexture $$2) {
                  RenderSystem.getDevice()
                     .createCommandEncoder()
                     .writeToTexture($$2, Glyph.this.image, 0, 0, $$0, $$1, Glyph.this.width, Glyph.this.height, Glyph.this.offsetX, Glyph.this.offsetY);
               }
   
               @Override
               public boolean isColored() {
                  return Glyph.this.image.format().components() > 1;
               }
            }
         );
      }
   }
}
