package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ScalableParticleOptionsBase;
import net.minecraft.util.Mth;

public class DustParticleBase<T extends ScalableParticleOptionsBase> extends SingleQuadParticle {
   private final SpriteSet sprites;

   protected DustParticleBase(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, T $$7, SpriteSet $$8) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$8.first());
      this.friction = 0.96F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = $$8;
      this.xd *= 0.1F;
      this.yd *= 0.1F;
      this.zd *= 0.1F;
      this.quadSize *= 0.75F * $$7.getScale();
      int $$9 = (int)(8.0 / (this.random.nextDouble() * 0.8 + 0.2));
      this.lifetime = (int)Math.max((float)$$9 * $$7.getScale(), 1.0F);
      this.setSpriteFromAge($$8);
   }

   protected float randomizeColor(float $$0, float $$1) {
      return (this.random.nextFloat() * 0.2F + 0.8F) * $$0 * $$1;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Override
   public float getQuadSize(float $$0) {
      return this.quadSize * Mth.clamp(((float)this.age + $$0) / (float)this.lifetime * 32.0F, 0.0F, 1.0F);
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }
}
