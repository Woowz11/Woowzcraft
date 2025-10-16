package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public abstract class RisingParticle extends SingleQuadParticle {
   protected RisingParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, TextureAtlasSprite $$7) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      this.friction = 0.96F;
      this.xd = this.xd * 0.01F + $$4;
      this.yd = this.yd * 0.01F + $$5;
      this.zd = this.zd * 0.01F + $$6;
      this.x += (double)((this.random.nextFloat() - this.random.nextFloat()) * 0.05F);
      this.y += (double)((this.random.nextFloat() - this.random.nextFloat()) * 0.05F);
      this.z += (double)((this.random.nextFloat() - this.random.nextFloat()) * 0.05F);
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
   }
}
