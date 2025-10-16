package net.minecraft.client.gui.font.providers;

import com.google.common.annotations.VisibleForTesting;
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
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.FastBufferedInputStream;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

public class UnihexProvider implements GlyphProvider {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int GLYPH_HEIGHT = 16;
   private static final int DIGITS_PER_BYTE = 2;
   private static final int DIGITS_FOR_WIDTH_8 = 32;
   private static final int DIGITS_FOR_WIDTH_16 = 64;
   private static final int DIGITS_FOR_WIDTH_24 = 96;
   private static final int DIGITS_FOR_WIDTH_32 = 128;
   private final CodepointMap<UnihexProvider.Glyph> glyphs;

   UnihexProvider(CodepointMap<UnihexProvider.Glyph> $$0) {
      this.glyphs = $$0;
   }

   @Nullable
   @Override
   public UnbakedGlyph getGlyph(int $$0) {
      return this.glyphs.get($$0);
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return this.glyphs.keySet();
   }

   @VisibleForTesting
   static void unpackBitsToBytes(IntBuffer $$0, int $$1, int $$2, int $$3) {
      int $$4 = 32 - $$2 - 1;
      int $$5 = 32 - $$3 - 1;

      for(int $$6 = $$4; $$6 >= $$5; --$$6) {
         if ($$6 < 32 && $$6 >= 0) {
            boolean $$7 = ($$1 >> $$6 & 1) != 0;
            $$0.put($$7 ? -1 : 0);
         } else {
            $$0.put(0);
         }
      }
   }

   static void unpackBitsToBytes(IntBuffer $$0, UnihexProvider.LineData $$1, int $$2, int $$3) {
      for(int $$4 = 0; $$4 < 16; ++$$4) {
         int $$5 = $$1.line($$4);
         unpackBitsToBytes($$0, $$5, $$2, $$3);
      }
   }

   @VisibleForTesting
   static void readFromStream(InputStream $$0, UnihexProvider.ReaderOutput $$1) throws IOException {
      int $$2 = 0;
      ByteList $$3 = new ByteArrayList(128);

      while(true) {
         boolean $$4 = copyUntil($$0, $$3, 58);
         int $$5 = $$3.size();
         if ($$5 == 0 && !$$4) {
            return;
         }

         if (!$$4 || $$5 != 4 && $$5 != 5 && $$5 != 6) {
            throw new IllegalArgumentException("Invalid entry at line " + $$2 + ": expected 4, 5 or 6 hex digits followed by a colon");
         }

         int $$6 = 0;

         for(int $$7 = 0; $$7 < $$5; ++$$7) {
            $$6 = $$6 << 4 | decodeHex($$2, $$3.getByte($$7));
         }

         $$3.clear();
         copyUntil($$0, $$3, 10);
         int $$8 = $$3.size();

         UnihexProvider.LineData $$9 = switch($$8) {
            case 32 -> UnihexProvider.ByteContents.read($$2, $$3);
            case 64 -> UnihexProvider.ShortContents.read($$2, $$3);
            case 96 -> UnihexProvider.IntContents.read24($$2, $$3);
            case 128 -> UnihexProvider.IntContents.read32($$2, $$3);
            default -> throw new IllegalArgumentException(
            "Invalid entry at line " + $$2 + ": expected hex number describing (8,16,24,32) x 16 bitmap, followed by a new line"
         );
         };
         $$1.accept($$6, $$9);
         ++$$2;
         $$3.clear();
      }
   }

   static int decodeHex(int $$0, ByteList $$1, int $$2) {
      return decodeHex($$0, $$1.getByte($$2));
   }

   private static int decodeHex(int $$0, byte $$1) {
      return switch($$1) {
         case 48 -> 0;
         case 49 -> 1;
         case 50 -> 2;
         case 51 -> 3;
         case 52 -> 4;
         case 53 -> 5;
         case 54 -> 6;
         case 55 -> 7;
         case 56 -> 8;
         case 57 -> 9;
         default -> throw new IllegalArgumentException("Invalid entry at line " + $$0 + ": expected hex digit, got " + (char)$$1);
         case 65 -> 10;
         case 66 -> 11;
         case 67 -> 12;
         case 68 -> 13;
         case 69 -> 14;
         case 70 -> 15;
      };
   }

