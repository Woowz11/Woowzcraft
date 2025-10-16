package com.mojang.realmsclient;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.Ping;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PingResult;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.dto.RegionPingResult;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.RealmsServerList;
import com.mojang.realmsclient.gui.screens.AddRealmPopupScreen;
import com.mojang.realmsclient.gui.screens.RealmsCreateRealmScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPendingInvitesScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.util.RealmsPersistence;
import com.mojang.realmsclient.util.RealmsUtil;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientActivePlayersTooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonLinks;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.GameType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

public class RealmsMainScreen extends RealmsScreen {
   static final ResourceLocation INFO_SPRITE = ResourceLocation.withDefaultNamespace("icon/info");
   static final ResourceLocation NEW_REALM_SPRITE = ResourceLocation.withDefaultNamespace("icon/new_realm");
   static final ResourceLocation EXPIRED_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/expired");
   static final ResourceLocation EXPIRES_SOON_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/expires_soon");
   static final ResourceLocation OPEN_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/open");
   static final ResourceLocation CLOSED_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/closed");
   private static final ResourceLocation INVITE_SPRITE = ResourceLocation.withDefaultNamespace("icon/invite");
   private static final ResourceLocation NEWS_SPRITE = ResourceLocation.withDefaultNamespace("icon/news");
   public static final ResourceLocation HARDCORE_MODE_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/hardcore_full");
   static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation NO_REALMS_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/no_realms.png");
   private static final Component TITLE = Component.translatable("menu.online");
   private static final Component LOADING_TEXT = Component.translatable("mco.selectServer.loading");
   static final Component SERVER_UNITIALIZED_TEXT = Component.translatable("mco.selectServer.uninitialized");
   static final Component SUBSCRIPTION_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredList");
   private static final Component SUBSCRIPTION_RENEW_TEXT = Component.translatable("mco.selectServer.expiredRenew");
   static final Component TRIAL_EXPIRED_TEXT = Component.translatable("mco.selectServer.expiredTrial");
   private static final Component PLAY_TEXT = Component.translatable("mco.selectServer.play");
   private static final Component LEAVE_SERVER_TEXT = Component.translatable("mco.selectServer.leave");
   private static final Component CONFIGURE_SERVER_TEXT = Component.translatable("mco.selectServer.configure");
   static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
   static final Component SERVER_EXPIRES_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
   static final Component SERVER_EXPIRES_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
   static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
   static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
   static final Component UNITIALIZED_WORLD_NARRATION = Component.translatable("gui.narrate.button", SERVER_UNITIALIZED_TEXT);
   private static final Component NO_REALMS_TEXT = Component.translatable("mco.selectServer.noRealms");
   private static final Component NO_PENDING_INVITES = Component.translatable("mco.invites.nopending");
   private static final Component PENDING_INVITES = Component.translatable("mco.invites.pending");
   private static final Component INCOMPATIBLE_POPUP_TITLE = Component.translatable("mco.compatibility.incompatible.popup.title");
   private static final Component INCOMPATIBLE_RELEASE_TYPE_POPUP_MESSAGE = Component.translatable("mco.compatibility.incompatible.releaseType.popup.message");
   private static final int BUTTON_WIDTH = 100;
   private static final int BUTTON_COLUMNS = 3;
   private static final int BUTTON_SPACING = 4;
   private static final int CONTENT_WIDTH = 308;
   private static final int LOGO_PADDING = 5;
   private static final int HEADER_HEIGHT = 44;
   private static final int FOOTER_PADDING = 11;
   private static final int NEW_REALM_SPRITE_WIDTH = 40;
   private static final int NEW_REALM_SPRITE_HEIGHT = 20;
   private static final boolean SNAPSHOT = !SharedConstants.getCurrentVersion().stable();
   private static boolean snapshotToggle = SNAPSHOT;
   private final CompletableFuture<RealmsAvailability.Result> availability = RealmsAvailability.get();
   @Nullable
   private DataFetcher.Subscription dataSubscription;
   private final Set<UUID> handledSeenNotifications = new HashSet();
   private static boolean regionsPinged;
   private final RateLimiter inviteNarrationLimiter;
   private final Screen lastScreen;
   private Button playButton;
   private Button backButton;
   private Button renewButton;
   private Button configureButton;
   private Button leaveButton;
   RealmsMainScreen.RealmSelectionList realmSelectionList;
   RealmsServerList serverList;
   List<RealmsServer> availableSnapshotServers = List.of();
   RealmsServerPlayerLists onlinePlayersPerRealm = new RealmsServerPlayerLists();
   private volatile boolean trialsAvailable;
   @Nullable
   private volatile String newsLink;
   final List<RealmsNotification> notifications = new ArrayList();
   private Button addRealmButton;
   private RealmsMainScreen.NotificationButton pendingInvitesButton;
   private RealmsMainScreen.NotificationButton newsButton;
   private RealmsMainScreen.LayoutState activeLayoutState;
   @Nullable
   private HeaderAndFooterLayout layout;

   public RealmsMainScreen(Screen $$0) {
      super(TITLE);
      this.lastScreen = $$0;
      this.inviteNarrationLimiter = RateLimiter.create(0.016666668F);
   }

