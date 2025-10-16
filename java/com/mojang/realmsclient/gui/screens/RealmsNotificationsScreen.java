package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.RealmsAvailability;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.task.DataFetcher;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;

public class RealmsNotificationsScreen extends RealmsScreen {
   private static final ResourceLocation UNSEEN_NOTIFICATION_SPRITE = ResourceLocation.withDefaultNamespace("icon/unseen_notification");
   private static final ResourceLocation NEWS_SPRITE = ResourceLocation.withDefaultNamespace("icon/news");
   private static final ResourceLocation INVITE_SPRITE = ResourceLocation.withDefaultNamespace("icon/invite");
   private static final ResourceLocation TRIAL_AVAILABLE_SPRITE = ResourceLocation.withDefaultNamespace("icon/trial_available");
   private final CompletableFuture<Boolean> validClient = RealmsAvailability.get().thenApply($$0 -> $$0.type() == RealmsAvailability.Type.SUCCESS);
   @Nullable
   private DataFetcher.Subscription realmsDataSubscription;
   @Nullable
   private RealmsNotificationsScreen.DataFetcherConfiguration currentConfiguration;
   private volatile int numberOfPendingInvites;
   private static boolean trialAvailable;
   private static boolean hasUnreadNews;
   private static boolean hasUnseenNotifications;
   private final RealmsNotificationsScreen.DataFetcherConfiguration showAll = new RealmsNotificationsScreen.DataFetcherConfiguration() {
      @Override
      public DataFetcher.Subscription initDataFetcher(RealmsDataFetcher $$0) {
         DataFetcher.Subscription $$1 = $$0.dataFetcher.createSubscription();
         RealmsNotificationsScreen.this.addNewsAndInvitesSubscriptions($$0, $$1);
         RealmsNotificationsScreen.this.addNotificationsSubscriptions($$0, $$1);
         return $$1;
      }

      @Override
      public boolean showOldNotifications() {
         return true;
      }
   };
   private final RealmsNotificationsScreen.DataFetcherConfiguration onlyNotifications = new RealmsNotificationsScreen.DataFetcherConfiguration() {
      @Override
      public DataFetcher.Subscription initDataFetcher(RealmsDataFetcher $$0) {
         DataFetcher.Subscription $$1 = $$0.dataFetcher.createSubscription();
         RealmsNotificationsScreen.this.addNotificationsSubscriptions($$0, $$1);
         return $$1;
      }

      @Override
      public boolean showOldNotifications() {
         return false;
      }
   };

   public RealmsNotificationsScreen() {
      super(GameNarrator.NO_TITLE);
   }

   @Override
   public void init() {
      if (this.realmsDataSubscription != null) {
         this.realmsDataSubscription.forceUpdate();
      }
   }

   @Override
   public void added() {
      super.added();
      this.minecraft.realmsDataFetcher().notificationsTask.reset();
   }

   @Nullable
   private RealmsNotificationsScreen.DataFetcherConfiguration getConfiguration() {
      boolean $$0 = this.inTitleScreen() && this.validClient.getNow(false);
      if (!$$0) {
         return null;
      } else {
         return this.getRealmsNotificationsEnabled() ? this.showAll : this.onlyNotifications;
      }
   }

   @Override
   public void tick() {
      RealmsNotificationsScreen.DataFetcherConfiguration $$0 = this.getConfiguration();
      if (!Objects.equals(this.currentConfiguration, $$0)) {
         this.currentConfiguration = $$0;
         if (this.currentConfiguration != null) {
            this.realmsDataSubscription = this.currentConfiguration.initDataFetcher(this.minecraft.realmsDataFetcher());
         } else {
            this.realmsDataSubscription = null;
         }
      }

      if (this.realmsDataSubscription != null) {
         this.realmsDataSubscription.tick();
      }
   }

   private boolean getRealmsNotificationsEnabled() {
      return this.minecraft.options.realmsNotifications().get();
   }

   private boolean inTitleScreen() {
      return this.minecraft.screen instanceof TitleScreen;
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      if (this.validClient.getNow(false)) {
         this.drawIcons($$0);
      }
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
   }

   private void drawIcons(GuiGraphics $$0) {
      int $$1 = this.numberOfPendingInvites;
      int $$2 = 24;
      int $$3 = this.height / 4 + 48;
      int $$4 = this.width / 2 + 100;
      int $$5 = $$3 + 48 + 2;
      int $$6 = $$4 - 3;
      if (hasUnseenNotifications) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, UNSEEN_NOTIFICATION_SPRITE, $$6 - 12, $$5 + 3, 10, 10);
         $$6 -= 16;
      }

      if (this.currentConfiguration != null && this.currentConfiguration.showOldNotifications()) {
         if (hasUnreadNews) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, NEWS_SPRITE, $$6 - 14, $$5 + 1, 14, 14);
            $$6 -= 16;
         }

         if ($$1 != 0) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, INVITE_SPRITE, $$6 - 14, $$5 + 1, 14, 14);
            $$6 -= 16;
         }

         if (trialAvailable) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, TRIAL_AVAILABLE_SPRITE, $$6 - 10, $$5 + 4, 8, 8);
         }
      }
   }

   void addNewsAndInvitesSubscriptions(RealmsDataFetcher $$0, DataFetcher.Subscription $$1) {
      $$1.subscribe($$0.pendingInvitesTask, $$0x -> this.numberOfPendingInvites = $$0x);
      $$1.subscribe($$0.trialAvailabilityTask, $$0x -> trialAvailable = $$0x);
      $$1.subscribe($$0.newsTask, $$1x -> {
         $$0.newsManager.updateUnreadNews($$1x);
         hasUnreadNews = $$0.newsManager.hasUnreadNews();
      });
   }

   void addNotificationsSubscriptions(RealmsDataFetcher $$0, DataFetcher.Subscription $$1) {
      $$1.subscribe($$0.notificationsTask, $$0x -> {
         hasUnseenNotifications = false;

         for(RealmsNotification $$1xx : $$0x) {
            if (!$$1xx.seen()) {
               hasUnseenNotifications = true;
               break;
            }
         }
      });
   }

   interface DataFetcherConfiguration {
      DataFetcher.Subscription initDataFetcher(RealmsDataFetcher var1);

      boolean showOldNotifications();
   }
}
