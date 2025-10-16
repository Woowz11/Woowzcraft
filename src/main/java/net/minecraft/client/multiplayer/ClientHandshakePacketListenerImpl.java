package net.minecraft.client.multiplayer;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.ForcedUsernameChangeException;
import com.mojang.authlib.exceptions.InsufficientPrivilegesException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.exceptions.UserBannedException;
import com.mojang.logging.LogUtils;
import java.math.BigInteger;
import java.security.PublicKey;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.Util;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.cookie.ClientboundCookieRequestPacket;
import net.minecraft.network.protocol.cookie.ServerboundCookieResponsePacket;
import net.minecraft.network.protocol.login.ClientLoginPacketListener;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerLinks;
import net.minecraft.util.Crypt;
import net.minecraft.world.flag.FeatureFlags;
import org.slf4j.Logger;

public class ClientHandshakePacketListenerImpl implements ClientLoginPacketListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Minecraft minecraft;
   @Nullable
   private final ServerData serverData;
   @Nullable
   private final Screen parent;
   private final Consumer<Component> updateStatus;
   private final Connection connection;
   private final boolean newWorld;
   @Nullable
   private final Duration worldLoadDuration;
   @Nullable
   private String minigameName;
   private final LevelLoadTracker levelLoadTracker;
   private final Map<ResourceLocation, byte[]> cookies;
   private final boolean wasTransferredTo;
   private final Map<UUID, PlayerInfo> seenPlayers;
   private final boolean seenInsecureChatWarning;
   private final AtomicReference<ClientHandshakePacketListenerImpl.State> state = new AtomicReference(ClientHandshakePacketListenerImpl.State.CONNECTING);

   public ClientHandshakePacketListenerImpl(
      Connection $$0,
      Minecraft $$1,
      @Nullable ServerData $$2,
      @Nullable Screen $$3,
      boolean $$4,
      @Nullable Duration $$5,
      Consumer<Component> $$6,
      LevelLoadTracker $$7,
      @Nullable TransferState $$8
   ) {
      this.connection = $$0;
      this.minecraft = $$1;
      this.serverData = $$2;
      this.parent = $$3;
      this.updateStatus = $$6;
      this.newWorld = $$4;
      this.worldLoadDuration = $$5;
      this.levelLoadTracker = $$7;
      this.cookies = $$8 != null ? new HashMap($$8.cookies()) : new HashMap();
      this.seenPlayers = $$8 != null ? $$8.seenPlayers() : Map.of();
      this.seenInsecureChatWarning = $$8 != null ? $$8.seenInsecureChatWarning() : false;
      this.wasTransferredTo = $$8 != null;
   }

   private void switchState(ClientHandshakePacketListenerImpl.State $$0) {
      ClientHandshakePacketListenerImpl.State $$1 = (ClientHandshakePacketListenerImpl.State)this.state.updateAndGet($$1x -> {
         if (!$$0.fromStates.contains($$1x)) {
            throw new IllegalStateException("Tried to switch to " + $$0 + " from " + $$1x + ", but expected one of " + $$0.fromStates);
         } else {
            return $$0;
         }
      });
      this.updateStatus.accept($$1.message);
   }

   @Override
   public void handleHello(ClientboundHelloPacket $$0) {
      this.switchState(ClientHandshakePacketListenerImpl.State.AUTHORIZING);

      Cipher $$4;
      Cipher $$5;
      String $$3;
      ServerboundKeyPacket $$7;
      try {
         SecretKey $$1 = Crypt.generateSecretKey();
         PublicKey $$2 = $$0.getPublicKey();
         $$3 = new BigInteger(Crypt.digestData($$0.getServerId(), $$2, $$1)).toString(16);
         $$4 = Crypt.getCipher(2, $$1);
         $$5 = Crypt.getCipher(1, $$1);
         byte[] $$6 = $$0.getChallenge();
         $$7 = new ServerboundKeyPacket($$1, $$2, $$6);
      } catch (Exception var9) {
         throw new IllegalStateException("Protocol error", var9);
      }

      if ($$0.shouldAuthenticate()) {
         Util.ioPool().execute(() -> {
            Component $$4 = this.authenticateServer($$3);
            if ($$4 != null) {
               if (this.serverData == null || !this.serverData.isLan()) {
                  this.connection.disconnect($$4);
                  return;
               }

               LOGGER.warn($$4.getString());
            }

            this.setEncryption($$7, $$4, $$5);
         });
      } else {
         this.setEncryption($$7, $$4, $$5);
      }
   }

   private void setEncryption(ServerboundKeyPacket $$0, Cipher $$1, Cipher $$2) {
      this.switchState(ClientHandshakePacketListenerImpl.State.ENCRYPTING);
      this.connection.send($$0, PacketSendListener.thenRun(() -> this.connection.setEncryptionKey($$1, $$2)));
   }

   @Nullable
   private Component authenticateServer(String $$0) {
      try {
         this.minecraft.services().sessionService().joinServer(this.minecraft.getUser().getProfileId(), this.minecraft.getUser().getAccessToken(), $$0);
         return null;
      } catch (AuthenticationUnavailableException var3) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.serversUnavailable"));
      } catch (InvalidCredentialsException var4) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.invalidSession"));
      } catch (InsufficientPrivilegesException var5) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.insufficientPrivileges"));
      } catch (ForcedUsernameChangeException | UserBannedException var6) {
         return Component.translatable("disconnect.loginFailedInfo", Component.translatable("disconnect.loginFailedInfo.userBanned"));
      } catch (AuthenticationException var7) {
         return Component.translatable("disconnect.loginFailedInfo", var7.getMessage());
      }
   }

   @Override
   public void handleLoginFinished(ClientboundLoginFinishedPacket $$0) {
      this.switchState(ClientHandshakePacketListenerImpl.State.JOINING);
      GameProfile $$1 = $$0.gameProfile();
      this.connection
         .setupInboundProtocol(
            ConfigurationProtocols.CLIENTBOUND,
            new ClientConfigurationPacketListenerImpl(
               this.minecraft,
               this.connection,
               new CommonListenerCookie(
                  this.levelLoadTracker,
                  $$1,
                  this.minecraft.getTelemetryManager().createWorldSessionManager(this.newWorld, this.worldLoadDuration, this.minigameName),
                  ClientRegistryLayer.createRegistryAccess().compositeAccess(),
                  FeatureFlags.DEFAULT_FLAGS,
                  null,
                  this.serverData,
                  this.parent,
                  this.cookies,
                  null,
                  Map.of(),
                  ServerLinks.EMPTY,
                  this.seenPlayers,
                  false
               )
            )
         );
      this.connection.send(ServerboundLoginAcknowledgedPacket.INSTANCE);
      this.connection.setupOutboundProtocol(ConfigurationProtocols.SERVERBOUND);
      this.connection.send(new ServerboundCustomPayloadPacket(new BrandPayload(ClientBrandRetriever.getClientModName())));
      this.connection.send(new ServerboundClientInformationPacket(this.minecraft.options.buildPlayerInformation()));
   }

   @Override
   public void onDisconnect(DisconnectionDetails $$0) {
      Component $$1 = this.wasTransferredTo ? CommonComponents.TRANSFER_CONNECT_FAILED : CommonComponents.CONNECT_FAILED;
      if (this.serverData != null && this.serverData.isRealm()) {
         this.minecraft.setScreen(new DisconnectedScreen(this.parent, $$1, $$0.reason(), CommonComponents.GUI_BACK));
      } else {
         this.minecraft.setScreen(new DisconnectedScreen(this.parent, $$1, $$0));
      }
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   public void handleDisconnect(ClientboundLoginDisconnectPacket $$0) {
      this.connection.disconnect($$0.reason());
   }

   @Override
   public void handleCompression(ClientboundLoginCompressionPacket $$0) {
      if (!this.connection.isMemoryConnection()) {
         this.connection.setupCompression($$0.getCompressionThreshold(), false);
      }
   }

   @Override
   public void handleCustomQuery(ClientboundCustomQueryPacket $$0) {
      this.updateStatus.accept(Component.translatable("connect.negotiating"));
      this.connection.send(new ServerboundCustomQueryAnswerPacket($$0.transactionId(), null));
   }

   public void setMinigameName(@Nullable String $$0) {
      this.minigameName = $$0;
   }

   @Override
   public void handleRequestCookie(ClientboundCookieRequestPacket $$0) {
      this.connection.send(new ServerboundCookieResponsePacket($$0.key(), (byte[])this.cookies.get($$0.key())));
   }

   @Override
   public void fillListenerSpecificCrashDetails(CrashReport $$0, CrashReportCategory $$1) {
      $$1.setDetail("Server type", (CrashReportDetail<String>)(() -> this.serverData != null ? this.serverData.type().toString() : "<unknown>"));
      $$1.setDetail("Login phase", (CrashReportDetail<String>)(() -> ((ClientHandshakePacketListenerImpl.State)this.state.get()).toString()));
      $$1.setDetail("Is Local", (CrashReportDetail<String>)(() -> String.valueOf(this.connection.isMemoryConnection())));
   }

   static enum State {
      CONNECTING(Component.translatable("connect.connecting"), Set.of()),
      AUTHORIZING(Component.translatable("connect.authorizing"), Set.of(CONNECTING)),
      ENCRYPTING(Component.translatable("connect.encrypting"), Set.of(AUTHORIZING)),
      JOINING(Component.translatable("connect.joining"), Set.of(ENCRYPTING, CONNECTING));

      final Component message;
      final Set<ClientHandshakePacketListenerImpl.State> fromStates;

      private State(final Component param3, final Set<ClientHandshakePacketListenerImpl.State> param4) {
         this.message = $$0;
         this.fromStates = $$1;
      }
   }
}
