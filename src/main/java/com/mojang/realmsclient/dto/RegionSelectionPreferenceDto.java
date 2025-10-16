package com.mojang.realmsclient.dto;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public class RegionSelectionPreferenceDto extends ValueObject implements ReflectionBasedSerialization {
   public static final RegionSelectionPreferenceDto DEFAULT = new RegionSelectionPreferenceDto(RegionSelectionPreference.AUTOMATIC_OWNER, null);
   private static final Logger LOGGER = LogUtils.getLogger();
   @SerializedName("regionSelectionPreference")
   @JsonAdapter(RegionSelectionPreference.RegionSelectionPreferenceJsonAdapter.class)
   public RegionSelectionPreference regionSelectionPreference;
   @SerializedName("preferredRegion")
   @JsonAdapter(RealmsRegion.RealmsRegionJsonAdapter.class)
   @Nullable
   public RealmsRegion preferredRegion;

   public RegionSelectionPreferenceDto(RegionSelectionPreference $$0, @Nullable RealmsRegion $$1) {
      this.regionSelectionPreference = $$0;
      this.preferredRegion = $$1;
   }

   private RegionSelectionPreferenceDto() {
   }

   public static RegionSelectionPreferenceDto parse(GuardedSerializer $$0, String $$1) {
      try {
         RegionSelectionPreferenceDto $$2 = $$0.fromJson($$1, RegionSelectionPreferenceDto.class);
         if ($$2 == null) {
            LOGGER.error("Could not parse RegionSelectionPreference: {}", $$1);
            return new RegionSelectionPreferenceDto();
         } else {
            return $$2;
         }
      } catch (Exception var3) {
         LOGGER.error("Could not parse RegionSelectionPreference: {}", var3.getMessage());
         return new RegionSelectionPreferenceDto();
      }
   }

   public RegionSelectionPreferenceDto clone() {
      return new RegionSelectionPreferenceDto(this.regionSelectionPreference, this.preferredRegion);
   }
}
