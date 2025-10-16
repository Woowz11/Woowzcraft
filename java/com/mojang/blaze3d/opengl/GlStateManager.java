package com.mojang.blaze3d.opengl;

import com.google.common.base.Charsets;
import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.Plot;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@DontObfuscate
public class GlStateManager {
   private static final Plot PLOT_TEXTURES = TracyClient.createPlot("GPU Textures");
   private static int numTextures = 0;
   private static final Plot PLOT_BUFFERS = TracyClient.createPlot("GPU Buffers");
   private static int numBuffers = 0;
   private static final GlStateManager.BlendState BLEND = new GlStateManager.BlendState();
   private static final GlStateManager.DepthState DEPTH = new GlStateManager.DepthState();
   private static final GlStateManager.CullState CULL = new GlStateManager.CullState();
   private static final GlStateManager.PolygonOffsetState POLY_OFFSET = new GlStateManager.PolygonOffsetState();
   private static final GlStateManager.ColorLogicState COLOR_LOGIC = new GlStateManager.ColorLogicState();
   private static final GlStateManager.ScissorState SCISSOR = new GlStateManager.ScissorState();
   private static int activeTexture;
   private static final GlStateManager.TextureState[] TEXTURES = (GlStateManager.TextureState[])IntStream.range(0, 12)
      .mapToObj($$0 -> new GlStateManager.TextureState())
      .toArray($$0 -> new GlStateManager.TextureState[$$0]);
   private static final GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
   private static int readFbo;
   private static int writeFbo;

   public static void _disableScissorTest() {
      RenderSystem.assertOnRenderThread();
      SCISSOR.mode.disable();
   }

   public static void _enableScissorTest() {
      RenderSystem.assertOnRenderThread();
      SCISSOR.mode.enable();
   }

   public static void _scissorBox(int $$0, int $$1, int $$2, int $$3) {
      RenderSystem.assertOnRenderThread();
      GL20.glScissor($$0, $$1, $$2, $$3);
   }

   public static void _disableDepthTest() {
      RenderSystem.assertOnRenderThread();
      DEPTH.mode.disable();
   }

   public static void _enableDepthTest() {
      RenderSystem.assertOnRenderThread();
      DEPTH.mode.enable();
   }

