package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

public class DustParticle extends DustParticleBase<DustParticleOptions> {
   protected DustParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, DustParticleOptions $$7, SpriteSet $$8) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
      float $$9 = this.random.nextFloat() * 0.4F + 0.6F;
      Vector3f $$10 = $$7.getColor();
      this.rCol = this.randomizeColor($$10.x(), $$9);
      this.gCol = this.randomizeColor($$10.y(), $$9);
      this.bCol = this.randomizeColor($$10.z(), $$9);
   }

   public static class Provider implements ParticleProvider<DustParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         DustParticleOptions $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new DustParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, $$0, this.sprites);
      }
   }
}
