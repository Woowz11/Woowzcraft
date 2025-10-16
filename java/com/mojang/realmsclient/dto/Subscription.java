package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import net.minecraft.util.LenientJsonParser;
import org.slf4j.Logger;

public class Subscription extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public long startDate;
   public int daysLeft;
   public Subscription.SubscriptionType type = Subscription.SubscriptionType.NORMAL;

   public static Subscription parse(String $$0) {
      Subscription $$1 = new Subscription();

      try {
         JsonObject $$2 = LenientJsonParser.parse($$0).getAsJsonObject();
         $$1.startDate = JsonUtils.getLongOr("startDate", $$2, 0L);
         $$1.daysLeft = JsonUtils.getIntOr("daysLeft", $$2, 0);
         $$1.type = typeFrom(JsonUtils.getStringOr("subscriptionType", $$2, Subscription.SubscriptionType.NORMAL.name()));
      } catch (Exception var3) {
         LOGGER.error("Could not parse Subscription: {}", var3.getMessage());
      }

      return $$1;
   }

   private static Subscription.SubscriptionType typeFrom(String $$0) {
      try {
         return Subscription.SubscriptionType.valueOf($$0);
      } catch (Exception var2) {
         return Subscription.SubscriptionType.NORMAL;
      }
   }

   public static enum SubscriptionType {
      NORMAL,
      RECURRING;
   }
}
