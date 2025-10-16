package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public record RealmsSetting(@SerializedName("name") String name, @SerializedName("value") String value) implements ReflectionBasedSerialization {
   public static RealmsSetting hardcoreSetting(boolean $$0) {
      return new RealmsSetting("hardcore", Boolean.toString($$0));
   }

   public static boolean isHardcore(List<RealmsSetting> $$0) {
      for(RealmsSetting $$1 : $$0) {
         if ($$1.name().equals("hardcore")) {
            return Boolean.parseBoolean($$1.value());
         }
      }

      return false;
   }
}
