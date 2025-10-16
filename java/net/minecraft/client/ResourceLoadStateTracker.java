package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.server.packs.PackResources;
import org.slf4j.Logger;

public class ResourceLoadStateTracker {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private ResourceLoadStateTracker.ReloadState reloadState;
   private int reloadCount;

   public void startReload(ResourceLoadStateTracker.ReloadReason $$0, List<PackResources> $$1) {
      ++this.reloadCount;
      if (this.reloadState != null && !this.reloadState.finished) {
         LOGGER.warn("Reload already ongoing, replacing");
      }

      this.reloadState = new ResourceLoadStateTracker.ReloadState(
         $$0, (List<String>)$$1.stream().map(PackResources::packId).collect(ImmutableList.toImmutableList())
      );
   }

   public void startRecovery(Throwable $$0) {
      if (this.reloadState == null) {
         LOGGER.warn("Trying to signal reload recovery, but nothing was started");
         this.reloadState = new ResourceLoadStateTracker.ReloadState(ResourceLoadStateTracker.ReloadReason.UNKNOWN, ImmutableList.of());
      }

      this.reloadState.recoveryReloadInfo = new ResourceLoadStateTracker.RecoveryInfo($$0);
   }

   public void finishReload() {
      if (this.reloadState == null) {
         LOGGER.warn("Trying to finish reload, but nothing was started");
      } else {
         this.reloadState.finished = true;
      }
   }

   public void fillCrashReport(CrashReport $$0) {
      CrashReportCategory $$1 = $$0.addCategory("Last reload");
      $$1.setDetail("Reload number", this.reloadCount);
      if (this.reloadState != null) {
         this.reloadState.fillCrashInfo($$1);
      }
   }

   static class RecoveryInfo {
      private final Throwable error;

      RecoveryInfo(Throwable $$0) {
         this.error = $$0;
      }

      public void fillCrashInfo(CrashReportCategory $$0) {
         $$0.setDetail("Recovery", "Yes");
         $$0.setDetail("Recovery reason", (CrashReportDetail<String>)(() -> {
            StringWriter $$0xx = new StringWriter();
            this.error.printStackTrace(new PrintWriter($$0xx));
            return $$0xx.toString();
         }));
      }
   }

   public static enum ReloadReason {
      INITIAL("initial"),
      MANUAL("manual"),
      UNKNOWN("unknown");

      final String name;

      private ReloadReason(final String param3) {
         this.name = $$0;
      }
   }

   static class ReloadState {
      private final ResourceLoadStateTracker.ReloadReason reloadReason;
      private final List<String> packs;
      @Nullable
      ResourceLoadStateTracker.RecoveryInfo recoveryReloadInfo;
      boolean finished;

      ReloadState(ResourceLoadStateTracker.ReloadReason $$0, List<String> $$1) {
         this.reloadReason = $$0;
         this.packs = $$1;
      }

      public void fillCrashInfo(CrashReportCategory $$0) {
         $$0.setDetail("Reload reason", this.reloadReason.name);
         $$0.setDetail("Finished", this.finished ? "Yes" : "No");
         $$0.setDetail("Packs", (CrashReportDetail<String>)(() -> String.join(", ", this.packs)));
         if (this.recoveryReloadInfo != null) {
            this.recoveryReloadInfo.fillCrashInfo($$0);
         }
      }
   }
}
