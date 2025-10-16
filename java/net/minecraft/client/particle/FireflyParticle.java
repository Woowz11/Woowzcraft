package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class FireflyParticle extends SingleQuadParticle {
   private static final float PARTICLE_FADE_OUT_LIGHT_TIME = 0.3F;
   private static final float PARTICLE_FADE_IN_LIGHT_TIME = 0.1F;
   private static final float PARTICLE_FADE_OUT_ALPHA_TIME = 0.5F;
   private static final float PARTICLE_FADE_IN_ALPHA_TIME = 0.3F;
   private static final int PARTICLE_MIN_LIFETIME = 200;
   private static final int PARTICLE_MAX_LIFETIME = 300;

   FireflyParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      this.speedUpWhenYMotionIsBlocked = true;
      this.friction = 0.96F;
      this.quadSize *= 0.75F;
      this.yd *= 0.8F;
      this.xd *= 0.8F;
      this.zd *= 0.8F;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public int getLightColor(float $$0) {
      return (int)(255.0F * getFadeAmount(this.getLifetimeProgress((float)this.age + $$0), 0.1F, 0.3F));
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).isAir()) {
         this.remove();
      } else {
         this.setAlpha(getFadeAmount(this.getLifetimeProgress((float)this.age), 0.3F, 0.5F));
         if (Math.random() > 0.95 || this.age == 1) {
            this.setParticleSpeed(-0.05F + 0.1F * Math.random(), -0.05F + 0.1F * Math.random(), -0.05F + 0.1F * Math.random());
         }
      }
   }

   private float getLifetimeProgress(float $$0) {
      return Mth.clamp($$0 / (float)this.lifetime, 0.0F, 1.0F);
   }

   private static float getFadeAmount(float $$0, float $$1, float $$2) {
      if ($$0 >= 1.0F - $$1) {
         return (1.0F - $$0) / $$1;
      } else {
         return $$0 <= $$2 ? $$0 / $$2 : 1.0F;
      }
   }

   public static class FireflyProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public FireflyProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         FireflyParticle $$9 = new FireflyParticle(
            $$1, $$2, $$3, $$4, 0.5 - $$8.nextDouble(), $$8.nextBoolean() ? $$6 : -$$6, 0.5 - $$8.nextDouble(), this.sprite.get($$8)
         );
         $$9.setLifetime($$8.nextIntBetweenInclusive(200, 300));
         $$9.scale(1.5F);
         $$9.setAlpha(0.0F);
         return $$9;
      }
   }
}
