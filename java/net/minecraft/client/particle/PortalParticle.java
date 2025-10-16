package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public class PortalParticle extends SingleQuadParticle {
   private final double xStart;
   private final double yStart;
   private final double zStart;

   protected PortalParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$7);
      this.xd = $$4;
      this.yd = $$5;
      this.zd = $$6;
      this.x = $$1;
      this.y = $$2;
      this.z = $$3;
      this.xStart = this.x;
      this.yStart = this.y;
      this.zStart = this.z;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.2F + 0.5F);
      float $$8 = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = $$8 * 0.9F;
      this.gCol = $$8 * 0.3F;
      this.bCol = $$8;
      this.lifetime = (int)(Math.random() * 10.0) + 40;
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
      $$1 = 1.0F - $$1;
      $$1 *= $$1;
      $$1 = 1.0F - $$1;
      return this.quadSize * $$1;
   }

   @Override
   public int getLightColor(float $$0) {
      int $$1 = super.getLightColor($$0);
      float $$2 = (float)this.age / (float)this.lifetime;
      $$2 *= $$2;
      $$2 *= $$2;
      int $$3 = $$1 & 0xFF;
      int $$4 = $$1 >> 16 & 0xFF;
      $$4 += (int)($$2 * 15.0F * 16.0F);
      if ($$4 > 240) {
         $$4 = 240;
      }

      return $$3 | $$4 << 16;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float $$0 = (float)this.age / (float)this.lifetime;
         float var3 = -$$0 + $$0 * $$0 * 2.0F;
         float var4 = 1.0F - var3;
         this.x = this.xStart + this.xd * (double)var4;
         this.y = this.yStart + this.yd * (double)var4 + (double)(1.0F - $$0);
         this.z = this.zStart + this.zd * (double)var4;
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
         return new PortalParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite.get($$8));
      }
   }
}
