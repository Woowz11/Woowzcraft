package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SonicBoomParticle extends HugeExplosionParticle {
   protected SonicBoomParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, SpriteSet $$5) {
      super($$0, $$1, $$2, $$3, $$4, $$5);
      this.lifetime = 16;
      this.quadSize = 1.5F;
      this.setSpriteFromAge($$5);
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new SonicBoomParticle($$1, $$2, $$3, $$4, $$5, this.sprites);
      }
   }
}
