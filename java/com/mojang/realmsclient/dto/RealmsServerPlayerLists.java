package com.mojang.realmsclient.dto;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.LenientJsonParser;
import net.minecraft.world.item.component.ResolvableProfile;
import org.slf4j.Logger;

public class RealmsServerPlayerLists extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public Map<Long, List<ResolvableProfile>> servers = Map.of();

   public static RealmsServerPlayerLists parse(String $$0) {
      RealmsServerPlayerLists $$1 = new RealmsServerPlayerLists();
      Builder<Long, List<ResolvableProfile>> $$2 = ImmutableMap.builder();

      try {
         JsonObject $$3 = GsonHelper.parse($$0);
         if (GsonHelper.isArrayNode($$3, "lists")) {
            for(JsonElement $$5 : $$3.getAsJsonArray("lists")) {
               JsonObject $$6 = $$5.getAsJsonObject();
               String $$7 = JsonUtils.getStringOr("playerList", $$6, null);
               List<ResolvableProfile> $$9;
               if ($$7 != null) {
                  JsonElement $$8 = LenientJsonParser.parse($$7);
                  if ($$8.isJsonArray()) {
                     $$9 = parsePlayers($$8.getAsJsonArray());
                  } else {
                     $$9 = Lists.<ResolvableProfile>newArrayList();
                  }
               } else {
                  $$9 = Lists.<ResolvableProfile>newArrayList();
               }

               $$2.put(JsonUtils.getLongOr("serverId", $$6, -1L), $$9);
            }
         }
      } catch (Exception var11) {
         LOGGER.error("Could not parse RealmsServerPlayerLists: {}", var11.getMessage());
      }

      $$1.servers = $$2.build();
      return $$1;
   }

   private static List<ResolvableProfile> parsePlayers(JsonArray $$0) {
      List<ResolvableProfile> $$1 = new ArrayList($$0.size());

      for(JsonElement $$2 : $$0) {
         if ($$2.isJsonObject()) {
            UUID $$3 = JsonUtils.getUuidOr("playerId", $$2.getAsJsonObject(), null);
            if ($$3 != null && !Minecraft.getInstance().isLocalPlayer($$3)) {
               $$1.add(ResolvableProfile.createUnresolved($$3));
            }
         }
      }

      return $$1;
   }

   public List<ResolvableProfile> getProfileResultsFor(long $$0) {
      List<ResolvableProfile> $$1 = (List)this.servers.get($$0);
      return $$1 != null ? $$1 : List.of();
   }
}
