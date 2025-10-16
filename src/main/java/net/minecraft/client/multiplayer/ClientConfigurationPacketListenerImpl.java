package net.minecraft.client.multiplayer;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.multiplayer.CodeOfConductScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.minecraft.network.protocol.configuration.ClientboundCodeOfConductPacket;
import net.minecraft.network.protocol.configuration.ClientboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ClientboundRegistryDataPacket;
import net.minecraft.network.protocol.configuration.ClientboundResetChatPacket;
import net.minecraft.network.protocol.configuration.ClientboundSelectKnownPacks;
import net.minecraft.network.protocol.configuration.ClientboundUpdateEnabledFeaturesPacket;
import net.minecraft.network.protocol.configuration.ServerboundAcceptCodeOfConductPacket;
import net.minecraft.network.protocol.configuration.ServerboundFinishConfigurationPacket;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import org.slf4j.Logger;

public class ClientConfigurationPacketListenerImpl extends ClientCommonPacketListenerImpl implements ClientConfigurationPacketListener, TickablePacketListener {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final Component DISCONNECTED_MESSAGE = Component.translatable("multiplayer.disconnect.code_of_conduct");
   private final LevelLoadTracker levelLoadTracker;
   private final GameProfile localGameProfile;
   private FeatureFlagSet enabledFeatures;
   private final RegistryAccess.Frozen receivedRegistries;
   private final RegistryDataCollector registryDataCollector = new RegistryDataCollector();
   @Nullable
   private KnownPacksManager knownPacks;
   @Nullable
   protected ChatComponent.State chatState;
   private boolean seenCodeOfConduct;

   public ClientConfigurationPacketListenerImpl(Minecraft $$0, Connection $$1, CommonListenerCookie $$2) {
      super($$0, $$1, $$2);
      this.levelLoadTracker = $$2.levelLoadTracker();
      this.localGameProfile = $$2.localGameProfile();
      this.receivedRegistries = $$2.receivedRegistries();
      this.enabledFeatures = $$2.enabledFeatures();
      this.chatState = $$2.chatState();
   }

   @Override
   public boolean isAcceptingMessages() {
      return this.connection.isConnected();
   }

   @Override
   protected void handleCustomPayload(CustomPacketPayload $$0) {
      this.handleUnknownCustomPayload($$0);
   }

   private void handleUnknownCustomPayload(CustomPacketPayload $$0) {
      LOGGER.warn("Unknown custom packet payload: {}", $$0.type().id());
   }

   @Override
   public void handleRegistryData(ClientboundRegistryDataPacket $$0) {
      PacketUtils.ensureRunningOnSameThread($$0, this, this.minecraft.packetProcessor());
      this.registryDataCollector.appendContents($$0.registry(), $$0.entries());
   }

   @Override
   public void handleUpdateTags(ClientboundUpdateTagsPacket $$0) {
      PacketUtils.ensureRunningOnSameThread($$0, this, this.minecraft.packetProcessor());
      this.registryDataCollector.appendTags($$0.getTags());
   }

   @Override
   public void handleEnabledFeatures(ClientboundUpdateEnabledFeaturesPacket $$0) {
      this.enabledFeatures = FeatureFlags.REGISTRY.fromNames($$0.features());
   }

   @Override
   public void handleSelectKnownPacks(ClientboundSelectKnownPacks $$0) {
      PacketUtils.ensureRunningOnSameThread($$0, this, this.minecraft.packetProcessor());
      if (this.knownPacks == null) {
         this.knownPacks = new KnownPacksManager();
      }

      List<KnownPack> $$1 = this.knownPacks.trySelectingPacks($$0.knownPacks());
      this.send(new ServerboundSelectKnownPacks($$1));
   }

   @Override
   public void handleResetChat(ClientboundResetChatPacket $$0) {
      this.chatState = null;
   }

   private <T> T runWithResources(Function<ResourceProvider, T> $$0) {
      if (this.knownPacks == null) {
         return (T)$$0.apply(ResourceProvider.EMPTY);
      } else {
         Object var3;
         try (CloseableResourceManager $$1 = this.knownPacks.createResourceManager()) {
            var3 = $$0.apply($$1);
         }

         return (T)var3;
      }
   }

   @Override
   public void handleCodeOfConduct(ClientboundCodeOfConductPacket $$0) {
      PacketUtils.ensureRunningOnSameThread($$0, this, this.minecraft.packetProcessor());
      if (this.seenCodeOfConduct) {
         throw new IllegalStateException("Server sent duplicate Code of Conduct");
      } else {
         this.seenCodeOfConduct = true;
         String $$1 = $$0.codeOfConduct();
         if (this.serverData != null && this.serverData.hasAcceptedCodeOfConduct($$1)) {
            this.send(ServerboundAcceptCodeOfConductPacket.INSTANCE);
         } else {
            Screen $$2 = this.minecraft.screen;
            this.minecraft.setScreen(new CodeOfConductScreen(this.serverData, $$2, $$1, $$1x -> {
               if ($$1x) {
                  this.send(ServerboundAcceptCodeOfConductPacket.INSTANCE);
                  this.minecraft.setScreen($$2);
               } else {
                  this.createDialogAccess().disconnect(DISCONNECTED_MESSAGE);
               }
            }));
         }
      }
   }

   @Override
   public void handleConfigurationFinished(ClientboundFinishConfigurationPacket $$0) {
      PacketUtils.ensureRunningOnSameThread($$0, this, this.minecraft.packetProcessor());
      RegistryAccess.Frozen $$1 = this.runWithResources(
         $$0x -> this.registryDataCollector.collectGameRegistries($$0x, this.receivedRegistries, this.connection.isMemoryConnection())
      );
      this.connection
         .setupInboundProtocol(
            GameProtocols.CLIENTBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator($$1)),
            new ClientPacketListener(
               this.minecraft,
               this.connection,
               new CommonListenerCookie(
                  this.levelLoadTracker,
                  this.localGameProfile,
                  this.telemetryManager,
                  $$1,
                  this.enabledFeatures,
                  this.serverBrand,
                  this.serverData,
                  this.postDisconnectScreen,
                  this.serverCookies,
                  this.chatState,
                  this.customReportDetails,
                  this.serverLinks(),
                  this.seenPlayers,
                  this.seenInsecureChatWarning
               )
            )
         );
      this.connection.send(ServerboundFinishConfigurationPacket.INSTANCE);
      this.connection.setupOutboundProtocol(GameProtocols.SERVERBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator($$1), new GameProtocols.Context(this) {
         @Override
         public boolean hasInfiniteMaterials() {
            return true;
         }
      }));
   }

   @Override
   public void tick() {
      this.sendDeferredPackets();
   }

   @Override
   public void onDisconnect(DisconnectionDetails $$0) {
      super.onDisconnect($$0);
      this.minecraft.clearDownloadedResourcePacks();
   }

   @Override
   protected DialogConnectionAccess createDialogAccess() {
      return new ClientCommonPacketListenerImpl.CommonDialogAccess(this) {
         @Override
         public void runCommand(String $$0, @Nullable Screen $$1) {
            ClientConfigurationPacketListenerImpl.LOGGER.warn("Commands are not supported in configuration phase, trying to run '{}'", $$0);
         }
      };
   }
}
