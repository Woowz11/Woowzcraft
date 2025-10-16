package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;

public class CloudRenderer extends SimplePreparableReloadListener<Optional<CloudRenderer.TextureData>> implements AutoCloseable {
   private static final int FLAG_INSIDE_FACE = 16;
   private static final int FLAG_USE_TOP_COLOR = 32;
   private static final int MAX_RADIUS_CHUNKS = 128;
   private static final float CELL_SIZE_IN_BLOCKS = 12.0F;
   private static final int UBO_SIZE = new Std140SizeCalculator().putVec4().putVec3().putVec3().get();
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/clouds.png");
   private static final float BLOCKS_PER_SECOND = 0.6F;
   private static final long EMPTY_CELL = 0L;
   private static final int COLOR_OFFSET = 4;
   private static final int NORTH_OFFSET = 3;
   private static final int EAST_OFFSET = 2;
   private static final int SOUTH_OFFSET = 1;
   private static final int WEST_OFFSET = 0;
   private boolean needsRebuild = true;
   private int prevCellX = Integer.MIN_VALUE;
   private int prevCellZ = Integer.MIN_VALUE;
   private CloudRenderer.RelativeCameraPos prevRelativeCameraPos = CloudRenderer.RelativeCameraPos.INSIDE_CLOUDS;
   @Nullable
   private CloudStatus prevType;
   @Nullable
   private CloudRenderer.TextureData texture;
   private int quadCount = 0;
   private final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
   private final MappableRingBuffer ubo = new MappableRingBuffer(() -> "Cloud UBO", 130, UBO_SIZE);
   @Nullable
   private MappableRingBuffer utb;

   protected Optional<CloudRenderer.TextureData> prepare(ResourceManager $$0, ProfilerFiller $$1) {
      try {
         InputStream $$2 = $$0.open(TEXTURE_LOCATION);

         Optional var20;
         try (NativeImage $$3 = NativeImage.read($$2)) {
            int $$4 = $$3.getWidth();
            int $$5 = $$3.getHeight();
            long[] $$6 = new long[$$4 * $$5];

            for(int $$7 = 0; $$7 < $$5; ++$$7) {
               for(int $$8 = 0; $$8 < $$4; ++$$8) {
                  int $$9 = $$3.getPixel($$8, $$7);
                  if (isCellEmpty($$9)) {
                     $$6[$$8 + $$7 * $$4] = 0L;
                  } else {
                     boolean $$10 = isCellEmpty($$3.getPixel($$8, Math.floorMod($$7 - 1, $$5)));
                     boolean $$11 = isCellEmpty($$3.getPixel(Math.floorMod($$8 + 1, $$5), $$7));
                     boolean $$12 = isCellEmpty($$3.getPixel($$8, Math.floorMod($$7 + 1, $$5)));
                     boolean $$13 = isCellEmpty($$3.getPixel(Math.floorMod($$8 - 1, $$5), $$7));
                     $$6[$$8 + $$7 * $$4] = packCellData($$9, $$10, $$11, $$12, $$13);
                  }
               }
            }

            var20 = Optional.of(new CloudRenderer.TextureData($$6, $$4, $$5));
         } catch (Throwable var18) {
            if ($$2 != null) {
               try {
                  $$2.close();
               } catch (Throwable var15) {
                  var18.addSuppressed(var15);
               }
            }

            throw var18;
         }

         if ($$2 != null) {
            $$2.close();
         }

         return var20;
      } catch (IOException var19) {
         LOGGER.error("Failed to load cloud texture", var19);
         return Optional.empty();
      }
   }

   private static int getSizeForCloudDistance(int $$0) {
      int $$1 = 4;
      int $$2 = ($$0 + 1) * 2 * ($$0 + 1) * 2 / 2;
      int $$3 = $$2 * 4 + 54;
      return $$3 * 3;
   }

   protected void apply(Optional<CloudRenderer.TextureData> $$0, ResourceManager $$1, ProfilerFiller $$2) {
      this.texture = (CloudRenderer.TextureData)$$0.orElse(null);
      this.needsRebuild = true;
   }

   private static boolean isCellEmpty(int $$0) {
      return ARGB.alpha($$0) < 10;
   }

   private static long packCellData(int $$0, boolean $$1, boolean $$2, boolean $$3, boolean $$4) {
      return (long)$$0 << 4 | (long)(($$1 ? 1 : 0) << 3) | (long)(($$2 ? 1 : 0) << 2) | (long)(($$3 ? 1 : 0) << 1) | (long)(($$4 ? 1 : 0) << 0);
   }

   private static boolean isNorthEmpty(long $$0) {
      return ($$0 >> 3 & 1L) != 0L;
   }

