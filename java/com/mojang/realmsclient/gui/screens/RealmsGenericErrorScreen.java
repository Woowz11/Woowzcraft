package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.client.RealmsError;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;

public class RealmsGenericErrorScreen extends RealmsScreen {
   private final Screen nextScreen;
   private final RealmsGenericErrorScreen.ErrorMessage lines;
   private MultiLineLabel line2Split = MultiLineLabel.EMPTY;

   public RealmsGenericErrorScreen(RealmsServiceException $$0, Screen $$1) {
      super(GameNarrator.NO_TITLE);
      this.nextScreen = $$1;
      this.lines = errorMessage($$0);
   }

   public RealmsGenericErrorScreen(Component $$0, Screen $$1) {
      super(GameNarrator.NO_TITLE);
      this.nextScreen = $$1;
      this.lines = errorMessage($$0);
   }

   public RealmsGenericErrorScreen(Component $$0, Component $$1, Screen $$2) {
      super(GameNarrator.NO_TITLE);
      this.nextScreen = $$2;
      this.lines = errorMessage($$0, $$1);
   }

   private static RealmsGenericErrorScreen.ErrorMessage errorMessage(RealmsServiceException $$0) {
      RealmsError $$1 = $$0.realmsError;
      return errorMessage(Component.translatable("mco.errorMessage.realmsService.realmsError", $$1.errorCode()), $$1.errorMessage());
   }

   private static RealmsGenericErrorScreen.ErrorMessage errorMessage(Component $$0) {
      return errorMessage(Component.translatable("mco.errorMessage.generic"), $$0);
   }

   private static RealmsGenericErrorScreen.ErrorMessage errorMessage(Component $$0, Component $$1) {
      return new RealmsGenericErrorScreen.ErrorMessage($$0, $$1);
   }

   @Override
   public void init() {
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_OK, $$0 -> this.onClose()).bounds(this.width / 2 - 100, this.height - 52, 200, 20).build());
      this.line2Split = MultiLineLabel.create(this.font, this.lines.detail, this.width * 3 / 4);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.nextScreen);
   }

   @Override
   public Component getNarrationMessage() {
      return Component.empty().append(this.lines.title).append(": ").append(this.lines.detail);
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.lines.title, this.width / 2, 80, -1);
      this.line2Split.render($$0, MultiLineLabel.Align.CENTER, this.width / 2, 100, 9, true, -2142128);
   }

   static record ErrorMessage(Component title, Component detail) {
      final Component title;
      final Component detail;
   }
}