   @Override
   public void init() {
      this.serverList = new RealmsServerList(this.minecraft);
      this.realmSelectionList = new RealmsMainScreen.RealmSelectionList();
      Component $$0 = Component.translatable("mco.invites.title");
      this.pendingInvitesButton = new RealmsMainScreen.NotificationButton(
         $$0, INVITE_SPRITE, $$1x -> this.minecraft.setScreen(new RealmsPendingInvitesScreen(this, $$0)), null
      );
      Component $$1 = Component.translatable("mco.news");
      this.newsButton = new RealmsMainScreen.NotificationButton($$1, NEWS_SPRITE, $$0x -> {
         String $$1xx = this.newsLink;
         if ($$1xx != null) {
            ConfirmLinkScreen.confirmLinkNow(this, $$1xx);
            if (this.newsButton.notificationCount() != 0) {
               RealmsPersistence.RealmsPersistenceData $$2 = RealmsPersistence.readFile();
               $$2.hasUnreadNews = false;
               RealmsPersistence.writeFile($$2);
               this.newsButton.setNotificationCount(0);
            }
         }
      }, $$1);
      this.playButton = Button.builder(PLAY_TEXT, $$0x -> play(this.getSelectedServer(), this)).width(100).build();
      this.configureButton = Button.builder(CONFIGURE_SERVER_TEXT, $$0x -> this.configureClicked(this.getSelectedServer())).width(100).build();
      this.renewButton = Button.builder(SUBSCRIPTION_RENEW_TEXT, $$0x -> this.onRenew(this.getSelectedServer())).width(100).build();
      this.leaveButton = Button.builder(LEAVE_SERVER_TEXT, $$0x -> this.leaveClicked(this.getSelectedServer())).width(100).build();
      this.addRealmButton = Button.builder(Component.translatable("mco.selectServer.purchase"), $$0x -> this.openTrialAvailablePopup()).size(100, 20).build();
      this.backButton = Button.builder(CommonComponents.GUI_BACK, $$0x -> this.onClose()).width(100).build();
      if (RealmsClient.ENVIRONMENT == RealmsClient.Environment.STAGE) {
         this.addRenderableWidget(
            CycleButton.booleanBuilder(Component.literal("Snapshot"), Component.literal("Release"))
               .create(5, 5, 100, 20, Component.literal("Realm"), ($$0x, $$1x) -> {
                  snapshotToggle = $$1x;
                  this.availableSnapshotServers = List.of();
                  this.debugRefreshDataFetchers();
               })
         );
      }

      this.updateLayout(RealmsMainScreen.LayoutState.LOADING);
      this.updateButtonStates();
      this.availability.thenAcceptAsync($$0x -> {
         Screen $$1xx = $$0x.createErrorScreen(this.lastScreen);
         if ($$1xx == null) {
            this.dataSubscription = this.initDataFetcher(this.minecraft.realmsDataFetcher());
         } else {
            this.minecraft.setScreen($$1xx);
         }
      }, this.screenExecutor);
   }

   public static boolean isSnapshot() {
      return SNAPSHOT && snapshotToggle;
   }

