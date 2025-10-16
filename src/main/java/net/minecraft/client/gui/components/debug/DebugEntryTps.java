package net.minecraft.client.gui.components.debug;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.Connection;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DebugEntryTps implements DebugScreenEntry {
   @Override
   public void display(DebugScreenDisplayer $$0, @Nullable Level $$1, @Nullable LevelChunk $$2, @Nullable LevelChunk $$3) {
      Minecraft $$4 = Minecraft.getInstance();
      IntegratedServer $$5 = $$4.getSingleplayerServer();
      ClientPacketListener $$6 = $$4.getConnection();
      if ($$6 != null && $$1 != null) {
         Connection $$7 = $$6.getConnection();
         float $$8 = $$7.getAverageSentPackets();
         float $$9 = $$7.getAverageReceivedPackets();
         TickRateManager $$10 = $$1.tickRateManager();
         String $$11;
         if ($$10.isSteppingForward()) {
            $$11 = " (frozen - stepping)";
         } else if ($$10.isFrozen()) {
            $$11 = " (frozen)";
         } else {
            $$11 = "";
         }

         String $$17;
         if ($$5 != null) {
            ServerTickRateManager $$14 = $$5.tickRateManager();
            boolean $$15 = $$14.isSprinting();
            if ($$15) {
               $$11 = " (sprinting)";
            }

            String $$16 = $$15 ? "-" : String.format(Locale.ROOT, "%.1f", $$10.millisecondsPerTick());
            $$17 = String.format(Locale.ROOT, "Integrated server @ %.1f/%s ms%s, %.0f tx, %.0f rx", $$5.getCurrentSmoothedTickTime(), $$16, $$11, $$8, $$9);
         } else {
            $$17 = String.format(Locale.ROOT, "\"%s\" server%s, %.0f tx, %.0f rx", $$6.serverBrand(), $$11, $$8, $$9);
         }

         $$0.addLine($$17);
      }
   }

   @Override
   public boolean isAllowed(boolean $$0) {
      return true;
   }
}
