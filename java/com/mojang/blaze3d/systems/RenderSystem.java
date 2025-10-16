package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.TracyFrameCapture;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.opengl.GlDevice;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeSource;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@DontObfuscate
public class RenderSystem {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final int MINIMUM_ATLAS_TEXTURE_SIZE = 1024;
   public static final int PROJECTION_MATRIX_UBO_SIZE = new Std140SizeCalculator().putMat4f().get();
   @Nullable
   private static Thread renderThread;
   @Nullable
   private static GpuDevice DEVICE;
   private static double lastDrawTime = Double.MIN_VALUE;
   private static final RenderSystem.AutoStorageIndexBuffer sharedSequential = new RenderSystem.AutoStorageIndexBuffer(1, 1, IntConsumer::accept);
   private static final RenderSystem.AutoStorageIndexBuffer sharedSequentialQuad = new RenderSystem.AutoStorageIndexBuffer(4, 6, ($$0, $$1) -> {
      $$0.accept($$1);
      $$0.accept($$1 + 1);
      $$0.accept($$1 + 2);
      $$0.accept($$1 + 2);
      $$0.accept($$1 + 3);
      $$0.accept($$1);
   });
   private static final RenderSystem.AutoStorageIndexBuffer sharedSequentialLines = new RenderSystem.AutoStorageIndexBuffer(4, 6, ($$0, $$1) -> {
      $$0.accept($$1);
      $$0.accept($$1 + 1);
      $$0.accept($$1 + 2);
      $$0.accept($$1 + 3);
      $$0.accept($$1 + 2);
      $$0.accept($$1 + 1);
   });
   private static ProjectionType projectionType = ProjectionType.PERSPECTIVE;
   private static ProjectionType savedProjectionType = ProjectionType.PERSPECTIVE;
   private static final Matrix4fStack modelViewStack = new Matrix4fStack(16);
   private static Matrix4f textureMatrix = new Matrix4f();
   public static final int TEXTURE_COUNT = 12;
   private static final GpuTextureView[] shaderTextures = new GpuTextureView[12];
   @Nullable
   private static GpuBufferSlice shaderFog = null;
   @Nullable
   private static GpuBufferSlice shaderLightDirections;
   @Nullable
   private static GpuBufferSlice projectionMatrixBuffer;
   @Nullable
   private static GpuBufferSlice savedProjectionMatrixBuffer;
   private static float shaderLineWidth = 1.0F;
   private static String apiDescription = "Unknown";
   private static final AtomicLong pollEventsWaitStart = new AtomicLong();
   private static final AtomicBoolean pollingEvents = new AtomicBoolean(false);
   private static final ArrayListDeque<RenderSystem.GpuAsyncTask> PENDING_FENCES = new ArrayListDeque();
   @Nullable
   public static GpuTextureView outputColorTextureOverride;
   @Nullable
   public static GpuTextureView outputDepthTextureOverride;
   @Nullable
   private static GpuBuffer globalSettingsUniform;
   @Nullable
   private static DynamicUniforms dynamicUniforms;
   private static ScissorState scissorStateForRenderTypeDraws = new ScissorState();

   public static void initRenderThread() {
      if (renderThread != null) {
         throw new IllegalStateException("Could not initialize render thread");
      } else {
         renderThread = Thread.currentThread();
      }
   }

   public static boolean isOnRenderThread() {
      return Thread.currentThread() == renderThread;
   }

   public static void assertOnRenderThread() {
      if (!isOnRenderThread()) {
         throw constructThreadException();
      }
   }

   private static IllegalStateException constructThreadException() {
      return new IllegalStateException("Rendersystem called from wrong thread");
   }

   private static void pollEvents() {
      pollEventsWaitStart.set(Util.getMillis());
      pollingEvents.set(true);
      GLFW.glfwPollEvents();
      pollingEvents.set(false);
   }

   public static boolean isFrozenAtPollEvents() {
      return pollingEvents.get() && Util.getMillis() - pollEventsWaitStart.get() > 200L;
   }

   public static void flipFrame(Window $$0, @Nullable TracyFrameCapture $$1) {
      pollEvents();
      Tesselator.getInstance().clear();
      GLFW.glfwSwapBuffers($$0.handle());
      if ($$1 != null) {
         $$1.endFrame();
      }

      dynamicUniforms.reset();
      Minecraft.getInstance().levelRenderer.endFrame();
      pollEvents();
   }

   public static void limitDisplayFPS(int $$0) {
      double $$1 = lastDrawTime + 1.0 / (double)$$0;

      double $$2;
      for($$2 = GLFW.glfwGetTime(); $$2 < $$1; $$2 = GLFW.glfwGetTime()) {
         GLFW.glfwWaitEventsTimeout($$1 - $$2);
      }

      lastDrawTime = $$2;
   }

