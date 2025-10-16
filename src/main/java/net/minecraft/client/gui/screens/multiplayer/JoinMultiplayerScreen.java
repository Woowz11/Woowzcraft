package net.minecraft.client.gui.screens.multiplayer;

import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.ManageServerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.server.LanServer;
import net.minecraft.client.server.LanServerDetection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public class JoinMultiplayerScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int TOP_ROW_BUTTON_WIDTH = 100;
   private static final int LOWER_ROW_BUTTON_WIDTH = 74;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 60);
   private final ServerStatusPinger pinger = new ServerStatusPinger();
   private final Screen lastScreen;
   protected ServerSelectionList serverSelectionList;
   private ServerList servers;
   private Button editButton;
   private Button selectButton;
   private Button deleteButton;
   private ServerData editingServer;
   private LanServerDetection.LanServerList lanServerList;
   @Nullable
   private LanServerDetection.LanServerDetector lanServerDetector;

   public JoinMultiplayerScreen(Screen $$0) {
      super(Component.translatable("multiplayer.title"));
      this.lastScreen = $$0;
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.servers = new ServerList(this.minecraft);
      this.servers.load();
      this.lanServerList = new LanServerDetection.LanServerList();

      try {
         this.lanServerDetector = new LanServerDetection.LanServerDetector(this.lanServerList);
         this.lanServerDetector.start();
      } catch (Exception var4) {
         LOGGER.warn("Unable to start LAN server detection: {}", var4.getMessage());
      }

      this.serverSelectionList = this.layout
         .addToContents(new ServerSelectionList(this, this.minecraft, this.width, this.layout.getContentHeight(), this.layout.getHeaderHeight(), 36));
      this.serverSelectionList.updateOnlineServers(this.servers);
      LinearLayout $$1 = this.layout.addToFooter(LinearLayout.vertical().spacing(4));
      $$1.defaultCellSetting().alignHorizontallyCenter();
      LinearLayout $$2 = $$1.addChild(LinearLayout.horizontal().spacing(4));
      LinearLayout $$3 = $$1.addChild(LinearLayout.horizontal().spacing(4));
      this.selectButton = $$2.addChild(Button.builder(Component.translatable("selectServer.select"), $$0 -> {
         ServerSelectionList.Entry $$1xx = this.serverSelectionList.getSelected();
         if ($$1xx != null) {
            $$1xx.join();
         }
      }).width(100).build());
      $$2.addChild(Button.builder(Component.translatable("selectServer.direct"), $$0 -> {
         this.editingServer = new ServerData(I18n.get("selectServer.defaultName"), "", ServerData.Type.OTHER);
         this.minecraft.setScreen(new DirectJoinServerScreen(this, this::directJoinCallback, this.editingServer));
      }).width(100).build());
      $$2.addChild(Button.builder(Component.translatable("selectServer.add"), $$0 -> {
         this.editingServer = new ServerData("", "", ServerData.Type.OTHER);
         this.minecraft.setScreen(new ManageServerScreen(this, Component.translatable("manageServer.add.title"), this::addServerCallback, this.editingServer));
      }).width(100).build());
      this.editButton = $$3.addChild(
         Button.builder(
               Component.translatable("selectServer.edit"),
               $$0 -> {
                  ServerSelectionList.Entry $$1xx = this.serverSelectionList.getSelected();
                  if ($$1xx instanceof ServerSelectionList.OnlineServerEntry) {
                     ServerData $$2xx = ((ServerSelectionList.OnlineServerEntry)$$1xx).getServerData();
                     this.editingServer = new ServerData($$2xx.name, $$2xx.ip, ServerData.Type.OTHER);
                     this.editingServer.copyFrom($$2xx);
                     this.minecraft
                        .setScreen(
                           new ManageServerScreen(this, Component.translatable("manageServer.edit.title"), this::editServerCallback, this.editingServer)
                        );
                  }
               }
            )
            .width(74)
            .build()
      );
      this.deleteButton = $$3.addChild(Button.builder(Component.translatable("selectServer.delete"), $$0 -> {
         ServerSelectionList.Entry $$1xx = this.serverSelectionList.getSelected();
         if ($$1xx instanceof ServerSelectionList.OnlineServerEntry) {
            String $$2xx = ((ServerSelectionList.OnlineServerEntry)$$1xx).getServerData().name;
            if ($$2xx != null) {
               Component $$3xx = Component.translatable("selectServer.deleteQuestion");
               Component $$4 = Component.translatable("selectServer.deleteWarning", $$2xx);
               Component $$5 = Component.translatable("selectServer.deleteButton");
               Component $$6 = CommonComponents.GUI_CANCEL;
               this.minecraft.setScreen(new ConfirmScreen(this::deleteCallback, $$3xx, $$4, $$5, $$6));
            }
         }
      }).width(74).build());
      $$3.addChild(Button.builder(Component.translatable("selectServer.refresh"), $$0 -> this.refreshServerList()).width(74).build());
      $$3.addChild(Button.builder(CommonComponents.GUI_BACK, $$0 -> this.onClose()).width(74).build());
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
      this.onSelectedChange();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.serverSelectionList != null) {
         this.serverSelectionList.updateSize(this.width, this.layout);
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public void tick() {
      super.tick();
      List<LanServer> $$0 = this.lanServerList.takeDirtyServers();
      if ($$0 != null) {
         this.serverSelectionList.updateNetworkServers($$0);
      }

      this.pinger.tick();
   }

   @Override
   public void removed() {
      if (this.lanServerDetector != null) {
         this.lanServerDetector.interrupt();
         this.lanServerDetector = null;
      }

      this.pinger.removeAll();
      this.serverSelectionList.removed();
   }

   private void refreshServerList() {
      this.minecraft.setScreen(new JoinMultiplayerScreen(this.lastScreen));
   }

   private void deleteCallback(boolean $$0) {
      ServerSelectionList.Entry $$1 = this.serverSelectionList.getSelected();
      if ($$0 && $$1 instanceof ServerSelectionList.OnlineServerEntry) {
         this.servers.remove(((ServerSelectionList.OnlineServerEntry)$$1).getServerData());
         this.servers.save();
         this.serverSelectionList.setSelected(null);
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.minecraft.setScreen(this);
   }

   private void editServerCallback(boolean $$0) {
      ServerSelectionList.Entry $$1 = this.serverSelectionList.getSelected();
      if ($$0 && $$1 instanceof ServerSelectionList.OnlineServerEntry) {
         ServerData $$2 = ((ServerSelectionList.OnlineServerEntry)$$1).getServerData();
         $$2.name = this.editingServer.name;
         $$2.ip = this.editingServer.ip;
         $$2.copyFrom(this.editingServer);
         this.servers.save();
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.minecraft.setScreen(this);
   }

   private void addServerCallback(boolean $$0) {
      if ($$0) {
         ServerData $$1 = this.servers.unhide(this.editingServer.ip);
         if ($$1 != null) {
            $$1.copyNameIconFrom(this.editingServer);
            this.servers.save();
         } else {
            this.servers.add(this.editingServer, false);
            this.servers.save();
         }

         this.serverSelectionList.setSelected(null);
         this.serverSelectionList.updateOnlineServers(this.servers);
      }

      this.minecraft.setScreen(this);
   }

   private void directJoinCallback(boolean $$0) {
      if ($$0) {
         ServerData $$1 = this.servers.get(this.editingServer.ip);
         if ($$1 == null) {
            this.servers.add(this.editingServer, true);
            this.servers.save();
            this.join(this.editingServer);
         } else {
            this.join($$1);
         }
      } else {
         this.minecraft.setScreen(this);
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if (super.keyPressed($$0)) {
         return true;
      } else if ($$0.key() == 294) {
         this.refreshServerList();
         return true;
      } else {
         return false;
      }
   }

   public void join(ServerData $$0) {
      ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString($$0.ip), $$0, false, null);
   }

   protected void onSelectedChange() {
      this.selectButton.active = false;
      this.editButton.active = false;
      this.deleteButton.active = false;
      ServerSelectionList.Entry $$0 = this.serverSelectionList.getSelected();
      if ($$0 != null && !($$0 instanceof ServerSelectionList.LANHeader)) {
         this.selectButton.active = true;
         if ($$0 instanceof ServerSelectionList.OnlineServerEntry) {
            this.editButton.active = true;
            this.deleteButton.active = true;
         }
      }
   }

   public ServerStatusPinger getPinger() {
      return this.pinger;
   }

   public ServerList getServers() {
      return this.servers;
   }
}
