package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class FallingDustParticle extends SingleQuadParticle {
   private final float rotSpeed;
   private final SpriteSet sprites;

   FallingDustParticle(ClientLevel $$0, double $$1, double $$2, double $$3, float $$4, float $$5, float $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, $$7.first());
      this.sprites = $$7;
      this.rCol = $$4;
      this.gCol = $$5;
      this.bCol = $$6;
      float $$8 = 0.9F;
      this.quadSize *= 0.67499995F;
      int $$9 = (int)(32.0 / (Math.random() * 0.8 + 0.2));
      this.lifetime = (int)Math.max((float)$$9 * 0.9F, 1.0F);
      this.setSpriteFromAge($$7);
      this.rotSpeed = ((float)Math.random() - 0.5F) * 0.1F;
      this.roll = (float)Math.random() * (float) (Math.PI * 2);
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
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.sprites);
         this.oRoll = this.roll;
         this.roll += (float) Math.PI * this.rotSpeed * 2.0F;
         if (this.onGround) {
            this.oRoll = this.roll = 0.0F;
         }

         this.move(this.xd, this.yd, this.zd);
         this.yd -= 0.003F;
         this.yd = Math.max(this.yd, -0.14F);
      }
   }

   public static class Provider implements ParticleProvider<BlockParticleOption> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      @Nullable
      public Particle createParticle(
         BlockParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         BlockState $$9 = $$0.getState();
         if (!$$9.isAir() && $$9.getRenderShape() == RenderShape.INVISIBLE) {
            return null;
         } else {
            BlockPos $$10 = BlockPos.containing($$2, $$3, $$4);
            int $$11 = Minecraft.getInstance().getBlockColors().getColor($$9, $$1, $$10);
            if ($$9.getBlock() instanceof FallingBlock) {
               $$11 = ((FallingBlock)$$9.getBlock()).getDustColor($$9, $$1, $$10);
            }

            float $$12 = (float)($$11 >> 16 & 0xFF) / 255.0F;
            float $$13 = (float)($$11 >> 8 & 0xFF) / 255.0F;
            float $$14 = (float)($$11 & 0xFF) / 255.0F;
            return new FallingDustParticle($$1, $$2, $$3, $$4, $$12, $$13, $$14, this.sprite);
         }
      }
   }
}
