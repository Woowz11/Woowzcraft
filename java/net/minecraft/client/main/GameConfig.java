package net.minecraft.client.main;

import com.mojang.blaze3d.platform.DisplayData;
import java.io.File;
import java.net.Proxy;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.client.User;
import net.minecraft.client.resources.IndexedAssetSource;
import net.minecraft.util.StringUtil;

public class GameConfig {
   public final GameConfig.UserData user;
   public final DisplayData display;
   public final GameConfig.FolderData location;
   public final GameConfig.GameData game;
   public final GameConfig.QuickPlayData quickPlay;

   public GameConfig(GameConfig.UserData $$0, DisplayData $$1, GameConfig.FolderData $$2, GameConfig.GameData $$3, GameConfig.QuickPlayData $$4) {
      this.user = $$0;
      this.display = $$1;
      this.location = $$2;
      this.game = $$3;
      this.quickPlay = $$4;
   }

   public static class FolderData {
      public final File gameDirectory;
      public final File resourcePackDirectory;
      public final File assetDirectory;
      @Nullable
      public final String assetIndex;

      public FolderData(File $$0, File $$1, File $$2, @Nullable String $$3) {
         this.gameDirectory = $$0;
         this.resourcePackDirectory = $$1;
         this.assetDirectory = $$2;
         this.assetIndex = $$3;
      }

      public Path getExternalAssetSource() {
         return this.assetIndex == null ? this.assetDirectory.toPath() : IndexedAssetSource.createIndexFs(this.assetDirectory.toPath(), this.assetIndex);
      }
   }

   public static class GameData {
      public final boolean demo;
      public final String launchVersion;
      public final String versionType;
      public final boolean disableMultiplayer;
      public final boolean disableChat;
      public final boolean captureTracyImages;
      public final boolean renderDebugLabels;
      public final boolean offlineDeveloperMode;

      public GameData(boolean $$0, String $$1, String $$2, boolean $$3, boolean $$4, boolean $$5, boolean $$6, boolean $$7) {
         this.demo = $$0;
         this.launchVersion = $$1;
         this.versionType = $$2;
         this.disableMultiplayer = $$3;
         this.disableChat = $$4;
         this.captureTracyImages = $$5;
         this.renderDebugLabels = $$6;
         this.offlineDeveloperMode = $$7;
      }
   }

   public static record QuickPlayData(@Nullable String logPath, GameConfig.QuickPlayVariant variant) {
      public boolean isEnabled() {
         return this.variant.isEnabled();
      }
   }

   public static record QuickPlayDisabled() implements GameConfig.QuickPlayVariant {
      @Override
      public boolean isEnabled() {
         return false;
      }
   }

   public static record QuickPlayMultiplayerData(String serverAddress) implements GameConfig.QuickPlayVariant {
      @Override
      public boolean isEnabled() {
         return !StringUtil.isBlank(this.serverAddress);
      }
   }

   public static record QuickPlayRealmsData(String realmId) implements GameConfig.QuickPlayVariant {
      @Override
      public boolean isEnabled() {
         return !StringUtil.isBlank(this.realmId);
      }
   }

   public static record QuickPlaySinglePlayerData(@Nullable String worldId) implements GameConfig.QuickPlayVariant {
      @Override
      public boolean isEnabled() {
         return true;
      }
   }

   public sealed interface QuickPlayVariant
      permits GameConfig.QuickPlaySinglePlayerData,
      GameConfig.QuickPlayMultiplayerData,
      GameConfig.QuickPlayRealmsData,
      GameConfig.QuickPlayDisabled {
      GameConfig.QuickPlayVariant DISABLED = new GameConfig.QuickPlayDisabled();

      boolean isEnabled();
   }

   public static class UserData {
      public final User user;
      public final Proxy proxy;

      public UserData(User $$0, Proxy $$1) {
         this.user = $$0;
         this.proxy = $$1;
      }
   }
}
