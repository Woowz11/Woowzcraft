package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class BlockMarker extends SingleQuadParticle {
   BlockMarker(ClientLevel $$0, double $$1, double $$2, double $$3, BlockState $$4) {
      super($$0, $$1, $$2, $$3, Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon($$4));
      this.gravity = 0.0F;
      this.lifetime = 80;
      this.hasPhysics = false;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TERRAIN;
   }

   @Override
   public float getQuadSize(float $$0) {
      return 0.5F;
   }

   public static class Provider implements ParticleProvider<BlockParticleOption> {
      public Particle createParticle(
         BlockParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new BlockMarker($$1, $$2, $$3, $$4, $$0.getState());
      }
   }
}