   @Override
   protected void repositionElements() {
      if (this.layout != null) {
         this.realmSelectionList.updateSize(this.width, this.layout);
         this.layout.arrangeElements();
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private void updateLayout() {
      if (this.serverList.isEmpty() && this.availableSnapshotServers.isEmpty() && this.notifications.isEmpty()) {
         this.updateLayout(RealmsMainScreen.LayoutState.NO_REALMS);
      } else {
         this.updateLayout(RealmsMainScreen.LayoutState.LIST);
      }
   }

   private void updateLayout(RealmsMainScreen.LayoutState $$0) {
      if (this.activeLayoutState != $$0) {
         if (this.layout != null) {
            this.layout.visitWidgets($$1 -> this.removeWidget($$1));
         }

         this.layout = this.createLayout($$0);
         this.activeLayoutState = $$0;
         this.layout.visitWidgets($$1 -> {
         });
         this.repositionElements();
      }
   }

   private HeaderAndFooterLayout createLayout(RealmsMainScreen.LayoutState $$0) {
      HeaderAndFooterLayout $$1 = new HeaderAndFooterLayout(this);
      $$1.setHeaderHeight(44);
      $$1.addToHeader(this.createHeader());
      Layout $$2 = this.createFooter($$0);
      $$2.arrangeElements();
      $$1.setFooterHeight($$2.getHeight() + 22);
      $$1.addToFooter($$2);
      switch($$0.ordinal()) {
         case 0:
            $$1.addToContents(new LoadingDotsWidget(this.font, LOADING_TEXT));
            break;
         case 1:
            $$1.addToContents(this.createNoRealmsContent());
            break;
         case 2:
            $$1.addToContents(this.realmSelectionList);
      }

      return $$1;
   }

   private Layout createHeader() {
      int $$0 = 90;
      LinearLayout $$1 = LinearLayout.horizontal().spacing(4);
      $$1.defaultCellSetting().alignVerticallyMiddle();
      $$1.addChild(this.pendingInvitesButton);
      $$1.addChild(this.newsButton);
      LinearLayout $$2 = LinearLayout.horizontal();
      $$2.defaultCellSetting().alignVerticallyMiddle();
      $$2.addChild(SpacerElement.width(90));
      $$2.addChild(realmsLogo(), LayoutSettings::alignHorizontallyCenter);
      $$2.addChild(new FrameLayout(90, 44)).addChild($$1, LayoutSettings::alignHorizontallyRight);
      return $$2;
   }

   private Layout createFooter(RealmsMainScreen.LayoutState $$0) {
      GridLayout $$1 = new GridLayout().spacing(4);
      GridLayout.RowHelper $$2 = $$1.createRowHelper(3);
      if ($$0 == RealmsMainScreen.LayoutState.LIST) {
         $$2.addChild(this.playButton);
         $$2.addChild(this.configureButton);
         $$2.addChild(this.renewButton);
         $$2.addChild(this.leaveButton);
      }

      $$2.addChild(this.addRealmButton);
      $$2.addChild(this.backButton);
      return $$1;
   }

   private LinearLayout createNoRealmsContent() {
      LinearLayout $$0 = LinearLayout.vertical().spacing(8);
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(ImageWidget.texture(130, 64, NO_REALMS_LOCATION, 130, 64));
      FocusableTextWidget $$1 = new FocusableTextWidget(308, NO_REALMS_TEXT, this.font, false, FocusableTextWidget.BackgroundFill.NEVER, 4);
      $$0.addChild($$1);
      return $$0;
   }

   void updateButtonStates() {
      RealmsServer $$0 = this.getSelectedServer();
      boolean $$1 = $$0 != null;
      this.addRealmButton.active = this.activeLayoutState != RealmsMainScreen.LayoutState.LOADING;
      this.playButton.active = $$1 && $$0.shouldPlayButtonBeActive();
      if (!this.playButton.active && $$1 && $$0.state == RealmsServer.State.CLOSED) {
         this.playButton.setTooltip(Tooltip.create(RealmsServer.WORLD_CLOSED_COMPONENT));
      }

      this.renewButton.active = $$1 && this.shouldRenewButtonBeActive($$0);
      this.leaveButton.active = $$1 && this.shouldLeaveButtonBeActive($$0);
      this.configureButton.active = $$1 && this.shouldConfigureButtonBeActive($$0);
   }

   private boolean shouldRenewButtonBeActive(RealmsServer $$0) {
      return $$0.expired && isSelfOwnedServer($$0);
   }

   private boolean shouldConfigureButtonBeActive(RealmsServer $$0) {
      return isSelfOwnedServer($$0) && $$0.state != RealmsServer.State.UNINITIALIZED;
   }

   private boolean shouldLeaveButtonBeActive(RealmsServer $$0) {
      return !isSelfOwnedServer($$0);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.dataSubscription != null) {
         this.dataSubscription.tick();
      }
   }

   public static void refreshPendingInvites() {
      Minecraft.getInstance().realmsDataFetcher().pendingInvitesTask.reset();
   }

   public static void refreshServerList() {
      Minecraft.getInstance().realmsDataFetcher().serverListUpdateTask.reset();
   }

   private void debugRefreshDataFetchers() {
      for(DataFetcher.Task<?> $$0 : this.minecraft.realmsDataFetcher().getTasks()) {
         $$0.reset();
      }
   }

   private DataFetcher.Subscription initDataFetcher(RealmsDataFetcher $$0) {
      DataFetcher.Subscription $$1 = $$0.dataFetcher.createSubscription();
      $$1.subscribe($$0.serverListUpdateTask, $$0x -> {
         this.serverList.updateServersList($$0x.serverList());
         this.availableSnapshotServers = $$0x.availableSnapshotServers();
         this.refreshListAndLayout();
         boolean $$1xx = false;

         for(RealmsServer $$2 : this.serverList) {
            if (this.isSelfOwnedNonExpiredServer($$2)) {
               $$1xx = true;
            }
         }

         if (!regionsPinged && $$1xx) {
            regionsPinged = true;
            this.pingRegions();
         }
      });
      callRealmsClient(RealmsClient::getNotifications, $$0x -> {
         this.notifications.clear();
         this.notifications.addAll($$0x);

         for(RealmsNotification $$1xx : $$0x) {
            if ($$1xx instanceof RealmsNotification.InfoPopup $$2) {
               PopupScreen $$3 = $$2.buildScreen(this, this::dismissNotification);
               if ($$3 != null) {
                  this.minecraft.setScreen($$3);
                  this.markNotificationsAsSeen(List.of($$1xx));
                  break;
               }
            }
         }

         if (!this.notifications.isEmpty() && this.activeLayoutState != RealmsMainScreen.LayoutState.LOADING) {
            this.refreshListAndLayout();
         }
      });
      $$1.subscribe($$0.pendingInvitesTask, $$0x -> {
         this.pendingInvitesButton.setNotificationCount($$0x);
         this.pendingInvitesButton.setTooltip($$0x == 0 ? Tooltip.create(NO_PENDING_INVITES) : Tooltip.create(PENDING_INVITES));
         if ($$0x > 0 && this.inviteNarrationLimiter.tryAcquire(1)) {
            this.minecraft.getNarrator().saySystemNow(Component.translatable("mco.configure.world.invite.narration", $$0x));
         }
      });
      $$1.subscribe($$0.trialAvailabilityTask, $$0x -> this.trialsAvailable = $$0x);
      $$1.subscribe($$0.onlinePlayersTask, $$0x -> this.onlinePlayersPerRealm = $$0x);
      $$1.subscribe($$0.newsTask, $$1x -> {
         $$0.newsManager.updateUnreadNews($$1x);
         this.newsLink = $$0.newsManager.newsLink();
         this.newsButton.setNotificationCount($$0.newsManager.hasUnreadNews() ? Integer.MAX_VALUE : 0);
      });
      return $$1;
   }

   void markNotificationsAsSeen(Collection<RealmsNotification> $$0) {
      List<UUID> $$1 = new ArrayList($$0.size());

      for(RealmsNotification $$2 : $$0) {
         if (!$$2.seen() && !this.handledSeenNotifications.contains($$2.uuid())) {
            $$1.add($$2.uuid());
         }
      }

      if (!$$1.isEmpty()) {
         callRealmsClient($$1x -> {
            $$1x.notificationsSeen($$1);
            return null;
         }, $$1x -> this.handledSeenNotifications.addAll($$1));
      }
   }

   private static <T> void callRealmsClient(RealmsMainScreen.RealmsCall<T> $$0, Consumer<T> $$1) {
      Minecraft $$2 = Minecraft.getInstance();
      CompletableFuture.supplyAsync(() -> {
         try {
            return $$0.request(RealmsClient.getOrCreate($$2));
         } catch (RealmsServiceException var3) {
            throw new RuntimeException(var3);
         }
      }).thenAcceptAsync($$1, $$2).exceptionally($$0x -> {
         LOGGER.error("Failed to execute call to Realms Service", $$0x);
         return null;
      });
   }

   private void refreshListAndLayout() {
      this.realmSelectionList.refreshEntries(this);
      this.updateLayout();
      this.updateButtonStates();
   }

   private void pingRegions() {
      new Thread(() -> {
         List<RegionPingResult> $$0 = Ping.pingAllRegions();
         RealmsClient $$1 = RealmsClient.getOrCreate();
         PingResult $$2 = new PingResult();
         $$2.pingResults = $$0;
         $$2.realmIds = this.getOwnedNonExpiredRealmIds();

         try {
            $$1.sendPingResults($$2);
         } catch (Throwable var5) {
            LOGGER.warn("Could not send ping result to Realms: ", var5);
         }
      }).start();
   }

   private List<Long> getOwnedNonExpiredRealmIds() {
      List<Long> $$0 = Lists.newArrayList();

      for(RealmsServer $$1 : this.serverList) {
         if (this.isSelfOwnedNonExpiredServer($$1)) {
            $$0.add($$1.id);
         }
      }

      return $$0;
   }

   private void onRenew(@Nullable RealmsServer $$0) {
      if ($$0 != null) {
         String $$1 = CommonLinks.extendRealms($$0.remoteSubscriptionId, this.minecraft.getUser().getProfileId(), $$0.expiredTrial);
         this.minecraft.setScreen(new ConfirmLinkScreen($$1x -> {
            if ($$1x) {
               Util.getPlatform().openUri($$1);
            } else {
               this.minecraft.setScreen(this);
            }
         }, $$1, true));
      }
   }

   private void configureClicked(@Nullable RealmsServer $$0) {
      if ($$0 != null && this.minecraft.isLocalPlayer($$0.ownerUUID)) {
         this.minecraft.setScreen(new RealmsConfigureWorldScreen(this, $$0.id));
      }
   }

   private void leaveClicked(@Nullable RealmsServer $$0) {
      if ($$0 != null && !this.minecraft.isLocalPlayer($$0.ownerUUID)) {
         Component $$1 = Component.translatable("mco.configure.world.leave.question.line1");
         this.minecraft.setScreen(RealmsPopups.infoPopupScreen(this, $$1, $$1x -> this.leaveServer($$0)));
      }
   }

   @Nullable
   private RealmsServer getSelectedServer() {
      AbstractSelectionList.Entry var2 = this.realmSelectionList.getSelected();
      return var2 instanceof RealmsMainScreen.ServerEntry $$0 ? $$0.getServer() : null;
   }

   private void leaveServer(final RealmsServer $$0) {
      (new Thread("Realms-leave-server") {
            public void run() {
               try {
                  RealmsClient $$0x = RealmsClient.getOrCreate();
                  $$0x.uninviteMyselfFrom($$0.id);
                  RealmsMainScreen.this.minecraft.execute(RealmsMainScreen::refreshServerList);
               } catch (RealmsServiceException var2) {
                  RealmsMainScreen.LOGGER.error("Couldn't configure world", var2);
                  RealmsMainScreen.this.minecraft
                     .execute(() -> RealmsMainScreen.this.minecraft.setScreen(new RealmsGenericErrorScreen(var2, RealmsMainScreen.this)));
               }
            }
         })
         .start();
      this.minecraft.setScreen(this);
   }

   void dismissNotification(UUID $$0) {
      callRealmsClient($$1 -> {
         $$1.notificationsDismiss(List.of($$0));
         return null;
      }, $$1 -> {
         this.notifications.removeIf($$1x -> $$1x.dismissable() && $$0.equals($$1x.uuid()));
         this.refreshListAndLayout();
      });
   }

   public void resetScreen() {
      this.realmSelectionList.setSelected(null);
      refreshServerList();
   }

   @Override
   public Component getNarrationMessage() {
      return (Component)(switch(this.activeLayoutState.ordinal()) {
         case 0 -> CommonComponents.joinForNarration(super.getNarrationMessage(), LOADING_TEXT);
         case 1 -> CommonComponents.joinForNarration(super.getNarrationMessage(), NO_REALMS_TEXT);
         case 2 -> super.getNarrationMessage();
         default -> throw new MatchException(null, null);
      });
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      if (isSnapshot()) {
         $$0.drawString(this.font, "Minecraft " + SharedConstants.getCurrentVersion().name(), 2, this.height - 10, -1);
      }

      if (this.trialsAvailable && this.addRealmButton.active) {
         AddRealmPopupScreen.renderDiamond($$0, this.addRealmButton);
      }

      switch(RealmsClient.ENVIRONMENT) {
         case STAGE:
            this.renderEnvironment($$0, "STAGE!", -256);
            break;
         case LOCAL:
            this.renderEnvironment($$0, "LOCAL!", -8388737);
      }
   }

   private void openTrialAvailablePopup() {
      this.minecraft.setScreen(new AddRealmPopupScreen(this, this.trialsAvailable));
   }

   public static void play(@Nullable RealmsServer $$0, Screen $$1) {
      play($$0, $$1, false);
   }

   public static void play(@Nullable RealmsServer $$0, Screen $$1, boolean $$2) {
      if ($$0 != null) {
         if (!isSnapshot() || $$2 || $$0.isMinigameActive()) {
            Minecraft.getInstance().setScreen(new RealmsLongRunningMcoTaskScreen($$1, new GetServerDetailsTask($$1, $$0)));
            return;
         }

         switch($$0.compatibility) {
            case COMPATIBLE:
               Minecraft.getInstance().setScreen(new RealmsLongRunningMcoTaskScreen($$1, new GetServerDetailsTask($$1, $$0)));
               break;
            case UNVERIFIABLE:
               confirmToPlay(
                  $$0,
                  $$1,
                  Component.translatable("mco.compatibility.unverifiable.title").withColor(-171),
                  Component.translatable("mco.compatibility.unverifiable.message"),
                  CommonComponents.GUI_CONTINUE
               );
               break;
            case NEEDS_DOWNGRADE:
               confirmToPlay(
                  $$0,
                  $$1,
                  Component.translatable("selectWorld.backupQuestion.downgrade").withColor(-2142128),
                  Component.translatable(
                     "mco.compatibility.downgrade.description",
                     Component.literal($$0.activeVersion).withColor(-171),
                     Component.literal(SharedConstants.getCurrentVersion().name()).withColor(-171)
                  ),
                  Component.translatable("mco.compatibility.downgrade")
               );
               break;
            case NEEDS_UPGRADE:
               upgradeRealmAndPlay($$0, $$1);
               break;
            case INCOMPATIBLE:
               Minecraft.getInstance()
                  .setScreen(
                     new PopupScreen.Builder($$1, INCOMPATIBLE_POPUP_TITLE)
                        .setMessage(
                           Component.translatable(
                              "mco.compatibility.incompatible.series.popup.message",
                              Component.literal($$0.activeVersion).withColor(-171),
                              Component.literal(SharedConstants.getCurrentVersion().name()).withColor(-171)
                           )
                        )
                        .addButton(CommonComponents.GUI_BACK, PopupScreen::onClose)
                        .build()
                  );
               break;
            case RELEASE_TYPE_INCOMPATIBLE:
               Minecraft.getInstance()
                  .setScreen(
                     new PopupScreen.Builder($$1, INCOMPATIBLE_POPUP_TITLE)
                        .setMessage(INCOMPATIBLE_RELEASE_TYPE_POPUP_MESSAGE)
                        .addButton(CommonComponents.GUI_BACK, PopupScreen::onClose)
                        .build()
                  );
         }
      }
   }

   private static void confirmToPlay(RealmsServer $$0, Screen $$1, Component $$2, Component $$3, Component $$4) {
      Minecraft.getInstance().setScreen(new PopupScreen.Builder($$1, $$2).setMessage($$3).addButton($$4, $$2x -> {
         Minecraft.getInstance().setScreen(new RealmsLongRunningMcoTaskScreen($$1, new GetServerDetailsTask($$1, $$0)));
         refreshServerList();
      }).addButton(CommonComponents.GUI_CANCEL, PopupScreen::onClose).build());
   }

   private static void upgradeRealmAndPlay(RealmsServer $$0, Screen $$1) {
      Component $$2 = Component.translatable("mco.compatibility.upgrade.title").withColor(-171);
      Component $$3 = Component.translatable("mco.compatibility.upgrade");
      Component $$4 = Component.literal($$0.activeVersion).withColor(-171);
      Component $$5 = Component.literal(SharedConstants.getCurrentVersion().name()).withColor(-171);
      Component $$6 = isSelfOwnedServer($$0)
         ? Component.translatable("mco.compatibility.upgrade.description", $$4, $$5)
         : Component.translatable("mco.compatibility.upgrade.friend.description", $$4, $$5);
      confirmToPlay($$0, $$1, $$2, $$6, $$3);
   }

   public static Component getVersionComponent(String $$0, boolean $$1) {
      return getVersionComponent($$0, $$1 ? -8355712 : -2142128);
   }

   public static Component getVersionComponent(String $$0, int $$1) {
      return (Component)(StringUtils.isBlank($$0) ? CommonComponents.EMPTY : Component.literal($$0).withColor($$1));
   }

   public static Component getGameModeComponent(int $$0, boolean $$1) {
      return (Component)($$1 ? Component.translatable("gameMode.hardcore").withColor(-65536) : GameType.byId($$0).getLongDisplayName());
   }

   static boolean isSelfOwnedServer(RealmsServer $$0) {
      return Minecraft.getInstance().isLocalPlayer($$0.ownerUUID);
   }

   private boolean isSelfOwnedNonExpiredServer(RealmsServer $$0) {
      return isSelfOwnedServer($$0) && !$$0.expired;
   }

   private void renderEnvironment(GuiGraphics $$0, String $$1, int $$2) {
      $$0.pose().pushMatrix();
      $$0.pose().translate((float)(this.width / 2 - 25), 20.0F);
      $$0.pose().rotate((float) (-Math.PI / 9));
      $$0.pose().scale(1.5F, 1.5F);
      $$0.drawString(this.font, $$1, 0, 0, $$2);
      $$0.pose().popMatrix();
   }

   class AvailableSnapshotEntry extends RealmsMainScreen.Entry {
      private static final Component START_SNAPSHOT_REALM = Component.translatable("mco.snapshot.start");
      private static final int TEXT_PADDING = 5;
      private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();
      private final RealmsServer parent;

      public AvailableSnapshotEntry(final RealmsServer param2) {
         this.parent = $$0;
         this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.tooltip")));
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, RealmsMainScreen.NEW_REALM_SPRITE, this.getContentX() - 5, this.getContentYMiddle() - 10, 40, 20);
         int $$5 = this.getContentYMiddle() - 9 / 2;
         $$0.drawString(RealmsMainScreen.this.font, START_SNAPSHOT_REALM, this.getContentX() + 40 - 2, $$5 - 5, -8388737);
         $$0.drawString(
            RealmsMainScreen.this.font,
            Component.translatable("mco.snapshot.description", Objects.requireNonNullElse(this.parent.name, "unknown server")),
            this.getContentX() + 40 - 2,
            $$5 + 5,
            -8355712
         );
         this.tooltip
            .refreshTooltipForNextRenderPass(
               $$0,
               $$1,
               $$2,
               $$3,
               this.isFocused(),
               new ScreenRectangle(this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight())
            );
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         this.addSnapshotRealm();
         return true;
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if ($$0.isSelection()) {
            this.addSnapshotRealm();
            return false;
         } else {
            return super.keyPressed($$0);
         }
      }

      private void addSnapshotRealm() {
         RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         RealmsMainScreen.this.minecraft
            .setScreen(
               new PopupScreen.Builder(RealmsMainScreen.this, Component.translatable("mco.snapshot.createSnapshotPopup.title"))
                  .setMessage(Component.translatable("mco.snapshot.createSnapshotPopup.text"))
                  .addButton(
                     Component.translatable("mco.selectServer.create"),
                     $$0 -> RealmsMainScreen.this.minecraft.setScreen(new RealmsCreateRealmScreen(RealmsMainScreen.this, this.parent, true))
                  )
                  .addButton(CommonComponents.GUI_CANCEL, PopupScreen::onClose)
                  .build()
            );
      }

      @Override
      public Component getNarration() {
         return Component.translatable(
            "gui.narrate.button",
            CommonComponents.joinForNarration(
               START_SNAPSHOT_REALM, Component.translatable("mco.snapshot.description", Objects.requireNonNullElse(this.parent.name, "unknown server"))
            )
         );
      }
   }

