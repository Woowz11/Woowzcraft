package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;

public class RealmsWorldOptions extends ValueObject implements ReflectionBasedSerialization {
   @SerializedName("spawnProtection")
   public int spawnProtection = 0;
   @SerializedName("forceGameMode")
   public boolean forceGameMode = false;
   @SerializedName("difficulty")
   public int difficulty = 2;
   @SerializedName("gameMode")
   public int gameMode = 0;
   @SerializedName("slotName")
   private String slotName = "";
   @SerializedName("version")
   public String version = "";
   @SerializedName("compatibility")
   public RealmsServer.Compatibility compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
   @SerializedName("worldTemplateId")
   public long templateId = -1L;
   @Nullable
   @SerializedName("worldTemplateImage")
   public String templateImage = null;
   public boolean empty;

   private RealmsWorldOptions() {
   }

   public RealmsWorldOptions(int $$0, int $$1, int $$2, boolean $$3, String $$4, String $$5, RealmsServer.Compatibility $$6) {
      this.spawnProtection = $$0;
      this.difficulty = $$1;
      this.gameMode = $$2;
      this.forceGameMode = $$3;
      this.slotName = $$4;
      this.version = $$5;
      this.compatibility = $$6;
   }

   public static RealmsWorldOptions createDefaults() {
      return new RealmsWorldOptions();
   }

   public static RealmsWorldOptions createDefaultsWith(GameType $$0, Difficulty $$1, boolean $$2, String $$3, String $$4) {
      RealmsWorldOptions $$5 = createDefaults();
      $$5.difficulty = $$1.getId();
      $$5.gameMode = $$0.getId();
      $$5.slotName = $$4;
      $$5.version = $$3;
      return $$5;
   }

   public static RealmsWorldOptions createFromSettings(LevelSettings $$0, String $$1) {
      return createDefaultsWith($$0.gameType(), $$0.difficulty(), $$0.hardcore(), $$1, $$0.levelName());
   }

   public static RealmsWorldOptions createEmptyDefaults() {
      RealmsWorldOptions $$0 = createDefaults();
      $$0.setEmpty(true);
      return $$0;
   }

   public void setEmpty(boolean $$0) {
      this.empty = $$0;
   }

   public static RealmsWorldOptions parse(GuardedSerializer $$0, String $$1) {
      RealmsWorldOptions $$2 = $$0.fromJson($$1, RealmsWorldOptions.class);
      if ($$2 == null) {
         return createDefaults();
      } else {
         finalize($$2);
         return $$2;
      }
   }

   private static void finalize(RealmsWorldOptions $$0) {
      if ($$0.slotName == null) {
         $$0.slotName = "";
      }

      if ($$0.version == null) {
         $$0.version = "";
      }

      if ($$0.compatibility == null) {
         $$0.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
      }
   }

   public String getSlotName(int $$0) {
      if (StringUtil.isBlank(this.slotName)) {
         return this.empty ? I18n.get("mco.configure.world.slot.empty") : this.getDefaultSlotName($$0);
      } else {
         return this.slotName;
      }
   }

   public String getDefaultSlotName(int $$0) {
      return I18n.get("mco.configure.world.slot", $$0);
   }

   public RealmsWorldOptions clone() {
      return new RealmsWorldOptions(this.spawnProtection, this.difficulty, this.gameMode, this.forceGameMode, this.slotName, this.version, this.compatibility);
   }
}