   private static boolean copyUntil(InputStream $$0, ByteList $$1, int $$2) throws IOException {
      while(true) {
         int $$3 = $$0.read();
         if ($$3 == -1) {
            return false;
         }

         if ($$3 == $$2) {
            return true;
         }

         $$1.add((byte)$$3);
      }
   }

   static record ByteContents(byte[] contents) implements UnihexProvider.LineData {
      @Override
      public int line(int $$0) {
         return this.contents[$$0] << 24;
      }

      static UnihexProvider.LineData read(int $$0, ByteList $$1) {
         byte[] $$2 = new byte[16];
         int $$3 = 0;

         for(int $$4 = 0; $$4 < 16; ++$$4) {
            int $$5 = UnihexProvider.decodeHex($$0, $$1, $$3++);
            int $$6 = UnihexProvider.decodeHex($$0, $$1, $$3++);
            byte $$7 = (byte)($$5 << 4 | $$6);
            $$2[$$4] = $$7;
         }

         return new UnihexProvider.ByteContents($$2);
      }

      @Override
      public int bitWidth() {
         return 8;
      }
   }

   public static class Definition implements GlyphProviderDefinition {
      public static final MapCodec<UnihexProvider.Definition> CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  ResourceLocation.CODEC.fieldOf("hex_file").forGetter($$0x -> $$0x.hexFile),
                  UnihexProvider.OverrideRange.CODEC.listOf().optionalFieldOf("size_overrides", List.of()).forGetter($$0x -> $$0x.sizeOverrides)
               )
               .apply($$0, UnihexProvider.Definition::new)
      );
      private final ResourceLocation hexFile;
      private final List<UnihexProvider.OverrideRange> sizeOverrides;

      private Definition(ResourceLocation $$0, List<UnihexProvider.OverrideRange> $$1) {
         this.hexFile = $$0;
         this.sizeOverrides = $$1;
      }

      @Override
      public GlyphProviderType type() {
         return GlyphProviderType.UNIHEX;
      }

      @Override
      public Either<GlyphProviderDefinition.Loader, GlyphProviderDefinition.Reference> unpack() {
         return Either.left(this::load);
      }

      private GlyphProvider load(ResourceManager $$0) throws IOException {
         InputStream $$1 = $$0.open(this.hexFile);

         UnihexProvider var3;
         try {
            var3 = this.loadData($$1);
         } catch (Throwable var6) {
            if ($$1 != null) {
               try {
                  $$1.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if ($$1 != null) {
            $$1.close();
         }

         return var3;
      }

      private UnihexProvider loadData(InputStream $$0) throws IOException {
         CodepointMap<UnihexProvider.LineData> $$1 = new CodepointMap<>($$0x -> new UnihexProvider.LineData[$$0x], $$0x -> new UnihexProvider.LineData[$$0x][]);
         UnihexProvider.ReaderOutput $$2 = $$1::put;
         ZipInputStream $$3 = new ZipInputStream($$0);

         UnihexProvider var17;
         try {
            ZipEntry $$4;
            while(($$4 = $$3.getNextEntry()) != null) {
               String $$5 = $$4.getName();
               if ($$5.endsWith(".hex")) {
                  UnihexProvider.LOGGER.info("Found {}, loading", $$5);
                  UnihexProvider.readFromStream(new FastBufferedInputStream($$3), $$2);
               }
            }

            CodepointMap<UnihexProvider.Glyph> $$6 = new CodepointMap<>($$0x -> new UnihexProvider.Glyph[$$0x], $$0x -> new UnihexProvider.Glyph[$$0x][]);

            for(UnihexProvider.OverrideRange $$7 : this.sizeOverrides) {
               int $$8 = $$7.from;
               int $$9 = $$7.to;
               UnihexProvider.Dimensions $$10 = $$7.dimensions;

               for(int $$11 = $$8; $$11 <= $$9; ++$$11) {
                  UnihexProvider.LineData $$12 = $$1.remove($$11);
                  if ($$12 != null) {
                     $$6.put($$11, new UnihexProvider.Glyph($$12, $$10.left, $$10.right));
                  }
               }
            }

            $$1.forEach(($$1x, $$2x) -> {
               int $$3xx = $$2x.calculateWidth();
               int $$4xx = UnihexProvider.Dimensions.left($$3xx);
               int $$5 = UnihexProvider.Dimensions.right($$3xx);
               $$6.put($$1x, new UnihexProvider.Glyph($$2x, $$4xx, $$5));
            });
            var17 = new UnihexProvider($$6);
         } catch (Throwable var15) {
            try {
               $$3.close();
            } catch (Throwable var14) {
               var15.addSuppressed(var14);
            }

            throw var15;
         }

         $$3.close();
         return var17;
      }
   }

   public static record Dimensions(int left, int right) {
      final int left;
      final int right;
      public static final MapCodec<UnihexProvider.Dimensions> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  Codec.INT.fieldOf("left").forGetter(UnihexProvider.Dimensions::left), Codec.INT.fieldOf("right").forGetter(UnihexProvider.Dimensions::right)
               )
               .apply($$0, UnihexProvider.Dimensions::new)
      );
      public static final Codec<UnihexProvider.Dimensions> CODEC = MAP_CODEC.codec();

      public int pack() {
         return pack(this.left, this.right);
      }

      public static int pack(int $$0, int $$1) {
         return ($$0 & 0xFF) << 8 | $$1 & 0xFF;
      }

      public static int left(int $$0) {
         return (byte)($$0 >> 8);
      }

      public static int right(int $$0) {
         return (byte)$$0;
      }
   }

   static record Glyph(UnihexProvider.LineData contents, int left, int right) implements UnbakedGlyph {
      final UnihexProvider.LineData contents;
      final int left;
      final int right;

      public int width() {
         return this.right - this.left + 1;
      }

      @Override
      public GlyphInfo info() {
         return new GlyphInfo() {
            @Override
            public float getAdvance() {
               return (float)(Glyph.this.width() / 2 + 1);
            }

            @Override
            public float getShadowOffset() {
               return 0.5F;
            }

            @Override
            public float getBoldOffset() {
               return 0.5F;
            }
         };
      }

      @Override
      public BakedGlyph bake(UnbakedGlyph.Stitcher $$0) {
         return $$0.stitch(
            this.info(),
            new GlyphBitmap() {
               @Override
               public float getOversample() {
                  return 2.0F;
               }
   
               @Override
               public int getPixelWidth() {
                  return Glyph.this.width();
               }
   
               @Override
               public int getPixelHeight() {
                  return 16;
               }
   
               @Override
               public void upload(int $$0, int $$1, GpuTexture $$2) {
                  IntBuffer $$3 = MemoryUtil.memAllocInt(Glyph.this.width() * 16);
                  UnihexProvider.unpackBitsToBytes($$3, Glyph.this.contents, Glyph.this.left, Glyph.this.right);
                  $$3.rewind();
                  RenderSystem.getDevice()
                     .createCommandEncoder()
                     .writeToTexture($$2, MemoryUtil.memByteBuffer($$3), NativeImage.Format.RGBA, 0, 0, $$0, $$1, Glyph.this.width(), 16);
                  MemoryUtil.memFree($$3);
               }
   
               @Override
               public boolean isColored() {
                  return true;
               }
            }
         );
      }
   }

   static record IntContents(int[] contents, int bitWidth) implements UnihexProvider.LineData {
      private static final int SIZE_24 = 24;

      @Override
      public int line(int $$0) {
         return this.contents[$$0];
      }

      static UnihexProvider.LineData read24(int $$0, ByteList $$1) {
         int[] $$2 = new int[16];
         int $$3 = 0;
         int $$4 = 0;

         for(int $$5 = 0; $$5 < 16; ++$$5) {
            int $$6 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$7 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$8 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$9 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$10 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$11 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$12 = $$6 << 20 | $$7 << 16 | $$8 << 12 | $$9 << 8 | $$10 << 4 | $$11;
            $$2[$$5] = $$12 << 8;
            $$3 |= $$12;
         }

         return new UnihexProvider.IntContents($$2, 24);
      }

      public static UnihexProvider.LineData read32(int $$0, ByteList $$1) {
         int[] $$2 = new int[16];
         int $$3 = 0;
         int $$4 = 0;

         for(int $$5 = 0; $$5 < 16; ++$$5) {
            int $$6 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$7 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$8 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$9 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$10 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$11 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$12 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$13 = UnihexProvider.decodeHex($$0, $$1, $$4++);
            int $$14 = $$6 << 28 | $$7 << 24 | $$8 << 20 | $$9 << 16 | $$10 << 12 | $$11 << 8 | $$12 << 4 | $$13;
            $$2[$$5] = $$14;
            $$3 |= $$14;
         }

         return new UnihexProvider.IntContents($$2, 32);
      }
   }

   public interface LineData {
      int line(int var1);

      int bitWidth();

      default int mask() {
         int $$0 = 0;

         for(int $$1 = 0; $$1 < 16; ++$$1) {
            $$0 |= this.line($$1);
         }

         return $$0;
      }

      default int calculateWidth() {
         int $$0 = this.mask();
         int $$1 = this.bitWidth();
         int $$2;
         int $$3;
         if ($$0 == 0) {
            $$2 = 0;
            $$3 = $$1;
         } else {
            $$2 = Integer.numberOfLeadingZeros($$0);
            $$3 = 32 - Integer.numberOfTrailingZeros($$0) - 1;
         }

         return UnihexProvider.Dimensions.pack($$2, $$3);
      }
   }

   static record OverrideRange(int from, int to, UnihexProvider.Dimensions dimensions) {
      final int from;
      final int to;
      final UnihexProvider.Dimensions dimensions;
      private static final Codec<UnihexProvider.OverrideRange> RAW_CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  ExtraCodecs.CODEPOINT.fieldOf("from").forGetter(UnihexProvider.OverrideRange::from),
                  ExtraCodecs.CODEPOINT.fieldOf("to").forGetter(UnihexProvider.OverrideRange::to),
                  UnihexProvider.Dimensions.MAP_CODEC.forGetter(UnihexProvider.OverrideRange::dimensions)
               )
               .apply($$0, UnihexProvider.OverrideRange::new)
      );
      public static final Codec<UnihexProvider.OverrideRange> CODEC = RAW_CODEC.validate(
         $$0 -> $$0.from >= $$0.to ? DataResult.error(() -> "Invalid range: [" + $$0.from + ";" + $$0.to + "]") : DataResult.success($$0)
      );
   }

   @FunctionalInterface
   public interface ReaderOutput {
      void accept(int var1, UnihexProvider.LineData var2);
   }

   static record ShortContents(short[] contents) implements UnihexProvider.LineData {
      @Override
      public int line(int $$0) {
         return this.contents[$$0] << 16;
      }

      static UnihexProvider.LineData read(int $$0, ByteList $$1) {
         short[] $$2 = new short[16];
         int $$3 = 0;

         for(int $$4 = 0; $$4 < 16; ++$$4) {
            int $$5 = UnihexProvider.decodeHex($$0, $$1, $$3++);
            int $$6 = UnihexProvider.decodeHex($$0, $$1, $$3++);
            int $$7 = UnihexProvider.decodeHex($$0, $$1, $$3++);
            int $$8 = UnihexProvider.decodeHex($$0, $$1, $$3++);
            short $$9 = (short)($$5 << 12 | $$6 << 8 | $$7 << 4 | $$8);
            $$2[$$4] = $$9;
         }

         return new UnihexProvider.ShortContents($$2);
      }

      @Override
      public int bitWidth() {
         return 16;
      }
   }
}
