package net.minecraft.client.player;

import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.server.players.ProfileResolver;

public class LocalPlayerResolver implements ProfileResolver {
   private final Minecraft minecraft;
   private final ProfileResolver parentResolver;

   public LocalPlayerResolver(Minecraft $$0, ProfileResolver $$1) {
      this.minecraft = $$0;
      this.parentResolver = $$1;
   }

   @Override
   public Optional<GameProfile> fetchByName(String $$0) {
      ClientPacketListener $$1 = this.minecraft.getConnection();
      if ($$1 != null) {
         PlayerInfo $$2 = $$1.getPlayerInfoIgnoreCase($$0);
         if ($$2 != null) {
            return Optional.of($$2.getProfile());
         }
      }

      return this.parentResolver.fetchByName($$0);
   }

   @Override
   public Optional<GameProfile> fetchById(UUID $$0) {
      ClientPacketListener $$1 = this.minecraft.getConnection();
      if ($$1 != null) {
         PlayerInfo $$2 = $$1.getPlayerInfo($$0);
         if ($$2 != null) {
            return Optional.of($$2.getProfile());
         }
      }

      return this.parentResolver.fetchById($$0);
   }
}
