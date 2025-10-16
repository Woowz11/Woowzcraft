package net.minecraft.client.particle;

import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SuspendedParticle extends SingleQuadParticle {
   SuspendedParticle(ClientLevel $$0, double $$1, double $$2, double $$3, TextureAtlasSprite $$4) {
      super($$0, $$1, $$2 - 0.125, $$3, $$4);
      this.setSize(0.01F, 0.01F);
      this.quadSize *= this.random.nextFloat() * 0.6F + 0.2F;
      this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      this.hasPhysics = false;
      this.friction = 1.0F;
      this.gravity = 0.0F;
   }

   SuspendedParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2 - 0.125, $$3, $$4, $$5, $$6, $$7);
      this.setSize(0.01F, 0.01F);
      this.quadSize *= this.random.nextFloat() * 0.6F + 0.6F;
      this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      this.hasPhysics = false;
      this.friction = 1.0F;
      this.gravity = 0.0F;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   public static class CrimsonSporeProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public CrimsonSporeProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         double $$9 = $$8.nextGaussian() * 1.0E-6F;
         double $$10 = $$8.nextGaussian() * 1.0E-4F;
         double $$11 = $$8.nextGaussian() * 1.0E-6F;
         SuspendedParticle $$12 = new SuspendedParticle($$1, $$2, $$3, $$4, $$9, $$10, $$11, this.sprite.get($$8));
         $$12.setColor(0.9F, 0.4F, 0.5F);
         return $$12;
      }
   }

   public static class SporeBlossomAirProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public SporeBlossomAirProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SuspendedParticle $$9 = new SuspendedParticle(this, $$1, $$2, $$3, $$4, 0.0, -0.8F, 0.0, this.sprite.get($$8)) {
            @Override
            public Optional<ParticleLimit> getParticleLimit() {
               return Optional.of(ParticleLimit.SPORE_BLOSSOM);
            }
         };
         $$9.lifetime = Mth.randomBetweenInclusive($$8, 500, 1000);
         $$9.gravity = 0.01F;
         $$9.setColor(0.32F, 0.5F, 0.22F);
         return $$9;
      }
   }

   public static class UnderwaterProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public UnderwaterProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SuspendedParticle $$9 = new SuspendedParticle($$1, $$2, $$3, $$4, this.sprite.get($$8));
         $$9.setColor(0.4F, 0.4F, 0.7F);
         return $$9;
      }
   }

   public static class WarpedSporeProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public WarpedSporeProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         double $$9 = (double)$$8.nextFloat() * -1.9 * (double)$$8.nextFloat() * 0.1;
         SuspendedParticle $$10 = new SuspendedParticle($$1, $$2, $$3, $$4, 0.0, $$9, 0.0, this.sprite.get($$8));
         $$10.setColor(0.1F, 0.1F, 0.3F);
         $$10.setSize(0.001F, 0.001F);
         return $$10;
      }
   }
}