   static class CrossButton extends ImageButton {
      private static final WidgetSprites SPRITES = new WidgetSprites(
         ResourceLocation.withDefaultNamespace("widget/cross_button"), ResourceLocation.withDefaultNamespace("widget/cross_button_highlighted")
      );

      protected CrossButton(Button.OnPress $$0, Component $$1) {
         super(0, 0, 14, 14, SPRITES, $$0);
         this.setTooltip(Tooltip.create($$1));
      }
   }

   abstract class Entry extends ObjectSelectionList.Entry<RealmsMainScreen.Entry> {
      protected static final int STATUS_LIGHT_WIDTH = 10;
      private static final int STATUS_LIGHT_HEIGHT = 28;
      protected static final int PADDING_X = 7;
      protected static final int PADDING_Y = 2;

      protected void renderStatusLights(RealmsServer $$0, GuiGraphics $$1, int $$2, int $$3, int $$4, int $$5) {
         int $$6 = $$2 - 10 - 7;
         int $$7 = $$3 + 2;
         if ($$0.expired) {
            this.drawRealmStatus($$1, $$6, $$7, $$4, $$5, RealmsMainScreen.EXPIRED_SPRITE, () -> RealmsMainScreen.SERVER_EXPIRED_TOOLTIP);
         } else if ($$0.state == RealmsServer.State.CLOSED) {
            this.drawRealmStatus($$1, $$6, $$7, $$4, $$5, RealmsMainScreen.CLOSED_SPRITE, () -> RealmsMainScreen.SERVER_CLOSED_TOOLTIP);
         } else if (RealmsMainScreen.isSelfOwnedServer($$0) && $$0.daysLeft < 7) {
            this.drawRealmStatus(
               $$1,
               $$6,
               $$7,
               $$4,
               $$5,
               RealmsMainScreen.EXPIRES_SOON_SPRITE,
               () -> {
                  if ($$0.daysLeft <= 0) {
                     return RealmsMainScreen.SERVER_EXPIRES_SOON_TOOLTIP;
                  } else {
                     return (Component)($$0.daysLeft == 1
                        ? RealmsMainScreen.SERVER_EXPIRES_IN_DAY_TOOLTIP
                        : Component.translatable("mco.selectServer.expires.days", $$0.daysLeft));
                  }
               }
            );
         } else if ($$0.state == RealmsServer.State.OPEN) {
            this.drawRealmStatus($$1, $$6, $$7, $$4, $$5, RealmsMainScreen.OPEN_SPRITE, () -> RealmsMainScreen.SERVER_OPEN_TOOLTIP);
         }
      }

