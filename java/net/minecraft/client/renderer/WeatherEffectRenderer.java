package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WeatherEffectRenderer {
   private static final int RAIN_RADIUS = 10;
   private static final int RAIN_DIAMETER = 21;
   private static final ResourceLocation RAIN_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/rain.png");
   private static final ResourceLocation SNOW_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/snow.png");
   private static final int RAIN_TABLE_SIZE = 32;
   private static final int HALF_RAIN_TABLE_SIZE = 16;
   private int rainSoundTime;
   private final float[] columnSizeX = new float[1024];
   private final float[] columnSizeZ = new float[1024];

   public WeatherEffectRenderer() {
      for(int $$0 = 0; $$0 < 32; ++$$0) {
         for(int $$1 = 0; $$1 < 32; ++$$1) {
            float $$2 = (float)($$1 - 16);
            float $$3 = (float)($$0 - 16);
            float $$4 = Mth.length($$2, $$3);
            this.columnSizeX[$$0 * 32 + $$1] = -$$3 / $$4;
            this.columnSizeZ[$$0 * 32 + $$1] = $$2 / $$4;
         }
      }
   }

   public void extractRenderState(Level $$0, int $$1, float $$2, Vec3 $$3, WeatherRenderState $$4) {
      $$4.intensity = $$0.getRainLevel($$2);
      if (!($$4.intensity <= 0.0F)) {
         $$4.radius = Minecraft.useFancyGraphics() ? 10 : 5;
         int $$5 = Mth.floor($$3.x);
         int $$6 = Mth.floor($$3.y);
         int $$7 = Mth.floor($$3.z);
         BlockPos.MutableBlockPos $$8 = new BlockPos.MutableBlockPos();
         RandomSource $$9 = RandomSource.create();

         for(int $$10 = $$7 - $$4.radius; $$10 <= $$7 + $$4.radius; ++$$10) {
            for(int $$11 = $$5 - $$4.radius; $$11 <= $$5 + $$4.radius; ++$$11) {
               int $$12 = $$0.getHeight(Heightmap.Types.MOTION_BLOCKING, $$11, $$10);
               int $$13 = Math.max($$6 - $$4.radius, $$12);
               int $$14 = Math.max($$6 + $$4.radius, $$12);
               if ($$14 - $$13 != 0) {
                  Biome.Precipitation $$15 = this.getPrecipitationAt($$0, $$8.set($$11, $$6, $$10));
                  if ($$15 != Biome.Precipitation.NONE) {
                     int $$16 = $$11 * $$11 * 3121 + $$11 * 45238971 ^ $$10 * $$10 * 418711 + $$10 * 13761;
                     $$9.setSeed((long)$$16);
                     int $$17 = Math.max($$6, $$12);
                     int $$18 = LevelRenderer.getLightColor($$0, $$8.set($$11, $$17, $$10));
                     if ($$15 == Biome.Precipitation.RAIN) {
                        $$4.rainColumns.add(this.createRainColumnInstance($$9, $$1, $$11, $$13, $$14, $$10, $$18, $$2));
                     } else if ($$15 == Biome.Precipitation.SNOW) {
                        $$4.snowColumns.add(this.createSnowColumnInstance($$9, $$1, $$11, $$13, $$14, $$10, $$18, $$2));
                     }
                  }
               }
            }
         }
      }
   }

   public void render(MultiBufferSource $$0, Vec3 $$1, WeatherRenderState $$2) {
      if (!$$2.rainColumns.isEmpty()) {
         RenderType $$3 = RenderType.weather(RAIN_LOCATION, Minecraft.useShaderTransparency());
         this.renderInstances($$0.getBuffer($$3), $$2.rainColumns, $$1, 1.0F, $$2.radius, $$2.intensity);
      }

      if (!$$2.snowColumns.isEmpty()) {
         RenderType $$4 = RenderType.weather(SNOW_LOCATION, Minecraft.useShaderTransparency());
         this.renderInstances($$0.getBuffer($$4), $$2.snowColumns, $$1, 0.8F, $$2.radius, $$2.intensity);
      }
   }

   private WeatherEffectRenderer.ColumnInstance createRainColumnInstance(RandomSource $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, float $$7) {
      int $$8 = $$1 & 131071;
      int $$9 = $$2 * $$2 * 3121 + $$2 * 45238971 + $$5 * $$5 * 418711 + $$5 * 13761 & 0xFF;
      float $$10 = 3.0F + $$0.nextFloat();
      float $$11 = -((float)($$8 + $$9) + $$7) / 32.0F * $$10;
      float $$12 = $$11 % 32.0F;
      return new WeatherEffectRenderer.ColumnInstance($$2, $$5, $$3, $$4, 0.0F, $$12, $$6);
   }

   private WeatherEffectRenderer.ColumnInstance createSnowColumnInstance(RandomSource $$0, int $$1, int $$2, int $$3, int $$4, int $$5, int $$6, float $$7) {
      float $$8 = (float)$$1 + $$7;
      float $$9 = (float)($$0.nextDouble() + (double)($$8 * 0.01F * (float)$$0.nextGaussian()));
      float $$10 = (float)($$0.nextDouble() + (double)($$8 * (float)$$0.nextGaussian() * 0.001F));
      float $$11 = -((float)($$1 & 511) + $$7) / 512.0F;
      int $$12 = LightTexture.pack((LightTexture.block($$6) * 3 + 15) / 4, (LightTexture.sky($$6) * 3 + 15) / 4);
      return new WeatherEffectRenderer.ColumnInstance($$2, $$5, $$3, $$4, $$9, $$11 + $$10, $$12);
   }

   private void renderInstances(VertexConsumer $$0, List<WeatherEffectRenderer.ColumnInstance> $$1, Vec3 $$2, float $$3, int $$4, float $$5) {
      for(WeatherEffectRenderer.ColumnInstance $$6 : $$1) {
         float $$7 = (float)((double)$$6.x + 0.5 - $$2.x);
         float $$8 = (float)((double)$$6.z + 0.5 - $$2.z);
         float $$9 = (float)Mth.lengthSquared((double)$$7, (double)$$8);
         float $$10 = Mth.lerp($$9 / (float)($$4 * $$4), $$3, 0.5F) * $$5;
         int $$11 = ARGB.white($$10);
         int $$12 = ($$6.z - Mth.floor($$2.z) + 16) * 32 + $$6.x - Mth.floor($$2.x) + 16;
         float $$13 = this.columnSizeX[$$12] / 2.0F;
         float $$14 = this.columnSizeZ[$$12] / 2.0F;
         float $$15 = $$7 - $$13;
         float $$16 = $$7 + $$13;
         float $$17 = (float)((double)$$6.topY - $$2.y);
         float $$18 = (float)((double)$$6.bottomY - $$2.y);
         float $$19 = $$8 - $$14;
         float $$20 = $$8 + $$14;
         float $$21 = $$6.uOffset + 0.0F;
         float $$22 = $$6.uOffset + 1.0F;
         float $$23 = (float)$$6.bottomY * 0.25F + $$6.vOffset;
         float $$24 = (float)$$6.topY * 0.25F + $$6.vOffset;
         $$0.addVertex($$15, $$17, $$19).setUv($$21, $$23).setColor($$11).setLight($$6.lightCoords);
         $$0.addVertex($$16, $$17, $$20).setUv($$22, $$23).setColor($$11).setLight($$6.lightCoords);
         $$0.addVertex($$16, $$18, $$20).setUv($$22, $$24).setColor($$11).setLight($$6.lightCoords);
         $$0.addVertex($$15, $$18, $$19).setUv($$21, $$24).setColor($$11).setLight($$6.lightCoords);
      }
   }

   public void tickRainParticles(ClientLevel $$0, Camera $$1, int $$2, ParticleStatus $$3) {
      float $$4 = $$0.getRainLevel(1.0F) / (Minecraft.useFancyGraphics() ? 1.0F : 2.0F);
      if (!($$4 <= 0.0F)) {
         RandomSource $$5 = RandomSource.create((long)$$2 * 312987231L);
         BlockPos $$6 = BlockPos.containing($$1.getPosition());
         BlockPos $$7 = null;
         int $$8 = (int)(100.0F * $$4 * $$4) / ($$3 == ParticleStatus.DECREASED ? 2 : 1);

         for(int $$9 = 0; $$9 < $$8; ++$$9) {
            int $$10 = $$5.nextInt(21) - 10;
            int $$11 = $$5.nextInt(21) - 10;
            BlockPos $$12 = $$0.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, $$6.offset($$10, 0, $$11));
            if ($$12.getY() > $$0.getMinY()
               && $$12.getY() <= $$6.getY() + 10
               && $$12.getY() >= $$6.getY() - 10
               && this.getPrecipitationAt($$0, $$12) == Biome.Precipitation.RAIN) {
               $$7 = $$12.below();
               if ($$3 == ParticleStatus.MINIMAL) {
                  break;
               }

               double $$13 = $$5.nextDouble();
               double $$14 = $$5.nextDouble();
               BlockState $$15 = $$0.getBlockState($$7);
               FluidState $$16 = $$0.getFluidState($$7);
               VoxelShape $$17 = $$15.getCollisionShape($$0, $$7);
               double $$18 = $$17.max(Direction.Axis.Y, $$13, $$14);
               double $$19 = (double)$$16.getHeight($$0, $$7);
               double $$20 = Math.max($$18, $$19);
               ParticleOptions $$21 = !$$16.is(FluidTags.LAVA) && !$$15.is(Blocks.MAGMA_BLOCK) && !CampfireBlock.isLitCampfire($$15)
                  ? ParticleTypes.RAIN
                  : ParticleTypes.SMOKE;
               $$0.addParticle($$21, (double)$$7.getX() + $$13, (double)$$7.getY() + $$20, (double)$$7.getZ() + $$14, 0.0, 0.0, 0.0);
            }
         }

         if ($$7 != null && $$5.nextInt(3) < this.rainSoundTime++) {
            this.rainSoundTime = 0;
            if ($$7.getY() > $$6.getY() + 1 && $$0.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, $$6).getY() > Mth.floor((float)$$6.getY())) {
               $$0.playLocalSound($$7, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F, 0.5F, false);
            } else {
               $$0.playLocalSound($$7, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F, 1.0F, false);
            }
         }
      }
   }

   private Biome.Precipitation getPrecipitationAt(Level $$0, BlockPos $$1) {
      if (!$$0.getChunkSource().hasChunk(SectionPos.blockToSectionCoord($$1.getX()), SectionPos.blockToSectionCoord($$1.getZ()))) {
         return Biome.Precipitation.NONE;
      } else {
         Biome $$2 = $$0.getBiome($$1).value();
         return $$2.getPrecipitationAt($$1, $$0.getSeaLevel());
      }
   }

   public static record ColumnInstance(int x, int z, int bottomY, int topY, float uOffset, float vOffset, int lightCoords) {
      final int x;
      final int z;
      final int bottomY;
      final int topY;
      final float uOffset;
      final float vOffset;
      final int lightCoords;
   }
}
