package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class FallingLeavesParticle extends SingleQuadParticle {
   private static final float ACCELERATION_SCALE = 0.0025F;
   private static final int INITIAL_LIFETIME = 300;
   private static final int CURVE_ENDPOINT_TIME = 300;
   private float rotSpeed = (float)Math.toRadians(this.random.nextBoolean() ? -30.0 : 30.0);
   private final float spinAcceleration = (float)Math.toRadians(this.random.nextBoolean() ? -5.0 : 5.0);
   private final float windBig;
   private final boolean swirl;
   private final boolean flowAway;
   private final double xaFlowScale;
   private final double zaFlowScale;
   private final double swirlPeriod;

   protected FallingLeavesParticle(
      ClientLevel $$0, double $$1, double $$2, double $$3, TextureAtlasSprite $$4, float $$5, float $$6, boolean $$7, boolean $$8, float $$9, float $$10
   ) {
      super($$0, $$1, $$2, $$3, $$4);
      this.windBig = $$6;
      this.swirl = $$7;
      this.flowAway = $$8;
      this.lifetime = 300;
      this.gravity = $$5 * 1.2F * 0.0025F;
      float $$11 = $$9 * (this.random.nextBoolean() ? 0.05F : 0.075F);
      this.quadSize = $$11;
      this.setSize($$11, $$11);
      this.friction = 1.0F;
      this.yd = (double)(-$$10);
      float $$12 = this.random.nextFloat();
      this.xaFlowScale = Math.cos(Math.toRadians((double)($$12 * 60.0F))) * (double)this.windBig;
      this.zaFlowScale = Math.sin(Math.toRadians((double)($$12 * 60.0F))) * (double)this.windBig;
      this.swirlPeriod = Math.toRadians((double)(1000.0F + $$12 * 3000.0F));
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.lifetime-- <= 0) {
         this.remove();
      }

      if (!this.removed) {
         float $$0 = (float)(300 - this.lifetime);
         float $$1 = Math.min($$0 / 300.0F, 1.0F);
         double $$2 = 0.0;
         double $$3 = 0.0;
         if (this.flowAway) {
            $$2 += this.xaFlowScale * Math.pow((double)$$1, 1.25);
            $$3 += this.zaFlowScale * Math.pow((double)$$1, 1.25);
         }

         if (this.swirl) {
            $$2 += (double)$$1 * Math.cos((double)$$1 * this.swirlPeriod) * (double)this.windBig;
            $$3 += (double)$$1 * Math.sin((double)$$1 * this.swirlPeriod) * (double)this.windBig;
         }

         this.xd += $$2 * 0.0025F;
         this.zd += $$3 * 0.0025F;
         this.yd -= (double)this.gravity;
         this.rotSpeed += this.spinAcceleration / 20.0F;
         this.oRoll = this.roll;
         this.roll += this.rotSpeed / 20.0F;
         this.move(this.xd, this.yd, this.zd);
         if (this.onGround || this.lifetime < 299 && (this.xd == 0.0 || this.zd == 0.0)) {
            this.remove();
         }

         if (!this.removed) {
            this.xd *= (double)this.friction;
            this.yd *= (double)this.friction;
            this.zd *= (double)this.friction;
         }
      }
   }

   public static class CherryProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public CherryProvider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new FallingLeavesParticle($$1, $$2, $$3, $$4, this.sprites.get($$8), 0.25F, 2.0F, false, true, 1.0F, 0.0F);
      }
   }

   public static class PaleOakProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public PaleOakProvider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new FallingLeavesParticle($$1, $$2, $$3, $$4, this.sprites.get($$8), 0.07F, 10.0F, true, false, 2.0F, 0.021F);
      }
   }

   public static class TintedLeavesProvider implements ParticleProvider<ColorParticleOption> {
      private final SpriteSet sprites;

      public TintedLeavesProvider(SpriteSet $$0) {
         this.sprites = $$0;
      }

      public Particle createParticle(
         ColorParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         FallingLeavesParticle $$9 = new FallingLeavesParticle($$1, $$2, $$3, $$4, this.sprites.get($$8), 0.07F, 10.0F, true, false, 2.0F, 0.021F);
         $$9.setColor($$0.getRed(), $$0.getGreen(), $$0.getBlue());
         return $$9;
      }
   }
}
