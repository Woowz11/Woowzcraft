package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class GlowParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   GlowParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7.first());
      this.friction = 0.96F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = $$7;
      this.quadSize *= 0.75F;
      this.hasPhysics = false;
      this.setSpriteFromAge($$7);
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public int getLightColor(float $$0) {
      float $$1 = ((float)this.age + $$0) / (float)this.lifetime;
      $$1 = Mth.clamp($$1, 0.0F, 1.0F);
      int $$2 = super.getLightColor($$0);
      int $$3 = $$2 & 0xFF;
      int $$4 = $$2 >> 16 & 0xFF;
      $$3 += (int)($$1 * 15.0F * 16.0F);
      if ($$3 > 240) {
         $$3 = 240;
      }

      return $$3 | $$4 << 16;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   public static class ElectricSparkProvider implements ParticleProvider<SimpleParticleType> {
      private static final double SPEED_FACTOR = 0.25;
      private final SpriteSet sprite;

      public ElectricSparkProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         GlowParticle $$9 = new GlowParticle($$1, $$2, $$3, $$4, 0.0, 0.0, 0.0, this.sprite);
         $$9.setColor(1.0F, 0.9F, 1.0F);
         $$9.setParticleSpeed($$5 * 0.25, $$6 * 0.25, $$7 * 0.25);
         int $$10 = 2;
         int $$11 = 4;
         $$9.setLifetime($$8.nextInt(2) + 2);
         return $$9;
      }
   }

   public static class GlowSquidProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public GlowSquidProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         GlowParticle $$9 = new GlowParticle($$1, $$2, $$3, $$4, 0.5 - $$8.nextDouble(), $$6, 0.5 - $$8.nextDouble(), this.sprite);
         if ($$8.nextBoolean()) {
            $$9.setColor(0.6F, 1.0F, 0.8F);
         } else {
            $$9.setColor(0.08F, 0.4F, 0.4F);
         }

         $$9.yd *= 0.2F;
         if ($$5 == 0.0 && $$7 == 0.0) {
            $$9.xd *= 0.1F;
            $$9.zd *= 0.1F;
         }

         $$9.setLifetime((int)(8.0 / ($$8.nextDouble() * 0.8 + 0.2)));
         return $$9;
      }
   }

   public static class ScrapeProvider implements ParticleProvider<SimpleParticleType> {
      private static final double SPEED_FACTOR = 0.01;
      private final SpriteSet sprite;

      public ScrapeProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         GlowParticle $$9 = new GlowParticle($$1, $$2, $$3, $$4, 0.0, 0.0, 0.0, this.sprite);
         if ($$8.nextBoolean()) {
            $$9.setColor(0.29F, 0.58F, 0.51F);
         } else {
            $$9.setColor(0.43F, 0.77F, 0.62F);
         }

         $$9.setParticleSpeed($$5 * 0.01, $$6 * 0.01, $$7 * 0.01);
         int $$10 = 10;
         int $$11 = 40;
         $$9.setLifetime($$8.nextInt(30) + 10);
         return $$9;
      }
   }

   public static class WaxOffProvider implements ParticleProvider<SimpleParticleType> {
      private static final double SPEED_FACTOR = 0.01;
      private final SpriteSet sprite;

      public WaxOffProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         GlowParticle $$9 = new GlowParticle($$1, $$2, $$3, $$4, 0.0, 0.0, 0.0, this.sprite);
         $$9.setColor(1.0F, 0.9F, 1.0F);
         $$9.setParticleSpeed($$5 * 0.01 / 2.0, $$6 * 0.01, $$7 * 0.01 / 2.0);
         int $$10 = 10;
         int $$11 = 40;
         $$9.setLifetime($$8.nextInt(30) + 10);
         return $$9;
      }
   }

   public static class WaxOnProvider implements ParticleProvider<SimpleParticleType> {
      private static final double SPEED_FACTOR = 0.01;
      private final SpriteSet sprite;

      public WaxOnProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         GlowParticle $$9 = new GlowParticle($$1, $$2, $$3, $$4, 0.0, 0.0, 0.0, this.sprite);
         $$9.setColor(0.91F, 0.55F, 0.08F);
         $$9.setParticleSpeed($$5 * 0.01 / 2.0, $$6 * 0.01, $$7 * 0.01 / 2.0);
         int $$10 = 10;
         int $$11 = 40;
         $$9.setLifetime($$8.nextInt(30) + 10);
         return $$9;
      }
   }
}
