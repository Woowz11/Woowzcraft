package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.textures.TextureFormat;

public sealed interface Uniform extends AutoCloseable permits Uniform.Ubo, Uniform.Utb, Uniform.Sampler {
   default void close() {
   }

   public static record Sampler(int location, int samplerIndex) implements Uniform {
   }

   public static record Ubo(int blockBinding) implements Uniform {
   }

   public static record Utb(int location, int samplerIndex, TextureFormat format, int texture) implements Uniform {
      public Utb(int $$0, int $$1, TextureFormat $$2) {
         this($$0, $$1, $$2, GlStateManager._genTexture());
      }

      @Override
      public void close() {
         GlStateManager._deleteTexture(this.texture);
      }
   }
}
