package net.minecraft.client.gui.screens;

import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.PublishCommand;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.level.GameType;

public class ShareToLanScreen extends Screen {
   private static final int PORT_LOWER_BOUND = 1024;
   private static final int PORT_HIGHER_BOUND = 65535;
   private static final Component ALLOW_COMMANDS_LABEL = Component.translatable("selectWorld.allowCommands");
   private static final Component GAME_MODE_LABEL = Component.translatable("selectWorld.gameMode");
   private static final Component INFO_TEXT = Component.translatable("lanServer.otherPlayers");
   private static final Component PORT_INFO_TEXT = Component.translatable("lanServer.port");
   private static final Component PORT_UNAVAILABLE = Component.translatable("lanServer.port.unavailable", 1024, 65535);
   private static final Component INVALID_PORT = Component.translatable("lanServer.port.invalid", 1024, 65535);
   private static final int INVALID_PORT_COLOR = -43691;
   private final Screen lastScreen;
   private GameType gameMode = GameType.SURVIVAL;
   private boolean commands;
   private int port = HttpUtil.getAvailablePort();
   @Nullable
   private EditBox portEdit;

   public ShareToLanScreen(Screen $$0) {
      super(Component.translatable("lanServer.title"));
      this.lastScreen = $$0;
   }

   @Override
   protected void init() {
      IntegratedServer $$0 = this.minecraft.getSingleplayerServer();
      this.gameMode = $$0.getDefaultGameType();
      this.commands = $$0.getWorldData().isAllowCommands();
      this.addRenderableWidget(
         CycleButton.builder(GameType::getShortDisplayName)
            .withValues(GameType.SURVIVAL, GameType.SPECTATOR, GameType.CREATIVE, GameType.ADVENTURE)
            .withInitialValue(this.gameMode)
            .create(this.width / 2 - 155, 100, 150, 20, GAME_MODE_LABEL, ($$0x, $$1x) -> this.gameMode = $$1x)
      );
      this.addRenderableWidget(
         CycleButton.onOffBuilder(this.commands).create(this.width / 2 + 5, 100, 150, 20, ALLOW_COMMANDS_LABEL, ($$0x, $$1x) -> this.commands = $$1x)
      );
      Button $$1 = Button.builder(Component.translatable("lanServer.start"), $$1x -> {
         this.minecraft.setScreen(null);
         Component $$2;
         if ($$0.publishServer(this.gameMode, this.commands, this.port)) {
            $$2 = PublishCommand.getSuccessMessage(this.port);
         } else {
            $$2 = Component.translatable("commands.publish.failed");
         }

         this.minecraft.gui.getChat().addMessage($$2);
         this.minecraft.getNarrator().saySystemQueued($$2);
         this.minecraft.updateTitle();
      }).bounds(this.width / 2 - 155, this.height - 28, 150, 20).build();
      this.portEdit = new EditBox(this.font, this.width / 2 - 75, 160, 150, 20, Component.translatable("lanServer.port"));
      this.portEdit.setResponder($$1x -> {
         Component $$2 = this.tryParsePort($$1x);
         this.portEdit.setHint(Component.literal(this.port + ""));
         if ($$2 == null) {
            this.portEdit.setTextColor(-2039584);
            this.portEdit.setTooltip(null);
            $$1.active = true;
         } else {
            this.portEdit.setTextColor(-43691);
            this.portEdit.setTooltip(Tooltip.create($$2));
            $$1.active = false;
         }
      });
      this.portEdit.setHint(Component.literal(this.port + ""));
      this.addRenderableWidget(this.portEdit);
      this.addRenderableWidget($$1);
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.onClose()).bounds(this.width / 2 + 5, this.height - 28, 150, 20).build()
      );
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Nullable
   private Component tryParsePort(String $$0) {
      if ($$0.isBlank()) {
         this.port = HttpUtil.getAvailablePort();
         return null;
      } else {
         try {
            this.port = Integer.parseInt($$0);
            if (this.port < 1024 || this.port > 65535) {
               return INVALID_PORT;
            } else {
               return !HttpUtil.isPortAvailable(this.port) ? PORT_UNAVAILABLE : null;
            }
         } catch (NumberFormatException var3) {
            this.port = HttpUtil.getAvailablePort();
            return INVALID_PORT;
         }
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.title, this.width / 2, 50, -1);
      $$0.drawCenteredString(this.font, INFO_TEXT, this.width / 2, 82, -1);
      $$0.drawCenteredString(this.font, PORT_INFO_TEXT, this.width / 2, 142, -1);
   }
}
