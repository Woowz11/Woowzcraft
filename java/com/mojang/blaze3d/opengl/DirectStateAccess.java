package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.GraphicsWorkarounds;
import java.nio.ByteBuffer;
import java.util.Set;
import javax.annotation.Nullable;
import org.lwjgl.opengl.ARBBufferStorage;
import org.lwjgl.opengl.ARBDirectStateAccess;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GLCapabilities;

public abstract class DirectStateAccess {
   public static DirectStateAccess create(GLCapabilities $$0, Set<String> $$1, GraphicsWorkarounds $$2) {
      if ($$0.GL_ARB_direct_state_access && GlDevice.USE_GL_ARB_direct_state_access && !$$2.isGlOnDx12()) {
         $$1.add("GL_ARB_direct_state_access");
         return new DirectStateAccess.Core();
      } else {
         return new DirectStateAccess.Emulated();
      }
   }

   abstract int createBuffer();

   abstract void bufferData(int var1, long var2, int var4);

   abstract void bufferData(int var1, ByteBuffer var2, int var3);

   abstract void bufferSubData(int var1, int var2, ByteBuffer var3, int var4);

   abstract void bufferStorage(int var1, long var2, int var4);

   abstract void bufferStorage(int var1, ByteBuffer var2, int var3);

   @Nullable
   abstract ByteBuffer mapBufferRange(int var1, int var2, int var3, int var4, int var5);

   abstract void unmapBuffer(int var1, int var2);

   abstract int createFrameBufferObject();

   abstract void bindFrameBufferTextures(int var1, int var2, int var3, int var4, int var5);

   abstract void blitFrameBuffers(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, int var11, int var12);

   abstract void flushMappedBufferRange(int var1, int var2, int var3, int var4);

   abstract void copyBufferSubData(int var1, int var2, int var3, int var4, int var5);

   static class Core extends DirectStateAccess {
      @Override
      int createBuffer() {
         GlStateManager.incrementTrackedBuffers();
         return ARBDirectStateAccess.glCreateBuffers();
      }

      @Override
      void bufferData(int $$0, long $$1, int $$2) {
         ARBDirectStateAccess.glNamedBufferData($$0, $$1, GlConst.bufferUsageToGlEnum($$2));
      }

      @Override
      void bufferData(int $$0, ByteBuffer $$1, int $$2) {
         ARBDirectStateAccess.glNamedBufferData($$0, $$1, GlConst.bufferUsageToGlEnum($$2));
      }

      @Override
      void bufferSubData(int $$0, int $$1, ByteBuffer $$2, int $$3) {
         ARBDirectStateAccess.glNamedBufferSubData($$0, (long)$$1, $$2);
      }

      @Override
      void bufferStorage(int $$0, long $$1, int $$2) {
         ARBDirectStateAccess.glNamedBufferStorage($$0, $$1, GlConst.bufferUsageToGlFlag($$2));
      }

      @Override
      void bufferStorage(int $$0, ByteBuffer $$1, int $$2) {
         ARBDirectStateAccess.glNamedBufferStorage($$0, $$1, GlConst.bufferUsageToGlFlag($$2));
      }

      @Nullable
      @Override
      ByteBuffer mapBufferRange(int $$0, int $$1, int $$2, int $$3, int $$4) {
         return ARBDirectStateAccess.glMapNamedBufferRange($$0, (long)$$1, (long)$$2, $$3);
      }

      @Override
      void unmapBuffer(int $$0, int $$1) {
         ARBDirectStateAccess.glUnmapNamedBuffer($$0);
      }

      @Override
      public int createFrameBufferObject() {
         return ARBDirectStateAccess.glCreateFramebuffers();
      }

      @Override
      public void bindFrameBufferTextures(int $$0, int $$1, int $$2, int $$3, int $$4) {
         ARBDirectStateAccess.glNamedFramebufferTexture($$0, 36064, $$1, $$3);
         ARBDirectStateAccess.glNamedFramebufferTexture($$0, 36096, $$2, $$3);
         if ($$4 != 0) {
            GlStateManager._glBindFramebuffer($$4, $$0);
         }
      }

      @Override
      public void blitFrameBuffers(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, int $$7, int $$8, int $$9, int $$10, int $$11) {
         ARBDirectStateAccess.glBlitNamedFramebuffer($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10, $$11);
      }

      @Override
      void flushMappedBufferRange(int $$0, int $$1, int $$2, int $$3) {
         ARBDirectStateAccess.glFlushMappedNamedBufferRange($$0, (long)$$1, (long)$$2);
      }

      @Override
      void copyBufferSubData(int $$0, int $$1, int $$2, int $$3, int $$4) {
         ARBDirectStateAccess.glCopyNamedBufferSubData($$0, $$1, (long)$$2, (long)$$3, (long)$$4);
      }
   }

   static class Emulated extends DirectStateAccess {
      private int selectBufferBindTarget(int $$0) {
         if (($$0 & 32) != 0) {
            return 34962;
         } else if (($$0 & 64) != 0) {
            return 34963;
         } else {
            return ($$0 & 128) != 0 ? 35345 : 36663;
         }
      }

