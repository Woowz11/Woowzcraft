package net.minecraft.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

public class ShriekParticle extends SingleQuadParticle {
   private static final float MAGICAL_X_ROT = 1.0472F;
   private int delay;

   ShriekParticle(ClientLevel $$0, double $$1, double $$2, double $$3, int $$4, TextureAtlasSprite $$5) {
      super($$0, $$1, $$2, $$3, 0.0, 0.0, 0.0, $$5);
      this.quadSize = 0.85F;
      this.delay = $$4;
      this.lifetime = 30;
      this.gravity = 0.0F;
      this.xd = 0.0;
      this.yd = 0.1;
      this.zd = 0.0;
   }

   @Override
   public float getQuadSize(float $$0) {
      return this.quadSize * Mth.clamp(((float)this.age + $$0) / (float)this.lifetime * 0.75F, 0.0F, 1.0F);
   }

   @Override
   public void extract(QuadParticleRenderState $$0, Camera $$1, float $$2) {
      if (this.delay <= 0) {
         this.alpha = 1.0F - Mth.clamp(((float)this.age + $$2) / (float)this.lifetime, 0.0F, 1.0F);
         Quaternionf $$3 = new Quaternionf();
         $$3.rotationX(-1.0472F);
         this.extractRotatedQuad($$0, $$1, $$3, $$2);
         $$3.rotationYXZ((float) -Math.PI, 1.0472F, 0.0F);
         this.extractRotatedQuad($$0, $$1, $$3, $$2);
      }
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
      if (this.delay > 0) {
         --this.delay;
      } else {
         super.tick();
      }
   }

   public static class Provider implements ParticleProvider<ShriekParticleOption> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         ShriekParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         ShriekParticle $$9 = new ShriekParticle($$1, $$2, $$3, $$4, $$0.getDelay(), this.sprite.get($$8));
         $$9.setAlpha(1.0F);
         return $$9;
      }
   }
}
