package net.minecraft.client.telemetry.events;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.TelemetryPropertyMap;
import net.minecraft.world.level.GameType;

public class WorldLoadEvent {
   private boolean eventSent;
   @Nullable
   private TelemetryProperty.GameMode gameMode;
   @Nullable
   private String serverBrand;
   @Nullable
   private final String minigameName;

   public WorldLoadEvent(@Nullable String $$0) {
      this.minigameName = $$0;
   }

   public void addProperties(TelemetryPropertyMap.Builder $$0) {
      if (this.serverBrand != null) {
         $$0.put(TelemetryProperty.SERVER_MODDED, !this.serverBrand.equals("vanilla"));
      }

      $$0.put(TelemetryProperty.SERVER_TYPE, this.getServerType());
   }

   private TelemetryProperty.ServerType getServerType() {
      ServerData $$0 = Minecraft.getInstance().getCurrentServer();
      if ($$0 != null && $$0.isRealm()) {
         return TelemetryProperty.ServerType.REALM;
      } else {
         return Minecraft.getInstance().hasSingleplayerServer() ? TelemetryProperty.ServerType.LOCAL : TelemetryProperty.ServerType.OTHER;
      }
   }

   public boolean send(TelemetryEventSender $$0) {
      if (!this.eventSent && this.gameMode != null && this.serverBrand != null) {
         this.eventSent = true;
         $$0.send(TelemetryEventType.WORLD_LOADED, $$0x -> {
            $$0x.put(TelemetryProperty.GAME_MODE, this.gameMode);
            if (this.minigameName != null) {
               $$0x.put(TelemetryProperty.REALMS_MAP_CONTENT, this.minigameName);
            }
         });
         return true;
      } else {
         return false;
      }
   }

   public void setGameMode(GameType $$0, boolean $$1) {
      this.gameMode = switch($$0) {
         case SURVIVAL -> $$1 ? TelemetryProperty.GameMode.HARDCORE : TelemetryProperty.GameMode.SURVIVAL;
         case CREATIVE -> TelemetryProperty.GameMode.CREATIVE;
         case ADVENTURE -> TelemetryProperty.GameMode.ADVENTURE;
         case SPECTATOR -> TelemetryProperty.GameMode.SPECTATOR;
         default -> throw new MatchException(null, null);
      };
   }

   public void setServerBrand(String $$0) {
      this.serverBrand = $$0;
   }
}
