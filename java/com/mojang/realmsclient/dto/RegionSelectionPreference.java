package com.mojang.realmsclient.dto;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import org.slf4j.Logger;

public enum RegionSelectionPreference {
   AUTOMATIC_PLAYER(0, "realms.configuration.region_preference.automatic_player"),
   AUTOMATIC_OWNER(1, "realms.configuration.region_preference.automatic_owner"),
   MANUAL(2, "");

   public static final RegionSelectionPreference DEFAULT_SELECTION = AUTOMATIC_PLAYER;
   public final int id;
   public final String translationKey;

   private RegionSelectionPreference(final int param3, final String param4) {
      this.id = $$0;
      this.translationKey = $$1;
   }

   public static class RegionSelectionPreferenceJsonAdapter extends TypeAdapter<RegionSelectionPreference> {
      private static final Logger LOGGER = LogUtils.getLogger();

      public void write(JsonWriter $$0, RegionSelectionPreference $$1) throws IOException {
         $$0.value((long)$$1.id);
      }

      public RegionSelectionPreference read(JsonReader $$0) throws IOException {
         int $$1 = $$0.nextInt();

         for(RegionSelectionPreference $$2 : RegionSelectionPreference.values()) {
            if ($$2.id == $$1) {
               return $$2;
            }
         }

         LOGGER.warn("Unsupported RegionSelectionPreference {}", $$1);
         return RegionSelectionPreference.DEFAULT_SELECTION;
      }
   }
}
