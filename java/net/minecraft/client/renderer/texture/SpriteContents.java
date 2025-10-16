package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.ARGB;
import org.slf4j.Logger;

public class SpriteContents implements Stitcher.Entry, AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   final ResourceLocation name;
   final int width;
   final int height;
   private final NativeImage originalImage;
   NativeImage[] byMipLevel;
   @Nullable
   private final SpriteContents.AnimatedTexture animatedTexture;
   private final List<MetadataSectionType.WithValue<?>> additionalMetadata;

   public SpriteContents(ResourceLocation $$0, FrameSize $$1, NativeImage $$2) {
      this($$0, $$1, $$2, Optional.empty(), List.of());
   }

   public SpriteContents(
      ResourceLocation $$0, FrameSize $$1, NativeImage $$2, Optional<AnimationMetadataSection> $$3, List<MetadataSectionType.WithValue<?>> $$4
   ) {
      this.name = $$0;
      this.width = $$1.width();
      this.height = $$1.height();
      this.additionalMetadata = $$4;
      this.animatedTexture = (SpriteContents.AnimatedTexture)$$3.map($$2x -> this.createAnimatedTexture($$1, $$2.getWidth(), $$2.getHeight(), $$2x))
         .orElse(null);
      this.originalImage = $$2;
      this.byMipLevel = new NativeImage[]{this.originalImage};
   }

   public void increaseMipLevel(int $$0) {
      try {
         this.byMipLevel = MipmapGenerator.generateMipLevels(this.byMipLevel, $$0);
      } catch (Throwable var5) {
         CrashReport $$2 = CrashReport.forThrowable(var5, "Generating mipmaps for frame");
         CrashReportCategory $$3 = $$2.addCategory("Frame being iterated");
         $$3.setDetail("Sprite name", this.name);
         $$3.setDetail("Sprite size", (CrashReportDetail<String>)(() -> this.width + " x " + this.height));
         $$3.setDetail("Sprite frames", (CrashReportDetail<String>)(() -> this.getFrameCount() + " frames"));
         $$3.setDetail("Mipmap levels", $$0);
         $$3.setDetail("Original image size", (CrashReportDetail<String>)(() -> this.originalImage.getWidth() + "x" + this.originalImage.getHeight()));
         throw new ReportedException($$2);
      }
   }

   private int getFrameCount() {
      return this.animatedTexture != null ? this.animatedTexture.frames.size() : 1;
   }

   public boolean isAnimated() {
      return this.getFrameCount() > 1;
   }

   @Nullable
   private SpriteContents.AnimatedTexture createAnimatedTexture(FrameSize $$0, int $$1, int $$2, AnimationMetadataSection $$3) {
      int $$4 = $$1 / $$0.width();
      int $$5 = $$2 / $$0.height();
      int $$6 = $$4 * $$5;
      int $$7 = $$3.defaultFrameTime();
      List<SpriteContents.FrameInfo> $$8;
      if ($$3.frames().isEmpty()) {
         $$8 = new ArrayList($$6);

         for(int $$9 = 0; $$9 < $$6; ++$$9) {
            $$8.add(new SpriteContents.FrameInfo($$9, $$7));
         }
      } else {
         List<AnimationFrame> $$10 = (List)$$3.frames().get();
         $$8 = new ArrayList($$10.size());

         for(AnimationFrame $$12 : $$10) {
            $$8.add(new SpriteContents.FrameInfo($$12.index(), $$12.timeOr($$7)));
         }

         int $$13 = 0;
         IntSet $$14 = new IntOpenHashSet();

         for(Iterator<SpriteContents.FrameInfo> $$15 = $$8.iterator(); $$15.hasNext(); ++$$13) {
            SpriteContents.FrameInfo $$16 = (SpriteContents.FrameInfo)$$15.next();
            boolean $$17 = true;
            if ($$16.time <= 0) {
               LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", this.name, $$13, $$16.time);
               $$17 = false;
            }

            if ($$16.index < 0 || $$16.index >= $$6) {
               LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", this.name, $$13, $$16.index);
               $$17 = false;
            }

            if ($$17) {
               $$14.add($$16.index);
            } else {
               $$15.remove();
            }
         }

         int[] $$18 = IntStream.range(0, $$6).filter($$1x -> !$$14.contains($$1x)).toArray();
         if ($$18.length > 0) {
            LOGGER.warn("Unused frames in sprite {}: {}", this.name, Arrays.toString($$18));
         }
      }

      return $$8.size() <= 1 ? null : new SpriteContents.AnimatedTexture(List.copyOf($$8), $$4, $$3.interpolatedFrames());
   }

   void upload(int $$0, int $$1, int $$2, int $$3, NativeImage[] $$4, GpuTexture $$5) {
      for(int $$6 = 0; $$6 < this.byMipLevel.length; ++$$6) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .writeToTexture($$5, $$4[$$6], $$6, 0, $$0 >> $$6, $$1 >> $$6, this.width >> $$6, this.height >> $$6, $$2 >> $$6, $$3 >> $$6);
      }
   }

   @Override
   public int width() {
      return this.width;
   }

   @Override
   public int height() {
      return this.height;
   }

   @Override
   public ResourceLocation name() {
      return this.name;
   }

   public IntStream getUniqueFrames() {
      return this.animatedTexture != null ? this.animatedTexture.getUniqueFrames() : IntStream.of(1);
   }

   @Nullable
   public SpriteTicker createTicker() {
      return this.animatedTexture != null ? this.animatedTexture.createTicker() : null;
   }

   public <T> Optional<T> getAdditionalMetadata(MetadataSectionType<T> $$0) {
      for(MetadataSectionType.WithValue<?> $$1 : this.additionalMetadata) {
         Optional<T> $$2 = $$1.unwrapToType($$0);
         if ($$2.isPresent()) {
            return $$2;
         }
      }

      return Optional.empty();
   }

   public void close() {
      for(NativeImage $$0 : this.byMipLevel) {
         $$0.close();
      }
   }

   public String toString() {
      return "SpriteContents{name=" + this.name + ", frameCount=" + this.getFrameCount() + ", height=" + this.height + ", width=" + this.width + "}";
   }

   public boolean isTransparent(int $$0, int $$1, int $$2) {
      int $$3 = $$1;
      int $$4 = $$2;
      if (this.animatedTexture != null) {
         $$3 = $$1 + this.animatedTexture.getFrameX($$0) * this.width;
         $$4 = $$2 + this.animatedTexture.getFrameY($$0) * this.height;
      }

      return ARGB.alpha(this.originalImage.getPixel($$3, $$4)) == 0;
   }

   public void uploadFirstFrame(int $$0, int $$1, GpuTexture $$2) {
      if (this.animatedTexture != null) {
         this.animatedTexture.uploadFirstFrame($$0, $$1, $$2);
      } else {
         this.upload($$0, $$1, 0, 0, this.byMipLevel, $$2);
      }
   }

   class AnimatedTexture {
      final List<SpriteContents.FrameInfo> frames;
      private final int frameRowSize;
      private final boolean interpolateFrames;

      AnimatedTexture(final List<SpriteContents.FrameInfo> param2, final int param3, final boolean param4) {
         this.frames = $$0;
         this.frameRowSize = $$1;
         this.interpolateFrames = $$2;
      }

      int getFrameX(int $$0) {
         return $$0 % this.frameRowSize;
      }

      int getFrameY(int $$0) {
         return $$0 / this.frameRowSize;
      }

      void uploadFrame(int $$0, int $$1, int $$2, GpuTexture $$3) {
         int $$4 = this.getFrameX($$2) * SpriteContents.this.width;
         int $$5 = this.getFrameY($$2) * SpriteContents.this.height;
         SpriteContents.this.upload($$0, $$1, $$4, $$5, SpriteContents.this.byMipLevel, $$3);
      }

      public SpriteTicker createTicker() {
         return SpriteContents.this.new Ticker(SpriteContents.this, this, this.interpolateFrames ? SpriteContents.this.new InterpolationData() : null);
      }

      public void uploadFirstFrame(int $$0, int $$1, GpuTexture $$2) {
         this.uploadFrame($$0, $$1, ((SpriteContents.FrameInfo)this.frames.get(0)).index, $$2);
      }

      public IntStream getUniqueFrames() {
         return this.frames.stream().mapToInt($$0 -> $$0.index).distinct();
      }
   }

   static record FrameInfo(int index, int time) {
      final int index;
      final int time;
   }

   final class InterpolationData implements AutoCloseable {
      private final NativeImage[] activeFrame = new NativeImage[SpriteContents.this.byMipLevel.length];

      InterpolationData() {
         for(int $$0 = 0; $$0 < this.activeFrame.length; ++$$0) {
            int $$1 = SpriteContents.this.width >> $$0;
            int $$2 = SpriteContents.this.height >> $$0;
            this.activeFrame[$$0] = new NativeImage($$1, $$2, false);
         }
      }

      void uploadInterpolatedFrame(int $$0, int $$1, SpriteContents.Ticker $$2, GpuTexture $$3) {
         SpriteContents.AnimatedTexture $$4 = $$2.animationInfo;
         List<SpriteContents.FrameInfo> $$5 = $$4.frames;
         SpriteContents.FrameInfo $$6 = (SpriteContents.FrameInfo)$$5.get($$2.frame);
         float $$7 = (float)$$2.subFrame / (float)$$6.time;
         int $$8 = $$6.index;
         int $$9 = ((SpriteContents.FrameInfo)$$5.get(($$2.frame + 1) % $$5.size())).index;
         if ($$8 != $$9) {
            for(int $$10 = 0; $$10 < this.activeFrame.length; ++$$10) {
               int $$11 = SpriteContents.this.width >> $$10;
               int $$12 = SpriteContents.this.height >> $$10;

               for(int $$13 = 0; $$13 < $$12; ++$$13) {
                  for(int $$14 = 0; $$14 < $$11; ++$$14) {
                     int $$15 = this.getPixel($$4, $$8, $$10, $$14, $$13);
                     int $$16 = this.getPixel($$4, $$9, $$10, $$14, $$13);
                     this.activeFrame[$$10].setPixel($$14, $$13, ARGB.lerp($$7, $$15, $$16));
                  }
               }
            }

            SpriteContents.this.upload($$0, $$1, 0, 0, this.activeFrame, $$3);
            if (SharedConstants.DEBUG_DUMP_INTERPOLATED_TEXTURE_FRAMES) {
               try {
                  Path $$17 = TextureUtil.getDebugTexturePath();
                  Path $$18 = $$17.resolve(SpriteContents.this.name.toDebugFileName());
                  Files.createDirectories($$18);

                  for(int $$19 = 0; $$19 < this.activeFrame.length; ++$$19) {
                     this.activeFrame[$$19]
                        .writeToFile($$18.resolve(SpriteContents.this.name.toDebugFileName() + "_" + $$19 + "_" + $$8 + "_" + $$9 + ".png"));
                  }
               } catch (IOException var18) {
               }
            }
         }
      }

      private int getPixel(SpriteContents.AnimatedTexture $$0, int $$1, int $$2, int $$3, int $$4) {
         return SpriteContents.this.byMipLevel[$$2]
            .getPixel($$3 + ($$0.getFrameX($$1) * SpriteContents.this.width >> $$2), $$4 + ($$0.getFrameY($$1) * SpriteContents.this.height >> $$2));
      }

      public void close() {
         for(NativeImage $$0 : this.activeFrame) {
            $$0.close();
         }
      }
   }

   class Ticker implements SpriteTicker {
      int frame;
      int subFrame;
      final SpriteContents.AnimatedTexture animationInfo;
      @Nullable
      private final SpriteContents.InterpolationData interpolationData;

      Ticker(final SpriteContents param1, @Nullable final SpriteContents.AnimatedTexture param2, final SpriteContents.InterpolationData param3) {
         this.animationInfo = $$0;
         this.interpolationData = $$1;
      }

      @Override
      public void tickAndUpload(int $$0, int $$1, GpuTexture $$2) {
         ++this.subFrame;
         SpriteContents.FrameInfo $$3 = (SpriteContents.FrameInfo)this.animationInfo.frames.get(this.frame);
         if (this.subFrame >= $$3.time) {
            int $$4 = $$3.index;
            this.frame = (this.frame + 1) % this.animationInfo.frames.size();
            this.subFrame = 0;
            int $$5 = ((SpriteContents.FrameInfo)this.animationInfo.frames.get(this.frame)).index;
            if ($$4 != $$5) {
               this.animationInfo.uploadFrame($$0, $$1, $$5, $$2);
            }
         } else if (this.interpolationData != null) {
            this.interpolationData.uploadInterpolatedFrame($$0, $$1, this, $$2);
         }
      }

      @Override
      public void close() {
         if (this.interpolationData != null) {
            this.interpolationData.close();
         }
      }
   }
}
