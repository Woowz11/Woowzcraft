package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.protocol.status.ClientStatusPacketListener;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.network.protocol.status.ServerboundStatusRequestPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import org.slf4j.Logger;

public class ServerStatusPinger {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component CANT_CONNECT_MESSAGE = Component.translatable("multiplayer.status.cannot_connect").withColor(-65536);
   private final List<Connection> connections = Collections.synchronizedList(Lists.newArrayList());

   public void pingServer(final ServerData $$0, final Runnable $$1, final Runnable $$2) throws UnknownHostException {
      final ServerAddress $$3 = ServerAddress.parseString($$0.ip);
      Optional<InetSocketAddress> $$4 = ServerNameResolver.DEFAULT.resolveAddress($$3).map(ResolvedServerAddress::asInetSocketAddress);
      if ($$4.isEmpty()) {
         this.onPingFailed(ConnectScreen.UNKNOWN_HOST_MESSAGE, $$0);
      } else {
         final InetSocketAddress $$5 = (InetSocketAddress)$$4.get();
         final Connection $$6 = Connection.connectToServer($$5, false, null);
         this.connections.add($$6);
         $$0.motd = Component.translatable("multiplayer.status.pinging");
         $$0.playerList = Collections.emptyList();
         ClientStatusPacketListener $$7 = new ClientStatusPacketListener() {
            private boolean success;
            private boolean receivedPing;
            private long pingStart;

            @Override
            public void handleStatusResponse(ClientboundStatusResponsePacket $$0x) {
               if (this.receivedPing) {
                  $$6.disconnect(Component.translatable("multiplayer.status.unrequested"));
               } else {
                  this.receivedPing = true;
                  ServerStatus $$1x = $$0.status();
                  $$0.motd = $$1x.description();
                  $$1x.version().ifPresentOrElse($$1xxx -> {
                     $$0.version = Component.literal($$1xxx.name());
                     $$0.protocol = $$1xxx.protocol();
                  }, () -> {
                     $$0.version = Component.translatable("multiplayer.status.old");
                     $$0.protocol = 0;
                  });
                  $$1x.players().ifPresentOrElse($$1xxx -> {
                     $$0.status = ServerStatusPinger.formatPlayerCount($$1xxx.online(), $$1xxx.max());
                     $$0.players = $$1xxx;
                     if (!$$1xxx.sample().isEmpty()) {
                        List<Component> $$2xxx = new ArrayList($$1xxx.sample().size());

                        for(NameAndId $$3xxx : $$1xxx.sample()) {
                           Component $$4;
                           if ($$3xxx.equals(MinecraftServer.ANONYMOUS_PLAYER_PROFILE)) {
                              $$4 = Component.translatable("multiplayer.status.anonymous_player");
                           } else {
                              $$4 = Component.literal($$3xxx.name());
                           }

                           $$2xxx.add($$4);
                        }

                        if ($$1xxx.sample().size() < $$1xxx.online()) {
                           $$2xxx.add(Component.translatable("multiplayer.status.and_more", $$1xxx.online() - $$1xxx.sample().size()));
                        }

                        $$0.playerList = $$2xxx;
                     } else {
                        $$0.playerList = List.of();
                     }
                  }, () -> $$0.status = Component.translatable("multiplayer.status.unknown").withStyle(ChatFormatting.DARK_GRAY));
                  $$1x.favicon().ifPresent($$2xx -> {
                     if (!Arrays.equals($$2xx.iconBytes(), $$0.getIconBytes())) {
                        $$0.setIconBytes(ServerData.validateIcon($$2xx.iconBytes()));
                        $$1.run();
                     }
                  });
                  this.pingStart = Util.getMillis();
                  $$6.send(new ServerboundPingRequestPacket(this.pingStart));
                  this.success = true;
               }
            }

            @Override
            public void handlePongResponse(ClientboundPongResponsePacket $$0x) {
               long $$1x = this.pingStart;
               long $$2x = Util.getMillis();
               $$0.ping = $$2x - $$1x;
               $$6.disconnect(Component.translatable("multiplayer.status.finished"));
               $$2.run();
            }

            @Override
            public void onDisconnect(DisconnectionDetails $$0x) {
               if (!this.success) {
                  ServerStatusPinger.this.onPingFailed($$0.reason(), $$0);
                  ServerStatusPinger.this.pingLegacyServer($$5, $$3, $$0);
               }
            }

            @Override
            public boolean isAcceptingMessages() {
               return $$6.isConnected();
            }
         };

         try {
            $$6.initiateServerboundStatusConnection($$3.getHost(), $$3.getPort(), $$7);
            $$6.send(ServerboundStatusRequestPacket.INSTANCE);
         } catch (Throwable var10) {
            LOGGER.error("Failed to ping server {}", $$3, var10);
         }
      }
   }

   void onPingFailed(Component $$0, ServerData $$1) {
      LOGGER.error("Can't ping {}: {}", $$1.ip, $$0.getString());
      $$1.motd = CANT_CONNECT_MESSAGE;
      $$1.status = CommonComponents.EMPTY;
   }

   void pingLegacyServer(InetSocketAddress $$0, final ServerAddress $$1, final ServerData $$2) {
      new Bootstrap().group((EventLoopGroup)Connection.NETWORK_WORKER_GROUP.get()).handler(new ChannelInitializer<Channel>(this) {
         @Override
         protected void initChannel(Channel $$0) {
            try {
               $$0.config().setOption(ChannelOption.TCP_NODELAY, true);
            } catch (ChannelException var3) {
            }

            $$0.pipeline().addLast(new LegacyServerPinger($$1, ($$1xx, $$2xx, $$3, $$4, $$5) -> {
               $$2.setState(ServerData.State.INCOMPATIBLE);
               $$2.version = Component.literal($$2xx);
               $$2.motd = Component.literal($$3);
               $$2.status = ServerStatusPinger.formatPlayerCount($$4, $$5);
               $$2.players = new ServerStatus.Players($$5, $$4, List.of());
            }));
         }
      }).channel(NioSocketChannel.class).connect($$0.getAddress(), $$0.getPort());
   }

   public static Component formatPlayerCount(int $$0, int $$1) {
      Component $$2 = Component.literal(Integer.toString($$0)).withStyle(ChatFormatting.GRAY);
      Component $$3 = Component.literal(Integer.toString($$1)).withStyle(ChatFormatting.GRAY);
      return Component.translatable("multiplayer.status.player_count", $$2, $$3).withStyle(ChatFormatting.DARK_GRAY);
   }

   public void tick() {
      synchronized(this.connections) {
         Iterator<Connection> $$0 = this.connections.iterator();

         while($$0.hasNext()) {
            Connection $$1 = (Connection)$$0.next();
            if ($$1.isConnected()) {
               $$1.tick();
            } else {
               $$0.remove();
               $$1.handleDisconnection();
            }
         }
      }
   }

   public void removeAll() {
      synchronized(this.connections) {
         Iterator<Connection> $$0 = this.connections.iterator();

         while($$0.hasNext()) {
            Connection $$1 = (Connection)$$0.next();
            if ($$1.isConnected()) {
               $$0.remove();
               $$1.disconnect(Component.translatable("multiplayer.status.cancelled"));
            }
         }
      }
   }
}
