package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.List;
import net.minecraft.util.LenientJsonParser;

public class ServerActivityList extends ValueObject {
   public long periodInMillis;
   public List<ServerActivity> serverActivities = Lists.<ServerActivity>newArrayList();

   public static ServerActivityList parse(String $$0) {
      ServerActivityList $$1 = new ServerActivityList();

      try {
         JsonElement $$2 = LenientJsonParser.parse($$0);
         JsonObject $$3 = $$2.getAsJsonObject();
         $$1.periodInMillis = JsonUtils.getLongOr("periodInMillis", $$3, -1L);
         JsonElement $$4 = $$3.get("playerActivityDto");
         if ($$4 != null && $$4.isJsonArray()) {
            for(JsonElement $$6 : $$4.getAsJsonArray()) {
               ServerActivity $$7 = ServerActivity.parse($$6.getAsJsonObject());
               $$1.serverActivities.add($$7);
            }
         }
      } catch (Exception var9) {
      }

      return $$1;
   }
}
