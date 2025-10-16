package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import javax.annotation.Nullable;

public class GlTexture extends GpuTexture {
   protected final int id;
   private final Int2IntMap fboCache = new Int2IntOpenHashMap();
   protected boolean closed;
   protected boolean modesDirty = true;
   private int views;

   protected GlTexture(int $$0, String $$1, TextureFormat $$2, int $$3, int $$4, int $$5, int $$6, int $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      this.id = $$7;
   }

   @Override
   public void close() {
      if (!this.closed) {
         this.closed = true;
         if (this.views == 0) {
            this.destroyImmediately();
         }
      }
   }

   private void destroyImmediately() {
      GlStateManager._deleteTexture(this.id);
      IntIterator var1 = this.fboCache.values().iterator();

      while(var1.hasNext()) {
         int $$0 = var1.next();
         GlStateManager._glDeleteFramebuffers($$0);
      }
   }

   @Override
   public boolean isClosed() {
      return this.closed;
   }

   public int getFbo(DirectStateAccess $$0, @Nullable GpuTexture $$1) {
      int $$2 = $$1 == null ? 0 : ((GlTexture)$$1).id;
      return this.fboCache.computeIfAbsent($$2, (Int2IntFunction)($$2x -> {
         int $$3 = $$0.createFrameBufferObject();
         $$0.bindFrameBufferTextures($$3, this.id, $$2, 0, 0);
         return $$3;
      }));
   }

   public void flushModeChanges(int $$0) {
      if (this.modesDirty) {
         GlStateManager._texParameter($$0, 10242, GlConst.toGl(this.addressModeU));
         GlStateManager._texParameter($$0, 10243, GlConst.toGl(this.addressModeV));
         switch(this.minFilter) {
            case NEAREST:
               GlStateManager._texParameter($$0, 10241, this.useMipmaps ? 9986 : 9728);
               break;
            case LINEAR:
               GlStateManager._texParameter($$0, 10241, this.useMipmaps ? 9987 : 9729);
         }

         switch(this.magFilter) {
            case NEAREST:
               GlStateManager._texParameter($$0, 10240, 9728);
               break;
            case LINEAR:
               GlStateManager._texParameter($$0, 10240, 9729);
         }

         this.modesDirty = false;
      }
   }

   public int glId() {
      return this.id;
   }

   @Override
   public void setAddressMode(AddressMode $$0, AddressMode $$1) {
      super.setAddressMode($$0, $$1);
      this.modesDirty = true;
   }

   @Override
   public void setTextureFilter(FilterMode $$0, FilterMode $$1, boolean $$2) {
      super.setTextureFilter($$0, $$1, $$2);
      this.modesDirty = true;
   }

   @Override
   public void setUseMipmaps(boolean $$0) {
      super.setUseMipmaps($$0);
      this.modesDirty = true;
   }

   public void addViews() {
      ++this.views;
   }

   public void removeViews() {
      --this.views;
      if (this.closed && this.views == 0) {
         this.destroyImmediately();
      }
   }
}
