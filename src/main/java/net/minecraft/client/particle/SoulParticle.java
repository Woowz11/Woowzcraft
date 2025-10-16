package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SoulParticle extends RisingParticle {
   private final SpriteSet sprites;
   protected boolean isGlowing;

   SoulParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7.first());
      this.sprites = $$7;
      this.scale(1.5F);
      this.setSpriteFromAge($$7);
   }

   @Override
   public int getLightColor(float $$0) {
      return this.isGlowing ? 240 : super.getLightColor($$0);
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   public static class EmissiveProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public EmissiveProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SoulParticle $$9 = new SoulParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         $$9.setAlpha(1.0F);
         $$9.isGlowing = true;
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
         SoulParticle $$9 = new SoulParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         $$9.setAlpha(1.0F);
         return $$9;
      }
   }
}
