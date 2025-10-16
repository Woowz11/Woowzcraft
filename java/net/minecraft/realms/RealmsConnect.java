package net.minecraft.realms;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.RealmsServer;
import java.net.InetSocketAddress;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.quickplay.QuickPlayLog;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import org.slf4j.Logger;

public class RealmsConnect {
   static final Logger LOGGER = LogUtils.getLogger();
   final Screen onlineScreen;
   volatile boolean aborted;
   @Nullable
   Connection connection;

   public RealmsConnect(Screen $$0) {
      this.onlineScreen = $$0;
   }

   public void connect(final RealmsServer $$0, ServerAddress $$1) {
      final Minecraft $$2 = Minecraft.getInstance();
      $$2.prepareForMultiplayer();
      $$2.getNarrator().saySystemNow(Component.translatable("mco.connect.success"));
      final String $$3 = $$1.getHost();
      final int $$4 = $$1.getPort();
      (new Thread("Realms-connect-task") {
            public void run() {
               InetSocketAddress $$0x = null;
   
               try {
                  $$0x = new InetSocketAddress($$3, $$4);
                  if (RealmsConnect.this.aborted) {
                     return;
                  }
   
                  RealmsConnect.this.connection = Connection.connectToServer(
                     $$0x, $$2.options.useNativeTransport(), $$2.getDebugOverlay().getBandwidthLogger()
                  );
                  if (RealmsConnect.this.aborted) {
                     return;
                  }
   
                  ClientHandshakePacketListenerImpl $$1 = new ClientHandshakePacketListenerImpl(
                     RealmsConnect.this.connection, $$2, $$0.toServerData($$3), RealmsConnect.this.onlineScreen, false, null, $$0xx -> {
                     }, new LevelLoadTracker(), null
                  );
                  if ($$0.isMinigameActive()) {
                     $$1.setMinigameName($$0.minigameName);
                  }
   
                  if (RealmsConnect.this.aborted) {
                     return;
                  }
   
                  RealmsConnect.this.connection.initiateServerboundPlayConnection($$3, $$4, $$1);
                  if (RealmsConnect.this.aborted) {
                     return;
                  }
   
                  RealmsConnect.this.connection.send(new ServerboundHelloPacket($$2.getUser().getName(), $$2.getUser().getProfileId()));
                  $$2.updateReportEnvironment(ReportEnvironment.realm($$0));
                  $$2.quickPlayLog().setWorldData(QuickPlayLog.Type.REALMS, String.valueOf($$0.id), (String)Objects.requireNonNullElse($$0.name, "unknown"));
                  $$2.getDownloadedPackSource().configureForServerControl(RealmsConnect.this.connection, ServerPackManager.PackPromptStatus.ALLOWED);
               } catch (Exception var5) {
                  $$2.getDownloadedPackSource().cleanupAfterDisconnect();
                  if (RealmsConnect.this.aborted) {
                     return;
                  }
   
                  RealmsConnect.LOGGER.error("Couldn't connect to world", var5);
                  String $$3x = var5.toString();
                  if ($$0x != null) {
                     String $$4x = $$0x + ":" + $$4;
                     $$3x = $$3x.replaceAll($$4x, "");
                  }
   
                  DisconnectedScreen $$5 = new DisconnectedScreen(
                     RealmsConnect.this.onlineScreen,
                     Component.translatable("mco.connect.failed"),
                     Component.translatable("disconnect.genericReason", $$3x),
                     CommonComponents.GUI_BACK
                  );
                  $$2.execute(() -> $$2.setScreen($$5));
               }
            }
         })
         .start();
   }

   public void abort() {
      this.aborted = true;
      if (this.connection != null && this.connection.isConnected()) {
         this.connection.disconnect(Component.translatable("disconnect.genericReason"));
         this.connection.handleDisconnection();
      }
   }

   public void tick() {
      if (this.connection != null) {
         if (this.connection.isConnected()) {
            this.connection.tick();
         } else {
            this.connection.handleDisconnection();
         }
      }
   }
}
