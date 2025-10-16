package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.datafixers.util.Pair;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Map.Entry;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.system.MemoryStack;

public class PostPass implements AutoCloseable {
   private static final int UBO_SIZE_PER_SAMPLER = new Std140SizeCalculator().putVec2().get();
   private final String name;
   private final RenderPipeline pipeline;
   private final ResourceLocation outputTargetId;
   private final Map<String, GpuBuffer> customUniforms = new HashMap();
   private final MappableRingBuffer infoUbo;
   private final List<PostPass.Input> inputs;

   public PostPass(RenderPipeline $$0, ResourceLocation $$1, Map<String, List<UniformValue>> $$2, List<PostPass.Input> $$3) {
      this.pipeline = $$0;
      this.name = $$0.getLocation().toString();
      this.outputTargetId = $$1;
      this.inputs = $$3;

      for(Entry<String, List<UniformValue>> $$4 : $$2.entrySet()) {
         List<UniformValue> $$5 = (List)$$4.getValue();
         if (!$$5.isEmpty()) {
            Std140SizeCalculator $$6 = new Std140SizeCalculator();

            for(UniformValue $$7 : $$5) {
               $$7.addSize($$6);
            }

            int $$8 = $$6.get();

            try (MemoryStack $$9 = MemoryStack.stackPush()) {
               Std140Builder $$10 = Std140Builder.onStack($$9, $$8);

               for(UniformValue $$11 : $$5) {
                  $$11.writeTo($$10);
               }

               this.customUniforms
                  .put((String)$$4.getKey(), RenderSystem.getDevice().createBuffer(() -> this.name + " / " + (String)$$4.getKey(), 128, $$10.get()));
            }
         }
      }

      this.infoUbo = new MappableRingBuffer(() -> this.name + " SamplerInfo", 130, ($$3.size() + 1) * UBO_SIZE_PER_SAMPLER);
   }

   public void addToFrame(FrameGraphBuilder $$0, Map<ResourceLocation, ResourceHandle<RenderTarget>> $$1, GpuBufferSlice $$2) {
      FramePass $$3 = $$0.addPass(this.name);

      for(PostPass.Input $$4 : this.inputs) {
         $$4.addToPass($$3, $$1);
      }

      ResourceHandle<RenderTarget> $$5 = (ResourceHandle)$$1.computeIfPresent(this.outputTargetId, ($$1x, $$2x) -> $$3.readsAndWrites($$2x));
      if ($$5 == null) {
         throw new IllegalStateException("Missing handle for target " + this.outputTargetId);
      } else {
         $$3.executes(
            () -> {
               RenderTarget $$3xx = $$5.get();
               RenderSystem.backupProjectionMatrix();
               RenderSystem.setProjectionMatrix($$2, ProjectionType.ORTHOGRAPHIC);
               CommandEncoder $$4xx = RenderSystem.getDevice().createCommandEncoder();
               List<Pair<String, GpuTextureView>> $$5 = this.inputs.stream().map($$1xx -> Pair.of($$1xx.samplerName(), $$1xx.texture($$1))).toList();
   
               try (GpuBuffer.MappedView $$6 = $$4xx.mapBuffer(this.infoUbo.currentBuffer(), false, true)) {
                  Std140Builder $$7 = Std140Builder.intoBuffer($$6.data());
                  $$7.putVec2((float)$$3xx.width, (float)$$3xx.height);
   
                  for(Pair<String, GpuTextureView> $$8 : $$5) {
                     $$7.putVec2((float)$$8.getSecond().getWidth(0), (float)$$8.getSecond().getHeight(0));
                  }
               }
   
               try (RenderPass $$9 = $$4xx.createRenderPass(
                     () -> "Post pass " + this.name,
                     $$3xx.getColorTextureView(),
                     OptionalInt.empty(),
                     $$3xx.useDepth ? $$3xx.getDepthTextureView() : null,
                     OptionalDouble.empty()
                  )) {
                  $$9.setPipeline(this.pipeline);
                  RenderSystem.bindDefaultUniforms($$9);
                  $$9.setUniform("SamplerInfo", this.infoUbo.currentBuffer());
   
                  for(Entry<String, GpuBuffer> $$10 : this.customUniforms.entrySet()) {
                     $$9.setUniform((String)$$10.getKey(), (GpuBuffer)$$10.getValue());
                  }
   
                  for(Pair<String, GpuTextureView> $$11 : $$5) {
                     $$9.bindSampler((String)$$11.getFirst() + "Sampler", $$11.getSecond());
                  }
   
                  $$9.draw(0, 3);
               }
   
               this.infoUbo.rotate();
               RenderSystem.restoreProjectionMatrix();
   
               for(PostPass.Input $$12 : this.inputs) {
                  $$12.cleanup($$1);
               }
            }
         );
      }
   }

   public void close() {
      for(GpuBuffer $$0 : this.customUniforms.values()) {
         $$0.close();
      }

      this.infoUbo.close();
   }

   public interface Input {
      void addToPass(FramePass var1, Map<ResourceLocation, ResourceHandle<RenderTarget>> var2);

      default void cleanup(Map<ResourceLocation, ResourceHandle<RenderTarget>> $$0) {
      }

      GpuTextureView texture(Map<ResourceLocation, ResourceHandle<RenderTarget>> var1);

      String samplerName();
   }

   public static record TargetInput(String samplerName, ResourceLocation targetId, boolean depthBuffer, boolean bilinear) implements PostPass.Input {
      private ResourceHandle<RenderTarget> getHandle(Map<ResourceLocation, ResourceHandle<RenderTarget>> $$0) {
         ResourceHandle<RenderTarget> $$1 = (ResourceHandle)$$0.get(this.targetId);
         if ($$1 == null) {
            throw new IllegalStateException("Missing handle for target " + this.targetId);
         } else {
            return $$1;
         }
      }

      @Override
      public void addToPass(FramePass $$0, Map<ResourceLocation, ResourceHandle<RenderTarget>> $$1) {
         $$0.reads(this.getHandle($$1));
      }

      @Override
      public void cleanup(Map<ResourceLocation, ResourceHandle<RenderTarget>> $$0) {
         if (this.bilinear) {
            this.getHandle($$0).get().setFilterMode(FilterMode.NEAREST);
         }
      }

      @Override
      public GpuTextureView texture(Map<ResourceLocation, ResourceHandle<RenderTarget>> $$0) {
         ResourceHandle<RenderTarget> $$1 = this.getHandle($$0);
         RenderTarget $$2 = $$1.get();
         $$2.setFilterMode(this.bilinear ? FilterMode.LINEAR : FilterMode.NEAREST);
         GpuTextureView $$3 = this.depthBuffer ? $$2.getDepthTextureView() : $$2.getColorTextureView();
         if ($$3 == null) {
            throw new IllegalStateException("Missing " + (this.depthBuffer ? "depth" : "color") + "texture for target " + this.targetId);
         } else {
            return $$3;
         }
      }
   }

   public static record TextureInput(String samplerName, AbstractTexture texture, int width, int height) implements PostPass.Input {
      @Override
      public void addToPass(FramePass $$0, Map<ResourceLocation, ResourceHandle<RenderTarget>> $$1) {
      }

      @Override
      public GpuTextureView texture(Map<ResourceLocation, ResourceHandle<RenderTarget>> $$0) {
         return this.texture.getTextureView();
      }
   }
}
