package net.minecraft.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class FlyTowardsPositionParticle extends SingleQuadParticle {
   private final double xStart;
   private final double yStart;
   private final double zStart;
   private final boolean isGlowing;
   private final Particle.LifetimeAlpha lifetimeAlpha;

   FlyTowardsPositionParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      this($$0, $$1, $$2, $$3, $$4, $$5, $$6, false, Particle.LifetimeAlpha.ALWAYS_OPAQUE, $$7);
   }

   FlyTowardsPositionParticle(
      ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, boolean $$7, Particle.LifetimeAlpha $$8, TextureAtlasSprite $$9
   ) {
      super($$0, $$1, $$2, $$3, $$9);
      this.isGlowing = $$7;
      this.lifetimeAlpha = $$8;
      this.setAlpha($$8.startAlpha());
      this.xd = $$4;
      this.yd = $$5;
      this.zd = $$6;
      this.xStart = $$1;
      this.yStart = $$2;
      this.zStart = $$3;
      this.xo = $$1 + $$4;
      this.yo = $$2 + $$5;
      this.zo = $$3 + $$6;
      this.x = this.xo;
      this.y = this.yo;
      this.z = this.zo;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.2F);
      float $$10 = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = 0.9F * $$10;
      this.gCol = 0.9F * $$10;
      this.bCol = $$10;
      this.hasPhysics = false;
      this.lifetime = (int)(Math.random() * 10.0) + 30;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return this.lifetimeAlpha.isOpaque() ? SingleQuadParticle.Layer.OPAQUE : SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public void move(double $$0, double $$1, double $$2) {
      this.setBoundingBox(this.getBoundingBox().move($$0, $$1, $$2));
      this.setLocationFromBoundingbox();
   }

   @Override
   public int getLightColor(float $$0) {
      if (this.isGlowing) {
         return 240;
      } else {
         int $$1 = super.getLightColor($$0);
         float $$2 = (float)this.age / (float)this.lifetime;
         $$2 *= $$2;
         $$2 *= $$2;
         int $$3 = $$1 & 0xFF;
         int $$4 = $$1 >> 16 & 0xFF;
         $$4 += (int)($$2 * 15.0F * 16.0F);
         if ($$4 > 240) {
            $$4 = 240;
         }

         return $$3 | $$4 << 16;
      }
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
         $$0 = 1.0F - $$0;
         float $$1 = 1.0F - $$0;
         $$1 *= $$1;
         $$1 *= $$1;
         this.x = this.xStart + this.xd * (double)$$0;
         this.y = this.yStart + this.yd * (double)$$0 - (double)($$1 * 1.2F);
         this.z = this.zStart + this.zd * (double)$$0;
      }
   }

   @Override
   public void extract(QuadParticleRenderState $$0, Camera $$1, float $$2) {
      this.setAlpha(this.lifetimeAlpha.currentAlphaForAge(this.age, this.lifetime, $$2));
      super.extract($$0, $$1, $$2);
   }

   public static class EnchantProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public EnchantProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new FlyTowardsPositionParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }

   public static class NautilusProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public NautilusProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new FlyTowardsPositionParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }

   public static class VaultConnectionProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public VaultConnectionProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         FlyTowardsPositionParticle $$9 = new FlyTowardsPositionParticle(
            $$1, $$2, $$3, $$4, $$5, $$6, $$7, true, new Particle.LifetimeAlpha(0.0F, 0.6F, 0.25F, 1.0F), this.sprite.get($$8)
         );
         $$9.scale(1.5F);
         return $$9;
      }
   }
}
