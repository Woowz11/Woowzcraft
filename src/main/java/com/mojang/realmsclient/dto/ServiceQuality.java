package com.mojang.realmsclient.dto;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public enum ServiceQuality {
   GREAT(1, "icon/ping_5"),
   GOOD(2, "icon/ping_4"),
   OKAY(3, "icon/ping_3"),
   POOR(4, "icon/ping_2"),
   UNKNOWN(5, "icon/ping_unknown");

   final int value;
   private final ResourceLocation icon;

   private ServiceQuality(final int param3, final String param4) {
      this.value = $$0;
      this.icon = ResourceLocation.withDefaultNamespace($$1);
   }

   @Nullable
   public static ServiceQuality byValue(int $$0) {
      for(ServiceQuality $$1 : values()) {
         if ($$1.getValue() == $$0) {
            return $$1;
         }
      }

      return null;
   }

   public int getValue() {
      return this.value;
   }

   public ResourceLocation getIcon() {
      return this.icon;
   }

   public static class RealmsServiceQualityJsonAdapter extends TypeAdapter<ServiceQuality> {
      private static final Logger LOGGER = LogUtils.getLogger();

      public void write(JsonWriter $$0, ServiceQuality $$1) throws IOException {
         $$0.value((long)$$1.value);
      }

      public ServiceQuality read(JsonReader $$0) throws IOException {
         int $$1 = $$0.nextInt();
         ServiceQuality $$2 = ServiceQuality.byValue($$1);
         if ($$2 == null) {
            LOGGER.warn("Unsupported ServiceQuality {}", $$1);
            return ServiceQuality.UNKNOWN;
         } else {
            return $$2;
         }
      }
   }
}
