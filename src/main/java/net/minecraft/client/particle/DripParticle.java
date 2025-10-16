package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class DripParticle extends SingleQuadParticle {
   private final Fluid type;
   protected boolean isGlowing;

   DripParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, TextureAtlasSprite $$5) {
      super($$0, $$1, $$2, $$3, $$5);
      this.setSize(0.01F, 0.01F);
      this.gravity = 0.06F;
      this.type = $$4;
   }

   protected Fluid getType() {
      return this.type;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Override
   public int getLightColor(float $$0) {
      return this.isGlowing ? 240 : super.getLightColor($$0);
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.preMoveUpdate();
      if (!this.removed) {
         this.yd -= (double)this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.postMoveUpdate();
         if (!this.removed) {
            this.xd *= 0.98F;
            this.yd *= 0.98F;
            this.zd *= 0.98F;
            if (this.type != Fluids.EMPTY) {
               BlockPos $$0 = BlockPos.containing(this.x, this.y, this.z);
               FluidState $$1 = this.level.getFluidState($$0);
               if ($$1.getType() == this.type && this.y < (double)((float)$$0.getY() + $$1.getHeight(this.level, $$0))) {
                  this.remove();
               }
            }
         }
      }
   }

   protected void preMoveUpdate() {
      if (this.lifetime-- <= 0) {
         this.remove();
      }
   }

   protected void postMoveUpdate() {
   }

   static class CoolingDripHangParticle extends DripParticle.DripHangParticle {
      CoolingDripHangParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, ParticleOptions $$5, TextureAtlasSprite $$6) {
         super($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      }

      @Override
      protected void preMoveUpdate() {
         this.rCol = 1.0F;
         this.gCol = 16.0F / (float)(40 - this.lifetime + 16);
         this.bCol = 4.0F / (float)(40 - this.lifetime + 8);
         super.preMoveUpdate();
      }
   }

   static class DripHangParticle extends DripParticle {
      private final ParticleOptions fallingParticle;

      DripHangParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, ParticleOptions $$5, TextureAtlasSprite $$6) {
         super($$0, $$1, $$2, $$3, $$4, $$6);
         this.fallingParticle = $$5;
         this.gravity *= 0.02F;
         this.lifetime = 40;
      }

      @Override
      protected void preMoveUpdate() {
         if (this.lifetime-- <= 0) {
            this.remove();
            this.level.addParticle(this.fallingParticle, this.x, this.y, this.z, this.xd, this.yd, this.zd);
         }
      }

      @Override
      protected void postMoveUpdate() {
         this.xd *= 0.02;
         this.yd *= 0.02;
         this.zd *= 0.02;
      }
   }

   static class DripLandParticle extends DripParticle {
      DripLandParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, TextureAtlasSprite $$5) {
         super($$0, $$1, $$2, $$3, $$4, $$5);
         this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      }
   }

   static class DripstoneFallAndLandParticle extends DripParticle.FallAndLandParticle {
      DripstoneFallAndLandParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, ParticleOptions $$5, TextureAtlasSprite $$6) {
         super($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
            this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            SoundEvent $$0 = this.getType() == Fluids.LAVA ? SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA : SoundEvents.POINTED_DRIPSTONE_DRIP_WATER;
            float $$1 = Mth.randomBetween(this.random, 0.3F, 1.0F);
            this.level.playLocalSound(this.x, this.y, this.z, $$0, SoundSource.BLOCKS, $$1, 1.0F, false);
         }
      }
   }

   public static class DripstoneLavaFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DripstoneLavaFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripstoneFallAndLandParticle($$1, $$2, $$3, $$4, Fluids.LAVA, ParticleTypes.LANDING_LAVA, this.sprite.get($$8));
         $$9.setColor(1.0F, 0.2857143F, 0.083333336F);
         return $$9;
      }
   }

   public static class DripstoneLavaHangProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DripstoneLavaHangProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new DripParticle.CoolingDripHangParticle($$1, $$2, $$3, $$4, Fluids.LAVA, ParticleTypes.FALLING_DRIPSTONE_LAVA, this.sprite.get($$8));
      }
   }

   public static class DripstoneWaterFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DripstoneWaterFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripstoneFallAndLandParticle($$1, $$2, $$3, $$4, Fluids.WATER, ParticleTypes.SPLASH, this.sprite.get($$8));
         $$9.setColor(0.2F, 0.3F, 1.0F);
         return $$9;
      }
   }

   public static class DripstoneWaterHangProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DripstoneWaterHangProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripHangParticle($$1, $$2, $$3, $$4, Fluids.WATER, ParticleTypes.FALLING_DRIPSTONE_WATER, this.sprite.get($$8));
         $$9.setColor(0.2F, 0.3F, 1.0F);
         return $$9;
      }
   }

   static class FallAndLandParticle extends DripParticle.FallingParticle {
      protected final ParticleOptions landParticle;

      FallAndLandParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, ParticleOptions $$5, TextureAtlasSprite $$6) {
         super($$0, $$1, $$2, $$3, $$4, $$6);
         this.landParticle = $$5;
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
            this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
         }
      }
   }

   static class FallingParticle extends DripParticle {
      FallingParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, TextureAtlasSprite $$5) {
         this($$0, $$1, $$2, $$3, $$4, (int)(64.0 / (Math.random() * 0.8 + 0.2)), $$5);
      }

      FallingParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, int $$5, TextureAtlasSprite $$6) {
         super($$0, $$1, $$2, $$3, $$4, $$6);
         this.lifetime = $$5;
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
         }
      }
   }

   static class HoneyFallAndLandParticle extends DripParticle.FallAndLandParticle {
      HoneyFallAndLandParticle(ClientLevel $$0, double $$1, double $$2, double $$3, Fluid $$4, ParticleOptions $$5, TextureAtlasSprite $$6) {
         super($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
            this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            float $$0 = Mth.randomBetween(this.random, 0.3F, 1.0F);
            this.level.playLocalSound(this.x, this.y, this.z, SoundEvents.BEEHIVE_DRIP, SoundSource.BLOCKS, $$0, 1.0F, false);
         }
      }
   }

   public static class HoneyFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public HoneyFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.HoneyFallAndLandParticle($$1, $$2, $$3, $$4, Fluids.EMPTY, ParticleTypes.LANDING_HONEY, this.sprite.get($$8));
         $$9.gravity = 0.01F;
         $$9.setColor(0.582F, 0.448F, 0.082F);
         return $$9;
      }
   }

   public static class HoneyHangProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public HoneyHangProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle.DripHangParticle $$9 = new DripParticle.DripHangParticle(
            $$1, $$2, $$3, $$4, Fluids.EMPTY, ParticleTypes.FALLING_HONEY, this.sprite.get($$8)
         );
         $$9.gravity *= 0.01F;
         $$9.lifetime = 100;
         $$9.setColor(0.622F, 0.508F, 0.082F);
         return $$9;
      }
   }

   public static class HoneyLandProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public HoneyLandProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripLandParticle($$1, $$2, $$3, $$4, Fluids.EMPTY, this.sprite.get($$8));
         $$9.lifetime = (int)(128.0 / (Math.random() * 0.8 + 0.2));
         $$9.setColor(0.522F, 0.408F, 0.082F);
         return $$9;
      }
   }

   public static class LavaFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public LavaFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.FallAndLandParticle($$1, $$2, $$3, $$4, Fluids.LAVA, ParticleTypes.LANDING_LAVA, this.sprite.get($$8));
         $$9.setColor(1.0F, 0.2857143F, 0.083333336F);
         return $$9;
      }
   }

   public static class LavaHangProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public LavaHangProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new DripParticle.CoolingDripHangParticle($$1, $$2, $$3, $$4, Fluids.LAVA, ParticleTypes.FALLING_LAVA, this.sprite.get($$8));
      }
   }

   public static class LavaLandProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public LavaLandProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripLandParticle($$1, $$2, $$3, $$4, Fluids.LAVA, this.sprite.get($$8));
         $$9.setColor(1.0F, 0.2857143F, 0.083333336F);
         return $$9;
      }
   }

   public static class NectarFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public NectarFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.FallingParticle($$1, $$2, $$3, $$4, Fluids.EMPTY, this.sprite.get($$8));
         $$9.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
         $$9.gravity = 0.007F;
         $$9.setColor(0.92F, 0.782F, 0.72F);
         return $$9;
      }
   }

   public static class ObsidianTearFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public ObsidianTearFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.FallAndLandParticle($$1, $$2, $$3, $$4, Fluids.EMPTY, ParticleTypes.LANDING_OBSIDIAN_TEAR, this.sprite.get($$8));
         $$9.isGlowing = true;
         $$9.gravity = 0.01F;
         $$9.setColor(0.51171875F, 0.03125F, 0.890625F);
         return $$9;
      }
   }

   public static class ObsidianTearHangProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public ObsidianTearHangProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle.DripHangParticle $$9 = new DripParticle.DripHangParticle(
            $$1, $$2, $$3, $$4, Fluids.EMPTY, ParticleTypes.FALLING_OBSIDIAN_TEAR, this.sprite.get($$8)
         );
         $$9.isGlowing = true;
         $$9.gravity *= 0.01F;
         $$9.lifetime = 100;
         $$9.setColor(0.51171875F, 0.03125F, 0.890625F);
         return $$9;
      }
   }

   public static class ObsidianTearLandProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public ObsidianTearLandProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripLandParticle($$1, $$2, $$3, $$4, Fluids.EMPTY, this.sprite.get($$8));
         $$9.isGlowing = true;
         $$9.lifetime = (int)(28.0 / (Math.random() * 0.8 + 0.2));
         $$9.setColor(0.51171875F, 0.03125F, 0.890625F);
         return $$9;
      }
   }

   public static class SporeBlossomFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public SporeBlossomFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         int $$9 = (int)(64.0F / Mth.randomBetween($$1.getRandom(), 0.1F, 0.9F));
         DripParticle $$10 = new DripParticle.FallingParticle($$1, $$2, $$3, $$4, Fluids.EMPTY, $$9, this.sprite.get($$8));
         $$10.gravity = 0.005F;
         $$10.setColor(0.32F, 0.5F, 0.22F);
         return $$10;
      }
   }

   public static class WaterFallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public WaterFallProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.FallAndLandParticle($$1, $$2, $$3, $$4, Fluids.WATER, ParticleTypes.SPLASH, this.sprite.get($$8));
         $$9.setColor(0.2F, 0.3F, 1.0F);
         return $$9;
      }
   }

   public static class WaterHangProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public WaterHangProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         DripParticle $$9 = new DripParticle.DripHangParticle($$1, $$2, $$3, $$4, Fluids.WATER, ParticleTypes.FALLING_WATER, this.sprite.get($$8));
         $$9.setColor(0.2F, 0.3F, 1.0F);
         return $$9;
      }
   }
}
