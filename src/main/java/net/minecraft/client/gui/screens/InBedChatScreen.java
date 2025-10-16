package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;

public class InBedChatScreen extends ChatScreen {
   private Button leaveBedButton;

   public InBedChatScreen(String $$0, boolean $$1) {
      super($$0, $$1);
   }

   @Override
   protected void init() {
      super.init();
      this.leaveBedButton = Button.builder(Component.translatable("multiplayer.stopSleeping"), $$0 -> this.sendWakeUp())
         .bounds(this.width / 2 - 100, this.height - 40, 200, 20)
         .build();
      this.addRenderableWidget(this.leaveBedButton);
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      if (!this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer())) {
         this.leaveBedButton.render($$0, $$1, $$2, $$3);
      } else {
         super.render($$0, $$1, $$2, $$3);
      }
   }

   @Override
   public void onClose() {
      this.sendWakeUp();
   }

   @Override
   public boolean charTyped(CharacterEvent $$0) {
      return !this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer()) ? true : super.charTyped($$0);
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if ($$0.isEscape()) {
         this.sendWakeUp();
      }

      if (!this.minecraft.getChatStatus().isChatAllowed(this.minecraft.isLocalServer())) {
         return true;
      } else if ($$0.isConfirmation()) {
         this.handleChatInput(this.input.getValue(), true);
         this.input.setValue("");
         this.minecraft.gui.getChat().resetChatScroll();
         return true;
      } else {
         return super.keyPressed($$0);
      }
   }

   private void sendWakeUp() {
      ClientPacketListener $$0 = this.minecraft.player.connection;
      $$0.send(new ServerboundPlayerCommandPacket(this.minecraft.player, ServerboundPlayerCommandPacket.Action.STOP_SLEEPING));
   }

   public void onPlayerWokeUp() {
      String $$0 = this.input.getValue();
      if (!this.isDraft && !$$0.isEmpty()) {
         this.exitReason = ChatScreen.ExitReason.DONE;
         this.minecraft.setScreen(new ChatScreen($$0, false));
      } else {
         this.exitReason = ChatScreen.ExitReason.INTERRUPTED;
         this.minecraft.setScreen(null);
      }
   }
}