   public static void setShaderFog(GpuBufferSlice $$0) {
      shaderFog = $$0;
   }

   @Nullable
   public static GpuBufferSlice getShaderFog() {
      return shaderFog;
   }

   public static void setShaderLights(GpuBufferSlice $$0) {
      shaderLightDirections = $$0;
   }

   @Nullable
   public static GpuBufferSlice getShaderLights() {
      return shaderLightDirections;
   }

   public static void lineWidth(float $$0) {
      assertOnRenderThread();
      shaderLineWidth = $$0;
   }

   public static float getShaderLineWidth() {
      assertOnRenderThread();
      return shaderLineWidth;
   }

   public static void enableScissorForRenderTypeDraws(int $$0, int $$1, int $$2, int $$3) {
      scissorStateForRenderTypeDraws.enable($$0, $$1, $$2, $$3);
   }

   public static void disableScissorForRenderTypeDraws() {
      scissorStateForRenderTypeDraws.disable();
   }

   public static ScissorState getScissorStateForRenderTypeDraws() {
      return scissorStateForRenderTypeDraws;
   }

   public static String getBackendDescription() {
      return String.format(Locale.ROOT, "LWJGL version %s", GLX._getLWJGLVersion());
   }

   public static String getApiDescription() {
      return apiDescription;
   }

   public static TimeSource.NanoTimeSource initBackendSystem() {
      return GLX._initGlfw()::getAsLong;
   }

   public static void initRenderer(long $$0, int $$1, boolean $$2, BiFunction<ResourceLocation, ShaderType, String> $$3, boolean $$4) {
      DEVICE = new GlDevice($$0, $$1, $$2, $$3, $$4);
      apiDescription = getDevice().getImplementationInformation();
      dynamicUniforms = new DynamicUniforms();
   }

   public static void setErrorCallback(GLFWErrorCallbackI $$0) {
      GLX._setGlfwErrorCallback($$0);
   }

   public static void setupDefaultState() {
      modelViewStack.clear();
      textureMatrix.identity();
   }

   public static void setupOverlayColor(@Nullable GpuTextureView $$0) {
      assertOnRenderThread();
      setShaderTexture(1, $$0);
   }

   public static void teardownOverlayColor() {
      assertOnRenderThread();
      setShaderTexture(1, null);
   }

   public static void setShaderTexture(int $$0, @Nullable GpuTextureView $$1) {
      assertOnRenderThread();
      if ($$0 >= 0 && $$0 < shaderTextures.length) {
         shaderTextures[$$0] = $$1;
      }
   }

   @Nullable
   public static GpuTextureView getShaderTexture(int $$0) {
      assertOnRenderThread();
      return $$0 >= 0 && $$0 < shaderTextures.length ? shaderTextures[$$0] : null;
   }

   public static void setProjectionMatrix(GpuBufferSlice $$0, ProjectionType $$1) {
      assertOnRenderThread();
      projectionMatrixBuffer = $$0;
      projectionType = $$1;
   }

   public static void setTextureMatrix(Matrix4f $$0) {
      assertOnRenderThread();
      textureMatrix = new Matrix4f($$0);
   }

   public static void resetTextureMatrix() {
      assertOnRenderThread();
      textureMatrix.identity();
   }

   public static void backupProjectionMatrix() {
      assertOnRenderThread();
      savedProjectionMatrixBuffer = projectionMatrixBuffer;
      savedProjectionType = projectionType;
   }

   public static void restoreProjectionMatrix() {
      assertOnRenderThread();
      projectionMatrixBuffer = savedProjectionMatrixBuffer;
      projectionType = savedProjectionType;
   }

   @Nullable
   public static GpuBufferSlice getProjectionMatrixBuffer() {
      assertOnRenderThread();
      return projectionMatrixBuffer;
   }

   public static Matrix4f getModelViewMatrix() {
      assertOnRenderThread();
      return modelViewStack;
   }

   public static Matrix4fStack getModelViewStack() {
      assertOnRenderThread();
      return modelViewStack;
   }

   public static Matrix4f getTextureMatrix() {
      assertOnRenderThread();
      return textureMatrix;
   }

   public static RenderSystem.AutoStorageIndexBuffer getSequentialBuffer(VertexFormat.Mode $$0) {
      assertOnRenderThread();

      return switch($$0) {
         case QUADS -> sharedSequentialQuad;
         case LINES -> sharedSequentialLines;
         default -> sharedSequential;
      };
   }

   public static void setGlobalSettingsUniform(GpuBuffer $$0) {
      globalSettingsUniform = $$0;
   }

   @Nullable
   public static GpuBuffer getGlobalSettingsUniform() {
      return globalSettingsUniform;
   }