      private void drawRealmStatus(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, ResourceLocation $$5, Supplier<Component> $$6) {
         $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$5, $$1, $$2, 10, 28);
         if (RealmsMainScreen.this.realmSelectionList.isMouseOver((double)$$3, (double)$$4) && $$3 >= $$1 && $$3 <= $$1 + 10 && $$4 >= $$2 && $$4 <= $$2 + 28) {
            $$0.setTooltipForNextFrame((Component)$$6.get(), $$3, $$4);
         }
      }

      protected void renderFirstLine(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, RealmsServer $$5) {
         int $$6 = this.textX($$2);
         int $$7 = this.firstLineY($$1);
         Component $$8 = RealmsMainScreen.getVersionComponent($$5.activeVersion, $$5.isCompatible());
         int $$9 = this.versionTextX($$2, $$3, $$8);
         this.renderClampedString($$0, $$5.getName(), $$6, $$7, $$9, $$4);
         if ($$8 != CommonComponents.EMPTY && !$$5.isMinigameActive()) {
            $$0.drawString(RealmsMainScreen.this.font, $$8, $$9, $$7, -8355712);
         }
      }

      protected void renderSecondLine(GuiGraphics $$0, int $$1, int $$2, int $$3, RealmsServer $$4) {
         int $$5 = this.textX($$2);
         int $$6 = this.firstLineY($$1);
         int $$7 = this.secondLineY($$6);
         String $$8 = $$4.getMinigameName();
         boolean $$9 = $$4.isMinigameActive();
         if ($$9 && $$8 != null) {
            Component $$10 = Component.literal($$8).withStyle(ChatFormatting.GRAY);
            $$0.drawString(RealmsMainScreen.this.font, Component.translatable("mco.selectServer.minigameName", $$10).withColor(-171), $$5, $$7, -1);
         } else {
            int $$11 = this.renderGameMode($$4, $$0, $$2, $$3, $$6);
            this.renderClampedString($$0, $$4.getDescription(), $$5, this.secondLineY($$6), $$11, -8355712);
         }
      }

