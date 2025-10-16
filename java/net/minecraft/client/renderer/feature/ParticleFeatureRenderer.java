package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Queue;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureManager;

public class ParticleFeatureRenderer implements AutoCloseable {
   private final Queue<ParticleFeatureRenderer.ParticleBufferCache> availableBuffers = new ArrayDeque();
   private final List<ParticleFeatureRenderer.ParticleBufferCache> usedBuffers = new ArrayList();

   public void render(SubmitNodeCollection $$0) {
      if (!$$0.getParticleGroupRenderers().isEmpty()) {
         GpuDevice $$1 = RenderSystem.getDevice();
         Minecraft $$2 = Minecraft.getInstance();
         TextureManager $$3 = $$2.getTextureManager();
         RenderTarget $$4 = $$2.getMainRenderTarget();
         RenderTarget $$5 = $$2.levelRenderer.getParticlesTarget();

         for(SubmitNodeCollector.ParticleGroupRenderer $$6 : $$0.getParticleGroupRenderers()) {
            ParticleFeatureRenderer.ParticleBufferCache $$7 = (ParticleFeatureRenderer.ParticleBufferCache)this.availableBuffers.poll();
            if ($$7 == null) {
               $$7 = new ParticleFeatureRenderer.ParticleBufferCache();
            }

            this.usedBuffers.add($$7);
            QuadParticleRenderState.PreparedBuffers $$8 = $$6.prepare($$7);
            if ($$8 != null) {
               try (RenderPass $$9 = $$1.createCommandEncoder()
                     .createRenderPass(
                        () -> "Particles - Main", $$4.getColorTextureView(), OptionalInt.empty(), $$4.getDepthTextureView(), OptionalDouble.empty()
                     )) {
                  this.prepareRenderPass($$9);
                  $$6.render($$8, $$7, $$9, $$3, false);
                  if ($$5 == null) {
                     $$6.render($$8, $$7, $$9, $$3, true);
                  }
               }

               if ($$5 != null) {
                  try (RenderPass $$10 = $$1.createCommandEncoder()
                        .createRenderPass(
                           () -> "Particles - Transparent", $$5.getColorTextureView(), OptionalInt.empty(), $$5.getDepthTextureView(), OptionalDouble.empty()
                        )) {
                     this.prepareRenderPass($$10);
                     $$6.render($$8, $$7, $$10, $$3, true);
                  }
               }
            }
         }
      }
   }

   public void endFrame() {
      for(ParticleFeatureRenderer.ParticleBufferCache $$0 : this.usedBuffers) {
         $$0.rotate();
      }

      this.availableBuffers.addAll(this.usedBuffers);
      this.usedBuffers.clear();
   }

   private void prepareRenderPass(RenderPass $$0) {
      $$0.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
      $$0.setUniform("Fog", RenderSystem.getShaderFog());
      $$0.bindSampler("Sampler2", Minecraft.getInstance().gameRenderer.lightTexture().getTextureView());
   }

   public void close() {
      this.availableBuffers.forEach(ParticleFeatureRenderer.ParticleBufferCache::close);
   }

   public static class ParticleBufferCache implements AutoCloseable {
      @Nullable
      private MappableRingBuffer ringBuffer;

      public void write(ByteBuffer $$0) {
         if (this.ringBuffer == null || this.ringBuffer.size() < $$0.remaining()) {
            if (this.ringBuffer != null) {
               this.ringBuffer.close();
            }

            this.ringBuffer = new MappableRingBuffer(() -> "Particle Vertices", 34, $$0.remaining());
         }

         try (GpuBuffer.MappedView $$1 = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.ringBuffer.currentBuffer().slice(), false, true)) {
            $$1.data().put($$0);
         }
      }

      public GpuBuffer get() {
         if (this.ringBuffer == null) {
            throw new IllegalStateException("Can't get buffer before it's made");
         } else {
            return this.ringBuffer.currentBuffer();
         }
      }

      void rotate() {
         if (this.ringBuffer != null) {
            this.ringBuffer.rotate();
         }
      }

      public void close() {
         if (this.ringBuffer != null) {
            this.ringBuffer.close();
         }
      }
   }
}
