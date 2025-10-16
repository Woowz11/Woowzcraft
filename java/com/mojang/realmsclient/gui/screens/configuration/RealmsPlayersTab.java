package com.mojang.realmsclient.gui.screens.configuration;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsConfirmScreen;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

class RealmsPlayersTab extends GridLayoutTab implements RealmsConfigurationTab {
   static final Logger LOGGER = LogUtils.getLogger();
   static final Component TITLE = Component.translatable("mco.configure.world.players.title");
   static final Component QUESTION_TITLE = Component.translatable("mco.question");
   private static final int PADDING = 8;
   final RealmsConfigureWorldScreen configurationScreen;
   final Minecraft minecraft;
   final Font font;
   RealmsServer serverData;
   final RealmsPlayersTab.InvitedObjectSelectionList invitedList;

   RealmsPlayersTab(RealmsConfigureWorldScreen $$0, Minecraft $$1, RealmsServer $$2) {
      super(TITLE);
      this.configurationScreen = $$0;
      this.minecraft = $$1;
      this.font = $$0.getFont();
      this.serverData = $$2;
      GridLayout.RowHelper $$3 = this.layout.spacing(8).createRowHelper(1);
      this.invitedList = $$3.addChild(
         new RealmsPlayersTab.InvitedObjectSelectionList($$0.width, this.calculateListHeight()),
         LayoutSettings.defaults().alignVerticallyTop().alignHorizontallyCenter()
      );
      $$3.addChild(
         Button.builder(Component.translatable("mco.configure.world.buttons.invite"), $$3x -> $$1.setScreen(new RealmsInviteScreen($$0, $$2))).build(),
         LayoutSettings.defaults().alignVerticallyBottom().alignHorizontallyCenter()
      );
      this.updateData($$2);
   }

   public int calculateListHeight() {
      return this.configurationScreen.getContentHeight() - 20 - 16;
   }

   @Override
   public void doLayout(ScreenRectangle $$0) {
      this.invitedList.updateSizeAndPosition(this.configurationScreen.width, this.calculateListHeight(), this.configurationScreen.layout.getHeaderHeight());
      super.doLayout($$0);
   }

   @Override
   public void updateData(RealmsServer $$0) {
      this.serverData = $$0;
      this.invitedList.updateList($$0);
   }

   abstract static class Entry extends ContainerObjectSelectionList.Entry<RealmsPlayersTab.Entry> {
   }

   class HeaderEntry extends RealmsPlayersTab.Entry {
      private final Font font;
      private String cachedNumberOfInvites = "";
      private final FocusableTextWidget invitedWidget;

      public HeaderEntry(final Font param2) {
         this.font = $$0;
         this.invitedWidget = new FocusableTextWidget(
            RealmsPlayersTab.this.invitedList.getRowWidth(),
            Component.translatable("mco.configure.world.invited.number", "").withStyle(ChatFormatting.UNDERLINE),
            $$0,
            false,
            FocusableTextWidget.BackgroundFill.ON_FOCUS,
            4
         );
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         String $$5 = RealmsPlayersTab.this.serverData.players != null ? Integer.toString(RealmsPlayersTab.this.serverData.players.size()) : "0";
         if (!$$5.equals(this.cachedNumberOfInvites)) {
            this.cachedNumberOfInvites = $$5;
            MutableComponent $$6 = Component.translatable("mco.configure.world.invited.number", $$5);
            this.invitedWidget.setMessage($$6.withStyle(ChatFormatting.UNDERLINE));
         }

         this.invitedWidget
            .setPosition(this.getX() + this.getWidth() / 2 - this.font.width(this.invitedWidget.getMessage()) / 2, this.getY() + this.getHeight() / 2 - 9 / 2);
         this.invitedWidget.render($$0, $$1, $$2, $$4);
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return List.of(this.invitedWidget);
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return List.of(this.invitedWidget);
      }
   }

   class InvitedObjectSelectionList extends ContainerObjectSelectionList<RealmsPlayersTab.Entry> {
      private static final int PLAYER_ENTRY_HEIGHT = 36;

