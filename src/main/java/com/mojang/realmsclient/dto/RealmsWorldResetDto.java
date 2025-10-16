package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import java.util.Set;

public class RealmsWorldResetDto extends ValueObject implements ReflectionBasedSerialization {
   @SerializedName("seed")
   private final String seed;
   @SerializedName("worldTemplateId")
   private final long worldTemplateId;
   @SerializedName("levelType")
   private final int levelType;
   @SerializedName("generateStructures")
   private final boolean generateStructures;
   @SerializedName("experiments")
   private final Set<String> experiments;

   public RealmsWorldResetDto(String $$0, long $$1, int $$2, boolean $$3, Set<String> $$4) {
      this.seed = $$0;
      this.worldTemplateId = $$1;
      this.levelType = $$2;
      this.generateStructures = $$3;
      this.experiments = $$4;
   }
}
