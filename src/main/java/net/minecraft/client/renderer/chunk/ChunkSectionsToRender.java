package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.EnumMap;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;

public record ChunkSectionsToRender(
   EnumMap<ChunkSectionLayer, List<RenderPass.Draw<GpuBufferSlice[]>>> drawsPerLayer, int maxIndicesRequired, GpuBufferSlice[] dynamicTransforms
) {
   public void renderGroup(ChunkSectionLayerGroup $$0) {
      RenderSystem.AutoStorageIndexBuffer $$1 = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
      GpuBuffer $$2 = this.maxIndicesRequired == 0 ? null : $$1.getBuffer(this.maxIndicesRequired);
      VertexFormat.IndexType $$3 = this.maxIndicesRequired == 0 ? null : $$1.type();
      ChunkSectionLayer[] $$4 = $$0.layers();
      Minecraft $$5 = Minecraft.getInstance();
      boolean $$6 = SharedConstants.DEBUG_HOTKEYS && $$5.wireframe;
      RenderTarget $$7 = $$0.outputTarget();

      try (RenderPass $$8 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(
               () -> "Section layers for " + $$0.label(), $$7.getColorTextureView(), OptionalInt.empty(), $$7.getDepthTextureView(), OptionalDouble.empty()
            )) {
         RenderSystem.bindDefaultUniforms($$8);
         $$8.bindSampler("Sampler2", $$5.gameRenderer.lightTexture().getTextureView());

         for(ChunkSectionLayer $$9 : $$4) {
            List<RenderPass.Draw<GpuBufferSlice[]>> $$10 = (List)this.drawsPerLayer.get($$9);
            if (!$$10.isEmpty()) {
               if ($$9 == ChunkSectionLayer.TRANSLUCENT) {
                  $$10 = $$10.reversed();
               }

               $$8.setPipeline($$6 ? RenderPipelines.WIREFRAME : $$9.pipeline());
               $$8.bindSampler("Sampler0", $$9.textureView());
               $$8.drawMultipleIndexed($$10, $$2, $$3, List.of("DynamicTransforms"), this.dynamicTransforms);
            }
         }
      }
   }
}
