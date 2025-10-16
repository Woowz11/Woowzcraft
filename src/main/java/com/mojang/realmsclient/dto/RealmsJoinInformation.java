package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public record RealmsJoinInformation(
   @Nullable @SerializedName("address") String address,
   @Nullable @SerializedName("resourcePackUrl") String resourcePackUrl,
   @Nullable @SerializedName("resourcePackHash") String resourcePackHash,
   @Nullable @SerializedName("sessionRegionData") RealmsJoinInformation.RegionData regionData
) implements ReflectionBasedSerialization {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final RealmsJoinInformation EMPTY = new RealmsJoinInformation(null, null, null, null);

   public static RealmsJoinInformation parse(GuardedSerializer $$0, String $$1) {
      try {
         RealmsJoinInformation $$2 = $$0.fromJson($$1, RealmsJoinInformation.class);
         if ($$2 == null) {
            LOGGER.error("Could not parse RealmsServerAddress: {}", $$1);
            return EMPTY;
         } else {
            return $$2;
         }
      } catch (Exception var3) {
         LOGGER.error("Could not parse RealmsServerAddress: {}", var3.getMessage());
         return EMPTY;
      }
   }

   public static record RegionData(
      @Nullable @SerializedName("regionName") RealmsRegion region, @Nullable @SerializedName("serviceQuality") ServiceQuality serviceQuality
   ) implements ReflectionBasedSerialization {
   }
}
