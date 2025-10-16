package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TerrainParticle extends SingleQuadParticle {
   private final BlockPos pos;
   private final float uo;
   private final float vo;

   public TerrainParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, BlockState $$7) {
      this($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, BlockPos.containing($$1, $$2, $$3));
   }

   public TerrainParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, BlockState $$7, BlockPos $$8) {
      super($$0, $$1, $$2, $$3, $$4, $$5, $$6, Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon($$7));
      this.pos = $$8;
      this.gravity = 1.0F;
      this.rCol = 0.6F;
      this.gCol = 0.6F;
      this.bCol = 0.6F;
      if (!$$7.is(Blocks.GRASS_BLOCK)) {
         int $$9 = Minecraft.getInstance().getBlockColors().getColor($$7, $$0, $$8, 0);
         this.rCol *= (float)($$9 >> 16 & 0xFF) / 255.0F;
         this.gCol *= (float)($$9 >> 8 & 0xFF) / 255.0F;
         this.bCol *= (float)($$9 & 0xFF) / 255.0F;
      }

      this.quadSize /= 2.0F;
      this.uo = this.random.nextFloat() * 3.0F;
      this.vo = this.random.nextFloat() * 3.0F;
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TERRAIN;
   }

   @Override
   protected float getU0() {
      return this.sprite.getU((this.uo + 1.0F) / 4.0F);
   }

   @Override
   protected float getU1() {
      return this.sprite.getU(this.uo / 4.0F);
   }

   @Override
   protected float getV0() {
      return this.sprite.getV(this.vo / 4.0F);
   }

   @Override
   protected float getV1() {
      return this.sprite.getV((this.vo + 1.0F) / 4.0F);
   }

   @Override
   public int getLightColor(float $$0) {
      int $$1 = super.getLightColor($$0);
      return $$1 == 0 && this.level.hasChunkAt(this.pos) ? LevelRenderer.getLightColor(this.level, this.pos) : $$1;
   }

   @Nullable
   static TerrainParticle createTerrainParticle(
      BlockParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7
   ) {
      BlockState $$8 = $$0.getState();
      return !$$8.isAir() && !$$8.is(Blocks.MOVING_PISTON) && $$8.shouldSpawnTerrainParticles()
         ? new TerrainParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8)
         : null;
   }

   public static class CrumblingProvider implements ParticleProvider<BlockParticleOption> {
      @Nullable
      public Particle createParticle(
         BlockParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         Particle $$9 = TerrainParticle.createTerrainParticle($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
         if ($$9 != null) {
            $$9.setParticleSpeed(0.0, 0.0, 0.0);
            $$9.setLifetime($$8.nextInt(10) + 1);
         }

         return $$9;
      }
   }

   public static class DustPillarProvider implements ParticleProvider<BlockParticleOption> {
      @Nullable
      public Particle createParticle(
         BlockParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         Particle $$9 = TerrainParticle.createTerrainParticle($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
         if ($$9 != null) {
            $$9.setParticleSpeed($$8.nextGaussian() / 30.0, $$6 + $$8.nextGaussian() / 2.0, $$8.nextGaussian() / 30.0);
            $$9.setLifetime($$8.nextInt(20) + 20);
         }

         return $$9;
      }
   }

   public static class Provider implements ParticleProvider<BlockParticleOption> {
      @Nullable
      public Particle createParticle(
         BlockParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return TerrainParticle.createTerrainParticle($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
      }
   }
}
