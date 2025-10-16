package com.mojang.blaze3d.opengl;

import com.google.common.collect.EvictingQueue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.DebugMemoryUntracker;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import javax.annotation.Nullable;
import org.lwjgl.opengl.ARBDebugOutput;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.GLDebugMessageARBCallback;
import org.lwjgl.opengl.GLDebugMessageCallback;
import org.lwjgl.opengl.KHRDebug;
import org.slf4j.Logger;

public class GlDebug {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int CIRCULAR_LOG_SIZE = 10;
   private final Queue<GlDebug.LogEntry> MESSAGE_BUFFER = EvictingQueue.create(10);
   @Nullable
   private volatile GlDebug.LogEntry lastEntry;
   private static final List<Integer> DEBUG_LEVELS = ImmutableList.of(37190, 37191, 37192, 33387);
   private static final List<Integer> DEBUG_LEVELS_ARB = ImmutableList.of(37190, 37191, 37192);

   private static String printUnknownToken(int $$0) {
      return "Unknown (0x" + Integer.toHexString($$0).toUpperCase() + ")";
   }

   public static String sourceToString(int $$0) {
      switch($$0) {
         case 33350:
            return "API";
         case 33351:
            return "WINDOW SYSTEM";
         case 33352:
            return "SHADER COMPILER";
         case 33353:
            return "THIRD PARTY";
         case 33354:
            return "APPLICATION";
         case 33355:
            return "OTHER";
         default:
            return printUnknownToken($$0);
      }
   }

   public static String typeToString(int $$0) {
      switch($$0) {
         case 33356:
            return "ERROR";
         case 33357:
            return "DEPRECATED BEHAVIOR";
         case 33358:
            return "UNDEFINED BEHAVIOR";
         case 33359:
            return "PORTABILITY";
         case 33360:
            return "PERFORMANCE";
         case 33361:
            return "OTHER";
         case 33384:
            return "MARKER";
         default:
            return printUnknownToken($$0);
      }
   }

   public static String severityToString(int $$0) {
      switch($$0) {
         case 33387:
            return "NOTIFICATION";
         case 37190:
            return "HIGH";
         case 37191:
            return "MEDIUM";
         case 37192:
            return "LOW";
         default:
            return printUnknownToken($$0);
      }
   }

   private void printDebugLog(int $$0, int $$1, int $$2, int $$3, int $$4, long $$5, long $$6) {
      String $$7 = GLDebugMessageCallback.getMessage($$4, $$5);
      GlDebug.LogEntry $$8;
      synchronized(this.MESSAGE_BUFFER) {
         $$8 = this.lastEntry;
         if ($$8 != null && $$8.isSame($$0, $$1, $$2, $$3, $$7)) {
            ++$$8.count;
         } else {
            $$8 = new GlDebug.LogEntry($$0, $$1, $$2, $$3, $$7);
            this.MESSAGE_BUFFER.add($$8);
            this.lastEntry = $$8;
         }
      }

      LOGGER.info("OpenGL debug message: {}", $$8);
   }

   public List<String> getLastOpenGlDebugMessages() {
      synchronized(this.MESSAGE_BUFFER) {
         List<String> $$0 = Lists.newArrayListWithCapacity(this.MESSAGE_BUFFER.size());

         for(GlDebug.LogEntry $$1 : this.MESSAGE_BUFFER) {
            $$0.add($$1 + " x " + $$1.count);
         }

         return $$0;
      }
   }

   @Nullable
   public static GlDebug enableDebugCallback(int $$0, boolean $$1, Set<String> $$2) {
      if ($$0 <= 0) {
         return null;
      } else {
         GLCapabilities $$3 = GL.getCapabilities();
         if ($$3.GL_KHR_debug && GlDevice.USE_GL_KHR_debug) {
            GlDebug $$4 = new GlDebug();
            $$2.add("GL_KHR_debug");
            GL11.glEnable(37600);
            if ($$1) {
               GL11.glEnable(33346);
            }

            for(int $$5 = 0; $$5 < DEBUG_LEVELS.size(); ++$$5) {
               boolean $$6 = $$5 < $$0;
               KHRDebug.glDebugMessageControl(4352, 4352, DEBUG_LEVELS.get($$5), (int[])null, $$6);
            }

            KHRDebug.glDebugMessageCallback(GLX.make(GLDebugMessageCallback.create($$4::printDebugLog), DebugMemoryUntracker::untrack), 0L);
            return $$4;
         } else if ($$3.GL_ARB_debug_output && GlDevice.USE_GL_ARB_debug_output) {
            GlDebug $$7 = new GlDebug();
            $$2.add("GL_ARB_debug_output");
            if ($$1) {
               GL11.glEnable(33346);
            }

            for(int $$8 = 0; $$8 < DEBUG_LEVELS_ARB.size(); ++$$8) {
               boolean $$9 = $$8 < $$0;
               ARBDebugOutput.glDebugMessageControlARB(4352, 4352, DEBUG_LEVELS_ARB.get($$8), (int[])null, $$9);
            }

            ARBDebugOutput.glDebugMessageCallbackARB(GLX.make(GLDebugMessageARBCallback.create($$7::printDebugLog), DebugMemoryUntracker::untrack), 0L);
            return $$7;
         } else {
            return null;
         }
      }
   }

   static class LogEntry {
      private final int id;
      private final int source;
      private final int type;
      private final int severity;
      private final String message;
      int count = 1;

      LogEntry(int $$0, int $$1, int $$2, int $$3, String $$4) {
         this.id = $$2;
         this.source = $$0;
         this.type = $$1;
         this.severity = $$3;
         this.message = $$4;
      }

      boolean isSame(int $$0, int $$1, int $$2, int $$3, String $$4) {
         return $$1 == this.type && $$0 == this.source && $$2 == this.id && $$3 == this.severity && $$4.equals(this.message);
      }

      public String toString() {
         return "id="
            + this.id
            + ", source="
            + GlDebug.sourceToString(this.source)
            + ", type="
            + GlDebug.typeToString(this.type)
            + ", severity="
            + GlDebug.severityToString(this.severity)
            + ", message='"
            + this.message
            + "'";
      }
   }
}
