package com.mojang.blaze3d.platform;

import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraft.util.ARGB;
import net.minecraft.util.PngInfo;
import org.apache.commons.io.IOUtils;
import org.lwjgl.stb.STBIWriteCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.stb.STBImageResize;
import org.lwjgl.stb.STBImageWrite;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FreeType;
import org.slf4j.Logger;

public final class NativeImage implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final MemoryPool MEMORY_POOL = TracyClient.createMemoryPool("NativeImage");
   private static final Set<StandardOpenOption> OPEN_OPTIONS = EnumSet.of(
      StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
   );
   private final NativeImage.Format format;
   private final int width;
   private final int height;
   private final boolean useStbFree;
   private long pixels;
   private final long size;

   public NativeImage(int $$0, int $$1, boolean $$2) {
      this(NativeImage.Format.RGBA, $$0, $$1, $$2);
   }

   public NativeImage(NativeImage.Format $$0, int $$1, int $$2, boolean $$3) {
      if ($$1 > 0 && $$2 > 0) {
         this.format = $$0;
         this.width = $$1;
         this.height = $$2;
         this.size = (long)$$1 * (long)$$2 * (long)$$0.components();
         this.useStbFree = false;
         if ($$3) {
            this.pixels = MemoryUtil.nmemCalloc(1L, this.size);
         } else {
            this.pixels = MemoryUtil.nmemAlloc(this.size);
         }

         MEMORY_POOL.malloc(this.pixels, (int)this.size);
         if (this.pixels == 0L) {
            throw new IllegalStateException("Unable to allocate texture of size " + $$1 + "x" + $$2 + " (" + $$0.components() + " channels)");
         }
      } else {
         throw new IllegalArgumentException("Invalid texture size: " + $$1 + "x" + $$2);
      }
   }

   public NativeImage(NativeImage.Format $$0, int $$1, int $$2, boolean $$3, long $$4) {
      if ($$1 > 0 && $$2 > 0) {
         this.format = $$0;
         this.width = $$1;
         this.height = $$2;
         this.useStbFree = $$3;
         this.pixels = $$4;
         this.size = (long)$$1 * (long)$$2 * (long)$$0.components();
      } else {
         throw new IllegalArgumentException("Invalid texture size: " + $$1 + "x" + $$2);
      }
   }

   public String toString() {
      return "NativeImage[" + this.format + " " + this.width + "x" + this.height + "@" + this.pixels + (this.useStbFree ? "S" : "N") + "]";
   }

   private boolean isOutsideBounds(int $$0, int $$1) {
      return $$0 < 0 || $$0 >= this.width || $$1 < 0 || $$1 >= this.height;
   }

   public static NativeImage read(InputStream $$0) throws IOException {
      return read(NativeImage.Format.RGBA, $$0);
   }

   public static NativeImage read(@Nullable NativeImage.Format $$0, InputStream $$1) throws IOException {
      ByteBuffer $$2 = null;

      NativeImage var3;
      try {
         $$2 = TextureUtil.readResource($$1);
         $$2.rewind();
         var3 = read($$0, $$2);
      } finally {
         MemoryUtil.memFree($$2);
         IOUtils.closeQuietly($$1);
      }

      return var3;
   }

   public static NativeImage read(ByteBuffer $$0) throws IOException {
      return read(NativeImage.Format.RGBA, $$0);
   }

   public static NativeImage read(byte[] $$0) throws IOException {
      MemoryStack $$1 = MemoryStack.stackGet();
      int $$2 = $$1.getPointer();
      if ($$2 < $$0.length) {
         ByteBuffer $$3 = MemoryUtil.memAlloc($$0.length);

         NativeImage var13;
         try {
            var13 = putAndRead($$3, $$0);
         } finally {
            MemoryUtil.memFree($$3);
         }

         return var13;
      } else {
         NativeImage var5;
         try (MemoryStack $$4 = MemoryStack.stackPush()) {
            ByteBuffer $$5 = $$4.malloc($$0.length);
            var5 = putAndRead($$5, $$0);
         }

         return var5;
      }
   }

   private static NativeImage putAndRead(ByteBuffer $$0, byte[] $$1) throws IOException {
      $$0.put($$1);
      $$0.rewind();
      return read($$0);
   }

   public static NativeImage read(@Nullable NativeImage.Format $$0, ByteBuffer $$1) throws IOException {
      if ($$0 != null && !$$0.supportedByStb()) {
         throw new UnsupportedOperationException("Don't know how to read format " + $$0);
      } else if (MemoryUtil.memAddress($$1) == 0L) {
         throw new IllegalArgumentException("Invalid buffer");
      } else {
         PngInfo.validateHeader($$1);

         NativeImage var9;
         try (MemoryStack $$2 = MemoryStack.stackPush()) {
            IntBuffer $$3 = $$2.mallocInt(1);
            IntBuffer $$4 = $$2.mallocInt(1);
            IntBuffer $$5 = $$2.mallocInt(1);
            ByteBuffer $$6 = STBImage.stbi_load_from_memory($$1, $$3, $$4, $$5, $$0 == null ? 0 : $$0.components);
            if ($$6 == null) {
               throw new IOException("Could not load image: " + STBImage.stbi_failure_reason());
            }

            long $$7 = MemoryUtil.memAddress($$6);
            MEMORY_POOL.malloc($$7, $$6.limit());
            var9 = new NativeImage($$0 == null ? NativeImage.Format.getStbFormat($$5.get(0)) : $$0, $$3.get(0), $$4.get(0), true, $$7);
         }

         return var9;
      }
   }

   private void checkAllocated() {
      if (this.pixels == 0L) {
         throw new IllegalStateException("Image is not allocated.");
      }
   }

   public void close() {
      if (this.pixels != 0L) {
         if (this.useStbFree) {
            STBImage.nstbi_image_free(this.pixels);
         } else {
            MemoryUtil.nmemFree(this.pixels);
         }

         MEMORY_POOL.free(this.pixels);
      }

      this.pixels = 0L;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public NativeImage.Format format() {
      return this.format;
   }

   private int getPixelABGR(int $$0, int $$1) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "getPixelRGBA only works on RGBA images; have %s", this.format));
      } else if (this.isOutsideBounds($$0, $$1)) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "(%s, %s) outside of image bounds (%s, %s)", $$0, $$1, this.width, this.height));
      } else {
         this.checkAllocated();
         long $$2 = ((long)$$0 + (long)$$1 * (long)this.width) * 4L;
         return MemoryUtil.memGetInt(this.pixels + $$2);
      }
   }

   public int getPixel(int $$0, int $$1) {
      return ARGB.fromABGR(this.getPixelABGR($$0, $$1));
   }

   public void setPixelABGR(int $$0, int $$1, int $$2) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "setPixelRGBA only works on RGBA images; have %s", this.format));
      } else if (this.isOutsideBounds($$0, $$1)) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "(%s, %s) outside of image bounds (%s, %s)", $$0, $$1, this.width, this.height));
      } else {
         this.checkAllocated();
         long $$3 = ((long)$$0 + (long)$$1 * (long)this.width) * 4L;
         MemoryUtil.memPutInt(this.pixels + $$3, $$2);
      }
   }

   public void setPixel(int $$0, int $$1, int $$2) {
      this.setPixelABGR($$0, $$1, ARGB.toABGR($$2));
   }

   public NativeImage mappedCopy(IntUnaryOperator $$0) {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "function application only works on RGBA images; have %s", this.format));
      } else {
         this.checkAllocated();
         NativeImage $$1 = new NativeImage(this.width, this.height, false);
         int $$2 = this.width * this.height;
         IntBuffer $$3 = MemoryUtil.memIntBuffer(this.pixels, $$2);
         IntBuffer $$4 = MemoryUtil.memIntBuffer($$1.pixels, $$2);

         for(int $$5 = 0; $$5 < $$2; ++$$5) {
            int $$6 = ARGB.fromABGR($$3.get($$5));
            int $$7 = $$0.applyAsInt($$6);
            $$4.put($$5, ARGB.toABGR($$7));
         }

         return $$1;
      }
   }

   public int[] getPixelsABGR() {
      if (this.format != NativeImage.Format.RGBA) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "getPixels only works on RGBA images; have %s", this.format));
      } else {
         this.checkAllocated();
         int[] $$0 = new int[this.width * this.height];
         MemoryUtil.memIntBuffer(this.pixels, this.width * this.height).get($$0);
         return $$0;
      }
   }

   public int[] getPixels() {
      int[] $$0 = this.getPixelsABGR();

      for(int $$1 = 0; $$1 < $$0.length; ++$$1) {
         $$0[$$1] = ARGB.fromABGR($$0[$$1]);
      }

      return $$0;
   }

   public byte getLuminanceOrAlpha(int $$0, int $$1) {
      if (!this.format.hasLuminanceOrAlpha()) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "no luminance or alpha in %s", this.format));
      } else if (this.isOutsideBounds($$0, $$1)) {
         throw new IllegalArgumentException(String.format(Locale.ROOT, "(%s, %s) outside of image bounds (%s, %s)", $$0, $$1, this.width, this.height));
      } else {
         int $$2 = ($$0 + $$1 * this.width) * this.format.components() + this.format.luminanceOrAlphaOffset() / 8;
         return MemoryUtil.memGetByte(this.pixels + (long)$$2);
      }
   }

   @Deprecated
   public int[] makePixelArray() {
      if (this.format != NativeImage.Format.RGBA) {
         throw new UnsupportedOperationException("can only call makePixelArray for RGBA images.");
      } else {
         this.checkAllocated();
         int[] $$0 = new int[this.getWidth() * this.getHeight()];

         for(int $$1 = 0; $$1 < this.getHeight(); ++$$1) {
            for(int $$2 = 0; $$2 < this.getWidth(); ++$$2) {
               $$0[$$2 + $$1 * this.getWidth()] = this.getPixel($$2, $$1);
            }
         }

         return $$0;
      }
   }

   public void writeToFile(File $$0) throws IOException {
      this.writeToFile($$0.toPath());
   }

   public boolean copyFromFont(FT_Face $$0, int $$1) {
      if (this.format.components() != 1) {
         throw new IllegalArgumentException("Can only write fonts into 1-component images.");
      } else if (FreeTypeUtil.checkError(FreeType.FT_Load_Glyph($$0, $$1, 4), "Loading glyph")) {
         return false;
      } else {
         FT_GlyphSlot $$2 = (FT_GlyphSlot)Objects.requireNonNull($$0.glyph(), "Glyph not initialized");
         FT_Bitmap $$3 = $$2.bitmap();
         if ($$3.pixel_mode() != 2) {
            throw new IllegalStateException("Rendered glyph was not 8-bit grayscale");
         } else if ($$3.width() == this.getWidth() && $$3.rows() == this.getHeight()) {
            int $$4 = $$3.width() * $$3.rows();
            ByteBuffer $$5 = (ByteBuffer)Objects.requireNonNull($$3.buffer($$4), "Glyph has no bitmap");
            MemoryUtil.memCopy(MemoryUtil.memAddress($$5), this.pixels, (long)$$4);
            return true;
         } else {
            throw new IllegalArgumentException(
               String.format(
                  Locale.ROOT, "Glyph bitmap of size %sx%s does not match image of size: %sx%s", $$3.width(), $$3.rows(), this.getWidth(), this.getHeight()
               )
            );
         }
      }
   }

   public void writeToFile(Path $$0) throws IOException {
      if (!this.format.supportedByStb()) {
         throw new UnsupportedOperationException("Don't know how to write format " + this.format);
      } else {
         this.checkAllocated();
         WritableByteChannel $$1 = Files.newByteChannel($$0, OPEN_OPTIONS);

         try {
            if (!this.writeToChannel($$1)) {
               throw new IOException("Could not write image to the PNG file \"" + $$0.toAbsolutePath() + "\": " + STBImage.stbi_failure_reason());
            }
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
      }
   }

   private boolean writeToChannel(WritableByteChannel $$0) throws IOException {
      NativeImage.WriteCallback $$1 = new NativeImage.WriteCallback($$0);

      boolean var4;
      try {
         int $$2 = Math.min(this.getHeight(), Integer.MAX_VALUE / this.getWidth() / this.format.components());
         if ($$2 < this.getHeight()) {
            LOGGER.warn("Dropping image height from {} to {} to fit the size into 32-bit signed int", this.getHeight(), $$2);
         }

         if (STBImageWrite.nstbi_write_png_to_func($$1.address(), 0L, this.getWidth(), $$2, this.format.components(), this.pixels, 0) != 0) {
            $$1.throwIfException();
            return true;
         }

         var4 = false;
      } finally {
         $$1.free();
      }

      return var4;
   }

   public void copyFrom(NativeImage $$0) {
      if ($$0.format() != this.format) {
         throw new UnsupportedOperationException("Image formats don't match.");
      } else {
         int $$1 = this.format.components();
         this.checkAllocated();
         $$0.checkAllocated();
         if (this.width == $$0.width) {
            MemoryUtil.memCopy($$0.pixels, this.pixels, Math.min(this.size, $$0.size));
         } else {
            int $$2 = Math.min(this.getWidth(), $$0.getWidth());
            int $$3 = Math.min(this.getHeight(), $$0.getHeight());

            for(int $$4 = 0; $$4 < $$3; ++$$4) {
               int $$5 = $$4 * $$0.getWidth() * $$1;
               int $$6 = $$4 * this.getWidth() * $$1;
               MemoryUtil.memCopy($$0.pixels + (long)$$5, this.pixels + (long)$$6, (long)$$2);
            }
         }
      }
   }

   public void fillRect(int $$0, int $$1, int $$2, int $$3, int $$4) {
      for(int $$5 = $$1; $$5 < $$1 + $$3; ++$$5) {
         for(int $$6 = $$0; $$6 < $$0 + $$2; ++$$6) {
            this.setPixel($$6, $$5, $$4);
         }
      }
   }

   public void copyRect(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, boolean $$6, boolean $$7) {
      this.copyRect(this, $$0, $$1, $$0 + $$2, $$1 + $$3, $$4, $$5, $$6, $$7);
   }

   public void copyRect(NativeImage $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, boolean $$7, boolean $$8) {
      for(int $$9 = 0; $$9 < $$6; ++$$9) {
         for(int $$10 = 0; $$10 < $$5; ++$$10) {
            int $$11 = $$7 ? $$5 - 1 - $$10 : $$10;
            int $$12 = $$8 ? $$6 - 1 - $$9 : $$9;
            int $$13 = this.getPixelABGR($$1 + $$10, $$2 + $$9);
            $$0.setPixelABGR($$3 + $$11, $$4 + $$12, $$13);
         }
      }
   }

   public void resizeSubRectTo(int $$0, int $$1, int $$2, int $$3, NativeImage $$4) {
      this.checkAllocated();
      if ($$4.format() != this.format) {
         throw new UnsupportedOperationException("resizeSubRectTo only works for images of the same format.");
      } else {
         int $$5 = this.format.components();
         STBImageResize.nstbir_resize_uint8(
            this.pixels + (long)(($$0 + $$1 * this.getWidth()) * $$5), $$2, $$3, this.getWidth() * $$5, $$4.pixels, $$4.getWidth(), $$4.getHeight(), 0, $$5
         );
      }
   }

   public void untrack() {
      DebugMemoryUntracker.untrack(this.pixels);
   }

   public long getPointer() {
      return this.pixels;
   }

   public static enum Format {
      RGBA(4, true, true, true, false, true, 0, 8, 16, 255, 24, true),
      RGB(3, true, true, true, false, false, 0, 8, 16, 255, 255, true),
      LUMINANCE_ALPHA(2, false, false, false, true, true, 255, 255, 255, 0, 8, true),
      LUMINANCE(1, false, false, false, true, false, 0, 0, 0, 0, 255, true);

      final int components;
      private final boolean hasRed;
      private final boolean hasGreen;
      private final boolean hasBlue;
      private final boolean hasLuminance;
      private final boolean hasAlpha;
      private final int redOffset;
      private final int greenOffset;
      private final int blueOffset;
      private final int luminanceOffset;
      private final int alphaOffset;
      private final boolean supportedByStb;

      private Format(
         final int param3,
         final boolean param4,
         final boolean param5,
         final boolean param6,
         final boolean param7,
         final boolean param8,
         final int param9,
         final int param10,
         final int param11,
         final int param12,
         final int param13,
         final boolean param14
      ) {
         this.components = $$0;
         this.hasRed = $$1;
         this.hasGreen = $$2;
         this.hasBlue = $$3;
         this.hasLuminance = $$4;
         this.hasAlpha = $$5;
         this.redOffset = $$6;
         this.greenOffset = $$7;
         this.blueOffset = $$8;
         this.luminanceOffset = $$9;
         this.alphaOffset = $$10;
         this.supportedByStb = $$11;
      }

      public int components() {
         return this.components;
      }

      public boolean hasRed() {
         return this.hasRed;
      }

      public boolean hasGreen() {
         return this.hasGreen;
      }

      public boolean hasBlue() {
         return this.hasBlue;
      }

      public boolean hasLuminance() {
         return this.hasLuminance;
      }

      public boolean hasAlpha() {
         return this.hasAlpha;
      }

      public int redOffset() {
         return this.redOffset;
      }

      public int greenOffset() {
         return this.greenOffset;
      }

      public int blueOffset() {
         return this.blueOffset;
      }

      public int luminanceOffset() {
         return this.luminanceOffset;
      }

      public int alphaOffset() {
         return this.alphaOffset;
      }

      public boolean hasLuminanceOrRed() {
         return this.hasLuminance || this.hasRed;
      }

      public boolean hasLuminanceOrGreen() {
         return this.hasLuminance || this.hasGreen;
      }

      public boolean hasLuminanceOrBlue() {
         return this.hasLuminance || this.hasBlue;
      }

      public boolean hasLuminanceOrAlpha() {
         return this.hasLuminance || this.hasAlpha;
      }

      public int luminanceOrRedOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.redOffset;
      }

      public int luminanceOrGreenOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.greenOffset;
      }

      public int luminanceOrBlueOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.blueOffset;
      }

      public int luminanceOrAlphaOffset() {
         return this.hasLuminance ? this.luminanceOffset : this.alphaOffset;
      }

      public boolean supportedByStb() {
         return this.supportedByStb;
      }

      static NativeImage.Format getStbFormat(int $$0) {
         switch($$0) {
            case 1:
               return LUMINANCE;
            case 2:
               return LUMINANCE_ALPHA;
            case 3:
               return RGB;
            case 4:
            default:
               return RGBA;
         }
      }
   }

   static class WriteCallback extends STBIWriteCallback {
      private final WritableByteChannel output;
      @Nullable
      private IOException exception;

      WriteCallback(WritableByteChannel $$0) {
         this.output = $$0;
      }

      @Override
      public void invoke(long $$0, long $$1, int $$2) {
         ByteBuffer $$3 = getData($$1, $$2);

         try {
            this.output.write($$3);
         } catch (IOException var8) {
            this.exception = var8;
         }
      }

      public void throwIfException() throws IOException {
         if (this.exception != null) {
            throw this.exception;
         }
      }
   }
}