      public InvitedObjectSelectionList(final int param2, final int param3) {
         super(Minecraft.getInstance(), $$0, $$1, RealmsPlayersTab.this.configurationScreen.getHeaderHeight(), 36);
      }

      void updateList(RealmsServer $$0) {
         this.clearEntries();
         this.populateList($$0);
      }

      private void populateList(RealmsServer $$0) {
         this.addEntry(RealmsPlayersTab.this.new HeaderEntry(RealmsPlayersTab.this.font), (int)(9.0F * 1.5F));

         for(RealmsPlayersTab.PlayerEntry $$1 : $$0.players.stream().map($$0x -> RealmsPlayersTab.this.new PlayerEntry($$0x)).toList()) {
            this.addEntry($$1);
         }
      }

      @Override
      protected void renderListBackground(GuiGraphics $$0) {
      }

      @Override
      protected void renderListSeparators(GuiGraphics $$0) {
      }

      @Override
      public int getRowWidth() {
         return 300;
      }
   }

   class PlayerEntry extends RealmsPlayersTab.Entry {
      protected static final int SKIN_FACE_SIZE = 32;
      private static final Component NORMAL_USER_TEXT = Component.translatable("mco.configure.world.invites.normal.tooltip");
      private static final Component OP_TEXT = Component.translatable("mco.configure.world.invites.ops.tooltip");
      private static final Component REMOVE_TEXT = Component.translatable("mco.configure.world.invites.remove.tooltip");
      private static final ResourceLocation MAKE_OP_SPRITE = ResourceLocation.withDefaultNamespace("player_list/make_operator");
      private static final ResourceLocation REMOVE_OP_SPRITE = ResourceLocation.withDefaultNamespace("player_list/remove_operator");
      private static final ResourceLocation REMOVE_PLAYER_SPRITE = ResourceLocation.withDefaultNamespace("player_list/remove_player");
      private static final int ICON_WIDTH = 8;
      private static final int ICON_HEIGHT = 7;
      private final PlayerInfo playerInfo;
      private final Button removeButton;
      private final Button makeOpButton;
      private final Button removeOpButton;

      public PlayerEntry(final PlayerInfo param2) {
         this.playerInfo = $$0;
         int $$1 = RealmsPlayersTab.this.serverData.players.indexOf(this.playerInfo);
         this.makeOpButton = SpriteIconButton.builder(NORMAL_USER_TEXT, $$1x -> this.op($$1), false)
            .sprite(MAKE_OP_SPRITE, 8, 7)
            .width(16 + RealmsPlayersTab.this.configurationScreen.getFont().width(NORMAL_USER_TEXT))
            .narration(
               $$1x -> CommonComponents.joinForNarration(
                     Component.translatable("mco.invited.player.narration", $$0.getName()),
                     (Component)$$1x.get(),
                     Component.translatable("narration.cycle_button.usage.focused", OP_TEXT)
                  )
            )
            .build();
         this.removeOpButton = SpriteIconButton.builder(OP_TEXT, $$1x -> this.deop($$1), false)
            .sprite(REMOVE_OP_SPRITE, 8, 7)
            .width(16 + RealmsPlayersTab.this.configurationScreen.getFont().width(OP_TEXT))
            .narration(
               $$1x -> CommonComponents.joinForNarration(
                     Component.translatable("mco.invited.player.narration", $$0.getName()),
                     (Component)$$1x.get(),
                     Component.translatable("narration.cycle_button.usage.focused", NORMAL_USER_TEXT)
                  )
            )
            .build();
         this.removeButton = SpriteIconButton.builder(REMOVE_TEXT, $$1x -> this.uninvite($$1), false)
            .sprite(REMOVE_PLAYER_SPRITE, 8, 7)
            .width(16 + RealmsPlayersTab.this.configurationScreen.getFont().width(REMOVE_TEXT))
            .narration($$1x -> CommonComponents.joinForNarration(Component.translatable("mco.invited.player.narration", $$0.getName()), (Component)$$1x.get()))
            .build();
         this.updateOpButtons();
      }

