package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.GraphicsWorkarounds;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;

@DontObfuscate
public class VertexFormat {
   public static final int UNKNOWN_ELEMENT = -1;
   private final List<VertexFormatElement> elements;
   private final List<String> names;
   private final int vertexSize;
   private final int elementsMask;
   private final int[] offsetsByElement = new int[32];
   @Nullable
   private GpuBuffer immediateDrawVertexBuffer;
   @Nullable
   private GpuBuffer immediateDrawIndexBuffer;

   VertexFormat(List<VertexFormatElement> $$0, List<String> $$1, IntList $$2, int $$3) {
      this.elements = $$0;
      this.names = $$1;
      this.vertexSize = $$3;
      this.elementsMask = $$0.stream().mapToInt(VertexFormatElement::mask).reduce(0, ($$0x, $$1x) -> $$0x | $$1x);

      for(int $$4 = 0; $$4 < this.offsetsByElement.length; ++$$4) {
         VertexFormatElement $$5 = VertexFormatElement.byId($$4);
         int $$6 = $$5 != null ? $$0.indexOf($$5) : -1;
         this.offsetsByElement[$$4] = $$6 != -1 ? $$2.getInt($$6) : -1;
      }
   }

   public static VertexFormat.Builder builder() {
      return new VertexFormat.Builder();
   }

   public String toString() {
      return "VertexFormat" + this.names;
   }

   public int getVertexSize() {
      return this.vertexSize;
   }

   public List<VertexFormatElement> getElements() {
      return this.elements;
   }

   public List<String> getElementAttributeNames() {
      return this.names;
   }

   public int[] getOffsetsByElement() {
      return this.offsetsByElement;
   }

   public int getOffset(VertexFormatElement $$0) {
      return this.offsetsByElement[$$0.id()];
   }

   public boolean contains(VertexFormatElement $$0) {
      return (this.elementsMask & $$0.mask()) != 0;
   }

   public int getElementsMask() {
      return this.elementsMask;
   }

   public String getElementName(VertexFormatElement $$0) {
      int $$1 = this.elements.indexOf($$0);
      if ($$1 == -1) {
         throw new IllegalArgumentException($$0 + " is not contained in format");
      } else {
         return (String)this.names.get($$1);
      }
   }

   public boolean equals(Object $$0) {
      if (this == $$0) {
         return true;
      } else {
         if ($$0 instanceof VertexFormat $$1
            && this.elementsMask == $$1.elementsMask
            && this.vertexSize == $$1.vertexSize
            && this.names.equals($$1.names)
            && Arrays.equals(this.offsetsByElement, $$1.offsetsByElement)) {
            return true;
         }

         return false;
      }
   }

   public int hashCode() {
      return this.elementsMask * 31 + Arrays.hashCode(this.offsetsByElement);
   }

   private static GpuBuffer uploadToBuffer(@Nullable GpuBuffer $$0, ByteBuffer $$1, int $$2, Supplier<String> $$3) {
      GpuDevice $$4 = RenderSystem.getDevice();
      if (GraphicsWorkarounds.get($$4).alwaysCreateFreshImmediateBuffer()) {
         if ($$0 != null) {
            $$0.close();
         }

         return $$4.createBuffer($$3, $$2, $$1);
      } else {
         if ($$0 == null) {
            $$0 = $$4.createBuffer($$3, $$2, $$1);
         } else {
            CommandEncoder $$5 = $$4.createCommandEncoder();
            if ($$0.size() < $$1.remaining()) {
               $$0.close();
               $$0 = $$4.createBuffer($$3, $$2, $$1);
            } else {
               $$5.writeToBuffer($$0.slice(), $$1);
            }
         }

         return $$0;
      }
   }

   public GpuBuffer uploadImmediateVertexBuffer(ByteBuffer $$0) {
      this.immediateDrawVertexBuffer = uploadToBuffer(this.immediateDrawVertexBuffer, $$0, 40, () -> "Immediate vertex buffer for " + this);
      return this.immediateDrawVertexBuffer;
   }

   public GpuBuffer uploadImmediateIndexBuffer(ByteBuffer $$0) {
      this.immediateDrawIndexBuffer = uploadToBuffer(this.immediateDrawIndexBuffer, $$0, 72, () -> "Immediate index buffer for " + this);
      return this.immediateDrawIndexBuffer;
   }

   @DontObfuscate
   public static class Builder {
      private final ImmutableMap.Builder<String, VertexFormatElement> elements = ImmutableMap.builder();
      private final IntList offsets = new IntArrayList();
      private int offset;

      Builder() {
      }

      public VertexFormat.Builder add(String $$0, VertexFormatElement $$1) {
         this.elements.put($$0, $$1);
         this.offsets.add(this.offset);
         this.offset += $$1.byteSize();
         return this;
      }

      public VertexFormat.Builder padding(int $$0) {
         this.offset += $$0;
         return this;
      }

      public VertexFormat build() {
         ImmutableMap<String, VertexFormatElement> $$0 = this.elements.buildOrThrow();
         ImmutableList<VertexFormatElement> $$1 = $$0.values().asList();
         ImmutableList<String> $$2 = $$0.keySet().asList();
         return new VertexFormat($$1, $$2, this.offsets, this.offset);
      }
   }

   public static enum IndexType {
      SHORT(2),
      INT(4);

      public final int bytes;

      private IndexType(final int param3) {
         this.bytes = $$0;
      }

      public static VertexFormat.IndexType least(int $$0) {
         return ($$0 & -65536) != 0 ? INT : SHORT;
      }
   }

   public static enum Mode {
      LINES(2, 2, false),
      LINE_STRIP(2, 1, true),
      DEBUG_LINES(2, 2, false),
      DEBUG_LINE_STRIP(2, 1, true),
      TRIANGLES(3, 3, false),
      TRIANGLE_STRIP(3, 1, true),
      TRIANGLE_FAN(3, 1, true),
      QUADS(4, 4, false);

      public final int primitiveLength;
      public final int primitiveStride;
      public final boolean connectedPrimitives;

      private Mode(final int param3, final int param4, final boolean param5) {
         this.primitiveLength = $$0;
         this.primitiveStride = $$1;
         this.connectedPrimitives = $$2;
      }

      public int indexCount(int $$0) {
         return switch(this.ordinal()) {
            case 0, 7 -> $$0 / 4 * 6;
            case 1, 2, 3, 4, 5, 6 -> $$0;
            default -> 0;
         };
      }
   }
}
