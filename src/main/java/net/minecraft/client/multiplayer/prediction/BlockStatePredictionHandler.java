package net.minecraft.client.multiplayer.prediction;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BlockStatePredictionHandler implements AutoCloseable {
   private final Long2ObjectOpenHashMap<BlockStatePredictionHandler.ServerVerifiedState> serverVerifiedStates = new Long2ObjectOpenHashMap<>();
   private int currentSequenceNr;
   private boolean isPredicting;

   public void retainKnownServerState(BlockPos $$0, BlockState $$1, LocalPlayer $$2) {
      this.serverVerifiedStates
         .compute(
            $$0.asLong(),
            ($$2x, $$3) -> $$3 != null
                  ? $$3.setSequence(this.currentSequenceNr)
                  : new BlockStatePredictionHandler.ServerVerifiedState(this.currentSequenceNr, $$1, $$2.position())
         );
   }

   public boolean updateKnownServerState(BlockPos $$0, BlockState $$1) {
      BlockStatePredictionHandler.ServerVerifiedState $$2 = this.serverVerifiedStates.get($$0.asLong());
      if ($$2 == null) {
         return false;
      } else {
         $$2.setBlockState($$1);
         return true;
      }
   }

   public void endPredictionsUpTo(int $$0, ClientLevel $$1) {
      ObjectIterator<Entry<BlockStatePredictionHandler.ServerVerifiedState>> $$2 = this.serverVerifiedStates.long2ObjectEntrySet().iterator();

      while($$2.hasNext()) {
         Entry<BlockStatePredictionHandler.ServerVerifiedState> $$3 = (Entry)$$2.next();
         BlockStatePredictionHandler.ServerVerifiedState $$4 = (BlockStatePredictionHandler.ServerVerifiedState)$$3.getValue();
         if ($$4.sequence <= $$0) {
            BlockPos $$5 = BlockPos.of($$3.getLongKey());
            $$2.remove();
            $$1.syncBlockState($$5, $$4.blockState, $$4.playerPos);
         }
      }
   }

   public BlockStatePredictionHandler startPredicting() {
      ++this.currentSequenceNr;
      this.isPredicting = true;
      return this;
   }

   public void close() {
      this.isPredicting = false;
   }

   public int currentSequence() {
      return this.currentSequenceNr;
   }

   public boolean isPredicting() {
      return this.isPredicting;
   }

   static class ServerVerifiedState {
      final Vec3 playerPos;
      int sequence;
      BlockState blockState;

      ServerVerifiedState(int $$0, BlockState $$1, Vec3 $$2) {
         this.sequence = $$0;
         this.blockState = $$1;
         this.playerPos = $$2;
      }

      BlockStatePredictionHandler.ServerVerifiedState setSequence(int $$0) {
         this.sequence = $$0;
         return this;
      }

      void setBlockState(BlockState $$0) {
         this.blockState = $$0;
      }
   }
}
