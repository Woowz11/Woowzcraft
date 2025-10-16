package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class HugeExplosionParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   protected HugeExplosionParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, SpriteSet $$5) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$5.first());
      this.lifetime = 6 + this.random.nextInt(4);
      float $$6 = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = $$6;
      this.gCol = $$6;
      this.bCol = $$6;
      this.quadSize = 2.0F * (1.0F - (float)$$4 * 0.5F);
      this.sprites = $$5;
      this.setSpriteFromAge($$5);
   }

   @Override
   public int getLightColor(float $$0) {
      return 15728880;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
      }
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new HugeExplosionParticle($$1, $$2, $$3, $$4, $$5, this.sprites);
      }
   }
}
