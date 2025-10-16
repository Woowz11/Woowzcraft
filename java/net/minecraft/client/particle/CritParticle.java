package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class CritParticle extends SingleQuadParticle {
   CritParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$7);
      this.friction = 0.7F;
      this.gravity = 0.5F;
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.xd += $$4 * 0.4;
      this.yd += $$5 * 0.4;
      this.zd += $$6 * 0.4;
      float $$8 = (float)(Math.random() * 0.3F + 0.6F);
      this.rCol = $$8;
      this.gCol = $$8;
      this.bCol = $$8;
      this.quadSize *= 0.75F;
      this.lifetime = Math.max((int)(6.0 / (Math.random() * 0.8 + 0.6)), 1);
      this.hasPhysics = false;
      this.tick();
   }

   @Override
   public float getQuadSize(float $$0) {
      return this.quadSize * Mth.clamp(((float)this.age + $$0) / (float)this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public void tick() {
      super.tick();
      this.gCol *= 0.96F;
      this.bCol *= 0.9F;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   public static class DamageIndicatorProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DamageIndicatorProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         CritParticle $$9 = new CritParticle($$1, $$2, $$3, $$4, $$5, $$6 + 1.0, $$7, this.sprite.get($$8));
         $$9.setLifetime(20);
         return $$9;
      }
   }

   public static class MagicProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public MagicProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         CritParticle $$9 = new CritParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
         $$9.rCol *= 0.3F;
         $$9.gCol *= 0.8F;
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
         return new CritParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }
}
