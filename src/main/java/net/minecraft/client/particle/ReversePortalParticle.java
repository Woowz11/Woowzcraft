package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class ReversePortalParticle extends PortalParticle {
   ReversePortalParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      this.quadSize *= 1.5F;
      this.lifetime = (int)(Math.random() * 2.0) + 60;
   }

   @Override
   public float getQuadSize(float $$0) {
      float $$1 = 1.0F - ((float)this.age + $$0) / ((float)this.lifetime * 1.5F);
      return this.quadSize * $$1;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float $$0 = (float)this.age / (float)this.lifetime;
         this.x += this.xd * (double)$$0;
         this.y += this.yd * (double)$$0;
         this.z += this.zd * (double)$$0;
      }
   }

   public static class ReversePortalProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public ReversePortalProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new ReversePortalParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }
}
