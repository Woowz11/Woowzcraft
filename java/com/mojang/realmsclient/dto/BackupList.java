package com.mojang.realmsclient.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.util.List;
import net.minecraft.util.LenientJsonParser;
import org.slf4j.Logger;

public class BackupList extends ValueObject {
   private static final Logger LOGGER = LogUtils.getLogger();
   public List<Backup> backups;

   public static BackupList parse(String $$0) {
      BackupList $$1 = new BackupList();
      $$1.backups = Lists.<Backup>newArrayList();

      try {
         JsonElement $$2 = LenientJsonParser.parse($$0).getAsJsonObject().get("backups");
         if ($$2.isJsonArray()) {
            for(JsonElement $$3 : $$2.getAsJsonArray()) {
               $$1.backups.add(Backup.parse($$3));
            }
         }
      } catch (Exception var5) {
         LOGGER.error("Could not parse BackupList: {}", var5.getMessage());
      }

      return $$1;
   }
}
