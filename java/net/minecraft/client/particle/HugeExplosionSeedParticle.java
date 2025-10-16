package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class HugeExplosionSeedParticle extends NoRenderParticle {
   HugeExplosionSeedParticle(ClientLevel $$0, double $$1, double $$2, double $$3) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0);
      this.lifetime = 8;
   }

   @Override
   public void tick() {
      for(int $$0 = 0; $$0 < 6; ++$$0) {
         double $$1 = this.x + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
         double $$2 = this.y + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
         double $$3 = this.z + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
         this.level.addParticle(ParticleTypes.EXPLOSION, $$1, $$2, $$3, (double)((float)this.age / (float)this.lifetime), 0.0, 0.0);
      }

      ++this.age;
      if (this.age == this.lifetime) {
         this.remove();
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new HugeExplosionSeedParticle($$1, $$2, $$3, $$4);
      }
   }
}
