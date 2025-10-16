package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

public class PlayerCloudParticle extends SingleQuadParticle {
   private final SpriteSet sprites;

   PlayerCloudParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$7.first());
      this.friction = 0.96F;
      this.sprites = $$7;
      float $$8 = 2.5F;
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.xd += $$4;
      this.yd += $$5;
      this.zd += $$6;
      float $$9 = 1.0F - (float)(Math.random() * 0.3F);
      this.rCol = $$9;
      this.gCol = $$9;
      this.bCol = $$9;
      this.quadSize *= 1.875F;
      int $$10 = (int)(8.0 / (Math.random() * 0.8 + 0.3));
      this.lifetime = (int)Math.max((float)$$10 * 2.5F, 1.0F);
      this.hasPhysics = false;
      this.setSpriteFromAge($$7);
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public float getQuadSize(float $$0) {
      return this.quadSize * Mth.clamp(((float)this.age + $$0) / (float)this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.removed) {
         this.setSpriteFromAge(this.sprites);
         Player $$0 = this.level.getNearestPlayer(this.x, this.y, this.z, 2.0, false);
         if ($$0 != null) {
            double $$1 = $$0.getY();
            if (this.y > $$1) {
               this.y += ($$1 - this.y) * 0.2;
               this.yd += ($$0.getDeltaMovement().y - this.yd) * 0.2;
               this.setPos(this.x, this.y, this.z);
            }
         }
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new PlayerCloudParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprites);
      }
   }

   public static class SneezeProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public SneezeProvider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         PlayerCloudParticle $$9 = new PlayerCloudParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprites);
         $$9.setColor(0.22F, 1.0F, 0.53F);
         $$9.setAlpha(0.4F);
         return $$9;
      }
   }
}