      protected void renderThirdLine(GuiGraphics $$0, int $$1, int $$2, RealmsServer $$3) {
         int $$4 = this.textX($$2);
         int $$5 = this.firstLineY($$1);
         int $$6 = this.thirdLineY($$5);
         if (!RealmsMainScreen.isSelfOwnedServer($$3)) {
            $$0.drawString(RealmsMainScreen.this.font, $$3.owner, $$4, this.thirdLineY($$5), -8355712);
         } else if ($$3.expired) {
            Component $$7 = $$3.expiredTrial ? RealmsMainScreen.TRIAL_EXPIRED_TEXT : RealmsMainScreen.SUBSCRIPTION_EXPIRED_TEXT;
            $$0.drawString(RealmsMainScreen.this.font, $$7, $$4, $$6, -2142128);
         }
      }

      protected void renderClampedString(GuiGraphics $$0, @Nullable String $$1, int $$2, int $$3, int $$4, int $$5) {
         if ($$1 != null) {
            int $$6 = $$4 - $$2;
            if (RealmsMainScreen.this.font.width($$1) > $$6) {
               String $$7 = RealmsMainScreen.this.font.plainSubstrByWidth($$1, $$6 - RealmsMainScreen.this.font.width("... "));
               $$0.drawString(RealmsMainScreen.this.font, $$7 + "...", $$2, $$3, $$5);
            } else {
               $$0.drawString(RealmsMainScreen.this.font, $$1, $$2, $$3, $$5);
            }
         }
      }

      protected int versionTextX(int $$0, int $$1, Component $$2) {
         return $$0 + $$1 - RealmsMainScreen.this.font.width($$2) - 20;
      }

      protected int gameModeTextX(int $$0, int $$1, Component $$2) {
         return $$0 + $$1 - RealmsMainScreen.this.font.width($$2) - 20;
      }

      protected int renderGameMode(RealmsServer $$0, GuiGraphics $$1, int $$2, int $$3, int $$4) {
         boolean $$5 = $$0.isHardcore;
         int $$6 = $$0.gameMode;
         int $$7 = $$2;
         if (GameType.isValidId($$6)) {
            Component $$8 = RealmsMainScreen.getGameModeComponent($$6, $$5);
            $$7 = this.gameModeTextX($$2, $$3, $$8);
            $$1.drawString(RealmsMainScreen.this.font, $$8, $$7, this.secondLineY($$4), -8355712);
         }

         if ($$5) {
            $$7 -= 10;
            $$1.blitSprite(RenderPipelines.GUI_TEXTURED, RealmsMainScreen.HARDCORE_MODE_SPRITE, $$7, this.secondLineY($$4), 8, 8);
         }

         return $$7;
      }

      protected int firstLineY(int $$0) {
         return $$0 + 1;
      }

      protected int lineHeight() {
         return 2 + 9;
      }

      protected int textX(int $$0) {
         return $$0 + 36 + 2;
      }

      protected int secondLineY(int $$0) {
         return $$0 + this.lineHeight();
      }