   public static ProjectionType getProjectionType() {
      assertOnRenderThread();
      return projectionType;
   }

   public static void queueFencedTask(Runnable $$0) {
      PENDING_FENCES.addLast(new RenderSystem.GpuAsyncTask($$0, getDevice().createCommandEncoder().createFence()));
   }

   public static void executePendingTasks() {
      for(RenderSystem.GpuAsyncTask $$0 = (RenderSystem.GpuAsyncTask)PENDING_FENCES.peekFirst();
         $$0 != null;
         $$0 = (RenderSystem.GpuAsyncTask)PENDING_FENCES.peekFirst()
      ) {
         if (!$$0.fence.awaitCompletion(0L)) {
            return;
         }

         try {
            $$0.callback.run();
         } finally {
            $$0.fence.close();
         }

         PENDING_FENCES.removeFirst();
      }
   }

   public static GpuDevice getDevice() {
      if (DEVICE == null) {
         throw new IllegalStateException("Can't getDevice() before it was initialized");
      } else {
         return DEVICE;
      }
   }

   @Nullable
   public static GpuDevice tryGetDevice() {
      return DEVICE;
   }

   public static DynamicUniforms getDynamicUniforms() {
      if (dynamicUniforms == null) {
         throw new IllegalStateException("Can't getDynamicUniforms() before device was initialized");
      } else {
         return dynamicUniforms;
      }
   }

   public static void bindDefaultUniforms(RenderPass $$0) {
      GpuBufferSlice $$1 = getProjectionMatrixBuffer();
      if ($$1 != null) {
         $$0.setUniform("Projection", $$1);
      }

      GpuBufferSlice $$2 = getShaderFog();
      if ($$2 != null) {
         $$0.setUniform("Fog", $$2);
      }

      GpuBuffer $$3 = getGlobalSettingsUniform();
      if ($$3 != null) {
         $$0.setUniform("Globals", $$3);
      }

      GpuBufferSlice $$4 = getShaderLights();
      if ($$4 != null) {
         $$0.setUniform("Lighting", $$4);
      }
   }

   public static final class AutoStorageIndexBuffer {
      private final int vertexStride;
      private final int indexStride;
      private final RenderSystem.AutoStorageIndexBuffer.IndexGenerator generator;
      @Nullable
      private GpuBuffer buffer;
      private VertexFormat.IndexType type = VertexFormat.IndexType.SHORT;
      private int indexCount;

      AutoStorageIndexBuffer(int $$0, int $$1, RenderSystem.AutoStorageIndexBuffer.IndexGenerator $$2) {
         this.vertexStride = $$0;
         this.indexStride = $$1;
         this.generator = $$2;
      }

      public boolean hasStorage(int $$0) {
         return $$0 <= this.indexCount;
      }

      public GpuBuffer getBuffer(int $$0) {
         this.ensureStorage($$0);
         return this.buffer;
      }

      private void ensureStorage(int $$0) {
         if (!this.hasStorage($$0)) {
            $$0 = Mth.roundToward($$0 * 2, this.indexStride);
            RenderSystem.LOGGER.debug("Growing IndexBuffer: Old limit {}, new limit {}.", this.indexCount, $$0);
            int $$1 = $$0 / this.indexStride;
            int $$2 = $$1 * this.vertexStride;
            VertexFormat.IndexType $$3 = VertexFormat.IndexType.least($$2);
            int $$4 = Mth.roundToward($$0 * $$3.bytes, 4);
            ByteBuffer $$5 = MemoryUtil.memAlloc($$4);

            try {
               this.type = $$3;
               it.unimi.dsi.fastutil.ints.IntConsumer $$6 = this.intConsumer($$5);

               for(int $$7 = 0; $$7 < $$0; $$7 += this.indexStride) {
                  this.generator.accept($$6, $$7 * this.vertexStride / this.indexStride);
               }

               $$5.flip();
               if (this.buffer != null) {
                  this.buffer.close();
               }

               this.buffer = RenderSystem.getDevice().createBuffer(() -> "Auto Storage index buffer", 64, $$5);
            } finally {
               MemoryUtil.memFree($$5);
            }

            this.indexCount = $$0;
         }
      }

      private it.unimi.dsi.fastutil.ints.IntConsumer intConsumer(ByteBuffer $$0) {
         switch(this.type) {
            case SHORT:
               return $$1 -> $$0.putShort((short)$$1);
            case INT:
            default:
               return $$0::putInt;
         }
      }

      public VertexFormat.IndexType type() {
         return this.type;
      }

      interface IndexGenerator {
         void accept(it.unimi.dsi.fastutil.ints.IntConsumer var1, int var2);
      }
   }

   static record GpuAsyncTask(Runnable callback, GpuFence fence) {
      final Runnable callback;
      final GpuFence fence;
   }
}
