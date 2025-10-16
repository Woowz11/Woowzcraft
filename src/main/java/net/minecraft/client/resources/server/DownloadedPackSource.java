package net.minecraft.client.resources.server;

import com.google.common.collect.Lists;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.Unit;
import com.mojang.util.UndashedUuid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.Proxy;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.main.GameConfig;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.server.packs.DownloadQueue;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.util.HttpUtil;
import org.slf4j.Logger;

public class DownloadedPackSource implements AutoCloseable {
   private static final Component SERVER_NAME = Component.translatable("resourcePack.server.name");
   private static final Pattern SHA1 = Pattern.compile("^[a-fA-F0-9]{40}$");
   static final Logger LOGGER = LogUtils.getLogger();
   private static final RepositorySource EMPTY_SOURCE = $$0 -> {
   };
   private static final PackSelectionConfig DOWNLOADED_PACK_SELECTION = new PackSelectionConfig(true, Pack.Position.TOP, true);
   private static final PackLoadFeedback LOG_ONLY_FEEDBACK = new PackLoadFeedback() {
      @Override
      public void reportUpdate(UUID $$0, PackLoadFeedback.Update $$1) {
         DownloadedPackSource.LOGGER.debug("Downloaded pack {} changed state to {}", $$0, $$1);
      }

      @Override
      public void reportFinalResult(UUID $$0, PackLoadFeedback.FinalResult $$1) {
         DownloadedPackSource.LOGGER.debug("Downloaded pack {} finished with state {}", $$0, $$1);
      }
   };
   final Minecraft minecraft;
   private RepositorySource packSource = EMPTY_SOURCE;
   @Nullable
   private PackReloadConfig.Callbacks pendingReload;
   final ServerPackManager manager;
   private final DownloadQueue downloadQueue;
   private PackSource packType = PackSource.SERVER;
   PackLoadFeedback packFeedback = LOG_ONLY_FEEDBACK;
   private int packIdSerialNumber;

   public DownloadedPackSource(Minecraft $$0, Path $$1, GameConfig.UserData $$2) {
      this.minecraft = $$0;

      try {
         this.downloadQueue = new DownloadQueue($$1);
      } catch (IOException var5) {
         throw new UncheckedIOException("Failed to open download queue in directory " + $$1, var5);
      }

      Executor $$4 = $$0::schedule;
      this.manager = new ServerPackManager(this.createDownloader(this.downloadQueue, $$4, $$2.user, $$2.proxy), new PackLoadFeedback() {
         @Override
         public void reportUpdate(UUID $$0, PackLoadFeedback.Update $$1) {
            DownloadedPackSource.this.packFeedback.reportUpdate($$0, $$1);
         }

         @Override
         public void reportFinalResult(UUID $$0, PackLoadFeedback.FinalResult $$1) {
            DownloadedPackSource.this.packFeedback.reportFinalResult($$0, $$1);
         }
      }, this.createReloadConfig(), this.createUpdateScheduler($$4), ServerPackManager.PackPromptStatus.PENDING);
   }

   HttpUtil.DownloadProgressListener createDownloadNotifier(final int $$0) {
      return new HttpUtil.DownloadProgressListener() {
         private final SystemToast.SystemToastId toastId = new SystemToast.SystemToastId();
         private Component title = Component.empty();
         @Nullable
         private Component message = null;
         private int count;
         private int failCount;
         private OptionalLong totalBytes = OptionalLong.empty();

         private void updateToast() {
            DownloadedPackSource.this.minecraft
               .execute(() -> SystemToast.addOrUpdate(DownloadedPackSource.this.minecraft.getToastManager(), this.toastId, this.title, this.message));
         }

         private void updateProgress(long $$0x) {
            if (this.totalBytes.isPresent()) {
               this.message = Component.translatable("download.pack.progress.percent", $$0 * 100L / this.totalBytes.getAsLong());
            } else {
               this.message = Component.translatable("download.pack.progress.bytes", Unit.humanReadable($$0));
            }

            this.updateToast();
         }

         @Override
         public void requestStart() {
            ++this.count;
            this.title = Component.translatable("download.pack.title", this.count, $$0);
            this.updateToast();
            DownloadedPackSource.LOGGER.debug("Starting pack {}/{} download", this.count, $$0);
         }

         @Override
         public void downloadStart(OptionalLong $$0x) {
            DownloadedPackSource.LOGGER.debug("File size = {} bytes", $$0);
            this.totalBytes = $$0;
            this.updateProgress(0L);
         }

         @Override
         public void downloadedBytes(long $$0x) {
            DownloadedPackSource.LOGGER.debug("Progress for pack {}: {} bytes", this.count, $$0);
            this.updateProgress($$0);
         }

         @Override
         public void requestFinished(boolean $$0x) {
            if (!$$0) {
               DownloadedPackSource.LOGGER.info("Pack {} failed to download", this.count);
               ++this.failCount;
            } else {
               DownloadedPackSource.LOGGER.debug("Download ended for pack {}", this.count);
            }

            if (this.count == $$0) {
               if (this.failCount > 0) {
                  this.title = Component.translatable("download.pack.failed", this.failCount, $$0);
                  this.message = null;
                  this.updateToast();
               } else {
                  SystemToast.forceHide(DownloadedPackSource.this.minecraft.getToastManager(), this.toastId);
               }
            }
         }
      };
   }