      protected int thirdLineY(int $$0) {
         return $$0 + this.lineHeight() * 2;
      }
   }

   static enum LayoutState {
      LOADING,
      NO_REALMS,
      LIST;
   }

   static class NotificationButton extends SpriteIconButton.CenteredIcon {
      private static final ResourceLocation[] NOTIFICATION_ICONS = new ResourceLocation[]{
         ResourceLocation.withDefaultNamespace("notification/1"),
         ResourceLocation.withDefaultNamespace("notification/2"),
         ResourceLocation.withDefaultNamespace("notification/3"),
         ResourceLocation.withDefaultNamespace("notification/4"),
         ResourceLocation.withDefaultNamespace("notification/5"),
         ResourceLocation.withDefaultNamespace("notification/more")
      };
      private static final int UNKNOWN_COUNT = Integer.MAX_VALUE;
      private static final int SIZE = 20;
      private static final int SPRITE_SIZE = 14;
      private int notificationCount;

      public NotificationButton(Component $$0, ResourceLocation $$1, Button.OnPress $$2, @Nullable Component $$3) {
         super(20, 20, $$0, 14, 14, new WidgetSprites($$1), $$2, $$3, null);
      }

      int notificationCount() {
         return this.notificationCount;
      }

      public void setNotificationCount(int $$0) {
         this.notificationCount = $$0;
      }

      @Override
      public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
         super.renderWidget($$0, $$1, $$2, $$3);
         if (this.active && this.notificationCount != 0) {
            this.drawNotificationCounter($$0);
         }
      }

      private void drawNotificationCounter(GuiGraphics $$0) {
         $$0.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            NOTIFICATION_ICONS[Math.min(this.notificationCount, 6) - 1],
            this.getX() + this.getWidth() - 5,
            this.getY() - 3,
            8,
            8
         );
      }
   }

   class NotificationMessageEntry extends RealmsMainScreen.Entry {
      private static final int SIDE_MARGINS = 40;
      public static final int PADDING = 7;
      public static final int HEIGHT_WITHOUT_TEXT = 38;
      private final Component text;
      private final List<AbstractWidget> children = new ArrayList();
      @Nullable
      private final RealmsMainScreen.CrossButton dismissButton;
      private final MultiLineTextWidget textWidget;
      private final GridLayout gridLayout;
      private final FrameLayout textFrame;
      private final Button button;
      private int lastEntryWidth = -1;

      public NotificationMessageEntry(final RealmsMainScreen param2, final int param3, final Component param4, final RealmsNotification.VisitUrl param5) {
         this.text = $$2;
         this.gridLayout = new GridLayout();
         this.gridLayout.addChild(ImageWidget.sprite(20, 20, RealmsMainScreen.INFO_SPRITE), 0, 0, this.gridLayout.newCellSettings().padding(7, 7, 0, 0));
         this.gridLayout.addChild(SpacerElement.width(40), 0, 0);
         this.textFrame = this.gridLayout.addChild(new FrameLayout(0, $$1), 0, 1, this.gridLayout.newCellSettings().paddingTop(7));
         this.textWidget = this.textFrame
            .addChild(
               new MultiLineTextWidget($$2, RealmsMainScreen.this.font).setCentered(true),
               this.textFrame.newChildLayoutSettings().alignHorizontallyCenter().alignVerticallyTop()
            );
         this.gridLayout.addChild(SpacerElement.width(40), 0, 2);
         if ($$3.dismissable()) {
            this.dismissButton = this.gridLayout
               .addChild(
                  new RealmsMainScreen.CrossButton(
                     $$1x -> RealmsMainScreen.this.dismissNotification($$3.uuid()), Component.translatable("mco.notification.dismiss")
                  ),
                  0,
                  2,
                  this.gridLayout.newCellSettings().alignHorizontallyRight().padding(0, 7, 7, 0)
               );
         } else {
            this.dismissButton = null;
         }

         this.button = this.gridLayout.addChild($$3.buildOpenLinkButton($$0), 1, 1, this.gridLayout.newCellSettings().alignHorizontallyCenter().padding(4));
         this.gridLayout.visitWidgets(this.children::add);
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if (this.dismissButton != null && this.dismissButton.keyPressed($$0)) {
            return true;
         } else {
            return this.button.keyPressed($$0) ? true : super.keyPressed($$0);
         }
      }

      private void updateEntryWidth() {
         int $$0 = this.getContentWidth();
         if (this.lastEntryWidth != $$0) {
            this.refreshLayout($$0);
            this.lastEntryWidth = $$0;
         }
      }

      private void refreshLayout(int $$0) {
         int $$1 = textWidth($$0);
         this.textFrame.setMinWidth($$1);
         this.textWidget.setMaxWidth($$1);
         this.gridLayout.arrangeElements();
      }

      public static int textWidth(int $$0) {
         return $$0 - 80;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.gridLayout.setPosition(this.getContentX(), this.getContentY());
         this.updateEntryWidth();
         this.children.forEach($$4x -> $$4x.render($$0, $$1, $$2, $$4));
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         if (this.dismissButton != null && this.dismissButton.mouseClicked($$0, $$1)) {
            return true;
         } else {
            return this.button.mouseClicked($$0, $$1) ? true : super.mouseClicked($$0, $$1);
         }
      }

      public Component getText() {
         return this.text;
      }

      @Override
      public Component getNarration() {
         return this.getText();
      }
   }

   class ParentEntry extends RealmsMainScreen.Entry {
      private final RealmsServer server;
      private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

      public ParentEntry(final RealmsMainScreen param1, final RealmsServer param2) {
         this.server = $$0;
         if (!$$0.expired) {
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.parent.tooltip")));
         }
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.renderStatusLights(this.server, $$0, this.getContentRight(), this.getContentY(), $$1, $$2);
         RealmsUtil.renderPlayerFace($$0, this.getContentX(), this.getContentY(), 32, this.server.ownerUUID);
         this.renderFirstLine($$0, this.getContentY(), this.getContentX(), this.getContentWidth(), -8355712, this.server);
         this.renderSecondLine($$0, this.getContentY(), this.getContentX(), this.getContentWidth(), this.server);
         this.renderThirdLine($$0, this.getContentY(), this.getContentX(), this.server);
         this.tooltip
            .refreshTooltipForNextRenderPass(
               $$0,
               $$1,
               $$2,
               $$3,
               this.isFocused(),
               new ScreenRectangle(this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight())
            );
      }

      @Override
      public Component getNarration() {
         return Component.literal((String)Objects.requireNonNullElse(this.server.name, "unknown server"));
      }
   }

   class RealmSelectionList extends ObjectSelectionList<RealmsMainScreen.Entry> {
      public RealmSelectionList() {
         super(Minecraft.getInstance(), RealmsMainScreen.this.width, RealmsMainScreen.this.height, 0, 36);
      }

      public void setSelected(@Nullable RealmsMainScreen.Entry $$0) {
         super.setSelected($$0);
         RealmsMainScreen.this.updateButtonStates();
      }

      @Override
      public int getRowWidth() {
         return 300;
      }

      void refreshEntries(RealmsMainScreen $$0) {
         RealmsMainScreen.Entry $$1 = this.getSelected();
         this.clearEntries();

         for(RealmsNotification $$2 : RealmsMainScreen.this.notifications) {
            if ($$2 instanceof RealmsNotification.VisitUrl $$3) {
               this.addEntriesForNotification($$3, $$0, $$1);
               RealmsMainScreen.this.markNotificationsAsSeen(List.of($$2));
               break;
            }
         }

         this.refreshServerEntries($$1);
      }

      private void addEntriesForNotification(RealmsNotification.VisitUrl $$0, RealmsMainScreen $$1, @Nullable RealmsMainScreen.Entry $$2) {
         Component $$3 = $$0.getMessage();
         int $$4 = RealmsMainScreen.this.font.wordWrapHeight($$3, RealmsMainScreen.NotificationMessageEntry.textWidth(this.getRowWidth()));
         RealmsMainScreen.NotificationMessageEntry $$5 = RealmsMainScreen.this.new NotificationMessageEntry($$1, $$4, $$3, $$0);
         this.addEntry($$5, 38 + $$4);
         if ($$2 instanceof RealmsMainScreen.NotificationMessageEntry $$6 && $$6.getText().equals($$3)) {
            this.setSelected((RealmsMainScreen.Entry)$$5);
         }
      }

      private void refreshServerEntries(@Nullable RealmsMainScreen.Entry $$0) {
         for(RealmsServer $$1 : RealmsMainScreen.this.availableSnapshotServers) {
            this.addEntry(RealmsMainScreen.this.new AvailableSnapshotEntry($$1));
         }

         for(RealmsServer $$2 : RealmsMainScreen.this.serverList) {
            RealmsMainScreen.Entry $$3;
            if (RealmsMainScreen.isSnapshot() && !$$2.isSnapshotRealm()) {
               if ($$2.state == RealmsServer.State.UNINITIALIZED) {
                  continue;
               }

               $$3 = RealmsMainScreen.this.new ParentEntry(RealmsMainScreen.this, $$2);
            } else {
               $$3 = RealmsMainScreen.this.new ServerEntry($$2);
            }

            this.addEntry($$3);
            if ($$0 instanceof RealmsMainScreen.ServerEntry $$5 && $$5.serverData.id == $$2.id) {
               this.setSelected($$3);
            }
         }
      }
   }

   interface RealmsCall<T> {
      T request(RealmsClient var1) throws RealmsServiceException;
   }

   class ServerEntry extends RealmsMainScreen.Entry {
      private static final Component ONLINE_PLAYERS_TOOLTIP_HEADER = Component.translatable("mco.onlinePlayers");
      private static final int PLAYERS_ONLINE_SPRITE_SIZE = 9;
      private static final int PLAYERS_ONLINE_SPRITE_SEPARATION = 3;
      private static final int SKIN_HEAD_LARGE_WIDTH = 36;
      final RealmsServer serverData;
      private final WidgetTooltipHolder tooltip = new WidgetTooltipHolder();

      public ServerEntry(final RealmsServer param2) {
         this.serverData = $$0;
         boolean $$1 = RealmsMainScreen.isSelfOwnedServer($$0);
         if (RealmsMainScreen.isSnapshot() && $$1 && $$0.isSnapshotRealm()) {
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.paired", $$0.parentWorldName)));
         } else if (!$$1 && $$0.needsDowngrade()) {
            this.tooltip.set(Tooltip.create(Component.translatable("mco.snapshot.friendsRealm.downgrade", $$0.activeVersion)));
         }
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, RealmsMainScreen.NEW_REALM_SPRITE, this.getContentX() - 5, this.getContentYMiddle() - 10, 40, 20);
            int $$5 = this.getContentYMiddle() - 9 / 2;
            $$0.drawString(RealmsMainScreen.this.font, RealmsMainScreen.SERVER_UNITIALIZED_TEXT, this.getContentX() + 40 - 2, $$5, -8388737);
         } else {
            RealmsUtil.renderPlayerFace($$0, this.getContentX(), this.getContentY(), 32, this.serverData.ownerUUID);
            this.renderFirstLine($$0, this.getContentY(), this.getContentX(), this.getContentWidth(), -1, this.serverData);
            this.renderSecondLine($$0, this.getContentY(), this.getContentX(), this.getContentWidth(), this.serverData);
            this.renderThirdLine($$0, this.getContentY(), this.getContentX(), this.serverData);
            this.renderStatusLights(this.serverData, $$0, this.getContentRight(), this.getContentY(), $$1, $$2);
            boolean $$6 = this.renderOnlinePlayers($$0, this.getContentY(), this.getContentX(), this.getContentWidth(), this.getContentHeight(), $$1, $$2, $$4);
            if (!$$6) {
               this.tooltip
                  .refreshTooltipForNextRenderPass(
                     $$0,
                     $$1,
                     $$2,
                     $$3,
                     this.isFocused(),
                     new ScreenRectangle(this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight())
                  );
            }
         }
      }

      private boolean renderOnlinePlayers(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, float $$7) {
         List<ResolvableProfile> $$8 = RealmsMainScreen.this.onlinePlayersPerRealm.getProfileResultsFor(this.serverData.id);
         int $$9 = $$8.size();
         if ($$9 > 0) {
            int $$10 = $$2 + $$3 - 21;
            int $$11 = $$1 + $$4 - 9 - 2;
            int $$12 = 9 * $$9 + 3 * ($$9 - 1);
            int $$13 = $$10 - $$12;
            List<PlayerSkinRenderCache.RenderInfo> $$14;
            if ($$5 >= $$13 && $$5 <= $$10 && $$6 >= $$11 && $$6 <= $$11 + 9) {
               $$14 = new ArrayList($$9);
            } else {
               $$14 = null;
            }

            PlayerSkinRenderCache $$16 = RealmsMainScreen.this.minecraft.playerSkinRenderCache();

            for(int $$17 = 0; $$17 < $$8.size(); ++$$17) {
               ResolvableProfile $$18 = (ResolvableProfile)$$8.get($$17);
               PlayerSkinRenderCache.RenderInfo $$19 = $$16.getOrDefault($$18);
               int $$20 = $$13 + 12 * $$17;
               PlayerFaceRenderer.draw($$0, $$19.playerSkin(), $$20, $$11, 9);
               if ($$14 != null) {
                  $$14.add($$19);
               }
            }

            if ($$14 != null) {
               $$0.setTooltipForNextFrame(
                  RealmsMainScreen.this.font,
                  List.of(ONLINE_PLAYERS_TOOLTIP_HEADER),
                  Optional.of(new ClientActivePlayersTooltip.ActivePlayersTooltip($$14)),
                  $$5,
                  $$6
               );
               return true;
            }
         }

         return false;
      }

      private void playRealm() {
         RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         RealmsMainScreen.play(this.serverData, RealmsMainScreen.this);
      }

      private void createUnitializedRealm() {
         RealmsMainScreen.this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         RealmsCreateRealmScreen $$0 = new RealmsCreateRealmScreen(RealmsMainScreen.this, this.serverData, this.serverData.isSnapshotRealm());
         RealmsMainScreen.this.minecraft.setScreen($$0);
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
         if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
            this.createUnitializedRealm();
         } else if (this.serverData.shouldPlayButtonBeActive() && $$1 && this.isFocused()) {
            this.playRealm();
         }

         return true;
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if ($$0.isSelection()) {
            if (this.serverData.state == RealmsServer.State.UNINITIALIZED) {
               this.createUnitializedRealm();
               return true;
            }

            if (this.serverData.shouldPlayButtonBeActive()) {
               this.playRealm();
               return true;
            }
         }

         return super.keyPressed($$0);
      }

      @Override
      public Component getNarration() {
         return (Component)(this.serverData.state == RealmsServer.State.UNINITIALIZED
            ? RealmsMainScreen.UNITIALIZED_WORLD_NARRATION
            : Component.translatable("narrator.select", Objects.requireNonNullElse(this.serverData.name, "unknown server")));
      }

      public RealmsServer getServer() {
         return this.serverData;
      }
   }
}
