package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class WakeParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   WakeParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$7.first());
      this.sprites = $$7;
      this.xd *= 0.3F;
      this.yd = Math.random() * 0.2F + 0.1F;
      this.zd *= 0.3F;
      this.setSize(0.01F, 0.01F);
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
      this.setSpriteFromAge($$7);
      this.gravity = 0.0F;
      this.xd = $$4;
      this.yd = $$5;
      this.zd = $$6;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      int $$0 = 60 - this.lifetime;
      if (this.lifetime-- <= 0) {
         this.remove();
      } else {
         this.yd -= (double)this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.98F;
         this.yd *= 0.98F;
         this.zd *= 0.98F;
         float $$1 = (float)$$0 * 0.001F;
         this.setSize($$1, $$1);
         this.setSprite(this.sprites.get($$0 % 4, 4));
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new WakeParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprites);
      }
   }
}
