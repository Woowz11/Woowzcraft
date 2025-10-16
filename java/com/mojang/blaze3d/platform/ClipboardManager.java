package com.mojang.blaze3d.platform;

import com.google.common.base.Charsets;
import java.nio.ByteBuffer;
import net.minecraft.util.StringDecomposer;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.system.MemoryUtil;

public class ClipboardManager {
   public static final int FORMAT_UNAVAILABLE = 65545;
   private final ByteBuffer clipboardScratchBuffer = BufferUtils.createByteBuffer(8192);

   public String getClipboard(Window $$0, GLFWErrorCallbackI $$1) {
      GLFWErrorCallback $$2 = GLFW.glfwSetErrorCallback($$1);
      String $$3 = GLFW.glfwGetClipboardString($$0.handle());
      $$3 = $$3 != null ? StringDecomposer.filterBrokenSurrogates($$3) : "";
      GLFWErrorCallback $$4 = GLFW.glfwSetErrorCallback($$2);
      if ($$4 != null) {
         $$4.free();
      }

      return $$3;
   }

   private static void pushClipboard(Window $$0, ByteBuffer $$1, byte[] $$2) {
      $$1.clear();
      $$1.put($$2);
      $$1.put((byte)0);
      $$1.flip();
      GLFW.glfwSetClipboardString($$0.handle(), $$1);
   }

   public void setClipboard(Window $$0, String $$1) {
      byte[] $$2 = $$1.getBytes(Charsets.UTF_8);
      int $$3 = $$2.length + 1;
      if ($$3 < this.clipboardScratchBuffer.capacity()) {
         pushClipboard($$0, this.clipboardScratchBuffer, $$2);
      } else {
         ByteBuffer $$4 = MemoryUtil.memAlloc($$3);

         try {
            pushClipboard($$0, $$4, $$2);
         } finally {
            MemoryUtil.memFree($$4);
         }
      }
   }
}
