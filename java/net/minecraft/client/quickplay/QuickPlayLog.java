package net.minecraft.client.quickplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;

public class QuickPlayLog {
   private static final QuickPlayLog INACTIVE = new QuickPlayLog("") {
      @Override
      public void log(Minecraft $$0) {
      }

      @Override
      public void setWorldData(QuickPlayLog.Type $$0, String $$1, String $$2) {
      }
   };
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Gson GSON = new GsonBuilder().create();
   private final Path path;
   @Nullable
   private QuickPlayLog.QuickPlayWorld worldData;

   QuickPlayLog(String $$0) {
      this.path = Minecraft.getInstance().gameDirectory.toPath().resolve($$0);
   }

   public static QuickPlayLog of(@Nullable String $$0) {
      return $$0 == null ? INACTIVE : new QuickPlayLog($$0);
   }

   public void setWorldData(QuickPlayLog.Type $$0, String $$1, String $$2) {
      this.worldData = new QuickPlayLog.QuickPlayWorld($$0, $$1, $$2);
   }

   public void log(Minecraft $$0) {
      if ($$0.gameMode != null && this.worldData != null) {
         Util.ioPool()
            .execute(
               () -> {
                  try {
                     Files.deleteIfExists(this.path);
                  } catch (IOException var3) {
                     LOGGER.error("Failed to delete quickplay log file {}", this.path, var3);
                  }
      
                  QuickPlayLog.QuickPlayEntry $$2 = new QuickPlayLog.QuickPlayEntry(this.worldData, Instant.now(), $$0.gameMode.getPlayerMode());
                  Codec.list(QuickPlayLog.QuickPlayEntry.CODEC)
                     .encodeStart(JsonOps.INSTANCE, List.of($$2))
                     .resultOrPartial(Util.prefix("Quick Play: ", LOGGER::error))
                     .ifPresent($$0xx -> {
                        try {
                           Files.createDirectories(this.path.getParent());
                           Files.writeString(this.path, GSON.toJson($$0xx));
                        } catch (IOException var3xx) {
                           LOGGER.error("Failed to write to quickplay log file {}", this.path, var3xx);
                        }
                     });
               }
            );
      } else {
         LOGGER.error("Failed to log session for quickplay. Missing world data or gamemode");
      }
   }

   static record QuickPlayEntry(QuickPlayLog.QuickPlayWorld quickPlayWorld, Instant lastPlayedTime, GameType gamemode) {
      public static final Codec<QuickPlayLog.QuickPlayEntry> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(
                  QuickPlayLog.QuickPlayWorld.MAP_CODEC.forGetter(QuickPlayLog.QuickPlayEntry::quickPlayWorld),
                  ExtraCodecs.INSTANT_ISO8601.fieldOf("lastPlayedTime").forGetter(QuickPlayLog.QuickPlayEntry::lastPlayedTime),
                  GameType.CODEC.fieldOf("gamemode").forGetter(QuickPlayLog.QuickPlayEntry::gamemode)
               )
               .apply($$0, QuickPlayLog.QuickPlayEntry::new)
      );
   }

   static record QuickPlayWorld(QuickPlayLog.Type type, String id, String name) {
      public static final MapCodec<QuickPlayLog.QuickPlayWorld> MAP_CODEC = RecordCodecBuilder.mapCodec(
         $$0 -> $$0.group(
                  QuickPlayLog.Type.CODEC.fieldOf("type").forGetter(QuickPlayLog.QuickPlayWorld::type),
                  ExtraCodecs.ESCAPED_STRING.fieldOf("id").forGetter(QuickPlayLog.QuickPlayWorld::id),
                  Codec.STRING.fieldOf("name").forGetter(QuickPlayLog.QuickPlayWorld::name)
               )
               .apply($$0, QuickPlayLog.QuickPlayWorld::new)
      );
   }

   public static enum Type implements StringRepresentable {
      SINGLEPLAYER("singleplayer"),
      MULTIPLAYER("multiplayer"),
      REALMS("realms");

      static final Codec<QuickPlayLog.Type> CODEC = StringRepresentable.fromEnum(QuickPlayLog.Type::values);
      private final String name;

      private Type(final String param3) {
         this.name = $$0;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }
}
