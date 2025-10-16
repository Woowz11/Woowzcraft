package net.minecraft.client.renderer.state;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ParticleFeatureRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class QuadParticleRenderState implements SubmitNodeCollector.ParticleGroupRenderer, ParticleGroupRenderState {
   private static final int INITIAL_PARTICLE_CAPACITY = 1024;
   private static final int FLOATS_PER_PARTICLE = 12;
   private static final int INTS_PER_PARTICLE = 2;
   private final Map<SingleQuadParticle.Layer, QuadParticleRenderState.Storage> particles = new HashMap();
   private int particleCount;

   public void add(
      SingleQuadParticle.Layer $$0,
      float $$1,
      float $$2,
      float $$3,
      float $$4,
      float $$5,
      float $$6,
      float $$7,
      float $$8,
      float $$9,
      float $$10,
      float $$11,
      float $$12,
      int $$13,
      int $$14
   ) {
      ((QuadParticleRenderState.Storage)this.particles.computeIfAbsent($$0, $$0x -> new QuadParticleRenderState.Storage()))
         .add($$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10, $$11, $$12, $$13, $$14);
      ++this.particleCount;
   }

   @Override
   public void clear() {
      this.particles.values().forEach(QuadParticleRenderState.Storage::clear);
      this.particleCount = 0;
   }

   @Nullable
   @Override
   public QuadParticleRenderState.PreparedBuffers prepare(ParticleFeatureRenderer.ParticleBufferCache $$0) {
      int $$1 = this.particleCount * 4;

      Object var13;
      try (ByteBufferBuilder $$2 = ByteBufferBuilder.exactlySized($$1 * DefaultVertexFormat.PARTICLE.getVertexSize())) {
         BufferBuilder $$3 = new BufferBuilder($$2, VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
         Map<SingleQuadParticle.Layer, QuadParticleRenderState.PreparedLayer> $$4 = new HashMap();
         int $$5 = 0;

         for(Entry<SingleQuadParticle.Layer, QuadParticleRenderState.Storage> $$6 : this.particles.entrySet()) {
            ((QuadParticleRenderState.Storage)$$6.getValue())
               .forEachParticle(
                  ($$1x, $$2x, $$3x, $$4x, $$5x, $$6, $$7, $$8x, $$9, $$10, $$11, $$12, $$13, $$14) -> this.renderRotatedQuad(
                        $$3, $$1x, $$2x, $$3x, $$4x, $$5x, $$6, $$7, $$8x, $$9, $$10, $$11, $$12, $$13, $$14
                     )
               );
            if (((QuadParticleRenderState.Storage)$$6.getValue()).count() > 0) {
               $$4.put(
                  (SingleQuadParticle.Layer)$$6.getKey(),
                  new QuadParticleRenderState.PreparedLayer($$5, ((QuadParticleRenderState.Storage)$$6.getValue()).count() * 6)
               );
            }

            $$5 += ((QuadParticleRenderState.Storage)$$6.getValue()).count() * 4;
         }

         MeshData $$7 = $$3.build();
         if ($$7 != null) {
            $$0.write($$7.vertexBuffer());
            RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS).getBuffer($$7.drawState().indexCount());
            GpuBufferSlice $$8 = RenderSystem.getDynamicUniforms()
               .writeTransform(
                  RenderSystem.getModelViewMatrix(),
                  new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                  new Vector3f(),
                  RenderSystem.getTextureMatrix(),
                  RenderSystem.getShaderLineWidth()
               );
            return new QuadParticleRenderState.PreparedBuffers($$7.drawState().indexCount(), $$8, $$4);
         }

         var13 = null;
      }

      return (QuadParticleRenderState.PreparedBuffers)var13;
   }

   @Override
   public void render(
      QuadParticleRenderState.PreparedBuffers $$0, ParticleFeatureRenderer.ParticleBufferCache $$1, RenderPass $$2, TextureManager $$3, boolean $$4
   ) {
      RenderSystem.AutoStorageIndexBuffer $$5 = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
      $$2.setVertexBuffer(0, $$1.get());
      $$2.setIndexBuffer($$5.getBuffer($$0.indexCount), $$5.type());
      $$2.setUniform("DynamicTransforms", $$0.dynamicTransforms);

      for(Entry<SingleQuadParticle.Layer, QuadParticleRenderState.PreparedLayer> $$6 : $$0.layers.entrySet()) {
         if ($$4 == ((SingleQuadParticle.Layer)$$6.getKey()).translucent()) {
            $$2.setPipeline(((SingleQuadParticle.Layer)$$6.getKey()).pipeline());
            $$2.bindSampler("Sampler0", $$3.getTexture(((SingleQuadParticle.Layer)$$6.getKey()).textureAtlasLocation()).getTextureView());
            $$2.drawIndexed(
               ((QuadParticleRenderState.PreparedLayer)$$6.getValue()).vertexOffset, 0, ((QuadParticleRenderState.PreparedLayer)$$6.getValue()).indexCount, 1
            );
         }
      }
   }

   protected void renderRotatedQuad(
      VertexConsumer $$0,
      float $$1,
      float $$2,
      float $$3,
      float $$4,
      float $$5,
      float $$6,
      float $$7,
      float $$8,
      float $$9,
      float $$10,
      float $$11,
      float $$12,
      int $$13,
      int $$14
   ) {
      Quaternionf $$15 = new Quaternionf($$4, $$5, $$6, $$7);
      this.renderVertex($$0, $$15, $$1, $$2, $$3, 1.0F, -1.0F, $$8, $$10, $$12, $$13, $$14);
      this.renderVertex($$0, $$15, $$1, $$2, $$3, 1.0F, 1.0F, $$8, $$10, $$11, $$13, $$14);
      this.renderVertex($$0, $$15, $$1, $$2, $$3, -1.0F, 1.0F, $$8, $$9, $$11, $$13, $$14);
      this.renderVertex($$0, $$15, $$1, $$2, $$3, -1.0F, -1.0F, $$8, $$9, $$12, $$13, $$14);
   }

   private void renderVertex(
      VertexConsumer $$0, Quaternionf $$1, float $$2, float $$3, float $$4, float $$5, float $$6, float $$7, float $$8, float $$9, int $$10, int $$11
   ) {
      Vector3f $$12 = new Vector3f($$5, $$6, 0.0F).rotate($$1).mul($$7).add($$2, $$3, $$4);
      $$0.addVertex($$12.x(), $$12.y(), $$12.z()).setUv($$8, $$9).setColor($$10).setLight($$11);
   }

   @Override
   public void submit(SubmitNodeCollector $$0, CameraRenderState $$1) {
      if (this.particleCount > 0) {
         $$0.submitParticleGroup(this);
      }
   }

   @FunctionalInterface
   public interface ParticleConsumer {
      void consume(
         float var1,
         float var2,
         float var3,
         float var4,
         float var5,
         float var6,
         float var7,
         float var8,
         float var9,
         float var10,
         float var11,
         float var12,
         int var13,
         int var14
      );
   }

   public static record PreparedBuffers(
      int indexCount, GpuBufferSlice dynamicTransforms, Map<SingleQuadParticle.Layer, QuadParticleRenderState.PreparedLayer> layers
   ) {
      final int indexCount;
      final GpuBufferSlice dynamicTransforms;
      final Map<SingleQuadParticle.Layer, QuadParticleRenderState.PreparedLayer> layers;
   }

   public static record PreparedLayer(int vertexOffset, int indexCount) {
      final int vertexOffset;
      final int indexCount;
   }

   static class Storage {
      private int capacity = 1024;
      private float[] floatValues = new float[12288];
      private int[] intValues = new int[2048];
      private int currentParticleIndex;

      public void add(
         float $$0,
         float $$1,
         float $$2,
         float $$3,
         float $$4,
         float $$5,
         float $$6,
         float $$7,
         float $$8,
         float $$9,
         float $$10,
         float $$11,
         int $$12,
         int $$13
      ) {
         if (this.currentParticleIndex >= this.capacity) {
            this.grow();
         }

         int $$14 = this.currentParticleIndex * 12;
         this.floatValues[$$14++] = $$0;
         this.floatValues[$$14++] = $$1;
         this.floatValues[$$14++] = $$2;
         this.floatValues[$$14++] = $$3;
         this.floatValues[$$14++] = $$4;
         this.floatValues[$$14++] = $$5;
         this.floatValues[$$14++] = $$6;
         this.floatValues[$$14++] = $$7;
         this.floatValues[$$14++] = $$8;
         this.floatValues[$$14++] = $$9;
         this.floatValues[$$14++] = $$10;
         this.floatValues[$$14] = $$11;
         $$14 = this.currentParticleIndex * 2;
         this.intValues[$$14++] = $$12;
         this.intValues[$$14] = $$13;
         ++this.currentParticleIndex;
      }

      public void forEachParticle(QuadParticleRenderState.ParticleConsumer $$0) {
         for(int $$1 = 0; $$1 < this.currentParticleIndex; ++$$1) {
            int $$2 = $$1 * 12;
            int $$3 = $$1 * 2;
            $$0.consume(
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2++],
               this.floatValues[$$2],
               this.intValues[$$3++],
               this.intValues[$$3]
            );
         }
      }

      public void clear() {
         this.currentParticleIndex = 0;
      }

      private void grow() {
         this.capacity *= 2;
         this.floatValues = Arrays.copyOf(this.floatValues, this.capacity * 12);
         this.intValues = Arrays.copyOf(this.intValues, this.capacity * 2);
      }

      public int count() {
         return this.currentParticleIndex;
      }
   }
}
