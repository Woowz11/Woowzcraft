package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class RealmsPendingInvitesScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component NO_PENDING_INVITES_TEXT = Component.translatable("mco.invites.nopending");
   private final Screen lastScreen;
   private final CompletableFuture<List<PendingInvite>> pendingInvites = CompletableFuture.supplyAsync(() -> {
      try {
         return RealmsClient.getOrCreate().pendingInvites().pendingInvites;
      } catch (RealmsServiceException var1xx) {
         LOGGER.error("Couldn't list invites", var1xx);
         return List.of();
      }
   }, Util.ioPool());
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   @Nullable
   RealmsPendingInvitesScreen.PendingInvitationSelectionList pendingInvitationSelectionList;

   public RealmsPendingInvitesScreen(Screen $$0, Component $$1) {
      super($$1);
      this.lastScreen = $$0;
   }

   @Override
   public void init() {
      RealmsMainScreen.refreshPendingInvites();
      this.layout.addTitleHeader(this.title, this.font);
      this.pendingInvitationSelectionList = this.layout.addToContents(new RealmsPendingInvitesScreen.PendingInvitationSelectionList(this, this.minecraft));
      this.pendingInvites.thenAcceptAsync($$0 -> {
         List<RealmsPendingInvitesScreen.Entry> $$1 = $$0.stream().map($$0x -> new RealmsPendingInvitesScreen.Entry($$0x)).toList();
         this.pendingInvitationSelectionList.replaceEntries($$1);
         if ($$1.isEmpty()) {
            this.minecraft.getNarrator().saySystemQueued(NO_PENDING_INVITES_TEXT);
         }
      }, this.screenExecutor);
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, $$0 -> this.onClose()).width(200).build());
      this.layout.visitWidgets($$1 -> {
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.pendingInvitationSelectionList != null) {
         this.pendingInvitationSelectionList.updateSize(this.width, this.layout);
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      if (this.pendingInvites.isDone() && this.pendingInvitationSelectionList.hasPendingInvites()) {
         $$0.drawCenteredString(this.font, NO_PENDING_INVITES_TEXT, this.width / 2, this.height / 2 - 20, -1);
      }
   }

   class Entry extends ContainerObjectSelectionList.Entry<RealmsPendingInvitesScreen.Entry> {
      private static final Component ACCEPT_INVITE = Component.translatable("mco.invites.button.accept");
      private static final Component REJECT_INVITE = Component.translatable("mco.invites.button.reject");
      private static final WidgetSprites ACCEPT_SPRITE = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("pending_invite/accept"), ResourceLocation.withDefaultNamespace("pending_invite/accept_highlighted")
      );
      private static final WidgetSprites REJECT_SPRITE = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("pending_invite/reject"), ResourceLocation.withDefaultNamespace("pending_invite/reject_highlighted")
      );
      private static final int SPRITE_TEXTURE_SIZE = 18;
      private static final int SPRITE_SIZE = 21;
      private static final int TEXT_LEFT = 38;
      private final PendingInvite pendingInvite;
      private final List<AbstractWidget> children = new ArrayList();
      private final SpriteIconButton acceptButton;
      private final SpriteIconButton rejectButton;
      private final StringWidget realmName;
      private final StringWidget realmOwnerName;
      private final StringWidget inviteDate;

      Entry(final PendingInvite param2) {
         this.pendingInvite = $$0;
         int $$1 = RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.getRowWidth() - 32 - 32 - 42;
         this.realmName = new StringWidget(Component.literal($$0.realmName), RealmsPendingInvitesScreen.this.font).setMaxWidth($$1).setColor(-1);
         this.realmOwnerName = new StringWidget(Component.literal($$0.realmOwnerName), RealmsPendingInvitesScreen.this.font)
            .setMaxWidth($$1)
            .setColor(-6250336);
         this.inviteDate = new StringWidget(RealmsUtil.convertToAgePresentationFromInstant($$0.date), RealmsPendingInvitesScreen.this.font)
            .setMaxWidth($$1)
            .setColor(-6250336);
         Button.CreateNarration $$2 = this.getCreateNarration($$0);
         this.acceptButton = SpriteIconButton.builder(ACCEPT_INVITE, $$0x -> this.handleInvitation(true), false)
            .sprite(ACCEPT_SPRITE, 18, 18)
            .size(21, 21)
            .narration($$2)
            .withTootip()
            .build();
         this.rejectButton = SpriteIconButton.builder(REJECT_INVITE, $$0x -> this.handleInvitation(false), false)
            .sprite(REJECT_SPRITE, 18, 18)
            .size(21, 21)
            .narration($$2)
            .withTootip()
            .build();
         this.children.addAll(List.of(this.acceptButton, this.rejectButton));
      }

      private Button.CreateNarration getCreateNarration(PendingInvite $$0) {
         return $$1 -> {
            MutableComponent $$2 = CommonComponents.joinForNarration(
               (Component)$$1.get(),
               Component.literal($$0.realmName),
               Component.literal($$0.realmOwnerName),
               RealmsUtil.convertToAgePresentationFromInstant($$0.date)
            );
            return Component.translatable("narrator.select", $$2);
         };
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5 = this.getContentX();
         int $$6 = this.getContentY();
         int $$7 = $$5 + 38;
         RealmsUtil.renderPlayerFace($$0, $$5, $$6, 32, this.pendingInvite.realmOwnerUuid);
         this.realmName.setPosition($$7, $$6 + 1);
         this.realmName.renderWidget($$0, $$1, $$2, (float)$$5);
         this.realmOwnerName.setPosition($$7, $$6 + 12);
         this.realmOwnerName.renderWidget($$0, $$1, $$2, (float)$$5);
         this.inviteDate.setPosition($$7, $$6 + 24);
         this.inviteDate.renderWidget($$0, $$1, $$2, (float)$$5);
         int $$8 = $$6 + this.getContentHeight() / 2 - 10;
         this.acceptButton.setPosition($$5 + this.getContentWidth() - 16 - 42, $$8);
         this.acceptButton.render($$0, $$1, $$2, $$4);
         this.rejectButton.setPosition($$5 + this.getContentWidth() - 8 - 21, $$8);
         this.rejectButton.render($$0, $$1, $$2, $$4);
      }

      private void handleInvitation(boolean $$0) {
         String $$1 = this.pendingInvite.invitationId;
         CompletableFuture.supplyAsync(() -> {
            try {
               RealmsClient $$2 = RealmsClient.getOrCreate();
               if ($$0) {
                  $$2.acceptInvitation($$1);
               } else {
                  $$2.rejectInvitation($$1);
               }

               return true;
            } catch (RealmsServiceException var3) {
               RealmsPendingInvitesScreen.LOGGER.error("Couldn't handle invite", var3);
               return false;
            }
         }, Util.ioPool()).thenAcceptAsync($$1x -> {
            if ($$1x) {
               RealmsPendingInvitesScreen.this.pendingInvitationSelectionList.removeInvitation(this);
               RealmsDataFetcher $$2 = RealmsPendingInvitesScreen.this.minecraft.realmsDataFetcher();
               if ($$0) {
                  $$2.serverListUpdateTask.reset();
               }

               $$2.pendingInvitesTask.reset();
            }
         }, RealmsPendingInvitesScreen.this.screenExecutor);
      }
   }

   class PendingInvitationSelectionList extends ContainerObjectSelectionList<RealmsPendingInvitesScreen.Entry> {
      public static final int ITEM_HEIGHT = 36;

      public PendingInvitationSelectionList(final RealmsPendingInvitesScreen param1, final Minecraft param2) {
         super($$0, var1.width, var1.layout.getContentHeight(), var1.layout.getHeaderHeight(), 36);
      }

      @Override
      public int getRowWidth() {
         return 280;
      }

      public boolean hasPendingInvites() {
         return this.getItemCount() == 0;
      }

      public void removeInvitation(RealmsPendingInvitesScreen.Entry $$0) {
         this.removeEntry($$0);
      }
   }
}