   private PackDownloader createDownloader(final DownloadQueue $$0, final Executor $$1, final User $$2, final Proxy $$3) {
      return new PackDownloader() {
         private static final int MAX_PACK_SIZE_BYTES = 262144000;
         private static final HashFunction CACHE_HASHING_FUNCTION = Hashing.sha1();

         private Map<String, String> createDownloadHeaders() {
            WorldVersion $$0x = SharedConstants.getCurrentVersion();
            return Map.of(
               "X-Minecraft-Username",
               $$2.getName(),
               "X-Minecraft-UUID",
               UndashedUuid.toString($$2.getProfileId()),
               "X-Minecraft-Version",
               $$0x.name(),
               "X-Minecraft-Version-ID",
               $$0x.id(),
               "X-Minecraft-Pack-Format",
               String.valueOf($$0x.packVersion(PackType.CLIENT_RESOURCES)),
               "User-Agent",
               "Minecraft Java/" + $$0x.name()
            );
         }

         @Override
         public void download(Map<UUID, DownloadQueue.DownloadRequest> $$0x, Consumer<DownloadQueue.BatchResult> $$1x) {
            $$0.downloadBatch(
                  new DownloadQueue.BatchConfig(
                     CACHE_HASHING_FUNCTION, 262144000, this.createDownloadHeaders(), $$3, DownloadedPackSource.this.createDownloadNotifier($$0.size())
                  ),
                  $$0
               )
               .thenAcceptAsync($$1, $$1);
         }
      };
   }

   private Runnable createUpdateScheduler(final Executor $$0) {
      return new Runnable() {
         private boolean scheduledInMainExecutor;
         private boolean hasUpdates;

         public void run() {
            this.hasUpdates = true;
            if (!this.scheduledInMainExecutor) {
               this.scheduledInMainExecutor = true;
               $$0.execute(this::runAllUpdates);
            }
         }

         private void runAllUpdates() {
            while(this.hasUpdates) {
               this.hasUpdates = false;
               DownloadedPackSource.this.manager.tick();
            }

            this.scheduledInMainExecutor = false;
         }
      };
   }

   private PackReloadConfig createReloadConfig() {
      return this::startReload;
   }

   @Nullable
   private List<Pack> loadRequestedPacks(List<PackReloadConfig.IdAndPath> $$0) {
      List<Pack> $$1 = new ArrayList($$0.size());

      for(PackReloadConfig.IdAndPath $$2 : Lists.reverse($$0)) {
         String $$3 = String.format(Locale.ROOT, "server/%08X/%s", this.packIdSerialNumber++, $$2.id());
         Path $$4 = $$2.path();
         PackLocationInfo $$5 = new PackLocationInfo($$3, SERVER_NAME, this.packType, Optional.empty());
         Pack.ResourcesSupplier $$6 = new FilePackResources.FileResourcesSupplier($$4);
         PackFormat $$7 = SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
         Pack.Metadata $$8 = Pack.readPackMetadata($$5, $$6, $$7, PackType.CLIENT_RESOURCES);
         if ($$8 == null) {
            LOGGER.warn("Invalid pack metadata in {}, ignoring all", $$4);
            return null;
         }

         $$1.add(new Pack($$5, $$6, $$8, DOWNLOADED_PACK_SELECTION));
      }

      return $$1;
   }

   public RepositorySource createRepositorySource() {
      return $$0 -> this.packSource.loadPacks($$0);
   }

   private static RepositorySource configureSource(List<Pack> $$0) {
      return $$0.isEmpty() ? EMPTY_SOURCE : $$0::forEach;
   }

   private void startReload(PackReloadConfig.Callbacks $$0) {
      this.pendingReload = $$0;
      List<PackReloadConfig.IdAndPath> $$1 = $$0.packsToLoad();
      List<Pack> $$2 = this.loadRequestedPacks($$1);
      if ($$2 == null) {
         $$0.onFailure(false);
         List<PackReloadConfig.IdAndPath> $$3 = $$0.packsToLoad();
         $$2 = this.loadRequestedPacks($$3);
         if ($$2 == null) {
            LOGGER.warn("Double failure in loading server packs");
            $$2 = List.of();
         }
      }

      this.packSource = configureSource($$2);
      this.minecraft.reloadResourcePacks();
   }

