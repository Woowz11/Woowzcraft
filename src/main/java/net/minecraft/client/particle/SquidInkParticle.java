package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;

public class SquidInkParticle extends SimpleAnimatedParticle {
   SquidInkParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, int $$7, SpriteSet $$8) {
      super($$0, $$1, $$2, $$3, $$8, 0.0F);
      this.friction = 0.92F;
      this.quadSize = 0.5F;
      this.setAlpha(1.0F);
      this.setColor(ARGB.redFloat($$7), ARGB.greenFloat($$7), ARGB.blueFloat($$7));
      this.lifetime = (int)((double)(this.quadSize * 12.0F) / (Math.random() * 0.8F + 0.2F));
      this.setSpriteFromAge($$8);
      this.hasPhysics = false;
      this.xd = $$4;
      this.yd = $$5;
      this.zd = $$6;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.removed) {
         this.setSpriteFromAge(this.sprites);
         if (this.age > this.lifetime / 2) {
            this.setAlpha(1.0F - ((float)this.age - (float)(this.lifetime / 2)) / (float)this.lifetime);
         }

         if (this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).isAir()) {
            this.yd -= 0.0074F;
         }
      }
   }

   public static class GlowInkProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public GlowInkProvider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new SquidInkParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, ARGB.colorFromFloat(1.0F, 0.2F, 0.8F, 0.6F), this.sprites);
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
         return new SquidInkParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, -16777216, this.sprites);
      }
   }
}
