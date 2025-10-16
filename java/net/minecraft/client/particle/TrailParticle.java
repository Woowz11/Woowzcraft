package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class TrailParticle extends SingleQuadParticle {
   private final Vec3 target;

   TrailParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, Vec3 $$7, int $$8, TextureAtlasSprite $$9) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$9);
      $$8 = ARGB.scaleRGB($$8, 0.875F + this.random.nextFloat() * 0.25F, 0.875F + this.random.nextFloat() * 0.25F, 0.875F + this.random.nextFloat() * 0.25F);
      this.rCol = (float)ARGB.red($$8) / 255.0F;
      this.gCol = (float)ARGB.green($$8) / 255.0F;
      this.bCol = (float)ARGB.blue($$8) / 255.0F;
      this.quadSize = 0.26F;
      this.target = $$7;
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
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         int $$0 = this.lifetime - this.age;
         double $$1 = 1.0 / (double)$$0;
         this.x = Mth.lerp($$1, this.x, this.target.x());
         this.y = Mth.lerp($$1, this.y, this.target.y());
         this.z = Mth.lerp($$1, this.z, this.target.z());
      }
   }

   @Override
   public int getLightColor(float $$0) {
      return 15728880;
   }

   public static class Provider implements ParticleProvider<TrailParticleOption> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         TrailParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         TrailParticle $$9 = new TrailParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, $$0.target(), $$0.color(), this.sprite.get($$8));
         $$9.setLifetime($$0.duration());
         return $$9;
      }
   }
}
