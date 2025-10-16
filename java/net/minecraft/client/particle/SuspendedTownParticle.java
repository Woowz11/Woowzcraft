package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SuspendedTownParticle extends SingleQuadParticle {
   SuspendedTownParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      float $$8 = this.random.nextFloat() * 0.1F + 0.2F;
      this.rCol = $$8;
      this.gCol = $$8;
      this.bCol = $$8;
      this.setSize(0.02F, 0.02F);
      this.quadSize *= this.random.nextFloat() * 0.6F + 0.5F;
      this.xd *= 0.02F;
      this.yd *= 0.02F;
      this.zd *= 0.02F;
      this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Override
   public void move(double $$0, double $$1, double $$2) {
      this.setBoundingBox(this.getBoundingBox().move($$0, $$1, $$2));
      this.setLocationFromBoundingbox();
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.lifetime-- <= 0) {
         this.remove();
      } else {
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.99;
         this.yd *= 0.99;
         this.zd *= 0.99;
      }
   }

   public static class ComposterFillProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public ComposterFillProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SuspendedTownParticle $$9 = new SuspendedTownParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
         $$9.setColor(1.0F, 1.0F, 1.0F);
         $$9.setLifetime(3 + $$1.getRandom().nextInt(5));
         return $$9;
      }
   }

   public static class DolphinSpeedProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DolphinSpeedProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SuspendedTownParticle $$9 = new SuspendedTownParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
         $$9.setColor(0.3F, 0.5F, 1.0F);
         $$9.setAlpha(1.0F - $$8.nextFloat() * 0.7F);
         $$9.setLifetime($$9.getLifetime() / 2);
         return $$9;
      }
   }

   public static class EggCrackProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public EggCrackProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SuspendedTownParticle $$9 = new SuspendedTownParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
         $$9.setColor(1.0F, 1.0F, 1.0F);
         return $$9;
      }
   }

   public static class HappyVillagerProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public HappyVillagerProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SuspendedTownParticle $$9 = new SuspendedTownParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
         $$9.setColor(1.0F, 1.0F, 1.0F);
         return $$9;
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new SuspendedTownParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }
}
