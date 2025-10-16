package net.minecraft.client.gui.screens.multiplayer;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.server.LanServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.slf4j.Logger;

public class ServerSelectionList extends ObjectSelectionList<ServerSelectionList.Entry> {
   static final ResourceLocation INCOMPATIBLE_SPRITE = ResourceLocation.withDefaultNamespace("server_list/incompatible");
   static final ResourceLocation UNREACHABLE_SPRITE = ResourceLocation.withDefaultNamespace("server_list/unreachable");
   static final ResourceLocation PING_1_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_1");
   static final ResourceLocation PING_2_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_2");
   static final ResourceLocation PING_3_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_3");
   static final ResourceLocation PING_4_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_4");
   static final ResourceLocation PING_5_SPRITE = ResourceLocation.withDefaultNamespace("server_list/ping_5");
   static final ResourceLocation PINGING_1_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_1");
   static final ResourceLocation PINGING_2_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_2");
   static final ResourceLocation PINGING_3_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_3");
   static final ResourceLocation PINGING_4_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_4");
   static final ResourceLocation PINGING_5_SPRITE = ResourceLocation.withDefaultNamespace("server_list/pinging_5");
   static final ResourceLocation JOIN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("server_list/join_highlighted");
   static final ResourceLocation JOIN_SPRITE = ResourceLocation.withDefaultNamespace("server_list/join");
   static final ResourceLocation MOVE_UP_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_up_highlighted");
   static final ResourceLocation MOVE_UP_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_up");
   static final ResourceLocation MOVE_DOWN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_down_highlighted");
   static final ResourceLocation MOVE_DOWN_SPRITE = ResourceLocation.withDefaultNamespace("server_list/move_down");
   static final Logger LOGGER = LogUtils.getLogger();
   static final ThreadPoolExecutor THREAD_POOL = new ScheduledThreadPoolExecutor(
      5,
      new ThreadFactoryBuilder()
         .setNameFormat("Server Pinger #%d")
         .setDaemon(true)
         .setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER))
         .build()
   );
   static final Component SCANNING_LABEL = Component.translatable("lanServer.scanning");
   static final Component CANT_RESOLVE_TEXT = Component.translatable("multiplayer.status.cannot_resolve").withColor(-65536);
   static final Component CANT_CONNECT_TEXT = Component.translatable("multiplayer.status.cannot_connect").withColor(-65536);
   static final Component INCOMPATIBLE_STATUS = Component.translatable("multiplayer.status.incompatible");
   static final Component NO_CONNECTION_STATUS = Component.translatable("multiplayer.status.no_connection");
   static final Component PINGING_STATUS = Component.translatable("multiplayer.status.pinging");
   static final Component ONLINE_STATUS = Component.translatable("multiplayer.status.online");
   private final JoinMultiplayerScreen screen;
   private final List<ServerSelectionList.OnlineServerEntry> onlineServers = Lists.<ServerSelectionList.OnlineServerEntry>newArrayList();
   private final ServerSelectionList.Entry lanHeader = new ServerSelectionList.LANHeader();
   private final List<ServerSelectionList.NetworkServerEntry> networkServers = Lists.<ServerSelectionList.NetworkServerEntry>newArrayList();

   public ServerSelectionList(JoinMultiplayerScreen $$0, Minecraft $$1, int $$2, int $$3, int $$4, int $$5) {
      super($$1, $$2, $$3, $$4, $$5);
      this.screen = $$0;
   }

   private void refreshEntries() {
      ServerSelectionList.Entry $$0 = this.getSelected();
      List<ServerSelectionList.Entry> $$1 = new ArrayList(this.onlineServers);
      $$1.add(this.lanHeader);
      $$1.addAll(this.networkServers);
      this.replaceEntries($$1);
      if ($$0 != null) {
         for(ServerSelectionList.Entry $$2 : $$1) {
            if ($$2.matches($$0)) {
               this.setSelected($$2);
               break;
            }
         }
      }
   }

   public void setSelected(@Nullable ServerSelectionList.Entry $$0) {
      super.setSelected($$0);
      this.screen.onSelectedChange();
   }

   public void updateOnlineServers(ServerList $$0) {
      this.onlineServers.clear();

      for(int $$1 = 0; $$1 < $$0.size(); ++$$1) {
         this.onlineServers.add(new ServerSelectionList.OnlineServerEntry(this.screen, $$0.get($$1)));
      }

      this.refreshEntries();
   }

   public void updateNetworkServers(List<LanServer> $$0) {
      int $$1 = $$0.size() - this.networkServers.size();
      this.networkServers.clear();

      for(LanServer $$2 : $$0) {
         this.networkServers.add(new ServerSelectionList.NetworkServerEntry(this.screen, $$2));
      }

      this.refreshEntries();

      for(int $$3 = this.networkServers.size() - $$1; $$3 < this.networkServers.size(); ++$$3) {
         ServerSelectionList.NetworkServerEntry $$4 = (ServerSelectionList.NetworkServerEntry)this.networkServers.get($$3);
         int $$5 = $$3 - this.networkServers.size() + this.children().size();
         int $$6 = this.getRowTop($$5);
         int $$7 = this.getRowBottom($$5);
         if ($$7 >= this.getY() && $$6 <= this.getBottom()) {
            this.minecraft.getNarrator().saySystemQueued(Component.translatable("multiplayer.lan.server_found", $$4.getServerNarration()));
         }
      }
   }

   @Override
   public int getRowWidth() {
      return 305;
   }

   public void removed() {
   }

   public abstract static class Entry extends ObjectSelectionList.Entry<ServerSelectionList.Entry> implements AutoCloseable {
      public void close() {
      }

      abstract boolean matches(ServerSelectionList.Entry var1);

      public abstract void join();
   }

   public static class LANHeader extends ServerSelectionList.Entry {
      private final Minecraft minecraft = Minecraft.getInstance();
      private final LoadingDotsWidget loadingDotsWidget = new LoadingDotsWidget(this.minecraft.font, ServerSelectionList.SCANNING_LABEL);

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.loadingDotsWidget.setPosition(this.getContentXMiddle() - this.minecraft.font.width(ServerSelectionList.SCANNING_LABEL) / 2, this.getContentY());
         this.loadingDotsWidget.render($$0, $$1, $$2, $$4);
      }

      @Override
      public Component getNarration() {
         return ServerSelectionList.SCANNING_LABEL;
      }

      @Override
      boolean matches(ServerSelectionList.Entry $$0) {
         return $$0 instanceof ServerSelectionList.LANHeader;
      }

      @Override
      public void join() {
      }
   }

   public static class NetworkServerEntry extends ServerSelectionList.Entry {
      private static final int ICON_WIDTH = 32;
      private static final Component LAN_SERVER_HEADER = Component.translatable("lanServer.title");
      private static final Component HIDDEN_ADDRESS_TEXT = Component.translatable("selectServer.hiddenAddress");
      private final JoinMultiplayerScreen screen;
      protected final Minecraft minecraft;
      protected final LanServer serverData;

      protected NetworkServerEntry(JoinMultiplayerScreen $$0, LanServer $$1) {
         this.screen = $$0;
         this.serverData = $$1;
         this.minecraft = Minecraft.getInstance();
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         $$0.drawString(this.minecraft.font, LAN_SERVER_HEADER, this.getContentX() + 32 + 3, this.getContentY() + 1, -1);
         $$0.drawString(this.minecraft.font, this.serverData.getMotd(), this.getContentX() + 32 + 3, this.getContentY() + 12, -8355712);
         if (this.minecraft.options.hideServerAddress) {
            $$0.drawString(this.minecraft.font, HIDDEN_ADDRESS_TEXT, this.getContentX() + 32 + 3, this.getContentY() + 12 + 11, -8355712);
         } else {
            $$0.drawString(this.minecraft.font, this.serverData.getAddress(), this.getContentX() + 32 + 3, this.getContentY() + 12 + 11, -8355712);
         }
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         if ($$1) {
            this.join();
         }

         return super.mouseClicked($$0, $$1);
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if ($$0.isSelection()) {
            this.join();
            return true;
         } else {
            return super.keyPressed($$0);
         }
      }

      @Override
      public void join() {
         this.screen.join(new ServerData(this.serverData.getMotd(), this.serverData.getAddress(), ServerData.Type.LAN));
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", this.getServerNarration());
      }

      public Component getServerNarration() {
         return Component.empty().append(LAN_SERVER_HEADER).append(CommonComponents.SPACE).append(this.serverData.getMotd());
      }

      @Override
      boolean matches(ServerSelectionList.Entry $$0) {
         if ($$0 instanceof ServerSelectionList.NetworkServerEntry $$1 && $$1.serverData == this.serverData) {
            return true;
         }

         return false;
      }
   }

   public class OnlineServerEntry extends ServerSelectionList.Entry {
      private static final int ICON_WIDTH = 32;
      private static final int ICON_HEIGHT = 32;
      private static final int SPACING = 5;
      private static final int STATUS_ICON_WIDTH = 10;
      private static final int STATUS_ICON_HEIGHT = 8;
      private final JoinMultiplayerScreen screen;
      private final Minecraft minecraft;
      private final ServerData serverData;
      private final FaviconTexture icon;
      @Nullable
      private byte[] lastIconBytes;
      @Nullable
      private List<Component> onlinePlayersTooltip;
      @Nullable
      private ResourceLocation statusIcon;
      @Nullable
      private Component statusIconTooltip;

      protected OnlineServerEntry(final JoinMultiplayerScreen param2, final ServerData param3) {
         this.screen = $$1;
         this.serverData = $$2;
         this.minecraft = Minecraft.getInstance();
         this.icon = FaviconTexture.forServer(this.minecraft.getTextureManager(), $$2.ip);
         this.refreshStatus();
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         if (this.serverData.state() == ServerData.State.INITIAL) {
            this.serverData.setState(ServerData.State.PINGING);
            this.serverData.motd = CommonComponents.EMPTY;
            this.serverData.status = CommonComponents.EMPTY;
            ServerSelectionList.THREAD_POOL
               .submit(
                  () -> {
                     try {
                        this.screen
                           .getPinger()
                           .pingServer(
                              this.serverData,
                              () -> this.minecraft.execute(this::updateServerList),
                              () -> {
                                 this.serverData
                                    .setState(
                                       this.serverData.protocol == SharedConstants.getCurrentVersion().protocolVersion()
                                          ? ServerData.State.SUCCESSFUL
                                          : ServerData.State.INCOMPATIBLE
                                    );
                                 this.minecraft.execute(this::refreshStatus);
                              }
                           );
                     } catch (UnknownHostException var2xx) {
                        this.serverData.setState(ServerData.State.UNREACHABLE);
                        this.serverData.motd = ServerSelectionList.CANT_RESOLVE_TEXT;
                        this.minecraft.execute(this::refreshStatus);
                     } catch (Exception var3xx) {
                        this.serverData.setState(ServerData.State.UNREACHABLE);
                        this.serverData.motd = ServerSelectionList.CANT_CONNECT_TEXT;
                        this.minecraft.execute(this::refreshStatus);
                     }
                  }
               );
         }

         $$0.drawString(this.minecraft.font, this.serverData.name, this.getContentX() + 32 + 3, this.getContentY() + 1, -1);
         List<FormattedCharSequence> $$5 = this.minecraft.font.split(this.serverData.motd, this.getContentWidth() - 32 - 2);

         for(int $$6 = 0; $$6 < Math.min($$5.size(), 2); ++$$6) {
            $$0.drawString(this.minecraft.font, (FormattedCharSequence)$$5.get($$6), this.getContentX() + 32 + 3, this.getContentY() + 12 + 9 * $$6, -8355712);
         }

         this.drawIcon($$0, this.getContentX(), this.getContentY(), this.icon.textureLocation());
         int $$7 = ServerSelectionList.this.children().indexOf(this);
         if (this.serverData.state() == ServerData.State.PINGING) {
            int $$8 = (int)(Util.getMillis() / 100L + (long)($$7 * 2) & 7L);
            if ($$8 > 4) {
               $$8 = 8 - $$8;
            }
            this.statusIcon = switch($$8) {
               case 1 -> ServerSelectionList.PINGING_2_SPRITE;
               case 2 -> ServerSelectionList.PINGING_3_SPRITE;
               case 3 -> ServerSelectionList.PINGING_4_SPRITE;
               case 4 -> ServerSelectionList.PINGING_5_SPRITE;
               default -> ServerSelectionList.PINGING_1_SPRITE;
            };
         }

         int $$9 = this.getContentRight() - 10 - 5;
         if (this.statusIcon != null) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, this.statusIcon, $$9, this.getContentY(), 10, 8);
         }

         byte[] $$10 = this.serverData.getIconBytes();
         if (!Arrays.equals($$10, this.lastIconBytes)) {
            if (this.uploadServerIcon($$10)) {
               this.lastIconBytes = $$10;
            } else {
               this.serverData.setIconBytes(null);
               this.updateServerList();
            }
         }

         Component $$11 = (Component)(this.serverData.state() == ServerData.State.INCOMPATIBLE
            ? this.serverData.version.copy().withStyle(ChatFormatting.RED)
            : this.serverData.status);
         int $$12 = this.minecraft.font.width($$11);
         int $$13 = $$9 - $$12 - 5;
         $$0.drawString(this.minecraft.font, $$11, $$13, this.getContentY() + 1, -8355712);
         if (this.statusIconTooltip != null && $$1 >= $$9 && $$1 <= $$9 + 10 && $$2 >= this.getContentY() && $$2 <= this.getContentY() + 8) {
            $$0.setTooltipForNextFrame(this.statusIconTooltip, $$1, $$2);
         } else if (this.onlinePlayersTooltip != null && $$1 >= $$13 && $$1 <= $$13 + $$12 && $$2 >= this.getContentY() && $$2 <= this.getContentY() - 1 + 9) {
            $$0.setTooltipForNextFrame(Lists.transform(this.onlinePlayersTooltip, Component::getVisualOrderText), $$1, $$2);
         }

         if (this.minecraft.options.touchscreen().get() || $$3) {
            $$0.fill(this.getContentX(), this.getContentY(), this.getContentX() + 32, this.getContentY() + 32, -1601138544);
            int $$14 = $$1 - this.getContentX();
            int $$15 = $$2 - this.getContentY();
            if (this.canJoin()) {
               if ($$14 < 32 && $$14 > 16) {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ServerSelectionList.JOIN_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
               } else {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ServerSelectionList.JOIN_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
               }
            }

            if ($$7 > 0) {
               if ($$14 < 16 && $$15 < 16) {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ServerSelectionList.MOVE_UP_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
               } else {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ServerSelectionList.MOVE_UP_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
               }
            }

            if ($$7 < this.screen.getServers().size() - 1) {
               if ($$14 < 16 && $$15 > 16) {
                  $$0.blitSprite(
                     RenderPipelines.GUI_TEXTURED, ServerSelectionList.MOVE_DOWN_HIGHLIGHTED_SPRITE, this.getContentX(), this.getContentY(), 32, 32
                  );
               } else {
                  $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ServerSelectionList.MOVE_DOWN_SPRITE, this.getContentX(), this.getContentY(), 32, 32);
               }
            }
         }
      }

      private void refreshStatus() {
         this.onlinePlayersTooltip = null;
         switch(this.serverData.state()) {
            case INITIAL:
            case PINGING:
               this.statusIcon = ServerSelectionList.PING_1_SPRITE;
               this.statusIconTooltip = ServerSelectionList.PINGING_STATUS;
               break;
            case INCOMPATIBLE:
               this.statusIcon = ServerSelectionList.INCOMPATIBLE_SPRITE;
               this.statusIconTooltip = ServerSelectionList.INCOMPATIBLE_STATUS;
               this.onlinePlayersTooltip = this.serverData.playerList;
               break;
            case UNREACHABLE:
               this.statusIcon = ServerSelectionList.UNREACHABLE_SPRITE;
               this.statusIconTooltip = ServerSelectionList.NO_CONNECTION_STATUS;
               break;
            case SUCCESSFUL:
               if (this.serverData.ping < 150L) {
                  this.statusIcon = ServerSelectionList.PING_5_SPRITE;
               } else if (this.serverData.ping < 300L) {
                  this.statusIcon = ServerSelectionList.PING_4_SPRITE;
               } else if (this.serverData.ping < 600L) {
                  this.statusIcon = ServerSelectionList.PING_3_SPRITE;
               } else if (this.serverData.ping < 1000L) {
                  this.statusIcon = ServerSelectionList.PING_2_SPRITE;
               } else {
                  this.statusIcon = ServerSelectionList.PING_1_SPRITE;
               }

               this.statusIconTooltip = Component.translatable("multiplayer.status.ping", this.serverData.ping);
               this.onlinePlayersTooltip = this.serverData.playerList;
         }
      }

      public void updateServerList() {
         this.screen.getServers().save();
      }

      protected void drawIcon(GuiGraphics $$0, int $$1, int $$2, ResourceLocation $$3) {
         $$0.blit(RenderPipelines.GUI_TEXTURED, $$3, $$1, $$2, 0.0F, 0.0F, 32, 32, 32, 32);
      }

      private boolean canJoin() {
         return true;
      }

      private boolean uploadServerIcon(@Nullable byte[] $$0) {
         if ($$0 == null) {
            this.icon.clear();
         } else {
            try {
               this.icon.upload(NativeImage.read($$0));
            } catch (Throwable var3) {
               ServerSelectionList.LOGGER.error("Invalid icon for server {} ({})", this.serverData.name, this.serverData.ip, var3);
               return false;
            }
         }

         return true;
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if ($$0.isSelection()) {
            this.join();
            return true;
         } else {
            if ($$0.hasShiftDown()) {
               ServerSelectionList $$1 = this.screen.serverSelectionList;
               int $$2 = $$1.children().indexOf(this);
               if ($$2 == -1) {
                  return true;
               }

               if ($$0.isDown() && $$2 < this.screen.getServers().size() - 1 || $$0.isUp() && $$2 > 0) {
                  this.swap($$2, $$0.isDown() ? $$2 + 1 : $$2 - 1);
                  return true;
               }
            }

            return super.keyPressed($$0);
         }
      }

      @Override
      public void join() {
         this.screen.join(this.serverData);
      }

      private void swap(int $$0, int $$1) {
         this.screen.getServers().swap($$0, $$1);
         this.screen.serverSelectionList.swap($$0, $$1);
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         double $$2 = $$0.x() - (double)this.getX();
         double $$3 = $$0.y() - (double)this.getY();
         if ($$2 <= 32.0) {
            if ($$2 < 32.0 && $$2 > 16.0 && this.canJoin()) {
               this.join();
               return true;
            }

            int $$4 = this.screen.serverSelectionList.children().indexOf(this);
            if ($$2 < 16.0 && $$3 < 16.0 && $$4 > 0) {
               this.swap($$4, $$4 - 1);
               return true;
            }

            if ($$2 < 16.0 && $$3 > 16.0 && $$4 < this.screen.getServers().size() - 1) {
               this.swap($$4, $$4 + 1);
               return true;
            }
         }

         if ($$1) {
            this.join();
         }

         return super.mouseClicked($$0, $$1);
      }

      public ServerData getServerData() {
         return this.serverData;
      }

      @Override
      public Component getNarration() {
         MutableComponent $$0 = Component.empty();
         $$0.append(Component.translatable("narrator.select", this.serverData.name));
         $$0.append(CommonComponents.NARRATION_SEPARATOR);
         switch(this.serverData.state()) {
            case PINGING:
               $$0.append(ServerSelectionList.PINGING_STATUS);
               break;
            case INCOMPATIBLE:
               $$0.append(ServerSelectionList.INCOMPATIBLE_STATUS);
               $$0.append(CommonComponents.NARRATION_SEPARATOR);
               $$0.append(Component.translatable("multiplayer.status.version.narration", this.serverData.version));
               $$0.append(CommonComponents.NARRATION_SEPARATOR);
               $$0.append(Component.translatable("multiplayer.status.motd.narration", this.serverData.motd));
               break;
            case UNREACHABLE:
               $$0.append(ServerSelectionList.NO_CONNECTION_STATUS);
               break;
            default:
               $$0.append(ServerSelectionList.ONLINE_STATUS);
               $$0.append(CommonComponents.NARRATION_SEPARATOR);
               $$0.append(Component.translatable("multiplayer.status.ping.narration", this.serverData.ping));
               $$0.append(CommonComponents.NARRATION_SEPARATOR);
               $$0.append(Component.translatable("multiplayer.status.motd.narration", this.serverData.motd));
               if (this.serverData.players != null) {
                  $$0.append(CommonComponents.NARRATION_SEPARATOR);
                  $$0.append(
                     Component.translatable("multiplayer.status.player_count.narration", this.serverData.players.online(), this.serverData.players.max())
                  );
                  $$0.append(CommonComponents.NARRATION_SEPARATOR);
                  $$0.append(ComponentUtils.formatList(this.serverData.playerList, Component.literal(", ")));
               }
         }

         return $$0;
      }

      @Override
      public void close() {
         this.icon.close();
      }

      @Override
      boolean matches(ServerSelectionList.Entry $$0) {
         if ($$0 instanceof ServerSelectionList.OnlineServerEntry $$1 && $$1.serverData == this.serverData) {
            return true;
         }

         return false;
      }
   }
}