   private static boolean isEastEmpty(long $$0) {
      return ($$0 >> 2 & 1L) != 0L;
   }

   private static boolean isSouthEmpty(long $$0) {
      return ($$0 >> 1 & 1L) != 0L;
   }

   private static boolean isWestEmpty(long $$0) {
      return ($$0 >> 0 & 1L) != 0L;
   }

   public void render(int $$0, CloudStatus $$1, float $$2, Vec3 $$3, float $$4) {
      if (this.texture != null) {
         int $$5 = Math.min(Minecraft.getInstance().options.cloudRange().get(), 128) * 16;
         int $$6 = Mth.ceil((float)$$5 / 12.0F);
         int $$7 = getSizeForCloudDistance($$6);
         if (this.utb == null || this.utb.currentBuffer().size() != $$7) {
            if (this.utb != null) {
               this.utb.close();
            }

            this.utb = new MappableRingBuffer(() -> "Cloud UTB", 258, $$7);
         }

         float $$8 = (float)((double)$$2 - $$3.y);
         float $$9 = $$8 + 4.0F;
         CloudRenderer.RelativeCameraPos $$10;
         if ($$9 < 0.0F) {
            $$10 = CloudRenderer.RelativeCameraPos.ABOVE_CLOUDS;
         } else if ($$8 > 0.0F) {
            $$10 = CloudRenderer.RelativeCameraPos.BELOW_CLOUDS;
         } else {
            $$10 = CloudRenderer.RelativeCameraPos.INSIDE_CLOUDS;
         }

         double $$13 = $$3.x + (double)($$4 * 0.030000001F);
         double $$14 = $$3.z + 3.96F;
         double $$15 = (double)this.texture.width * 12.0;
         double $$16 = (double)this.texture.height * 12.0;
         $$13 -= (double)Mth.floor($$13 / $$15) * $$15;
         $$14 -= (double)Mth.floor($$14 / $$16) * $$16;
         int $$17 = Mth.floor($$13 / 12.0);
         int $$18 = Mth.floor($$14 / 12.0);
         float $$19 = (float)($$13 - (double)((float)$$17 * 12.0F));
         float $$20 = (float)($$14 - (double)((float)$$18 * 12.0F));
         boolean $$21 = $$1 == CloudStatus.FANCY;
         RenderPipeline $$22 = $$21 ? RenderPipelines.CLOUDS : RenderPipelines.FLAT_CLOUDS;
         if (this.needsRebuild || $$17 != this.prevCellX || $$18 != this.prevCellZ || $$10 != this.prevRelativeCameraPos || $$1 != this.prevType) {
            this.needsRebuild = false;
            this.prevCellX = $$17;
            this.prevCellZ = $$18;
            this.prevRelativeCameraPos = $$10;
            this.prevType = $$1;
            this.utb.rotate();

            try (GpuBuffer.MappedView $$23 = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.utb.currentBuffer(), false, true)) {
               this.buildMesh($$10, $$23.data(), $$17, $$18, $$21, $$6);
               this.quadCount = $$23.data().position() / 3;
            }
         }

         if (this.quadCount != 0) {
            try (GpuBuffer.MappedView $$24 = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.ubo.currentBuffer(), false, true)) {
               Std140Builder.intoBuffer($$24.data())
                  .putVec4(ARGB.redFloat($$0), ARGB.greenFloat($$0), ARGB.blueFloat($$0), 1.0F)
                  .putVec3(-$$19, $$8, -$$20)
                  .putVec3(12.0F, 4.0F, 12.0F);
            }

            GpuBufferSlice $$25 = RenderSystem.getDynamicUniforms()
               .writeTransform(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f(), 0.0F);
            RenderTarget $$26 = Minecraft.getInstance().getMainRenderTarget();
            RenderTarget $$27 = Minecraft.getInstance().levelRenderer.getCloudsTarget();
            RenderSystem.AutoStorageIndexBuffer $$28 = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            GpuBuffer $$29 = $$28.getBuffer(6 * this.quadCount);
            GpuTextureView $$30;
            GpuTextureView $$31;
            if ($$27 != null) {
               $$30 = $$27.getColorTextureView();
               $$31 = $$27.getDepthTextureView();
            } else {
               $$30 = $$26.getColorTextureView();
               $$31 = $$26.getDepthTextureView();
            }

            try (RenderPass $$34 = RenderSystem.getDevice()
                  .createCommandEncoder()
                  .createRenderPass(() -> "Clouds", $$30, OptionalInt.empty(), $$31, OptionalDouble.empty())) {
               $$34.setPipeline($$22);
               RenderSystem.bindDefaultUniforms($$34);
               $$34.setUniform("DynamicTransforms", $$25);
               $$34.setIndexBuffer($$29, $$28.type());
               $$34.setUniform("CloudInfo", this.ubo.currentBuffer());
               $$34.setUniform("CloudFaces", this.utb.currentBuffer());
               $$34.drawIndexed(0, 0, 6 * this.quadCount, 1);
            }
         }
      }
   }

   private void buildMesh(CloudRenderer.RelativeCameraPos $$0, ByteBuffer $$1, int $$2, int $$3, boolean $$4, int $$5) {
      if (this.texture != null) {
         long[] $$6 = this.texture.cells;
         int $$7 = this.texture.width;
         int $$8 = this.texture.height;

         for(int $$9 = 0; $$9 <= 2 * $$5; ++$$9) {
            for(int $$10 = -$$9; $$10 <= $$9; ++$$10) {
               int $$11 = $$9 - Math.abs($$10);
               if ($$11 >= 0 && $$11 <= $$5 && $$10 * $$10 + $$11 * $$11 <= $$5 * $$5) {
                  if ($$11 != 0) {
                     this.tryBuildCell($$0, $$1, $$2, $$3, $$4, $$10, $$7, -$$11, $$8, $$6);
                  }

                  this.tryBuildCell($$0, $$1, $$2, $$3, $$4, $$10, $$7, $$11, $$8, $$6);
               }
            }
         }
      }
   }

   private void tryBuildCell(
      CloudRenderer.RelativeCameraPos $$0, ByteBuffer $$1, int $$2, int $$3, boolean $$4, int $$5, int $$6, int $$7, int $$8, long[] $$9
   ) {
      int $$10 = Math.floorMod($$2 + $$5, $$6);
      int $$11 = Math.floorMod($$3 + $$7, $$8);
      long $$12 = $$9[$$10 + $$11 * $$6];
      if ($$12 != 0L) {
         if ($$4) {
            this.buildExtrudedCell($$0, $$1, $$5, $$7, $$12);
         } else {
            this.buildFlatCell($$1, $$5, $$7);
         }
      }
   }

   private void buildFlatCell(ByteBuffer $$0, int $$1, int $$2) {
      this.encodeFace($$0, $$1, $$2, Direction.DOWN, 32);
   }

   private void encodeFace(ByteBuffer $$0, int $$1, int $$2, Direction $$3, int $$4) {
      int $$5 = $$3.get3DDataValue() | $$4;
      $$5 |= ($$1 & 1) << 7;
      $$5 |= ($$2 & 1) << 6;
      $$0.put((byte)($$1 >> 1)).put((byte)($$2 >> 1)).put((byte)$$5);
   }

   private void buildExtrudedCell(CloudRenderer.RelativeCameraPos $$0, ByteBuffer $$1, int $$2, int $$3, long $$4) {
      if ($$0 != CloudRenderer.RelativeCameraPos.BELOW_CLOUDS) {
         this.encodeFace($$1, $$2, $$3, Direction.UP, 0);
      }

      if ($$0 != CloudRenderer.RelativeCameraPos.ABOVE_CLOUDS) {
         this.encodeFace($$1, $$2, $$3, Direction.DOWN, 0);
      }

      if (isNorthEmpty($$4) && $$3 > 0) {
         this.encodeFace($$1, $$2, $$3, Direction.NORTH, 0);
      }

      if (isSouthEmpty($$4) && $$3 < 0) {
         this.encodeFace($$1, $$2, $$3, Direction.SOUTH, 0);
      }

      if (isWestEmpty($$4) && $$2 > 0) {
         this.encodeFace($$1, $$2, $$3, Direction.WEST, 0);
      }

      if (isEastEmpty($$4) && $$2 < 0) {
         this.encodeFace($$1, $$2, $$3, Direction.EAST, 0);
      }

      boolean $$5 = Math.abs($$2) <= 1 && Math.abs($$3) <= 1;
      if ($$5) {
         for(Direction $$6 : Direction.values()) {
            this.encodeFace($$1, $$2, $$3, $$6, 16);
         }
      }
   }

   public void markForRebuild() {
      this.needsRebuild = true;
   }

   public void endFrame() {
      this.ubo.rotate();
   }

   public void close() {
      this.ubo.close();
      if (this.utb != null) {
         this.utb.close();
      }
   }

   static enum RelativeCameraPos {
      ABOVE_CLOUDS,
      INSIDE_CLOUDS,
      BELOW_CLOUDS;
   }

   public static record TextureData(long[] cells, int width, int height) {
      final long[] cells;
      final int width;
      final int height;
   }
}
