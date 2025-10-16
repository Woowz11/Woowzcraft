package com.mojang.blaze3d.platform;

import ca.weblite.objc.Client;
import ca.weblite.objc.NSObject;
import com.sun.jna.Pointer;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.packs.resources.IoSupplier;
import org.lwjgl.glfw.GLFWNativeCocoa;

public class MacosUtil {
   public static final boolean IS_MACOS = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("mac");
   private static final int NS_RESIZABLE_WINDOW_MASK = 8;
   private static final int NS_FULL_SCREEN_WINDOW_MASK = 16384;

   public static void exitNativeFullscreen(Window $$0) {
      getNsWindow($$0).filter(MacosUtil::isInNativeFullscreen).ifPresent(MacosUtil::toggleNativeFullscreen);
   }

   public static void clearResizableBit(Window $$0) {
      getNsWindow($$0).ifPresent($$0x -> {
         long $$1 = getStyleMask($$0x);
         $$0x.send("setStyleMask:", new Object[]{$$1 & -9L});
      });
   }

   private static Optional<NSObject> getNsWindow(Window $$0) {
      long $$1 = GLFWNativeCocoa.glfwGetCocoaWindow($$0.handle());
      return $$1 != 0L ? Optional.of(new NSObject(new Pointer($$1))) : Optional.empty();
   }

   private static boolean isInNativeFullscreen(NSObject $$0) {
      return (getStyleMask($$0) & 16384L) != 0L;
   }

   private static long getStyleMask(NSObject $$0) {
      return $$0.sendRaw("styleMask", new Object[0]);
   }

   private static void toggleNativeFullscreen(NSObject $$0) {
      $$0.send("toggleFullScreen:", new Object[]{Pointer.NULL});
   }

   public static void loadIcon(IoSupplier<InputStream> $$0) throws IOException {
      InputStream $$1 = (InputStream)$$0.get();

      try {
         String $$2 = Base64.getEncoder().encodeToString($$1.readAllBytes());
         Client $$3 = Client.getInstance();
         Object $$4 = $$3.sendProxy("NSData", "alloc").send("initWithBase64Encoding:", $$2);
         Object $$5 = $$3.sendProxy("NSImage", "alloc").send("initWithData:", $$4);
         $$3.sendProxy("NSApplication", "sharedApplication").send("setApplicationIconImage:", $$5);
      } catch (Throwable var7) {
         if ($$1 != null) {
            try {
               $$1.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if ($$1 != null) {
         $$1.close();
      }
   }
}
