package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import javax.annotation.Nullable;

public class RealmsDescriptionDto extends ValueObject implements ReflectionBasedSerialization {
   @SerializedName("name")
   @Nullable
   public String name;
   @SerializedName("description")
   public String description;

   public RealmsDescriptionDto(@Nullable String $$0, String $$1) {
      this.name = $$0;
      this.description = $$1;
   }
}
