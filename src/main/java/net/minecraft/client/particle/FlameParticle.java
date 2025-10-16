package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class FlameParticle extends RisingParticle {
   FlameParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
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
   public float getQuadSize(float $$0) {
      float $$1 = ((float)this.age + $$0) / (float)this.lifetime;
      return this.quadSize * (1.0F - $$1 * $$1 * 0.5F);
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

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new FlameParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }

   public static class SmallFlameProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public SmallFlameProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         FlameParticle $$9 = new FlameParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
         $$9.scale(0.5F);
         return $$9;
      }
   }
}
