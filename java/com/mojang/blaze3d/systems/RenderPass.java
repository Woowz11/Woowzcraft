package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;

@DontObfuscate
public interface RenderPass extends AutoCloseable {
   void pushDebugGroup(Supplier<String> var1);

   void popDebugGroup();

   void setPipeline(RenderPipeline var1);

   void bindSampler(String var1, @Nullable GpuTextureView var2);

   void setUniform(String var1, GpuBuffer var2);

   void setUniform(String var1, GpuBufferSlice var2);

   void enableScissor(int var1, int var2, int var3, int var4);

   void disableScissor();

   void setVertexBuffer(int var1, GpuBuffer var2);

   void setIndexBuffer(GpuBuffer var1, VertexFormat.IndexType var2);

   void drawIndexed(int var1, int var2, int var3, int var4);

   <T> void drawMultipleIndexed(
      Collection<RenderPass.Draw<T>> var1, @Nullable GpuBuffer var2, @Nullable VertexFormat.IndexType var3, Collection<String> var4, T var5
   );

   void draw(int var1, int var2);

   void close();

   public static record Draw<T>(
      int slot,
      GpuBuffer vertexBuffer,
      @Nullable GpuBuffer indexBuffer,
      @Nullable VertexFormat.IndexType indexType,
      int firstIndex,
      int indexCount,
      @Nullable BiConsumer<T, RenderPass.UniformUploader> uniformUploaderConsumer
   ) {
      public Draw(int $$0, GpuBuffer $$1, GpuBuffer $$2, VertexFormat.IndexType $$3, int $$4, int $$5) {
         this($$0, $$1, $$2, $$3, $$4, $$5, null);
      }
   }

   public interface UniformUploader {
      void upload(String var1, GpuBufferSlice var2);
   }
}