   public static void _depthFunc(int $$0) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != DEPTH.func) {
         DEPTH.func = $$0;
         GL11.glDepthFunc($$0);
      }
   }

   public static void _depthMask(boolean $$0) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != DEPTH.mask) {
         DEPTH.mask = $$0;
         GL11.glDepthMask($$0);
      }
   }

   public static void _disableBlend() {
      RenderSystem.assertOnRenderThread();
      BLEND.mode.disable();
   }

   public static void _enableBlend() {
      RenderSystem.assertOnRenderThread();
      BLEND.mode.enable();
   }

   public static void _blendFuncSeparate(int $$0, int $$1, int $$2, int $$3) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != BLEND.srcRgb || $$1 != BLEND.dstRgb || $$2 != BLEND.srcAlpha || $$3 != BLEND.dstAlpha) {
         BLEND.srcRgb = $$0;
         BLEND.dstRgb = $$1;
         BLEND.srcAlpha = $$2;
         BLEND.dstAlpha = $$3;
         glBlendFuncSeparate($$0, $$1, $$2, $$3);
      }
   }

   public static int glGetProgrami(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetProgrami($$0, $$1);
   }

   public static void glAttachShader(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      GL20.glAttachShader($$0, $$1);
   }

   public static void glDeleteShader(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL20.glDeleteShader($$0);
   }

   public static int glCreateShader(int $$0) {
      RenderSystem.assertOnRenderThread();
      return GL20.glCreateShader($$0);
   }

   public static void glShaderSource(int $$0, String $$1) {
      RenderSystem.assertOnRenderThread();
      byte[] $$2 = $$1.getBytes(Charsets.UTF_8);
      ByteBuffer $$3 = MemoryUtil.memAlloc($$2.length + 1);
      $$3.put($$2);
      $$3.put((byte)0);
      $$3.flip();

      try (MemoryStack $$4 = MemoryStack.stackPush()) {
         PointerBuffer $$5 = $$4.mallocPointer(1);
         $$5.put($$3);
         GL20C.nglShaderSource($$0, 1, $$5.address0(), 0L);
      } finally {
         MemoryUtil.memFree($$3);
      }
   }

   public static void glCompileShader(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL20.glCompileShader($$0);
   }

   public static int glGetShaderi(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetShaderi($$0, $$1);
   }

   public static void _glUseProgram(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL20.glUseProgram($$0);
   }

   public static int glCreateProgram() {
      RenderSystem.assertOnRenderThread();
      return GL20.glCreateProgram();
   }

   public static void glDeleteProgram(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL20.glDeleteProgram($$0);
   }

   public static void glLinkProgram(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL20.glLinkProgram($$0);
   }

   public static int _glGetUniformLocation(int $$0, CharSequence $$1) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetUniformLocation($$0, $$1);
   }

   public static void _glUniform1i(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      GL20.glUniform1i($$0, $$1);
   }

   public static void _glBindAttribLocation(int $$0, int $$1, CharSequence $$2) {
      RenderSystem.assertOnRenderThread();
      GL20.glBindAttribLocation($$0, $$1, $$2);
   }

   public static void incrementTrackedBuffers() {
      ++numBuffers;
      PLOT_BUFFERS.setValue((double)numBuffers);
   }

   public static int _glGenBuffers() {
      RenderSystem.assertOnRenderThread();
      incrementTrackedBuffers();
      return GL15.glGenBuffers();
   }

   public static int _glGenVertexArrays() {
      RenderSystem.assertOnRenderThread();
      return GL30.glGenVertexArrays();
   }

   public static void _glBindBuffer(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      GL15.glBindBuffer($$0, $$1);
   }

   public static void _glBindVertexArray(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL30.glBindVertexArray($$0);
   }

   public static void _glBufferData(int $$0, ByteBuffer $$1, int $$2) {
      RenderSystem.assertOnRenderThread();
      GL15.glBufferData($$0, $$1, $$2);
   }

   public static void _glBufferSubData(int $$0, int $$1, ByteBuffer $$2) {
      RenderSystem.assertOnRenderThread();
      GL15.glBufferSubData($$0, (long)$$1, $$2);
   }

   public static void _glBufferData(int $$0, long $$1, int $$2) {
      RenderSystem.assertOnRenderThread();
      GL15.glBufferData($$0, $$1, $$2);
   }

   @Nullable
   public static ByteBuffer _glMapBufferRange(int $$0, int $$1, int $$2, int $$3) {
      RenderSystem.assertOnRenderThread();
      return GL30.glMapBufferRange($$0, (long)$$1, (long)$$2, $$3);
   }

   public static void _glUnmapBuffer(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL15.glUnmapBuffer($$0);
   }

   public static void _glDeleteBuffers(int $$0) {
      RenderSystem.assertOnRenderThread();
      --numBuffers;
      PLOT_BUFFERS.setValue((double)numBuffers);
      GL15.glDeleteBuffers($$0);
   }

   public static void _glBindFramebuffer(int $$0, int $$1) {
      if (($$0 == 36008 || $$0 == 36160) && readFbo != $$1) {
         GL30.glBindFramebuffer(36008, $$1);
         readFbo = $$1;
      }

      if (($$0 == 36009 || $$0 == 36160) && writeFbo != $$1) {
         GL30.glBindFramebuffer(36009, $$1);
         writeFbo = $$1;
      }
   }

   public static int getFrameBuffer(int $$0) {
      if ($$0 == 36008) {
         return readFbo;
      } else {
         return $$0 == 36009 ? writeFbo : 0;
      }
   }

   public static void _glBlitFrameBuffer(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, int $$7, int $$8, int $$9) {
      RenderSystem.assertOnRenderThread();
      GL30.glBlitFramebuffer($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9);
   }

   public static void _glDeleteFramebuffers(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL30.glDeleteFramebuffers($$0);
      if (readFbo == $$0) {
         readFbo = 0;
      }

      if (writeFbo == $$0) {
         writeFbo = 0;
      }
   }

   public static int glGenFramebuffers() {
      RenderSystem.assertOnRenderThread();
      return GL30.glGenFramebuffers();
   }

   public static void _glFramebufferTexture2D(int $$0, int $$1, int $$2, int $$3, int $$4) {
      RenderSystem.assertOnRenderThread();
      GL30.glFramebufferTexture2D($$0, $$1, $$2, $$3, $$4);
   }

   public static void glBlendFuncSeparate(int $$0, int $$1, int $$2, int $$3) {
      RenderSystem.assertOnRenderThread();
      GL14.glBlendFuncSeparate($$0, $$1, $$2, $$3);
   }

   public static String glGetShaderInfoLog(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetShaderInfoLog($$0, $$1);
   }

   public static String glGetProgramInfoLog(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      return GL20.glGetProgramInfoLog($$0, $$1);
   }

   public static void _enableCull() {
      RenderSystem.assertOnRenderThread();
      CULL.enable.enable();
   }

   public static void _disableCull() {
      RenderSystem.assertOnRenderThread();
      CULL.enable.disable();
   }

   public static void _polygonMode(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      GL11.glPolygonMode($$0, $$1);
   }

   public static void _enablePolygonOffset() {
      RenderSystem.assertOnRenderThread();
      POLY_OFFSET.fill.enable();
   }

   public static void _disablePolygonOffset() {
      RenderSystem.assertOnRenderThread();
      POLY_OFFSET.fill.disable();
   }

   public static void _polygonOffset(float $$0, float $$1) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != POLY_OFFSET.factor || $$1 != POLY_OFFSET.units) {
         POLY_OFFSET.factor = $$0;
         POLY_OFFSET.units = $$1;
         GL11.glPolygonOffset($$0, $$1);
      }
   }

   public static void _enableColorLogicOp() {
      RenderSystem.assertOnRenderThread();
      COLOR_LOGIC.enable.enable();
   }

   public static void _disableColorLogicOp() {
      RenderSystem.assertOnRenderThread();
      COLOR_LOGIC.enable.disable();
   }

   public static void _logicOp(int $$0) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != COLOR_LOGIC.op) {
         COLOR_LOGIC.op = $$0;
         GL11.glLogicOp($$0);
      }
   }

   public static void _activeTexture(int $$0) {
      RenderSystem.assertOnRenderThread();
      if (activeTexture != $$0 - 33984) {
         activeTexture = $$0 - 33984;
         GL13.glActiveTexture($$0);
      }
   }

   public static void _texParameter(int $$0, int $$1, int $$2) {
      RenderSystem.assertOnRenderThread();
      GL11.glTexParameteri($$0, $$1, $$2);
   }

   public static int _getTexLevelParameter(int $$0, int $$1, int $$2) {
      return GL11.glGetTexLevelParameteri($$0, $$1, $$2);
   }

   public static int _genTexture() {
      RenderSystem.assertOnRenderThread();
      ++numTextures;
      PLOT_TEXTURES.setValue((double)numTextures);
      return GL11.glGenTextures();
   }

   public static void _deleteTexture(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL11.glDeleteTextures($$0);

      for(GlStateManager.TextureState $$1 : TEXTURES) {
         if ($$1.binding == $$0) {
            $$1.binding = -1;
         }
      }

      --numTextures;
      PLOT_TEXTURES.setValue((double)numTextures);
   }

   public static void _bindTexture(int $$0) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != TEXTURES[activeTexture].binding) {
         TEXTURES[activeTexture].binding = $$0;
         GL11.glBindTexture(3553, $$0);
      }
   }

   public static void _texImage2D(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, int $$7, @Nullable ByteBuffer $$8) {
      RenderSystem.assertOnRenderThread();
      GL11.glTexImage2D($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
   }

   public static void _texSubImage2D(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, int $$7, long $$8) {
      RenderSystem.assertOnRenderThread();
      GL11.glTexSubImage2D($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
   }

   public static void _texSubImage2D(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, int $$7, ByteBuffer $$8) {
      RenderSystem.assertOnRenderThread();
      GL11.glTexSubImage2D($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
   }

   public static void _viewport(int $$0, int $$1, int $$2, int $$3) {
      GL11.glViewport($$0, $$1, $$2, $$3);
   }

   public static void _colorMask(boolean $$0, boolean $$1, boolean $$2, boolean $$3) {
      RenderSystem.assertOnRenderThread();
      if ($$0 != COLOR_MASK.red || $$1 != COLOR_MASK.green || $$2 != COLOR_MASK.blue || $$3 != COLOR_MASK.alpha) {
         COLOR_MASK.red = $$0;
         COLOR_MASK.green = $$1;
         COLOR_MASK.blue = $$2;
         COLOR_MASK.alpha = $$3;
         GL11.glColorMask($$0, $$1, $$2, $$3);
      }
   }

   public static void _clear(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL11.glClear($$0);
      if (MacosUtil.IS_MACOS) {
         _getError();
      }
   }

   public static void _vertexAttribPointer(int $$0, int $$1, int $$2, boolean $$3, int $$4, long $$5) {
      RenderSystem.assertOnRenderThread();
      GL20.glVertexAttribPointer($$0, $$1, $$2, $$3, $$4, $$5);
   }

   public static void _vertexAttribIPointer(int $$0, int $$1, int $$2, int $$3, long $$4) {
      RenderSystem.assertOnRenderThread();
      GL30.glVertexAttribIPointer($$0, $$1, $$2, $$3, $$4);
   }

   public static void _enableVertexAttribArray(int $$0) {
      RenderSystem.assertOnRenderThread();
      GL20.glEnableVertexAttribArray($$0);
   }

   public static void _drawElements(int $$0, int $$1, int $$2, long $$3) {
      RenderSystem.assertOnRenderThread();
      GL11.glDrawElements($$0, $$1, $$2, $$3);
   }

   public static void _drawArrays(int $$0, int $$1, int $$2) {
      RenderSystem.assertOnRenderThread();
      GL11.glDrawArrays($$0, $$1, $$2);
   }

   public static void _pixelStore(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      GL11.glPixelStorei($$0, $$1);
   }

   public static void _readPixels(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5, long $$6) {
      RenderSystem.assertOnRenderThread();
      GL11.glReadPixels($$0, $$1, $$2, $$3, $$4, $$5, $$6);
   }

   public static int _getError() {
      RenderSystem.assertOnRenderThread();
      return GL11.glGetError();
   }

   public static void clearGlErrors() {
      RenderSystem.assertOnRenderThread();

      while(GL11.glGetError() != 0) {
      }
   }

   public static String _getString(int $$0) {
      RenderSystem.assertOnRenderThread();
      return GL11.glGetString($$0);
   }

   public static int _getInteger(int $$0) {
      RenderSystem.assertOnRenderThread();
      return GL11.glGetInteger($$0);
   }

   public static long _glFenceSync(int $$0, int $$1) {
      RenderSystem.assertOnRenderThread();
      return GL32.glFenceSync($$0, $$1);
   }

   public static int _glClientWaitSync(long $$0, int $$1, long $$2) {
      RenderSystem.assertOnRenderThread();
      return GL32.glClientWaitSync($$0, $$1, $$2);
   }

   public static void _glDeleteSync(long $$0) {
      RenderSystem.assertOnRenderThread();
      GL32.glDeleteSync($$0);
   }

   static class BlendState {
      public final GlStateManager.BooleanState mode = new GlStateManager.BooleanState(3042);
      public int srcRgb = 1;
      public int dstRgb = 0;
      public int srcAlpha = 1;
      public int dstAlpha = 0;
   }

   static class BooleanState {
      private final int state;
      private boolean enabled;

      public BooleanState(int $$0) {
         this.state = $$0;
      }

      public void disable() {
         this.setEnabled(false);
      }

      public void enable() {
         this.setEnabled(true);
      }

      public void setEnabled(boolean $$0) {
         RenderSystem.assertOnRenderThread();
         if ($$0 != this.enabled) {
            this.enabled = $$0;
            if ($$0) {
               GL11.glEnable(this.state);
            } else {
               GL11.glDisable(this.state);
            }
         }
      }
   }

   static class ColorLogicState {
      public final GlStateManager.BooleanState enable = new GlStateManager.BooleanState(3058);
      public int op = 5379;
   }

   static class ColorMask {
      public boolean red = true;
      public boolean green = true;
      public boolean blue = true;
      public boolean alpha = true;
   }

   static class CullState {
      public final GlStateManager.BooleanState enable = new GlStateManager.BooleanState(2884);
   }

   static class DepthState {
      public final GlStateManager.BooleanState mode = new GlStateManager.BooleanState(2929);
      public boolean mask = true;
      public int func = 513;
   }

   static class PolygonOffsetState {
      public final GlStateManager.BooleanState fill = new GlStateManager.BooleanState(32823);
      public float factor;
      public float units;
   }

   static class ScissorState {
      public final GlStateManager.BooleanState mode = new GlStateManager.BooleanState(3089);
   }

   static class TextureState {
      public int binding;
   }
}
