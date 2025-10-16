package com.mojang.blaze3d.resource;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;

public record RenderTargetDescriptor(int width, int height, boolean useDepth, int clearColor) implements ResourceDescriptor<RenderTarget> {
   public RenderTarget allocate() {
      return new TextureTarget(null, this.width, this.height, this.useDepth);
   }

   public void prepare(RenderTarget $$0) {
      if (this.useDepth) {
         RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures($$0.getColorTexture(), this.clearColor, $$0.getDepthTexture(), 1.0);
      } else {
         RenderSystem.getDevice().createCommandEncoder().clearColorTexture($$0.getColorTexture(), this.clearColor);
      }
   }

   public void free(RenderTarget $$0) {
      $$0.destroyBuffers();
   }

   @Override
   public boolean canUsePhysicalResource(ResourceDescriptor<?> $$0) {
      if (!($$0 instanceof RenderTargetDescriptor)) {
         return false;
      } else {
         RenderTargetDescriptor $$1 = (RenderTargetDescriptor)$$0;
         return this.width == $$1.width && this.height == $$1.height && this.useDepth == $$1.useDepth;
      }
   }
}
