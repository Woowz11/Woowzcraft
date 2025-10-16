package com.mojang.blaze3d.vertex;

import it.unimi.dsi.fastutil.ints.IntConsumer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import javax.annotation.Nullable;
import org.apache.commons.lang3.mutable.MutableLong;
import org.lwjgl.system.MemoryUtil;

public class MeshData implements AutoCloseable {
   private final ByteBufferBuilder.Result vertexBuffer;
   @Nullable
   private ByteBufferBuilder.Result indexBuffer;
   private final MeshData.DrawState drawState;

   public MeshData(ByteBufferBuilder.Result $$0, MeshData.DrawState $$1) {
      this.vertexBuffer = $$0;
      this.drawState = $$1;
   }

   private static CompactVectorArray unpackQuadCentroids(ByteBuffer $$0, int $$1, VertexFormat $$2) {
      int $$3 = $$2.getOffset(VertexFormatElement.POSITION);
      if ($$3 == -1) {
         throw new IllegalArgumentException("Cannot identify quad centers with no position element");
      } else {
         FloatBuffer $$4 = $$0.asFloatBuffer();
         int $$5 = $$2.getVertexSize() / 4;
         int $$6 = $$5 * 4;
         int $$7 = $$1 / 4;
         CompactVectorArray $$8 = new CompactVectorArray($$7);

         for(int $$9 = 0; $$9 < $$7; ++$$9) {
            int $$10 = $$9 * $$6 + $$3;
            int $$11 = $$10 + $$5 * 2;
            float $$12 = $$4.get($$10 + 0);
            float $$13 = $$4.get($$10 + 1);
            float $$14 = $$4.get($$10 + 2);
            float $$15 = $$4.get($$11 + 0);
            float $$16 = $$4.get($$11 + 1);
            float $$17 = $$4.get($$11 + 2);
            float $$18 = ($$12 + $$15) / 2.0F;
            float $$19 = ($$13 + $$16) / 2.0F;
            float $$20 = ($$14 + $$17) / 2.0F;
            $$8.set($$9, $$18, $$19, $$20);
         }

         return $$8;
      }
   }

   public ByteBuffer vertexBuffer() {
      return this.vertexBuffer.byteBuffer();
   }

   @Nullable
   public ByteBuffer indexBuffer() {
      return this.indexBuffer != null ? this.indexBuffer.byteBuffer() : null;
   }

   public MeshData.DrawState drawState() {
      return this.drawState;
   }

   @Nullable
   public MeshData.SortState sortQuads(ByteBufferBuilder $$0, VertexSorting $$1) {
      if (this.drawState.mode() != VertexFormat.Mode.QUADS) {
         return null;
      } else {
         CompactVectorArray $$2 = unpackQuadCentroids(this.vertexBuffer.byteBuffer(), this.drawState.vertexCount(), this.drawState.format());
         MeshData.SortState $$3 = new MeshData.SortState($$2, this.drawState.indexType());
         this.indexBuffer = $$3.buildSortedIndexBuffer($$0, $$1);
         return $$3;
      }
   }

   public void close() {
      this.vertexBuffer.close();
      if (this.indexBuffer != null) {
         this.indexBuffer.close();
      }
   }

   public static record DrawState(VertexFormat format, int vertexCount, int indexCount, VertexFormat.Mode mode, VertexFormat.IndexType indexType) {
   }

   public static record SortState(CompactVectorArray centroids, VertexFormat.IndexType indexType) {
      @Nullable
      public ByteBufferBuilder.Result buildSortedIndexBuffer(ByteBufferBuilder $$0, VertexSorting $$1) {
         int[] $$2 = $$1.sort(this.centroids);
         long $$3 = $$0.reserve($$2.length * 6 * this.indexType.bytes);
         IntConsumer $$4 = this.indexWriter($$3, this.indexType);

         for(int $$5 : $$2) {
            $$4.accept($$5 * 4 + 0);
            $$4.accept($$5 * 4 + 1);
            $$4.accept($$5 * 4 + 2);
            $$4.accept($$5 * 4 + 2);
            $$4.accept($$5 * 4 + 3);
            $$4.accept($$5 * 4 + 0);
         }

         return $$0.build();
      }

      private IntConsumer indexWriter(long $$0, VertexFormat.IndexType $$1) {
         MutableLong $$2 = new MutableLong($$0);

         return switch($$1) {
            case SHORT -> $$1x -> MemoryUtil.memPutShort($$2.getAndAdd(2L), (short)$$1x);
            case INT -> $$1x -> MemoryUtil.memPutInt($$2.getAndAdd(4L), $$1x);
            default -> throw new MatchException(null, null);
         };
      }
   }
}
