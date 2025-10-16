package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

public abstract class SimpleAnimatedParticle extends SingleQuadParticle {
   protected final SpriteSet sprites;
   private float fadeR;
   private float fadeG;
   private float fadeB;
   private boolean hasFade;

   protected SimpleAnimatedParticle(ClientLevel $$0, double $$1, double $$2, double $$3, SpriteSet $$4, float $$5) {
      super($$0, $$1, $$2, $$3, $$4.first());
      this.friction = 0.91F;
      this.gravity = $$5;
      this.sprites = $$4;
   }

   public void setColor(int $$0) {
      float $$1 = (float)(($$0 & 0xFF0000) >> 16) / 255.0F;
      float $$2 = (float)(($$0 & 0xFF00) >> 8) / 255.0F;
      float $$3 = (float)(($$0 & 0xFF) >> 0) / 255.0F;
      float $$4 = 1.0F;
      this.setColor($$1 * 1.0F, $$2 * 1.0F, $$3 * 1.0F);
   }

   public void setFadeColor(int $$0) {
      this.fadeR = (float)(($$0 & 0xFF0000) >> 16) / 255.0F;
      this.fadeG = (float)(($$0 & 0xFF00) >> 8) / 255.0F;
      this.fadeB = (float)(($$0 & 0xFF) >> 0) / 255.0F;
      this.hasFade = true;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      if (this.age > this.lifetime / 2) {
         this.setAlpha(1.0F - ((float)this.age - (float)(this.lifetime / 2)) / (float)this.lifetime);
         if (this.hasFade) {
            this.rCol += (this.fadeR - this.rCol) * 0.2F;
            this.gCol += (this.fadeG - this.gCol) * 0.2F;
            this.bCol += (this.fadeB - this.bCol) * 0.2F;
         }
      }
   }

   @Override
   public int getLightColor(float $$0) {
      return 15728880;
   }
}
