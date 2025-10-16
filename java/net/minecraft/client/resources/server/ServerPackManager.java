package net.minecraft.client.resources.server;

import com.google.common.hash.HashCode;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.packs.DownloadQueue;

public class ServerPackManager {
   private final PackDownloader downloader;
   final PackLoadFeedback packLoadFeedback;
   private final PackReloadConfig reloadConfig;
   private final Runnable updateRequest;
   private ServerPackManager.PackPromptStatus packPromptStatus;
   final List<ServerPackManager.ServerPackData> packs = new ArrayList();

   public ServerPackManager(PackDownloader $$0, PackLoadFeedback $$1, PackReloadConfig $$2, Runnable $$3, ServerPackManager.PackPromptStatus $$4) {
      this.downloader = $$0;
      this.packLoadFeedback = $$1;
      this.reloadConfig = $$2;
      this.updateRequest = $$3;
      this.packPromptStatus = $$4;
   }

   void registerForUpdate() {
      this.updateRequest.run();
   }

   private void markExistingPacksAsRemoved(UUID $$0) {
      for(ServerPackManager.ServerPackData $$1 : this.packs) {
         if ($$1.id.equals($$0)) {
            $$1.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.SERVER_REPLACED);
         }
      }
   }

   public void pushPack(UUID $$0, URL $$1, @Nullable HashCode $$2) {
      if (this.packPromptStatus == ServerPackManager.PackPromptStatus.DECLINED) {
         this.packLoadFeedback.reportFinalResult($$0, PackLoadFeedback.FinalResult.DECLINED);
      } else {
         this.pushNewPack($$0, new ServerPackManager.ServerPackData($$0, $$1, $$2));
      }
   }

   public void pushLocalPack(UUID $$0, Path $$1) {
      if (this.packPromptStatus == ServerPackManager.PackPromptStatus.DECLINED) {
         this.packLoadFeedback.reportFinalResult($$0, PackLoadFeedback.FinalResult.DECLINED);
      } else {
         URL $$2;
         try {
            $$2 = $$1.toUri().toURL();
         } catch (MalformedURLException var5) {
            throw new IllegalStateException("Can't convert path to URL " + $$1, var5);
         }

         ServerPackManager.ServerPackData $$5 = new ServerPackManager.ServerPackData($$0, $$2, null);
         $$5.downloadStatus = ServerPackManager.PackDownloadStatus.DONE;
         $$5.path = $$1;
         this.pushNewPack($$0, $$5);
      }
   }

   private void pushNewPack(UUID $$0, ServerPackManager.ServerPackData $$1) {
      this.markExistingPacksAsRemoved($$0);
      this.packs.add($$1);
      if (this.packPromptStatus == ServerPackManager.PackPromptStatus.ALLOWED) {
         this.acceptPack($$1);
      }

      this.registerForUpdate();
   }

   private void acceptPack(ServerPackManager.ServerPackData $$0) {
      this.packLoadFeedback.reportUpdate($$0.id, PackLoadFeedback.Update.ACCEPTED);
      $$0.promptAccepted = true;
   }

   @Nullable
   private ServerPackManager.ServerPackData findPackInfo(UUID $$0) {
      for(ServerPackManager.ServerPackData $$1 : this.packs) {
         if (!$$1.isRemoved() && $$1.id.equals($$0)) {
            return $$1;
         }
      }

      return null;
   }

   public void popPack(UUID $$0) {
      ServerPackManager.ServerPackData $$1 = this.findPackInfo($$0);
      if ($$1 != null) {
         $$1.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.SERVER_REMOVED);
         this.registerForUpdate();
      }
   }

   public void popAll() {
      for(ServerPackManager.ServerPackData $$0 : this.packs) {
         $$0.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.SERVER_REMOVED);
      }

      this.registerForUpdate();
   }

   public void allowServerPacks() {
      this.packPromptStatus = ServerPackManager.PackPromptStatus.ALLOWED;

      for(ServerPackManager.ServerPackData $$0 : this.packs) {
         if (!$$0.promptAccepted && !$$0.isRemoved()) {
            this.acceptPack($$0);
         }
      }

      this.registerForUpdate();
   }

   public void rejectServerPacks() {
      this.packPromptStatus = ServerPackManager.PackPromptStatus.DECLINED;

      for(ServerPackManager.ServerPackData $$0 : this.packs) {
         if (!$$0.promptAccepted) {
            $$0.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DECLINED);
         }
      }

      this.registerForUpdate();
   }

   public void resetPromptStatus() {
      this.packPromptStatus = ServerPackManager.PackPromptStatus.PENDING;
   }

   public void tick() {
      boolean $$0 = this.updateDownloads();
      if (!$$0) {
         this.triggerReloadIfNeeded();
      }

      this.cleanupRemovedPacks();
   }

   private void cleanupRemovedPacks() {
      this.packs.removeIf($$0 -> {
         if ($$0.activationStatus != ServerPackManager.ActivationStatus.INACTIVE) {
            return false;
         } else if ($$0.removalReason != null) {
            PackLoadFeedback.FinalResult $$1 = $$0.removalReason.serverResponse;
            if ($$1 != null) {
               this.packLoadFeedback.reportFinalResult($$0.id, $$1);
            }

            return true;
         } else {
            return false;
         }
      });
   }

   private void onDownload(Collection<ServerPackManager.ServerPackData> $$0, DownloadQueue.BatchResult $$1) {
      if (!$$1.failed().isEmpty()) {
         for(ServerPackManager.ServerPackData $$2 : this.packs) {
            if ($$2.activationStatus != ServerPackManager.ActivationStatus.ACTIVE) {
               if ($$1.failed().contains($$2.id)) {
                  $$2.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DOWNLOAD_FAILED);
               } else {
                  $$2.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DISCARDED);
               }
            }
         }
      }

      for(ServerPackManager.ServerPackData $$3 : $$0) {
         Path $$4 = (Path)$$1.downloaded().get($$3.id);
         if ($$4 != null) {
            $$3.downloadStatus = ServerPackManager.PackDownloadStatus.DONE;
            $$3.path = $$4;
            if (!$$3.isRemoved()) {
               this.packLoadFeedback.reportUpdate($$3.id, PackLoadFeedback.Update.DOWNLOADED);
            }
         }
      }

      this.registerForUpdate();
   }

   private boolean updateDownloads() {
      List<ServerPackManager.ServerPackData> $$0 = new ArrayList();
      boolean $$1 = false;

      for(ServerPackManager.ServerPackData $$2 : this.packs) {
         if (!$$2.isRemoved() && $$2.promptAccepted) {
            if ($$2.downloadStatus != ServerPackManager.PackDownloadStatus.DONE) {
               $$1 = true;
            }

            if ($$2.downloadStatus == ServerPackManager.PackDownloadStatus.REQUESTED) {
               $$2.downloadStatus = ServerPackManager.PackDownloadStatus.PENDING;
               $$0.add($$2);
            }
         }
      }

      if (!$$0.isEmpty()) {
         Map<UUID, DownloadQueue.DownloadRequest> $$3 = new HashMap();

         for(ServerPackManager.ServerPackData $$4 : $$0) {
            $$3.put($$4.id, new DownloadQueue.DownloadRequest($$4.url, $$4.hash));
         }

         this.downloader.download($$3, $$1x -> this.onDownload($$0, $$1x));
      }

      return $$1;
   }

   private void triggerReloadIfNeeded() {
      boolean $$0 = false;
      final List<ServerPackManager.ServerPackData> $$1 = new ArrayList();
      final List<ServerPackManager.ServerPackData> $$2 = new ArrayList();

      for(ServerPackManager.ServerPackData $$3 : this.packs) {
         if ($$3.activationStatus == ServerPackManager.ActivationStatus.PENDING) {
            return;
         }

         boolean $$4 = $$3.promptAccepted && $$3.downloadStatus == ServerPackManager.PackDownloadStatus.DONE && !$$3.isRemoved();
         if ($$4 && $$3.activationStatus == ServerPackManager.ActivationStatus.INACTIVE) {
            $$1.add($$3);
            $$0 = true;
         }

         if ($$3.activationStatus == ServerPackManager.ActivationStatus.ACTIVE) {
            if (!$$4) {
               $$0 = true;
               $$2.add($$3);
            } else {
               $$1.add($$3);
            }
         }
      }

      if ($$0) {
         for(ServerPackManager.ServerPackData $$5 : $$1) {
            if ($$5.activationStatus != ServerPackManager.ActivationStatus.ACTIVE) {
               $$5.activationStatus = ServerPackManager.ActivationStatus.PENDING;
            }
         }

         for(ServerPackManager.ServerPackData $$6 : $$2) {
            $$6.activationStatus = ServerPackManager.ActivationStatus.PENDING;
         }

         this.reloadConfig.scheduleReload(new PackReloadConfig.Callbacks() {
            @Override
            public void onSuccess() {
               for(ServerPackManager.ServerPackData $$0 : $$1) {
                  $$0.activationStatus = ServerPackManager.ActivationStatus.ACTIVE;
                  if ($$0.removalReason == null) {
                     ServerPackManager.this.packLoadFeedback.reportFinalResult($$0.id, PackLoadFeedback.FinalResult.APPLIED);
                  }
               }

               for(ServerPackManager.ServerPackData $$1x : $$2) {
                  $$1x.activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
               }

               ServerPackManager.this.registerForUpdate();
            }

            @Override
            public void onFailure(boolean $$0) {
               if (!$$0) {
                  $$1.clear();

                  for(ServerPackManager.ServerPackData $$1x : ServerPackManager.this.packs) {
                     switch($$1x.activationStatus.ordinal()) {
                        case 0:
                           $$1x.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.DISCARDED);
                           break;
                        case 1:
                           $$1x.activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
                           $$1x.setRemovalReasonIfNotSet(ServerPackManager.RemovalReason.ACTIVATION_FAILED);
                           break;
                        case 2:
                           $$1.add($$1x);
                     }
                  }

                  ServerPackManager.this.registerForUpdate();
               } else {
                  for(ServerPackManager.ServerPackData $$2x : ServerPackManager.this.packs) {
                     if ($$2x.activationStatus == ServerPackManager.ActivationStatus.PENDING) {
                        $$2x.activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
                     }
                  }
               }
            }

            @Override
            public List<PackReloadConfig.IdAndPath> packsToLoad() {
               return $$1.stream().map($$0 -> new PackReloadConfig.IdAndPath($$0.id, $$0.path)).toList();
            }
         });
      }
   }

   static enum ActivationStatus {
      INACTIVE,
      PENDING,
      ACTIVE;
   }

   static enum PackDownloadStatus {
      REQUESTED,
      PENDING,
      DONE;
   }

   public static enum PackPromptStatus {
      PENDING,
      ALLOWED,
      DECLINED;
   }

   static enum RemovalReason {
      DOWNLOAD_FAILED(PackLoadFeedback.FinalResult.DOWNLOAD_FAILED),
      ACTIVATION_FAILED(PackLoadFeedback.FinalResult.ACTIVATION_FAILED),
      DECLINED(PackLoadFeedback.FinalResult.DECLINED),
      DISCARDED(PackLoadFeedback.FinalResult.DISCARDED),
      SERVER_REMOVED(null),
      SERVER_REPLACED(null);

      @Nullable
      final PackLoadFeedback.FinalResult serverResponse;

      private RemovalReason(@Nullable final PackLoadFeedback.FinalResult param3) {
         this.serverResponse = $$0;
      }
   }

   static class ServerPackData {
      final UUID id;
      final URL url;
      @Nullable
      final HashCode hash;
      @Nullable
      Path path;
      @Nullable
      ServerPackManager.RemovalReason removalReason;
      ServerPackManager.PackDownloadStatus downloadStatus = ServerPackManager.PackDownloadStatus.REQUESTED;
      ServerPackManager.ActivationStatus activationStatus = ServerPackManager.ActivationStatus.INACTIVE;
      boolean promptAccepted;

      ServerPackData(UUID $$0, URL $$1, @Nullable HashCode $$2) {
         this.id = $$0;
         this.url = $$1;
         this.hash = $$2;
      }

      public void setRemovalReasonIfNotSet(ServerPackManager.RemovalReason $$0) {
         if (this.removalReason == null) {
            this.removalReason = $$0;
         }
      }

      public boolean isRemoved() {
         return this.removalReason != null;
      }
   }
}
