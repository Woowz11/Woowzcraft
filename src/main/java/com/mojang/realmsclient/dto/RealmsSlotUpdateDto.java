package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;

public final class RealmsSlotUpdateDto implements ReflectionBasedSerialization {
   @SerializedName("slotId")
   public final int slotId;
   @SerializedName("spawnProtection")
   private final int spawnProtection;
   @SerializedName("forceGameMode")
   private final boolean forceGameMode;
   @SerializedName("difficulty")
   private final int difficulty;
   @SerializedName("gameMode")
   private final int gameMode;
   @SerializedName("slotName")
   private final String slotName;
   @SerializedName("version")
   private final String version;
   @SerializedName("compatibility")
   private final RealmsServer.Compatibility compatibility;
   @SerializedName("worldTemplateId")
   private final long templateId;
   @Nullable
   @SerializedName("worldTemplateImage")
   private final String templateImage;
   @SerializedName("hardcore")
   private final boolean hardcore;

   public RealmsSlotUpdateDto(int $$0, RealmsWorldOptions $$1, boolean $$2) {
      this.slotId = $$0;
      this.spawnProtection = $$1.spawnProtection;
      this.forceGameMode = $$1.forceGameMode;
      this.difficulty = $$1.difficulty;
      this.gameMode = $$1.gameMode;
      this.slotName = $$1.getSlotName($$0);
      this.version = $$1.version;
      this.compatibility = $$1.compatibility;
      this.templateId = $$1.templateId;
      this.templateImage = $$1.templateImage;
      this.hardcore = $$2;
   }
}
