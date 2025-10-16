package net.minecraft.client.gui.screens;

import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

public class TitleScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("narrator.screen.title");
   private static final Component COPYRIGHT_TEXT = Component.translatable("title.credits");
   private static final String DEMO_LEVEL_ID = "Demo_World";
   @Nullable
   private SplashRenderer splash;
   @Nullable
   private RealmsNotificationsScreen realmsNotificationsScreen;
   private boolean fading;
   private long fadeInStart;
   private final LogoRenderer logoRenderer;

   public TitleScreen() {
      this(false);
   }

   public TitleScreen(boolean $$0) {
      this($$0, null);
   }

   public TitleScreen(boolean $$0, @Nullable LogoRenderer $$1) {
      super(TITLE);
      this.fading = $$0;
      this.logoRenderer = (LogoRenderer)Objects.requireNonNullElseGet($$1, () -> new LogoRenderer(false));
   }

   private boolean realmsNotificationsEnabled() {
      return this.realmsNotificationsScreen != null;
   }

   @Override
   public void tick() {
      if (this.realmsNotificationsEnabled()) {
         this.realmsNotificationsScreen.tick();
      }
   }

   public static void registerTextures(TextureManager $$0) {
      $$0.registerForNextReload(LogoRenderer.MINECRAFT_LOGO);
      $$0.registerForNextReload(LogoRenderer.MINECRAFT_EDITION);
      $$0.registerForNextReload(PanoramaRenderer.PANORAMA_OVERLAY);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   protected void init() {
      if (this.splash == null) {
         this.splash = this.minecraft.getSplashManager().getSplash();
      }

      int $$0 = this.font.width(COPYRIGHT_TEXT);
      int $$1 = this.width - $$0 - 2;
      int $$2 = 24;
      int $$3 = this.height / 4 + 48;
      if (this.minecraft.isDemo()) {
         $$3 = this.createDemoMenuOptions($$3, 24);
      } else {
         $$3 = this.createNormalMenuOptions($$3, 24);
      }

      $$3 = this.createTestWorldButton($$3, 24);
      SpriteIconButton $$4 = this.addRenderableWidget(
         CommonButtons.language(
            20, $$0x -> this.minecraft.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())), true
         )
      );
      int var10001 = this.width / 2 - 124;
      $$3 += 36;
      $$4.setPosition(var10001, $$3);
      this.addRenderableWidget(
         Button.builder(Component.translatable("menu.options"), $$0x -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)))
            .bounds(this.width / 2 - 100, $$3, 98, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.translatable("menu.quit"), $$0x -> this.minecraft.stop()).bounds(this.width / 2 + 2, $$3, 98, 20).build()
      );
      SpriteIconButton $$5 = this.addRenderableWidget(
         CommonButtons.accessibility(20, $$0x -> this.minecraft.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options)), true)
      );
      $$5.setPosition(this.width / 2 + 104, $$3);
      this.addRenderableWidget(
         new PlainTextButton(
            $$1, this.height - 10, $$0, 10, COPYRIGHT_TEXT, $$0x -> this.minecraft.setScreen(new CreditsAndAttributionScreen(this)), this.font
         )
      );
      if (this.realmsNotificationsScreen == null) {
         this.realmsNotificationsScreen = new RealmsNotificationsScreen();
      }

      if (this.realmsNotificationsEnabled()) {
         this.realmsNotificationsScreen.init(this.minecraft, this.width, this.height);
      }
   }

   private int createTestWorldButton(int $$0, int $$1) {
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         this.addRenderableWidget(
            Button.builder(Component.literal("Create Test World"), $$0x -> CreateWorldScreen.testWorld(this.minecraft, () -> this.minecraft.setScreen(this)))
               .bounds(this.width / 2 - 100, $$0 += $$1, 200, 20)
               .build()
         );
      }

      return $$0;
   }

   private int createNormalMenuOptions(int $$0, int $$1) {
      this.addRenderableWidget(
         Button.builder(Component.translatable("menu.singleplayer"), $$0x -> this.minecraft.setScreen(new SelectWorldScreen(this)))
            .bounds(this.width / 2 - 100, $$0, 200, 20)
            .build()
      );
      Component $$2 = this.getMultiplayerDisabledReason();
      boolean $$3 = $$2 == null;
      Tooltip $$4 = $$2 != null ? Tooltip.create($$2) : null;
      int var6;
      this.addRenderableWidget(Button.builder(Component.translatable("menu.multiplayer"), $$0x -> {
         Screen $$1xx = (Screen)(this.minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this));
         this.minecraft.setScreen($$1xx);
      }).bounds(this.width / 2 - 100, var6 = $$0 + $$1, 200, 20).tooltip($$4).build()).active = $$3;
      this.addRenderableWidget(
            Button.builder(Component.translatable("menu.online"), $$0x -> this.minecraft.setScreen(new RealmsMainScreen(this)))
               .bounds(this.width / 2 - 100, $$0 = var6 + $$1, 200, 20)
               .tooltip($$4)
               .build()
         )
         .active = $$3;
      return $$0;
   }

   @Nullable
   private Component getMultiplayerDisabledReason() {
      if (this.minecraft.allowsMultiplayer()) {
         return null;
      } else if (this.minecraft.isNameBanned()) {
         return Component.translatable("title.multiplayer.disabled.banned.name");
      } else {
         BanDetails $$0 = this.minecraft.multiplayerBan();
         if ($$0 != null) {
            return $$0.expires() != null
               ? Component.translatable("title.multiplayer.disabled.banned.temporary")
               : Component.translatable("title.multiplayer.disabled.banned.permanent");
         } else {
            return Component.translatable("title.multiplayer.disabled");
         }
      }
   }

   private int createDemoMenuOptions(int $$0, int $$1) {
      boolean $$2 = this.checkDemoWorldPresence();
      this.addRenderableWidget(
         Button.builder(
               Component.translatable("menu.playdemo"),
               $$1x -> {
                  if ($$2) {
                     this.minecraft.createWorldOpenFlows().openWorld("Demo_World", () -> this.minecraft.setScreen(this));
                  } else {
                     this.minecraft
                        .createWorldOpenFlows()
                        .createFreshLevel(
                           "Demo_World", MinecraftServer.DEMO_SETTINGS, WorldOptions.DEMO_OPTIONS, WorldPresets::createNormalWorldDimensions, this
                        );
                  }
               }
            )
            .bounds(this.width / 2 - 100, $$0, 200, 20)
            .build()
      );
      int var5;
      Button $$3 = this.addRenderableWidget(
         Button.builder(
               Component.translatable("menu.resetdemo"),
               $$0x -> {
                  LevelStorageSource $$1xx = this.minecraft.getLevelSource();
         
                  try (LevelStorageSource.LevelStorageAccess $$2xx = $$1xx.createAccess("Demo_World")) {
                     if ($$2xx.hasWorldData()) {
                        this.minecraft
                           .setScreen(
                              new ConfirmScreen(
                                 this::confirmDemo,
                                 Component.translatable("selectWorld.deleteQuestion"),
                                 Component.translatable("selectWorld.deleteWarning", MinecraftServer.DEMO_SETTINGS.levelName()),
                                 Component.translatable("selectWorld.deleteButton"),
                                 CommonComponents.GUI_CANCEL
                              )
                           );
                     }
                  } catch (IOException var8) {
                     SystemToast.onWorldAccessFailure(this.minecraft, "Demo_World");
                     LOGGER.warn("Failed to access demo world", var8);
                  }
               }
            )
            .bounds(this.width / 2 - 100, var5 = $$0 + $$1, 200, 20)
            .build()
      );
      $$3.active = $$2;
      return var5;
   }

   private boolean checkDemoWorldPresence() {
      try {
         boolean var2;
         try (LevelStorageSource.LevelStorageAccess $$0 = this.minecraft.getLevelSource().createAccess("Demo_World")) {
            var2 = $$0.hasWorldData();
         }

         return var2;
      } catch (IOException var6) {
         SystemToast.onWorldAccessFailure(this.minecraft, "Demo_World");
         LOGGER.warn("Failed to read demo world data", var6);
         return false;
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      if (this.fadeInStart == 0L && this.fading) {
         this.fadeInStart = Util.getMillis();
      }

      float $$4 = 1.0F;
      if (this.fading) {
         float $$5 = (float)(Util.getMillis() - this.fadeInStart) / 2000.0F;
         if ($$5 > 1.0F) {
            this.fading = false;
         } else {
            $$5 = Mth.clamp($$5, 0.0F, 1.0F);
            $$4 = Mth.clampedMap($$5, 0.5F, 1.0F, 0.0F, 1.0F);
         }

         this.fadeWidgets($$4);
      }

      this.renderPanorama($$0, $$3);
      super.render($$0, $$1, $$2, $$3);
      this.logoRenderer.renderLogo($$0, this.width, this.logoRenderer.keepLogoThroughFade() ? 1.0F : $$4);
      if (this.splash != null && !this.minecraft.options.hideSplashTexts().get()) {
         this.splash.render($$0, this.width, this.font, $$4);
      }

      String $$6 = "Minecraft " + SharedConstants.getCurrentVersion().name();
      if (this.minecraft.isDemo()) {
         $$6 = $$6 + " Demo";
      } else {
         $$6 = $$6 + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType());
      }

      if (Minecraft.checkModStatus().shouldReportAsModified()) {
         $$6 = $$6 + I18n.get("menu.modded");
      }

      $$0.drawString(this.font, $$6, 2, this.height - 10, ARGB.color($$4, -1));
      if (this.realmsNotificationsEnabled() && $$4 >= 1.0F) {
         this.realmsNotificationsScreen.render($$0, $$1, $$2, $$3);
      }
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      if (super.mouseClicked($$0, $$1)) {
         return true;
      } else {
         return this.realmsNotificationsEnabled() && this.realmsNotificationsScreen.mouseClicked($$0, $$1);
      }
   }

   @Override
   public void removed() {
      if (this.realmsNotificationsScreen != null) {
         this.realmsNotificationsScreen.removed();
      }
   }

   @Override
   public void added() {
      super.added();
      if (this.realmsNotificationsScreen != null) {
         this.realmsNotificationsScreen.added();
      }
   }

   private void confirmDemo(boolean $$0) {
      if ($$0) {
         try (LevelStorageSource.LevelStorageAccess $$1 = this.minecraft.getLevelSource().createAccess("Demo_World")) {
            $$1.deleteLevel();
         } catch (IOException var7) {
            SystemToast.onWorldDeleteFailure(this.minecraft, "Demo_World");
            LOGGER.warn("Failed to delete demo world", var7);
         }
      }

      this.minecraft.setScreen(this);
   }

   @Override
   public boolean canInterruptWithAnotherScreen() {
      return true;
   }
}
