package net.minecraft.client.gui.components.debug;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryMemory implements DebugScreenEntry {
   private static final ResourceLocation GROUP = ResourceLocation.withDefaultNamespace("memory");
   private final DebugEntryMemory.AllocationRateCalculator allocationRateCalculator = new DebugEntryMemory.AllocationRateCalculator();

   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      long $$4 = Runtime.getRuntime().maxMemory();
      long $$5 = Runtime.getRuntime().totalMemory();
      long $$6 = Runtime.getRuntime().freeMemory();
      long $$7 = $$5 - $$6;
      $$0.addToGroup(
         GROUP,
         List.of(
            String.format(Locale.ROOT, "Mem: %2d%% %03d/%03dMB", $$7 * 100L / $$4, bytesToMegabytes($$7), bytesToMegabytes($$4)),
            String.format(Locale.ROOT, "Allocation rate: %03dMB/s", bytesToMegabytes(this.allocationRateCalculator.bytesAllocatedPerSecond($$7))),
            String.format(Locale.ROOT, "Allocated: %2d%% %03dMB", $$5 * 100L / $$4, bytesToMegabytes($$5))
         )
      );
   }

   private static long bytesToMegabytes(long $$0) {
      return $$0 / 1024L / 1024L;
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }

   static class AllocationRateCalculator {
      private static final int UPDATE_INTERVAL_MS = 500;
      private static final List<GarbageCollectorMXBean> GC_MBEANS = ManagementFactory.getGarbageCollectorMXBeans();
      private long lastTime = 0L;
      private long lastHeapUsage = -1L;
      private long lastGcCounts = -1L;
      private long lastRate = 0L;

      long bytesAllocatedPerSecond(long $$0) {
         long $$1 = System.currentTimeMillis();
         if ($$1 - this.lastTime < 500L) {
            return this.lastRate;
         } else {
            long $$2 = gcCounts();
            if (this.lastTime != 0L && $$2 == this.lastGcCounts) {
               double $$3 = (double)TimeUnit.SECONDS.toMillis(1L) / (double)($$1 - this.lastTime);
               long $$4 = $$0 - this.lastHeapUsage;
               this.lastRate = Math.round((double)$$4 * $$3);
            }

            this.lastTime = $$1;
            this.lastHeapUsage = $$0;
            this.lastGcCounts = $$2;
            return this.lastRate;
         }
      }

      private static long gcCounts() {
         long $$0 = 0L;

         for(GarbageCollectorMXBean $$1 : GC_MBEANS) {
            $$0 += $$1.getCollectionCount();
         }

         return $$0;
      }
   }
}
