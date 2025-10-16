package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SculkChargeParticleOptions;
import net.minecraft.util.RandomSource;

public class SculkChargeParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   SculkChargeParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7.first());
      this.friction = 0.96F;
      this.sprites = $$7;
      this.scale(1.5F);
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

   public static record Provider(SpriteSet sprite) implements ParticleProvider<SculkChargeParticleOptions> {
      public Particle createParticle(
         SculkChargeParticleOptions $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SculkChargeParticle $$9 = new SculkChargeParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         $$9.setAlpha(1.0F);
         $$9.setParticleSpeed($$5, $$6, $$7);
         $$9.oRoll = $$0.roll();
         $$9.roll = $$0.roll();
         $$9.setLifetime($$8.nextInt(12) + 8);
         return $$9;
      }
   }
}
