package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class EndRodParticle extends SimpleAnimatedParticle {
   EndRodParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, $$7, 0.0125F);
      this.xd = $$4;
      this.yd = $$5;
      this.zd = $$6;
      this.quadSize *= 0.75F;
      this.lifetime = 60 + this.random.nextInt(12);
      this.setFadeColor(15916745);
      this.setSpriteFromAge($$7);
   }

   @Override
   public void move(double $$0, double $$1, double $$2) {
      this.setBoundingBox(this.getBoundingBox().move($$0, $$1, $$2));
      this.setLocationFromBoundingbox();
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new EndRodParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprites);
      }
   }
}
