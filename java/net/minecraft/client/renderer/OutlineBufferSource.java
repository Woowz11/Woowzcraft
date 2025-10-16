package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;

public class OutlineBufferSource implements MultiBufferSource {
   private final MultiBufferSource.BufferSource outlineBufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
   private int outlineColor = -1;

   @Override
   public VertexConsumer getBuffer(RenderType $$0) {
      if ($$0.isOutline()) {
         VertexConsumer $$1 = this.outlineBufferSource.getBuffer($$0);
         return new OutlineBufferSource.EntityOutlineGenerator($$1, this.outlineColor);
      } else {
         Optional<RenderType> $$2 = $$0.outline();
         if ($$2.isPresent()) {
            VertexConsumer $$3 = this.outlineBufferSource.getBuffer((RenderType)$$2.get());
            return new OutlineBufferSource.EntityOutlineGenerator($$3, this.outlineColor);
         } else {
            throw new IllegalStateException("Can't render an outline for this rendertype!");
         }
      }
   }

   public void setColor(int $$0) {
      this.outlineColor = $$0;
   }

   public void endOutlineBatch() {
      this.outlineBufferSource.endBatch();
   }

   static record EntityOutlineGenerator(VertexConsumer delegate, int color) implements VertexConsumer {
      @Override
      public VertexConsumer addVertex(float $$0, float $$1, float $$2) {
         this.delegate.addVertex($$0, $$1, $$2).setColor(this.color);
         return this;
      }

      @Override
      public VertexConsumer setColor(int $$0, int $$1, int $$2, int $$3) {
         return this;
      }

      @Override
      public VertexConsumer setUv(float $$0, float $$1) {
         this.delegate.setUv($$0, $$1);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int $$0, int $$1) {
         return this;
      }

      @Override
      public VertexConsumer setUv2(int $$0, int $$1) {
         return this;
      }

      @Override
      public VertexConsumer setNormal(float $$0, float $$1, float $$2) {
         return this;
      }
   }
}