      private void op(int $$0) {
         UUID $$1 = ((PlayerInfo)RealmsPlayersTab.this.serverData.players.get($$0)).getUuid();
         RealmsUtil.supplyAsync($$1x -> $$1x.op(RealmsPlayersTab.this.serverData.id, $$1), $$0x -> RealmsPlayersTab.LOGGER.error("Couldn't op the user", $$0x))
            .thenAcceptAsync($$0x -> {
               this.updateOps($$0x);
               this.updateOpButtons();
               this.setFocused(this.removeOpButton);
            }, RealmsPlayersTab.this.minecraft);
      }

      private void deop(int $$0) {
         UUID $$1 = ((PlayerInfo)RealmsPlayersTab.this.serverData.players.get($$0)).getUuid();
         RealmsUtil.supplyAsync(
               $$1x -> $$1x.deop(RealmsPlayersTab.this.serverData.id, $$1), $$0x -> RealmsPlayersTab.LOGGER.error("Couldn't deop the user", $$0x)
            )
            .thenAcceptAsync($$0x -> {
               this.updateOps($$0x);
               this.updateOpButtons();
               this.setFocused(this.makeOpButton);
            }, RealmsPlayersTab.this.minecraft);
      }

      private void uninvite(int $$0) {
         if ($$0 >= 0 && $$0 < RealmsPlayersTab.this.serverData.players.size()) {
            PlayerInfo $$1 = (PlayerInfo)RealmsPlayersTab.this.serverData.players.get($$0);
            RealmsConfirmScreen $$2 = new RealmsConfirmScreen(
               $$2x -> {
                  if ($$2x) {
                     RealmsUtil.runAsync(
                        $$1xx -> $$1xx.uninvite(RealmsPlayersTab.this.serverData.id, $$1.getUuid()),
                        $$0xx -> RealmsPlayersTab.LOGGER.error("Couldn't uninvite user", $$0xx)
                     );
                     RealmsPlayersTab.this.serverData.players.remove($$0);
                     RealmsPlayersTab.this.updateData(RealmsPlayersTab.this.serverData);
                  }
   
                  RealmsPlayersTab.this.minecraft.setScreen(RealmsPlayersTab.this.configurationScreen);
               },
               RealmsPlayersTab.QUESTION_TITLE,
               Component.translatable("mco.configure.world.uninvite.player", $$1.getName())
            );
            RealmsPlayersTab.this.minecraft.setScreen($$2);
         }
      }

      private void updateOps(Ops $$0) {
         for(PlayerInfo $$1 : RealmsPlayersTab.this.serverData.players) {
            $$1.setOperator($$0.ops.contains($$1.getName()));
         }
      }

      private void updateOpButtons() {
         this.makeOpButton.visible = !this.playerInfo.isOperator();
         this.removeOpButton.visible = !this.makeOpButton.visible;
      }

      private Button activeOpButton() {
         return this.makeOpButton.visible ? this.makeOpButton : this.removeOpButton;
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return ImmutableList.of(this.activeOpButton(), this.removeButton);
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(this.activeOpButton(), this.removeButton);
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5;
         if (!this.playerInfo.getAccepted()) {
            $$5 = -6250336;
         } else if (this.playerInfo.getOnline()) {
            $$5 = -16711936;
         } else {
            $$5 = -1;
         }

         int $$8 = this.getContentYMiddle() - 16;
         RealmsUtil.renderPlayerFace($$0, this.getContentX(), $$8, 32, this.playerInfo.getUuid());
         int $$9 = this.getContentYMiddle() - 9 / 2;
         $$0.drawString(RealmsPlayersTab.this.font, this.playerInfo.getName(), this.getContentX() + 8 + 32, $$9, $$5);
         int $$10 = this.getContentYMiddle() - 10;
         int $$11 = this.getContentRight() - this.removeButton.getWidth();
         this.removeButton.setPosition($$11, $$10);
         this.removeButton.render($$0, $$1, $$2, $$4);
         int $$12 = $$11 - this.activeOpButton().getWidth() - 8;
         this.makeOpButton.setPosition($$12, $$10);
         this.makeOpButton.render($$0, $$1, $$2, $$4);
         this.removeOpButton.setPosition($$12, $$10);
         this.removeOpButton.render($$0, $$1, $$2, $$4);
      }
   }
}