      @Override
      int createBuffer() {
         return GlStateManager._glGenBuffers();
      }

      @Override
      void bufferData(int $$0, long $$1, int $$2) {
         int $$3 = this.selectBufferBindTarget($$2);
         GlStateManager._glBindBuffer($$3, $$0);
         GlStateManager._glBufferData($$3, $$1, GlConst.bufferUsageToGlEnum($$2));
         GlStateManager._glBindBuffer($$3, 0);
      }

      @Override
      void bufferData(int $$0, ByteBuffer $$1, int $$2) {
         int $$3 = this.selectBufferBindTarget($$2);
         GlStateManager._glBindBuffer($$3, $$0);
         GlStateManager._glBufferData($$3, $$1, GlConst.bufferUsageToGlEnum($$2));
         GlStateManager._glBindBuffer($$3, 0);
      }

      @Override
      void bufferSubData(int $$0, int $$1, ByteBuffer $$2, int $$3) {
         int $$4 = this.selectBufferBindTarget($$3);
         GlStateManager._glBindBuffer($$4, $$0);
         GlStateManager._glBufferSubData($$4, $$1, $$2);
         GlStateManager._glBindBuffer($$4, 0);
      }

      @Override
      void bufferStorage(int $$0, long $$1, int $$2) {
         int $$3 = this.selectBufferBindTarget($$2);
         GlStateManager._glBindBuffer($$3, $$0);
         ARBBufferStorage.glBufferStorage($$3, $$1, GlConst.bufferUsageToGlFlag($$2));
         GlStateManager._glBindBuffer($$3, 0);
      }

      @Override
      void bufferStorage(int $$0, ByteBuffer $$1, int $$2) {
         int $$3 = this.selectBufferBindTarget($$2);
         GlStateManager._glBindBuffer($$3, $$0);
         ARBBufferStorage.glBufferStorage($$3, $$1, GlConst.bufferUsageToGlFlag($$2));
         GlStateManager._glBindBuffer($$3, 0);
      }

      @Nullable
      @Override
      ByteBuffer mapBufferRange(int $$0, int $$1, int $$2, int $$3, int $$4) {
         int $$5 = this.selectBufferBindTarget($$4);
         GlStateManager._glBindBuffer($$5, $$0);
         ByteBuffer $$6 = GlStateManager._glMapBufferRange($$5, $$1, $$2, $$3);
         GlStateManager._glBindBuffer($$5, 0);
         return $$6;
      }

      @Override
      void unmapBuffer(int $$0, int $$1) {
         int $$2 = this.selectBufferBindTarget($$1);
         GlStateManager._glBindBuffer($$2, $$0);
         GlStateManager._glUnmapBuffer($$2);
         GlStateManager._glBindBuffer($$2, 0);
      }

      @Override
      void flushMappedBufferRange(int $$0, int $$1, int $$2, int $$3) {
         int $$4 = this.selectBufferBindTarget($$3);
         GlStateManager._glBindBuffer($$4, $$0);
         GL30.glFlushMappedBufferRange($$4, (long)$$1, (long)$$2);
         GlStateManager._glBindBuffer($$4, 0);
      }

      @Override
      void copyBufferSubData(int $$0, int $$1, int $$2, int $$3, int $$4) {
         GlStateManager._glBindBuffer(36662, $$0);
         GlStateManager._glBindBuffer(36663, $$1);
         GL31.glCopyBufferSubData(36662, 36663, (long)$$2, (long)$$3, (long)$$4);
         GlStateManager._glBindBuffer(36662, 0);
         GlStateManager._glBindBuffer(36663, 0);
      }

      @Override
      public int createFrameBufferObject() {
         return GlStateManager.glGenFramebuffers();
      }

      @Override
      public void bindFrameBufferTextures(int $$0, int $$1, int $$2, int $$3, int $$4) {
         int $$5 = $$4 == 0 ? '\u8ca9' : $$4;
         int $$6 = GlStateManager.getFrameBuffer($$5);
         GlStateManager._glBindFramebuffer($$5, $$0);
         GlStateManager._glFramebufferTexture2D($$5, 36064, 3553, $$1, $$3);
         GlStateManager._glFramebufferTexture2D($$5, 36096, 3553, $$2, $$3);
         if ($$4 == 0) {
            GlStateManager._glBindFramebuffer($$5, $$6);
         }
      }

      @Override
      public void blitFrameBuffers(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, int $$7, int $$8, int $$9, int $$10, int $$11) {
         int $$12 = GlStateManager.getFrameBuffer(36008);
         int $$13 = GlStateManager.getFrameBuffer(36009);
         GlStateManager._glBindFramebuffer(36008, $$0);
         GlStateManager._glBindFramebuffer(36009, $$1);
         GlStateManager._glBlitFrameBuffer($$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10, $$11);
         GlStateManager._glBindFramebuffer(36008, $$12);
         GlStateManager._glBindFramebuffer(36009, $$13);
      }
   }
}
