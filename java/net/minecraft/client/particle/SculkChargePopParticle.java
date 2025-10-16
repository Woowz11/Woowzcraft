package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class SculkChargePopParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   SculkChargePopParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7.first());
      this.friction = 0.96F;
      this.sprites = $$7;
      this.scale(1.0F);
      this.hasPhysics = false;
      this.setSpriteFromAge($$7);
   }

   @Override
   public int getLightColor(float $$0) {
      return 240;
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

   public static record Provider(SpriteSet sprite) implements ParticleProvider<SimpleParticleType> {
      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SculkChargePopParticle $$9 = new SculkChargePopParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         $$9.setAlpha(1.0F);
         $$9.setParticleSpeed($$5, $$6, $$7);
         $$9.setLifetime($$8.nextInt(4) + 6);
         return $$9;
      }
   }
}
