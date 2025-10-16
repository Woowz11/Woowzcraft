package com.mojang.blaze3d.platform.cursor;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;

public class CursorType {
   public static final CursorType DEFAULT = new CursorType("default", 0L);
   private final String name;
   private final long handle;

   private CursorType(String $$0, long $$1) {
      this.name = $$0;
      this.handle = $$1;
   }

   public void select(Window $$0) {
      GLFW.glfwSetCursor($$0.handle(), this.handle);
   }

   public String toString() {
      return this.name;
   }

   public static CursorType createStandardCursor(int $$0, String $$1, CursorType $$2) {
      long $$3 = GLFW.glfwCreateStandardCursor($$0);
      return $$3 == 0L ? $$2 : new CursorType($$1, $$3);
   }
}
