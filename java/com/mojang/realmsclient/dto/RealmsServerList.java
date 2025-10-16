package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;

public class RealmsServerList extends ValueObject implements ReflectionBasedSerialization {
   private static final Logger LOGGER = LogUtils.getLogger();
   @SerializedName("servers")
   public List<RealmsServer> servers = new ArrayList();

   public static RealmsServerList parse(GuardedSerializer $$0, String $$1) {
      try {
         RealmsServerList $$2 = $$0.fromJson($$1, RealmsServerList.class);
         if ($$2 == null) {
            LOGGER.error("Could not parse McoServerList: {}", $$1);
            return new RealmsServerList();
         } else {
            $$2.servers.forEach(RealmsServer::finalize);
            return $$2;
         }
      } catch (Exception var3) {
         LOGGER.error("Could not parse McoServerList: {}", var3.getMessage());
         return new RealmsServerList();
      }
   }
}
