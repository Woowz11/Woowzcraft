package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.List;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ModelBlockRenderer {
   private static final Direction[] DIRECTIONS = Direction.values();
   private final BlockColors blockColors;
   private static final int CACHE_SIZE = 100;
   static final ThreadLocal<ModelBlockRenderer.Cache> CACHE = ThreadLocal.withInitial(ModelBlockRenderer.Cache::new);

   public ModelBlockRenderer(BlockColors $$0) {
      this.blockColors = $$0;
   }

   public void tesselateBlock(
      BlockAndTintGetter $$0, List<BlockModelPart> $$1, BlockState $$2, BlockPos $$3, PoseStack $$4, VertexConsumer $$5, boolean $$6, int $$7
   ) {
      if (!$$1.isEmpty()) {
         boolean $$8 = Minecraft.useAmbientOcclusion() && $$2.getLightEmission() == 0 && ((BlockModelPart)$$1.getFirst()).useAmbientOcclusion();
         $$4.translate($$2.getOffset($$3));

         try {
            if ($$8) {
               this.tesselateWithAO($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
            } else {
               this.tesselateWithoutAO($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7);
            }
         } catch (Throwable var13) {
            CrashReport $$10 = CrashReport.forThrowable(var13, "Tesselating block model");
            CrashReportCategory $$11 = $$10.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails($$11, $$0, $$3, $$2);
            $$11.setDetail("Using AO", $$8);
            throw new ReportedException($$10);
         }
      }
   }

   private static boolean shouldRenderFace(BlockAndTintGetter $$0, BlockState $$1, boolean $$2, Direction $$3, BlockPos $$4) {
      if (!$$2) {
         return true;
      } else {
         BlockState $$5 = $$0.getBlockState($$4);
         return Block.shouldRenderFace($$1, $$5, $$3);
      }
   }

   public void tesselateWithAO(
      BlockAndTintGetter $$0, List<BlockModelPart> $$1, BlockState $$2, BlockPos $$3, PoseStack $$4, VertexConsumer $$5, boolean $$6, int $$7
   ) {
      ModelBlockRenderer.AmbientOcclusionRenderStorage $$8 = new ModelBlockRenderer.AmbientOcclusionRenderStorage();
      int $$9 = 0;
      int $$10 = 0;

      for(BlockModelPart $$11 : $$1) {
         for(Direction $$12 : DIRECTIONS) {
            int $$13 = 1 << $$12.ordinal();
            boolean $$14 = ($$9 & $$13) == 1;
            boolean $$15 = ($$10 & $$13) == 1;
            if (!$$14 || $$15) {
               List<BakedQuad> $$16 = $$11.getQuads($$12);
               if (!$$16.isEmpty()) {
                  if (!$$14) {
                     $$15 = shouldRenderFace($$0, $$2, $$6, $$12, $$8.scratchPos.setWithOffset($$3, $$12));
                     $$9 |= $$13;
                     if ($$15) {
                        $$10 |= $$13;
                     }
                  }

                  if ($$15) {
                     this.renderModelFaceAO($$0, $$2, $$3, $$4, $$5, $$16, $$8, $$7);
                  }
               }
            }
         }

         List<BakedQuad> $$17 = $$11.getQuads(null);
         if (!$$17.isEmpty()) {
            this.renderModelFaceAO($$0, $$2, $$3, $$4, $$5, $$17, $$8, $$7);
         }
      }
   }

   public void tesselateWithoutAO(
      BlockAndTintGetter $$0, List<BlockModelPart> $$1, BlockState $$2, BlockPos $$3, PoseStack $$4, VertexConsumer $$5, boolean $$6, int $$7
   ) {
      ModelBlockRenderer.CommonRenderStorage $$8 = new ModelBlockRenderer.CommonRenderStorage();
      int $$9 = 0;
      int $$10 = 0;

      for(BlockModelPart $$11 : $$1) {
         for(Direction $$12 : DIRECTIONS) {
            int $$13 = 1 << $$12.ordinal();
            boolean $$14 = ($$9 & $$13) == 1;
            boolean $$15 = ($$10 & $$13) == 1;
            if (!$$14 || $$15) {
               List<BakedQuad> $$16 = $$11.getQuads($$12);
               if (!$$16.isEmpty()) {
                  BlockPos $$17 = $$8.scratchPos.setWithOffset($$3, $$12);
                  if (!$$14) {
                     $$15 = shouldRenderFace($$0, $$2, $$6, $$12, $$17);
                     $$9 |= $$13;
                     if ($$15) {
                        $$10 |= $$13;
                     }
                  }

                  if ($$15) {
                     int $$18 = $$8.cache.getLightColor($$2, $$0, $$17);
                     this.renderModelFaceFlat($$0, $$2, $$3, $$18, $$7, false, $$4, $$5, $$16, $$8);
                  }
               }
            }
         }

         List<BakedQuad> $$19 = $$11.getQuads(null);
         if (!$$19.isEmpty()) {
            this.renderModelFaceFlat($$0, $$2, $$3, -1, $$7, true, $$4, $$5, $$19, $$8);
         }
      }
   }

   private void renderModelFaceAO(
      BlockAndTintGetter $$0,
      BlockState $$1,
      BlockPos $$2,
      PoseStack $$3,
      VertexConsumer $$4,
      List<BakedQuad> $$5,
      ModelBlockRenderer.AmbientOcclusionRenderStorage $$6,
      int $$7
   ) {
      for(BakedQuad $$8 : $$5) {
         calculateShape($$0, $$1, $$2, $$8.vertices(), $$8.direction(), $$6);
         $$6.calculate($$0, $$1, $$2, $$8.direction(), $$8.shade());
         this.putQuadData($$0, $$1, $$2, $$4, $$3.last(), $$8, $$6, $$7);
      }
   }

   private void putQuadData(
      BlockAndTintGetter $$0,
      BlockState $$1,
      BlockPos $$2,
      VertexConsumer $$3,
      PoseStack.Pose $$4,
      BakedQuad $$5,
      ModelBlockRenderer.CommonRenderStorage $$6,
      int $$7
   ) {
      int $$8 = $$5.tintIndex();
      float $$11;
      float $$12;
      float $$13;
      if ($$8 != -1) {
         int $$9;
         if ($$6.tintCacheIndex == $$8) {
            $$9 = $$6.tintCacheValue;
         } else {
            $$9 = this.blockColors.getColor($$1, $$0, $$2, $$8);
            $$6.tintCacheIndex = $$8;
            $$6.tintCacheValue = $$9;
         }

         $$11 = ARGB.redFloat($$9);
         $$12 = ARGB.greenFloat($$9);
         $$13 = ARGB.blueFloat($$9);
      } else {
         $$11 = 1.0F;
         $$12 = 1.0F;
         $$13 = 1.0F;
      }

      $$3.putBulkData($$4, $$5, $$6.brightness, $$11, $$12, $$13, 1.0F, $$6.lightmap, $$7, true);
   }

   private static void calculateShape(
      BlockAndTintGetter $$0, BlockState $$1, BlockPos $$2, int[] $$3, Direction $$4, ModelBlockRenderer.CommonRenderStorage $$5
   ) {
      float $$6 = 32.0F;
      float $$7 = 32.0F;
      float $$8 = 32.0F;
      float $$9 = -32.0F;
      float $$10 = -32.0F;
      float $$11 = -32.0F;

      for(int $$12 = 0; $$12 < 4; ++$$12) {
         float $$13 = Float.intBitsToFloat($$3[$$12 * 8]);
         float $$14 = Float.intBitsToFloat($$3[$$12 * 8 + 1]);
         float $$15 = Float.intBitsToFloat($$3[$$12 * 8 + 2]);
         $$6 = Math.min($$6, $$13);
         $$7 = Math.min($$7, $$14);
         $$8 = Math.min($$8, $$15);
         $$9 = Math.max($$9, $$13);
         $$10 = Math.max($$10, $$14);
         $$11 = Math.max($$11, $$15);
      }

      if ($$5 instanceof ModelBlockRenderer.AmbientOcclusionRenderStorage $$16) {
         $$16.faceShape[ModelBlockRenderer.SizeInfo.WEST.index] = $$6;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.EAST.index] = $$9;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.DOWN.index] = $$7;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.UP.index] = $$10;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.NORTH.index] = $$8;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.SOUTH.index] = $$11;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.FLIP_WEST.index] = 1.0F - $$6;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.FLIP_EAST.index] = 1.0F - $$9;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.FLIP_DOWN.index] = 1.0F - $$7;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.FLIP_UP.index] = 1.0F - $$10;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.FLIP_NORTH.index] = 1.0F - $$8;
         $$16.faceShape[ModelBlockRenderer.SizeInfo.FLIP_SOUTH.index] = 1.0F - $$11;
      }

      float $$17 = 1.0E-4F;
      float $$18 = 0.9999F;

      $$5.facePartial = switch($$4) {
         case DOWN, UP -> $$6 >= 1.0E-4F || $$8 >= 1.0E-4F || $$9 <= 0.9999F || $$11 <= 0.9999F;
         case NORTH, SOUTH -> $$6 >= 1.0E-4F || $$7 >= 1.0E-4F || $$9 <= 0.9999F || $$10 <= 0.9999F;
         case WEST, EAST -> $$7 >= 1.0E-4F || $$8 >= 1.0E-4F || $$10 <= 0.9999F || $$11 <= 0.9999F;
         default -> throw new MatchException(null, null);
      };

      $$5.faceCubic = switch($$4) {
         case DOWN -> $$7 == $$10 && ($$7 < 1.0E-4F || $$1.isCollisionShapeFullBlock($$0, $$2));
         case UP -> $$7 == $$10 && ($$10 > 0.9999F || $$1.isCollisionShapeFullBlock($$0, $$2));
         case NORTH -> $$8 == $$11 && ($$8 < 1.0E-4F || $$1.isCollisionShapeFullBlock($$0, $$2));
         case SOUTH -> $$8 == $$11 && ($$11 > 0.9999F || $$1.isCollisionShapeFullBlock($$0, $$2));
         case WEST -> $$6 == $$9 && ($$6 < 1.0E-4F || $$1.isCollisionShapeFullBlock($$0, $$2));
         case EAST -> $$6 == $$9 && ($$9 > 0.9999F || $$1.isCollisionShapeFullBlock($$0, $$2));
         default -> throw new MatchException(null, null);
      };
   }

   private void renderModelFaceFlat(
      BlockAndTintGetter $$0,
      BlockState $$1,
      BlockPos $$2,
      int $$3,
      int $$4,
      boolean $$5,
      PoseStack $$6,
      VertexConsumer $$7,
      List<BakedQuad> $$8,
      ModelBlockRenderer.CommonRenderStorage $$9
   ) {
      for(BakedQuad $$10 : $$8) {
         if ($$5) {
            calculateShape($$0, $$1, $$2, $$10.vertices(), $$10.direction(), $$9);
            BlockPos $$11 = (BlockPos)($$9.faceCubic ? $$9.scratchPos.setWithOffset($$2, $$10.direction()) : $$2);
            $$3 = $$9.cache.getLightColor($$1, $$0, $$11);
         }

         float $$12 = $$0.getShade($$10.direction(), $$10.shade());
         $$9.brightness[0] = $$12;
         $$9.brightness[1] = $$12;
         $$9.brightness[2] = $$12;
         $$9.brightness[3] = $$12;
         $$9.lightmap[0] = $$3;
         $$9.lightmap[1] = $$3;
         $$9.lightmap[2] = $$3;
         $$9.lightmap[3] = $$3;
         this.putQuadData($$0, $$1, $$2, $$7, $$6.last(), $$10, $$9, $$4);
      }
   }

   public static void renderModel(PoseStack.Pose $$0, VertexConsumer $$1, BlockStateModel $$2, float $$3, float $$4, float $$5, int $$6, int $$7) {
      for(BlockModelPart $$8 : $$2.collectParts(RandomSource.create(42L))) {
         for(Direction $$9 : DIRECTIONS) {
            renderQuadList($$0, $$1, $$3, $$4, $$5, $$8.getQuads($$9), $$6, $$7);
         }

         renderQuadList($$0, $$1, $$3, $$4, $$5, $$8.getQuads(null), $$6, $$7);
      }
   }

   private static void renderQuadList(PoseStack.Pose $$0, VertexConsumer $$1, float $$2, float $$3, float $$4, List<BakedQuad> $$5, int $$6, int $$7) {
      for(BakedQuad $$8 : $$5) {
         float $$9;
         float $$10;
         float $$11;
         if ($$8.isTinted()) {
            $$9 = Mth.clamp($$2, 0.0F, 1.0F);
            $$10 = Mth.clamp($$3, 0.0F, 1.0F);
            $$11 = Mth.clamp($$4, 0.0F, 1.0F);
         } else {
            $$9 = 1.0F;
            $$10 = 1.0F;
            $$11 = 1.0F;
         }

         $$1.putBulkData($$0, $$8, $$9, $$10, $$11, 1.0F, $$6, $$7);
      }
   }

   public static void enableCaching() {
      ((ModelBlockRenderer.Cache)CACHE.get()).enable();
   }

   public static void clearCache() {
      ((ModelBlockRenderer.Cache)CACHE.get()).disable();
   }

   protected static enum AdjacencyInfo {
      DOWN(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
         0.5F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      ),
      UP(
         new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
         1.0F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      ),
      NORTH(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
         0.8F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST
         }
      ),
      SOUTH(
         new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
         0.8F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.WEST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_WEST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.WEST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.WEST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.EAST
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_EAST,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.EAST,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.EAST
         }
      ),
      WEST(
         new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      ),
      EAST(
         new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
         0.6F,
         true,
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.SOUTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.DOWN,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.NORTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_NORTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.NORTH
         },
         new ModelBlockRenderer.SizeInfo[]{
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.SOUTH,
            ModelBlockRenderer.SizeInfo.FLIP_UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
            ModelBlockRenderer.SizeInfo.UP,
            ModelBlockRenderer.SizeInfo.SOUTH
         }
      );

      final Direction[] corners;
      final boolean doNonCubicWeight;
      final ModelBlockRenderer.SizeInfo[] vert0Weights;
      final ModelBlockRenderer.SizeInfo[] vert1Weights;
      final ModelBlockRenderer.SizeInfo[] vert2Weights;
      final ModelBlockRenderer.SizeInfo[] vert3Weights;
      private static final ModelBlockRenderer.AdjacencyInfo[] BY_FACING = Util.make(new ModelBlockRenderer.AdjacencyInfo[6], $$0 -> {
         $$0[Direction.DOWN.get3DDataValue()] = DOWN;
         $$0[Direction.UP.get3DDataValue()] = UP;
         $$0[Direction.NORTH.get3DDataValue()] = NORTH;
         $$0[Direction.SOUTH.get3DDataValue()] = SOUTH;
         $$0[Direction.WEST.get3DDataValue()] = WEST;
         $$0[Direction.EAST.get3DDataValue()] = EAST;
      });

      private AdjacencyInfo(
         final Direction[] param3,
         final float param4,
         final boolean param5,
         final ModelBlockRenderer.SizeInfo[] param6,
         final ModelBlockRenderer.SizeInfo[] param7,
         final ModelBlockRenderer.SizeInfo[] param8,
         final ModelBlockRenderer.SizeInfo[] param9
      ) {
         this.corners = $$0;
         this.doNonCubicWeight = $$2;
         this.vert0Weights = $$3;
         this.vert1Weights = $$4;
         this.vert2Weights = $$5;
         this.vert3Weights = $$6;
      }

      public static ModelBlockRenderer.AdjacencyInfo fromFacing(Direction $$0) {
         return BY_FACING[$$0.get3DDataValue()];
      }
   }

   static class AmbientOcclusionRenderStorage extends ModelBlockRenderer.CommonRenderStorage {
      final float[] faceShape = new float[ModelBlockRenderer.SizeInfo.COUNT];

      public AmbientOcclusionRenderStorage() {
      }

      public void calculate(BlockAndTintGetter $$0, BlockState $$1, BlockPos $$2, Direction $$3, boolean $$4) {
         BlockPos $$5 = this.faceCubic ? $$2.relative($$3) : $$2;
         ModelBlockRenderer.AdjacencyInfo $$6 = ModelBlockRenderer.AdjacencyInfo.fromFacing($$3);
         BlockPos.MutableBlockPos $$7 = this.scratchPos;
         $$7.setWithOffset($$5, $$6.corners[0]);
         BlockState $$8 = $$0.getBlockState($$7);
         int $$9 = this.cache.getLightColor($$8, $$0, $$7);
         float $$10 = this.cache.getShadeBrightness($$8, $$0, $$7);
         $$7.setWithOffset($$5, $$6.corners[1]);
         BlockState $$11 = $$0.getBlockState($$7);
         int $$12 = this.cache.getLightColor($$11, $$0, $$7);
         float $$13 = this.cache.getShadeBrightness($$11, $$0, $$7);
         $$7.setWithOffset($$5, $$6.corners[2]);
         BlockState $$14 = $$0.getBlockState($$7);
         int $$15 = this.cache.getLightColor($$14, $$0, $$7);
         float $$16 = this.cache.getShadeBrightness($$14, $$0, $$7);
         $$7.setWithOffset($$5, $$6.corners[3]);
         BlockState $$17 = $$0.getBlockState($$7);
         int $$18 = this.cache.getLightColor($$17, $$0, $$7);
         float $$19 = this.cache.getShadeBrightness($$17, $$0, $$7);
         BlockState $$20 = $$0.getBlockState($$7.setWithOffset($$5, $$6.corners[0]).move($$3));
         boolean $$21 = !$$20.isViewBlocking($$0, $$7) || $$20.getLightBlock() == 0;
         BlockState $$22 = $$0.getBlockState($$7.setWithOffset($$5, $$6.corners[1]).move($$3));
         boolean $$23 = !$$22.isViewBlocking($$0, $$7) || $$22.getLightBlock() == 0;
         BlockState $$24 = $$0.getBlockState($$7.setWithOffset($$5, $$6.corners[2]).move($$3));
         boolean $$25 = !$$24.isViewBlocking($$0, $$7) || $$24.getLightBlock() == 0;
         BlockState $$26 = $$0.getBlockState($$7.setWithOffset($$5, $$6.corners[3]).move($$3));
         boolean $$27 = !$$26.isViewBlocking($$0, $$7) || $$26.getLightBlock() == 0;
         float $$31;
         int $$32;
         if (!$$25 && !$$21) {
            $$31 = $$10;
            $$32 = $$9;
         } else {
            $$7.setWithOffset($$5, $$6.corners[0]).move($$6.corners[2]);
            BlockState $$28 = $$0.getBlockState($$7);
            $$31 = this.cache.getShadeBrightness($$28, $$0, $$7);
            $$32 = this.cache.getLightColor($$28, $$0, $$7);
         }

         float $$36;
         int $$37;
         if (!$$27 && !$$21) {
            $$36 = $$10;
            $$37 = $$9;
         } else {
            $$7.setWithOffset($$5, $$6.corners[0]).move($$6.corners[3]);
            BlockState $$33 = $$0.getBlockState($$7);
            $$36 = this.cache.getShadeBrightness($$33, $$0, $$7);
            $$37 = this.cache.getLightColor($$33, $$0, $$7);
         }

         float $$41;
         int $$42;
         if (!$$25 && !$$23) {
            $$41 = $$10;
            $$42 = $$9;
         } else {
            $$7.setWithOffset($$5, $$6.corners[1]).move($$6.corners[2]);
            BlockState $$38 = $$0.getBlockState($$7);
            $$41 = this.cache.getShadeBrightness($$38, $$0, $$7);
            $$42 = this.cache.getLightColor($$38, $$0, $$7);
         }

         float $$46;
         int $$47;
         if (!$$27 && !$$23) {
            $$46 = $$10;
            $$47 = $$9;
         } else {
            $$7.setWithOffset($$5, $$6.corners[1]).move($$6.corners[3]);
            BlockState $$43 = $$0.getBlockState($$7);
            $$46 = this.cache.getShadeBrightness($$43, $$0, $$7);
            $$47 = this.cache.getLightColor($$43, $$0, $$7);
         }

         int $$48 = this.cache.getLightColor($$1, $$0, $$2);
         $$7.setWithOffset($$2, $$3);
         BlockState $$49 = $$0.getBlockState($$7);
         if (this.faceCubic || !$$49.isSolidRender()) {
            $$48 = this.cache.getLightColor($$49, $$0, $$7);
         }

         float $$50 = this.faceCubic
            ? this.cache.getShadeBrightness($$0.getBlockState($$5), $$0, $$5)
            : this.cache.getShadeBrightness($$0.getBlockState($$2), $$0, $$2);
         ModelBlockRenderer.AmbientVertexRemap $$51 = ModelBlockRenderer.AmbientVertexRemap.fromFacing($$3);
         if (this.facePartial && $$6.doNonCubicWeight) {
            float $$56 = ($$19 + $$10 + $$36 + $$50) * 0.25F;
            float $$57 = ($$16 + $$10 + $$31 + $$50) * 0.25F;
            float $$58 = ($$16 + $$13 + $$41 + $$50) * 0.25F;
            float $$59 = ($$19 + $$13 + $$46 + $$50) * 0.25F;
            float $$60 = this.faceShape[$$6.vert0Weights[0].index] * this.faceShape[$$6.vert0Weights[1].index];
            float $$61 = this.faceShape[$$6.vert0Weights[2].index] * this.faceShape[$$6.vert0Weights[3].index];
            float $$62 = this.faceShape[$$6.vert0Weights[4].index] * this.faceShape[$$6.vert0Weights[5].index];
            float $$63 = this.faceShape[$$6.vert0Weights[6].index] * this.faceShape[$$6.vert0Weights[7].index];
            float $$64 = this.faceShape[$$6.vert1Weights[0].index] * this.faceShape[$$6.vert1Weights[1].index];
            float $$65 = this.faceShape[$$6.vert1Weights[2].index] * this.faceShape[$$6.vert1Weights[3].index];
            float $$66 = this.faceShape[$$6.vert1Weights[4].index] * this.faceShape[$$6.vert1Weights[5].index];
            float $$67 = this.faceShape[$$6.vert1Weights[6].index] * this.faceShape[$$6.vert1Weights[7].index];
            float $$68 = this.faceShape[$$6.vert2Weights[0].index] * this.faceShape[$$6.vert2Weights[1].index];
            float $$69 = this.faceShape[$$6.vert2Weights[2].index] * this.faceShape[$$6.vert2Weights[3].index];
            float $$70 = this.faceShape[$$6.vert2Weights[4].index] * this.faceShape[$$6.vert2Weights[5].index];
            float $$71 = this.faceShape[$$6.vert2Weights[6].index] * this.faceShape[$$6.vert2Weights[7].index];
            float $$72 = this.faceShape[$$6.vert3Weights[0].index] * this.faceShape[$$6.vert3Weights[1].index];
            float $$73 = this.faceShape[$$6.vert3Weights[2].index] * this.faceShape[$$6.vert3Weights[3].index];
            float $$74 = this.faceShape[$$6.vert3Weights[4].index] * this.faceShape[$$6.vert3Weights[5].index];
            float $$75 = this.faceShape[$$6.vert3Weights[6].index] * this.faceShape[$$6.vert3Weights[7].index];
            this.brightness[$$51.vert0] = Math.clamp($$56 * $$60 + $$57 * $$61 + $$58 * $$62 + $$59 * $$63, 0.0F, 1.0F);
            this.brightness[$$51.vert1] = Math.clamp($$56 * $$64 + $$57 * $$65 + $$58 * $$66 + $$59 * $$67, 0.0F, 1.0F);
            this.brightness[$$51.vert2] = Math.clamp($$56 * $$68 + $$57 * $$69 + $$58 * $$70 + $$59 * $$71, 0.0F, 1.0F);
            this.brightness[$$51.vert3] = Math.clamp($$56 * $$72 + $$57 * $$73 + $$58 * $$74 + $$59 * $$75, 0.0F, 1.0F);
            int $$76 = blend($$18, $$9, $$37, $$48);
            int $$77 = blend($$15, $$9, $$32, $$48);
            int $$78 = blend($$15, $$12, $$42, $$48);
            int $$79 = blend($$18, $$12, $$47, $$48);
            this.lightmap[$$51.vert0] = blend($$76, $$77, $$78, $$79, $$60, $$61, $$62, $$63);
            this.lightmap[$$51.vert1] = blend($$76, $$77, $$78, $$79, $$64, $$65, $$66, $$67);
            this.lightmap[$$51.vert2] = blend($$76, $$77, $$78, $$79, $$68, $$69, $$70, $$71);
            this.lightmap[$$51.vert3] = blend($$76, $$77, $$78, $$79, $$72, $$73, $$74, $$75);
         } else {
            float $$52 = ($$19 + $$10 + $$36 + $$50) * 0.25F;
            float $$53 = ($$16 + $$10 + $$31 + $$50) * 0.25F;
            float $$54 = ($$16 + $$13 + $$41 + $$50) * 0.25F;
            float $$55 = ($$19 + $$13 + $$46 + $$50) * 0.25F;
            this.lightmap[$$51.vert0] = blend($$18, $$9, $$37, $$48);
            this.lightmap[$$51.vert1] = blend($$15, $$9, $$32, $$48);
            this.lightmap[$$51.vert2] = blend($$15, $$12, $$42, $$48);
            this.lightmap[$$51.vert3] = blend($$18, $$12, $$47, $$48);
            this.brightness[$$51.vert0] = $$52;
            this.brightness[$$51.vert1] = $$53;
            this.brightness[$$51.vert2] = $$54;
            this.brightness[$$51.vert3] = $$55;
         }

         float $$80 = $$0.getShade($$3, $$4);

         for(int $$81 = 0; $$81 < this.brightness.length; ++$$81) {
            this.brightness[$$81] *= $$80;
         }
      }

      private static int blend(int $$0, int $$1, int $$2, int $$3) {
         if ($$0 == 0) {
            $$0 = $$3;
         }

         if ($$1 == 0) {
            $$1 = $$3;
         }

         if ($$2 == 0) {
            $$2 = $$3;
         }

         return $$0 + $$1 + $$2 + $$3 >> 2 & 16711935;
      }

      private static int blend(int $$0, int $$1, int $$2, int $$3, float $$4, float $$5, float $$6, float $$7) {
         int $$8 = (int)((float)($$0 >> 16 & 0xFF) * $$4 + (float)($$1 >> 16 & 0xFF) * $$5 + (float)($$2 >> 16 & 0xFF) * $$6 + (float)($$3 >> 16 & 0xFF) * $$7)
            & 0xFF;
         int $$9 = (int)((float)($$0 & 0xFF) * $$4 + (float)($$1 & 0xFF) * $$5 + (float)($$2 & 0xFF) * $$6 + (float)($$3 & 0xFF) * $$7) & 0xFF;
         return $$8 << 16 | $$9;
      }
   }

   static enum AmbientVertexRemap {
      DOWN(0, 1, 2, 3),
      UP(2, 3, 0, 1),
      NORTH(3, 0, 1, 2),
      SOUTH(0, 1, 2, 3),
      WEST(3, 0, 1, 2),
      EAST(1, 2, 3, 0);

      final int vert0;
      final int vert1;
      final int vert2;
      final int vert3;
      private static final ModelBlockRenderer.AmbientVertexRemap[] BY_FACING = Util.make(new ModelBlockRenderer.AmbientVertexRemap[6], $$0 -> {
         $$0[Direction.DOWN.get3DDataValue()] = DOWN;
         $$0[Direction.UP.get3DDataValue()] = UP;
         $$0[Direction.NORTH.get3DDataValue()] = NORTH;
         $$0[Direction.SOUTH.get3DDataValue()] = SOUTH;
         $$0[Direction.WEST.get3DDataValue()] = WEST;
         $$0[Direction.EAST.get3DDataValue()] = EAST;
      });

      private AmbientVertexRemap(final int param3, final int param4, final int param5, final int param6) {
         this.vert0 = $$0;
         this.vert1 = $$1;
         this.vert2 = $$2;
         this.vert3 = $$3;
      }

      public static ModelBlockRenderer.AmbientVertexRemap fromFacing(Direction $$0) {
         return BY_FACING[$$0.get3DDataValue()];
      }
   }

   static class Cache {
      private boolean enabled;
      private final Long2IntLinkedOpenHashMap colorCache = Util.make(() -> {
         Long2IntLinkedOpenHashMap $$0 = new Long2IntLinkedOpenHashMap(100, 0.25F) {
            @Override
            protected void rehash(int $$0) {
            }
         };
         $$0.defaultReturnValue(Integer.MAX_VALUE);
         return $$0;
      });
      private final Long2FloatLinkedOpenHashMap brightnessCache = Util.make(() -> {
         Long2FloatLinkedOpenHashMap $$0 = new Long2FloatLinkedOpenHashMap(100, 0.25F) {
            @Override
            protected void rehash(int $$0) {
            }
         };
         $$0.defaultReturnValue(Float.NaN);
         return $$0;
      });
      private final LevelRenderer.BrightnessGetter cachedBrightnessGetter = ($$0, $$1) -> {
         long $$2 = $$1.asLong();
         int $$3 = this.colorCache.get($$2);
         if ($$3 != Integer.MAX_VALUE) {
            return $$3;
         } else {
            int $$4 = LevelRenderer.BrightnessGetter.DEFAULT.packedBrightness($$0, $$1);
            if (this.colorCache.size() == 100) {
               this.colorCache.removeFirstInt();
            }

            this.colorCache.put($$2, $$4);
            return $$4;
         }
      };

      private Cache() {
      }

      public void enable() {
         this.enabled = true;
      }

      public void disable() {
         this.enabled = false;
         this.colorCache.clear();
         this.brightnessCache.clear();
      }

      public int getLightColor(BlockState $$0, BlockAndTintGetter $$1, BlockPos $$2) {
         return LevelRenderer.getLightColor(this.enabled ? this.cachedBrightnessGetter : LevelRenderer.BrightnessGetter.DEFAULT, $$1, $$0, $$2);
      }

      public float getShadeBrightness(BlockState $$0, BlockAndTintGetter $$1, BlockPos $$2) {
         long $$3 = $$2.asLong();
         if (this.enabled) {
            float $$4 = this.brightnessCache.get($$3);
            if (!Float.isNaN($$4)) {
               return $$4;
            }
         }

         float $$5 = $$0.getShadeBrightness($$1, $$2);
         if (this.enabled) {
            if (this.brightnessCache.size() == 100) {
               this.brightnessCache.removeFirstFloat();
            }

            this.brightnessCache.put($$3, $$5);
         }

         return $$5;
      }
   }

   static class CommonRenderStorage {
      public final BlockPos.MutableBlockPos scratchPos = new BlockPos.MutableBlockPos();
      public boolean faceCubic;
      public boolean facePartial;
      public final float[] brightness = new float[4];
      public final int[] lightmap = new int[4];
      public int tintCacheIndex = -1;
      public int tintCacheValue;
      public final ModelBlockRenderer.Cache cache = (ModelBlockRenderer.Cache)ModelBlockRenderer.CACHE.get();
   }

   protected static enum SizeInfo {
      DOWN(0),
      UP(1),
      NORTH(2),
      SOUTH(3),
      WEST(4),
      EAST(5),
      FLIP_DOWN(6),
      FLIP_UP(7),
      FLIP_NORTH(8),
      FLIP_SOUTH(9),
      FLIP_WEST(10),
      FLIP_EAST(11);

      public static final int COUNT = values().length;
      final int index;

      private SizeInfo(final int param3) {
         this.index = $$0;
      }
   }
}
