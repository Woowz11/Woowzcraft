package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsJoinInformation;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.exception.RetryCallException;
import com.mojang.realmsclient.gui.screens.RealmsBrokenWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoConnectTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.gui.screens.RealmsTermsScreen;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public class GetServerDetailsTask extends LongRunningTask {
   private static final Component APPLYING_PACK_TEXT = Component.translatable("multiplayer.applyingPack");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.connect.connecting");
   private final RealmsServer server;
   private final Screen lastScreen;

   public GetServerDetailsTask(Screen $$0, RealmsServer $$1) {
      this.lastScreen = $$0;
      this.server = $$1;
   }

   public void run() {
      RealmsJoinInformation $$0;
      try {
         $$0 = this.fetchServerAddress();
      } catch (CancellationException var4) {
         LOGGER.info("User aborted connecting to realms");
         return;
      } catch (RealmsServiceException var5) {
         switch(var5.realmsError.errorCode()) {
            case 6002:
               setScreen(new RealmsTermsScreen(this.lastScreen, this.server));
               return;
            case 6006:
               boolean $$3 = Minecraft.getInstance().isLocalPlayer(this.server.ownerUUID);
               setScreen(
                  (Screen)($$3
                     ? new RealmsBrokenWorldScreen(this.lastScreen, this.server.id, this.server.isMinigameActive())
                     : new RealmsGenericErrorScreen(
                        Component.translatable("mco.brokenworld.nonowner.title"), Component.translatable("mco.brokenworld.nonowner.error"), this.lastScreen
                     ))
               );
               return;
            default:
               this.error(var5);
               LOGGER.error("Couldn't connect to world", var5);
               return;
         }
      } catch (TimeoutException var6) {
         this.error(Component.translatable("mco.errorMessage.connectionFailure"));
         return;
      } catch (Exception var7) {
         LOGGER.error("Couldn't connect to world", var7);
         this.error(var7);
         return;
      }

      if ($$0.address() == null) {
         this.error(Component.translatable("mco.errorMessage.connectionFailure"));
      } else {
         boolean $$7 = $$0.resourcePackUrl() != null && $$0.resourcePackHash() != null;
         Screen $$8 = (Screen)($$7
            ? this.resourcePackDownloadConfirmationScreen($$0, generatePackId(this.server), this::connectScreen)
            : this.connectScreen($$0));
         setScreen($$8);
      }
   }

   private static UUID generatePackId(RealmsServer $$0) {
      return $$0.minigameName != null
         ? UUID.nameUUIDFromBytes(("minigame:" + $$0.minigameName).getBytes(StandardCharsets.UTF_8))
         : UUID.nameUUIDFromBytes(("realms:" + (String)Objects.requireNonNullElse($$0.name, "") + ":" + $$0.activeSlot).getBytes(StandardCharsets.UTF_8));
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }

   private RealmsJoinInformation fetchServerAddress() throws RealmsServiceException, TimeoutException, CancellationException {
      RealmsClient $$0 = RealmsClient.getOrCreate();

      for(int $$1 = 0; $$1 < 40; ++$$1) {
         if (this.aborted()) {
            throw new CancellationException();
         }

         try {
            return $$0.join(this.server.id);
         } catch (RetryCallException var4) {
            pause((long)var4.delaySeconds);
         }
      }

      throw new TimeoutException();
   }

   public RealmsLongRunningMcoTaskScreen connectScreen(RealmsJoinInformation $$0) {
      return new RealmsLongRunningMcoConnectTaskScreen(this.lastScreen, $$0, new ConnectTask(this.lastScreen, this.server, $$0));
   }

   private PopupScreen resourcePackDownloadConfirmationScreen(RealmsJoinInformation $$0, UUID $$1, Function<RealmsJoinInformation, Screen> $$2) {
      Component $$3 = Component.translatable("mco.configure.world.resourcepack.question");
      return RealmsPopups.infoPopupScreen(this.lastScreen, $$3, $$3x -> {
         setScreen(new GenericMessageScreen(APPLYING_PACK_TEXT));
         this.scheduleResourcePackDownload($$0, $$1).thenRun(() -> setScreen((Screen)$$2.apply($$0))).exceptionally($$1xx -> {
            Minecraft.getInstance().getDownloadedPackSource().cleanupAfterDisconnect();
            LOGGER.error("Failed to download resource pack from {}", $$0, $$1xx);
            setScreen(new RealmsGenericErrorScreen(Component.translatable("mco.download.resourcePack.fail"), this.lastScreen));
            return null;
         });
      });
   }

   private CompletableFuture<?> scheduleResourcePackDownload(RealmsJoinInformation $$0, UUID $$1) {
      try {
         if ($$0.resourcePackUrl() == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("resourcePackUrl was null"));
         } else if ($$0.resourcePackHash() == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("resourcePackHash was null"));
         } else {
            DownloadedPackSource $$2 = Minecraft.getInstance().getDownloadedPackSource();
            CompletableFuture<Void> $$3 = $$2.waitForPackFeedback($$1);
            $$2.allowServerPacks();
            $$2.pushPack($$1, new URL($$0.resourcePackUrl()), $$0.resourcePackHash());
            return $$3;
         }
      } catch (Exception var5) {
         return CompletableFuture.failedFuture(var5);
      }
   }
}