   public void onRecovery() {
      if (this.pendingReload != null) {
         this.pendingReload.onFailure(false);
         List<Pack> $$0 = this.loadRequestedPacks(this.pendingReload.packsToLoad());
         if ($$0 == null) {
            LOGGER.warn("Double failure in loading server packs");
            $$0 = List.of();
         }

         this.packSource = configureSource($$0);
      }
   }

   public void onRecoveryFailure() {
      if (this.pendingReload != null) {
         this.pendingReload.onFailure(true);
         this.pendingReload = null;
         this.packSource = EMPTY_SOURCE;
      }
   }

   public void onReloadSuccess() {
      if (this.pendingReload != null) {
         this.pendingReload.onSuccess();
         this.pendingReload = null;
      }
   }

   @Nullable
   private static HashCode tryParseSha1Hash(@Nullable String $$0) {
      return $$0 != null && SHA1.matcher($$0).matches() ? HashCode.fromString($$0.toLowerCase(Locale.ROOT)) : null;
   }

   public void pushPack(UUID $$0, URL $$1, @Nullable String $$2) {
      HashCode $$3 = tryParseSha1Hash($$2);
      this.manager.pushPack($$0, $$1, $$3);
   }

   public void pushLocalPack(UUID $$0, Path $$1) {
      this.manager.pushLocalPack($$0, $$1);
   }

   public void popPack(UUID $$0) {
      this.manager.popPack($$0);
   }

   public void popAll() {
      this.manager.popAll();
   }

   private static PackLoadFeedback createPackResponseSender(final Connection $$0) {
      return new PackLoadFeedback() {
         @Override
         public void reportUpdate(UUID $$0x, PackLoadFeedback.Update $$1) {
            DownloadedPackSource.LOGGER.debug("Pack {} changed status to {}", $$0, $$1);

            ServerboundResourcePackPacket.Action $$2 = switch($$1) {
               case ACCEPTED -> ServerboundResourcePackPacket.Action.ACCEPTED;
               case DOWNLOADED -> ServerboundResourcePackPacket.Action.DOWNLOADED;
               default -> throw new MatchException(null, null);
            };
            $$0.send(new ServerboundResourcePackPacket($$0, $$2));
         }

         @Override
         public void reportFinalResult(UUID $$0x, PackLoadFeedback.FinalResult $$1) {
            DownloadedPackSource.LOGGER.debug("Pack {} changed status to {}", $$0, $$1);

            ServerboundResourcePackPacket.Action $$2 = switch($$1) {
               case APPLIED -> ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED;
               case DOWNLOAD_FAILED -> ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD;
               case DECLINED -> ServerboundResourcePackPacket.Action.DECLINED;
               case DISCARDED -> ServerboundResourcePackPacket.Action.DISCARDED;
               case ACTIVATION_FAILED -> ServerboundResourcePackPacket.Action.FAILED_RELOAD;
               default -> throw new MatchException(null, null);
            };
            $$0.send(new ServerboundResourcePackPacket($$0, $$2));
         }
      };
   }

   public void configureForServerControl(Connection $$0, ServerPackManager.PackPromptStatus $$1) {
      this.packType = PackSource.SERVER;
      this.packFeedback = createPackResponseSender($$0);
      switch($$1) {
         case ALLOWED:
            this.manager.allowServerPacks();
            break;
         case DECLINED:
            this.manager.rejectServerPacks();
            break;
         case PENDING:
            this.manager.resetPromptStatus();
      }
   }

   public void configureForLocalWorld() {
      this.packType = PackSource.WORLD;
      this.packFeedback = LOG_ONLY_FEEDBACK;
      this.manager.allowServerPacks();
   }

   public void allowServerPacks() {
      this.manager.allowServerPacks();
   }

   public void rejectServerPacks() {
      this.manager.rejectServerPacks();
   }

   public CompletableFuture<Void> waitForPackFeedback(final UUID $$0) {
      final CompletableFuture<Void> $$1 = new CompletableFuture();
      final PackLoadFeedback $$2 = this.packFeedback;
      this.packFeedback = new PackLoadFeedback() {
         @Override
         public void reportUpdate(UUID $$0x, PackLoadFeedback.Update $$1x) {
            $$2.reportUpdate($$0, $$1);
         }

         @Override
         public void reportFinalResult(UUID $$0x, PackLoadFeedback.FinalResult $$1x) {
            if ($$0.equals($$0)) {
               DownloadedPackSource.this.packFeedback = $$2;
               if ($$1 == PackLoadFeedback.FinalResult.APPLIED) {
                  $$1.complete(null);
               } else {
                  $$1.completeExceptionally(new IllegalStateException("Failed to apply pack " + $$0 + ", reason: " + $$1));
               }
            }

            $$2.reportFinalResult($$0, $$1);
         }
      };
      return $$1;
   }

   public void cleanupAfterDisconnect() {
      this.manager.popAll();
      this.packFeedback = LOG_ONLY_FEEDBACK;
      this.manager.resetPromptStatus();
   }

   public void close() throws IOException {
      this.downloadQueue.close();
   }
}
