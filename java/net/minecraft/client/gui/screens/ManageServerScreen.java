package net.minecraft.client.gui.screens;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ManageServerScreen extends Screen {
   private static final Component NAME_LABEL = Component.translatable("manageServer.enterName");
   private static final Component IP_LABEL = Component.translatable("manageServer.enterIp");
   private static final Component DEFAULT_SERVER_NAME = Component.translatable("selectServer.defaultName");
   private Button addButton;
   private final BooleanConsumer callback;
   private final ServerData serverData;
   private EditBox ipEdit;
   private EditBox nameEdit;
   private final Screen lastScreen;

   public ManageServerScreen(Screen $$0, Component $$1, BooleanConsumer $$2, ServerData $$3) {
      super($$1);
      this.lastScreen = $$0;
      this.callback = $$2;
      this.serverData = $$3;
   }

   @Override
   protected void init() {
      this.nameEdit = new EditBox(this.font, this.width / 2 - 100, 66, 200, 20, NAME_LABEL);
      this.nameEdit.setValue(this.serverData.name);
      this.nameEdit.setHint(DEFAULT_SERVER_NAME);
      this.nameEdit.setResponder($$0 -> this.updateAddButtonStatus());
      this.addWidget(this.nameEdit);
      this.ipEdit = new EditBox(this.font, this.width / 2 - 100, 106, 200, 20, IP_LABEL);
      this.ipEdit.setMaxLength(128);
      this.ipEdit.setValue(this.serverData.ip);
      this.ipEdit.setResponder($$0 -> this.updateAddButtonStatus());
      this.addWidget(this.ipEdit);
      this.addRenderableWidget(
         CycleButton.builder(ServerData.ServerPackStatus::getName)
            .withValues(ServerData.ServerPackStatus.values())
            .withInitialValue(this.serverData.getResourcePackStatus())
            .create(
               this.width / 2 - 100,
               this.height / 4 + 72,
               200,
               20,
               Component.translatable("manageServer.resourcePack"),
               ($$0, $$1) -> this.serverData.setResourcePackStatus($$1)
            )
      );
      this.addButton = this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, $$0 -> this.onAdd()).bounds(this.width / 2 - 100, this.height / 4 + 96 + 18, 200, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, $$0 -> this.callback.accept(false))
            .bounds(this.width / 2 - 100, this.height / 4 + 120 + 18, 200, 20)
            .build()
      );
      this.updateAddButtonStatus();
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.nameEdit);
   }

   @Override
   public void resize(Minecraft $$0, int $$1, int $$2) {
      String $$3 = this.ipEdit.getValue();
      String $$4 = this.nameEdit.getValue();
      this.init($$0, $$1, $$2);
      this.ipEdit.setValue($$3);
      this.nameEdit.setValue($$4);
   }

   private void onAdd() {
      String $$0 = this.nameEdit.getValue();
      this.serverData.name = $$0.isEmpty() ? DEFAULT_SERVER_NAME.getString() : $$0;
      this.serverData.ip = this.ipEdit.getValue();
      this.callback.accept(true);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private void updateAddButtonStatus() {
      this.addButton.active = ServerAddress.isValidAddress(this.ipEdit.getValue());
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);
      $$0.drawString(this.font, NAME_LABEL, this.width / 2 - 100 + 1, 53, -6250336);
      $$0.drawString(this.font, IP_LABEL, this.width / 2 - 100 + 1, 94, -6250336);
      this.nameEdit.render($$0, $$1, $$2, $$3);
      this.ipEdit.render($$0, $$1, $$2, $$3);
   }
}
