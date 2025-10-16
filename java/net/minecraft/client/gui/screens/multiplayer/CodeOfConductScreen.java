package net.minecraft.client.gui.screens.multiplayer;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CodeOfConductScreen extends WarningScreen {
   private static final Component TITLE = Component.translatable("multiplayer.codeOfConduct.title").withStyle(ChatFormatting.BOLD);
   private static final Component CHECK = Component.translatable("multiplayer.codeOfConduct.check");
   @Nullable
   private final ServerData serverData;
   private final String codeOfConductText;
   private final BooleanConsumer resultConsumer;
   private final Screen parent;

   private CodeOfConductScreen(@Nullable ServerData $$0, Screen $$1, Component $$2, String $$3, BooleanConsumer $$4) {
      super(TITLE, $$2, CHECK, TITLE.copy().append("\n").append($$2));
      this.serverData = $$0;
      this.parent = $$1;
      this.codeOfConductText = $$3;
      this.resultConsumer = $$4;
   }

   public CodeOfConductScreen(@Nullable ServerData $$0, Screen $$1, String $$2, BooleanConsumer $$3) {
      this($$0, $$1, Component.literal($$2), $$2, $$3);
   }

   @Override
   protected Layout addFooterButtons() {
      LinearLayout $$0 = LinearLayout.horizontal().spacing(8);
      $$0.addChild(Button.builder(CommonComponents.GUI_ACKNOWLEDGE, $$0x -> this.onResult(true)).build());
      $$0.addChild(Button.builder(CommonComponents.GUI_DISCONNECT, $$0x -> this.onResult(false)).build());
      return $$0;
   }

   private void onResult(boolean $$0) {
      this.resultConsumer.accept($$0);
      if (this.serverData != null) {
         if ($$0 && this.stopShowing.selected()) {
            this.serverData.acceptCodeOfConduct(this.codeOfConductText);
         } else {
            this.serverData.clearCodeOfConduct();
         }

         ServerList.saveSingleServer(this.serverData);
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.parent instanceof ConnectScreen || this.parent instanceof ServerReconfigScreen) {
         this.parent.tick();
      }
   }
}
