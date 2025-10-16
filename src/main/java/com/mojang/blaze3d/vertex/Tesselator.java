package com.mojang.blaze3d.vertex;

import javax.annotation.Nullable;

public class Tesselator {
   private static final int MAX_BYTES = 786432;
   private final ByteBufferBuilder buffer;
   @Nullable
   private static Tesselator instance;

   public static void init() {
      if (instance != null) {
         throw new IllegalStateException("Tesselator has already been initialized");
      } else {
         instance = new Tesselator();
      }
   }

   public static Tesselator getInstance() {
      if (instance == null) {
         throw new IllegalStateException("Tesselator has not been initialized");
      } else {
         return instance;
      }
   }

   public Tesselator(int $$0) {
      this.buffer = new ByteBufferBuilder($$0);
   }

   public Tesselator() {
      this(786432);
   }

   public BufferBuilder begin(VertexFormat.Mode $$0, VertexFormat $$1) {
      return new BufferBuilder(this.buffer, $$0, $$1);
   }

   public void clear() {
      this.buffer.clear();
   }
}
