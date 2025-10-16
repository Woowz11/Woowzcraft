package net.minecraft.client.server;

import com.mojang.logging.LogUtils;
import java.net.SocketAddress;
import javax.annotation.Nullable;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.level.storage.TagValueOutput;
import org.slf4j.Logger;

public class IntegratedPlayerList extends PlayerList {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private CompoundTag playerData;

   public IntegratedPlayerList(IntegratedServer $$0, LayeredRegistryAccess<RegistryLayer> $$1, PlayerDataStorage $$2) {
      super($$0, $$1, $$2, $$0.notificationManager());
      this.setViewDistance(10);
   }

   @Override
   protected void save(ServerPlayer $$0) {
      if (this.getServer().isSingleplayerOwner($$0.nameAndId())) {
         try (ProblemReporter.ScopedCollector $$1 = new ProblemReporter.ScopedCollector($$0.problemPath(), LOGGER)) {
            TagValueOutput $$2 = TagValueOutput.createWithContext($$1, $$0.registryAccess());
            $$0.saveWithoutId($$2);
            this.playerData = $$2.buildResult();
         }
      }

      super.save($$0);
   }

   @Override
   public Component canPlayerLogin(SocketAddress $$0, NameAndId $$1) {
      return (Component)(this.getServer().isSingleplayerOwner($$1) && this.getPlayerByName($$1.name()) != null
         ? Component.translatable("multiplayer.disconnect.name_taken")
         : super.canPlayerLogin($$0, $$1));
   }

   public IntegratedServer getServer() {
      return (IntegratedServer)super.getServer();
   }

   @Nullable
   @Override
   public CompoundTag getSingleplayerData() {
      return this.playerData;
   }
}
