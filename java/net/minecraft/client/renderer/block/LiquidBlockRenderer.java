package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LiquidBlockRenderer {
   private static final float MAX_FLUID_HEIGHT = 0.8888889F;
   private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
   private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
   private TextureAtlasSprite waterOverlay;

   protected void setupSprites(BlockModelShaper $$0, MaterialSet $$1) {
      this.lavaIcons[0] = $$0.getBlockModel(Blocks.LAVA.defaultBlockState()).particleIcon();
      this.lavaIcons[1] = $$1.get(ModelBakery.LAVA_FLOW);
      this.waterIcons[0] = $$0.getBlockModel(Blocks.WATER.defaultBlockState()).particleIcon();
      this.waterIcons[1] = $$1.get(ModelBakery.WATER_FLOW);
      this.waterOverlay = $$1.get(ModelBakery.WATER_OVERLAY);
   }

   private static boolean isNeighborSameFluid(FluidState $$0, FluidState $$1) {
      return $$1.getType().isSame($$0.getType());
   }

   private static boolean isFaceOccludedByState(Direction $$0, float $$1, BlockState $$2) {
      VoxelShape $$3 = $$2.getFaceOcclusionShape($$0.getOpposite());
      if ($$3 == Shapes.empty()) {
         return false;
      } else if ($$3 == Shapes.block()) {
         boolean $$4 = $$1 == 1.0F;
         return $$0 != Direction.UP || $$4;
      } else {
         VoxelShape $$5 = Shapes.box(0.0, 0.0, 0.0, 1.0, (double)$$1, 1.0);
         return Shapes.blockOccludes($$5, $$3, $$0);
      }
   }

   private static boolean isFaceOccludedByNeighbor(Direction $$0, float $$1, BlockState $$2) {
      return isFaceOccludedByState($$0, $$1, $$2);
   }

   private static boolean isFaceOccludedBySelf(BlockState $$0, Direction $$1) {
      return isFaceOccludedByState($$1.getOpposite(), 1.0F, $$0);
   }

   public static boolean shouldRenderFace(FluidState $$0, BlockState $$1, Direction $$2, FluidState $$3) {
      return !isFaceOccludedBySelf($$1, $$2) && !isNeighborSameFluid($$0, $$3);
   }

   public void tesselate(BlockAndTintGetter $$0, BlockPos $$1, VertexConsumer $$2, BlockState $$3, FluidState $$4) {
      boolean $$5 = $$4.is(FluidTags.LAVA);
      TextureAtlasSprite[] $$6 = $$5 ? this.lavaIcons : this.waterIcons;
      int $$7 = $$5 ? 16777215 : BiomeColors.getAverageWaterColor($$0, $$1);
      float $$8 = (float)($$7 >> 16 & 0xFF) / 255.0F;
      float $$9 = (float)($$7 >> 8 & 0xFF) / 255.0F;
      float $$10 = (float)($$7 & 0xFF) / 255.0F;
      BlockState $$11 = $$0.getBlockState($$1.relative(Direction.DOWN));
      FluidState $$12 = $$11.getFluidState();
      BlockState $$13 = $$0.getBlockState($$1.relative(Direction.UP));
      FluidState $$14 = $$13.getFluidState();
      BlockState $$15 = $$0.getBlockState($$1.relative(Direction.NORTH));
      FluidState $$16 = $$15.getFluidState();
      BlockState $$17 = $$0.getBlockState($$1.relative(Direction.SOUTH));
      FluidState $$18 = $$17.getFluidState();
      BlockState $$19 = $$0.getBlockState($$1.relative(Direction.WEST));
      FluidState $$20 = $$19.getFluidState();
      BlockState $$21 = $$0.getBlockState($$1.relative(Direction.EAST));
      FluidState $$22 = $$21.getFluidState();
      boolean $$23 = !isNeighborSameFluid($$4, $$14);
      boolean $$24 = shouldRenderFace($$4, $$3, Direction.DOWN, $$12) && !isFaceOccludedByNeighbor(Direction.DOWN, 0.8888889F, $$11);
      boolean $$25 = shouldRenderFace($$4, $$3, Direction.NORTH, $$16);
      boolean $$26 = shouldRenderFace($$4, $$3, Direction.SOUTH, $$18);
      boolean $$27 = shouldRenderFace($$4, $$3, Direction.WEST, $$20);
      boolean $$28 = shouldRenderFace($$4, $$3, Direction.EAST, $$22);
      if ($$23 || $$24 || $$28 || $$27 || $$25 || $$26) {
         float $$29 = $$0.getShade(Direction.DOWN, true);
         float $$30 = $$0.getShade(Direction.UP, true);
         float $$31 = $$0.getShade(Direction.NORTH, true);
         float $$32 = $$0.getShade(Direction.WEST, true);
         Fluid $$33 = $$4.getType();
         float $$34 = this.getHeight($$0, $$33, $$1, $$3, $$4);
         float $$35;
         float $$36;
         float $$37;
         float $$38;
         if ($$34 >= 1.0F) {
            $$35 = 1.0F;
            $$36 = 1.0F;
            $$37 = 1.0F;
            $$38 = 1.0F;
         } else {
            float $$39 = this.getHeight($$0, $$33, $$1.north(), $$15, $$16);
            float $$40 = this.getHeight($$0, $$33, $$1.south(), $$17, $$18);
            float $$41 = this.getHeight($$0, $$33, $$1.east(), $$21, $$22);
            float $$42 = this.getHeight($$0, $$33, $$1.west(), $$19, $$20);
            $$35 = this.calculateAverageHeight($$0, $$33, $$34, $$39, $$41, $$1.relative(Direction.NORTH).relative(Direction.EAST));
            $$36 = this.calculateAverageHeight($$0, $$33, $$34, $$39, $$42, $$1.relative(Direction.NORTH).relative(Direction.WEST));
            $$37 = this.calculateAverageHeight($$0, $$33, $$34, $$40, $$41, $$1.relative(Direction.SOUTH).relative(Direction.EAST));
            $$38 = this.calculateAverageHeight($$0, $$33, $$34, $$40, $$42, $$1.relative(Direction.SOUTH).relative(Direction.WEST));
         }

         float $$47 = (float)($$1.getX() & 15);
         float $$48 = (float)($$1.getY() & 15);
         float $$49 = (float)($$1.getZ() & 15);
         float $$50 = 0.001F;
         float $$51 = $$24 ? 0.001F : 0.0F;
         if ($$23 && !isFaceOccludedByNeighbor(Direction.UP, Math.min(Math.min($$36, $$38), Math.min($$37, $$35)), $$13)) {
            $$36 -= 0.001F;
            $$38 -= 0.001F;
            $$37 -= 0.001F;
            $$35 -= 0.001F;
            Vec3 $$52 = $$4.getFlow($$0, $$1);
            float $$54;
            float $$56;
            float $$58;
            float $$60;
            float $$55;
            float $$57;
            float $$59;
            float $$61;
            if ($$52.x == 0.0 && $$52.z == 0.0) {
               TextureAtlasSprite $$53 = $$6[0];
               $$54 = $$53.getU(0.0F);
               $$55 = $$53.getV(0.0F);
               $$56 = $$54;
               $$57 = $$53.getV(1.0F);
               $$58 = $$53.getU(1.0F);
               $$59 = $$57;
               $$60 = $$58;
               $$61 = $$55;
            } else {
               TextureAtlasSprite $$62 = $$6[1];
               float $$63 = (float)Mth.atan2($$52.z, $$52.x) - (float) (Math.PI / 2);
               float $$64 = Mth.sin($$63) * 0.25F;
               float $$65 = Mth.cos($$63) * 0.25F;
               float $$66 = 0.5F;
               $$54 = $$62.getU(0.5F + (-$$65 - $$64));
               $$55 = $$62.getV(0.5F + -$$65 + $$64);
               $$56 = $$62.getU(0.5F + -$$65 + $$64);
               $$57 = $$62.getV(0.5F + $$65 + $$64);
               $$58 = $$62.getU(0.5F + $$65 + $$64);
               $$59 = $$62.getV(0.5F + ($$65 - $$64));
               $$60 = $$62.getU(0.5F + ($$65 - $$64));
               $$61 = $$62.getV(0.5F + (-$$65 - $$64));
            }

            float $$75 = ($$54 + $$56 + $$58 + $$60) / 4.0F;
            float $$76 = ($$55 + $$57 + $$59 + $$61) / 4.0F;
            float $$77 = $$6[0].uvShrinkRatio();
            $$54 = Mth.lerp($$77, $$54, $$75);
            $$56 = Mth.lerp($$77, $$56, $$75);
            $$58 = Mth.lerp($$77, $$58, $$75);
            $$60 = Mth.lerp($$77, $$60, $$75);
            $$55 = Mth.lerp($$77, $$55, $$76);
            $$57 = Mth.lerp($$77, $$57, $$76);
            $$59 = Mth.lerp($$77, $$59, $$76);
            $$61 = Mth.lerp($$77, $$61, $$76);
            int $$78 = this.getLightColor($$0, $$1);
            float $$79 = $$30 * $$8;
            float $$80 = $$30 * $$9;
            float $$81 = $$30 * $$10;
            this.vertex($$2, $$47 + 0.0F, $$48 + $$36, $$49 + 0.0F, $$79, $$80, $$81, $$54, $$55, $$78);
            this.vertex($$2, $$47 + 0.0F, $$48 + $$38, $$49 + 1.0F, $$79, $$80, $$81, $$56, $$57, $$78);
            this.vertex($$2, $$47 + 1.0F, $$48 + $$37, $$49 + 1.0F, $$79, $$80, $$81, $$58, $$59, $$78);
            this.vertex($$2, $$47 + 1.0F, $$48 + $$35, $$49 + 0.0F, $$79, $$80, $$81, $$60, $$61, $$78);
            if ($$4.shouldRenderBackwardUpFace($$0, $$1.above())) {
               this.vertex($$2, $$47 + 0.0F, $$48 + $$36, $$49 + 0.0F, $$79, $$80, $$81, $$54, $$55, $$78);
               this.vertex($$2, $$47 + 1.0F, $$48 + $$35, $$49 + 0.0F, $$79, $$80, $$81, $$60, $$61, $$78);
               this.vertex($$2, $$47 + 1.0F, $$48 + $$37, $$49 + 1.0F, $$79, $$80, $$81, $$58, $$59, $$78);
               this.vertex($$2, $$47 + 0.0F, $$48 + $$38, $$49 + 1.0F, $$79, $$80, $$81, $$56, $$57, $$78);
            }
         }

         if ($$24) {
            float $$82 = $$6[0].getU0();
            float $$83 = $$6[0].getU1();
            float $$84 = $$6[0].getV0();
            float $$85 = $$6[0].getV1();
            int $$86 = this.getLightColor($$0, $$1.below());
            float $$87 = $$29 * $$8;
            float $$88 = $$29 * $$9;
            float $$89 = $$29 * $$10;
            this.vertex($$2, $$47, $$48 + $$51, $$49 + 1.0F, $$87, $$88, $$89, $$82, $$85, $$86);
            this.vertex($$2, $$47, $$48 + $$51, $$49, $$87, $$88, $$89, $$82, $$84, $$86);
            this.vertex($$2, $$47 + 1.0F, $$48 + $$51, $$49, $$87, $$88, $$89, $$83, $$84, $$86);
            this.vertex($$2, $$47 + 1.0F, $$48 + $$51, $$49 + 1.0F, $$87, $$88, $$89, $$83, $$85, $$86);
         }

         int $$90 = this.getLightColor($$0, $$1);

         for(Direction $$91 : Direction.Plane.HORIZONTAL) {
            float $$92;
            float $$93;
            float $$94;
            float $$96;
            float $$95;
            float $$97;
            boolean $$98;
            switch($$91) {
               case NORTH:
                  $$92 = $$36;
                  $$93 = $$35;
                  $$94 = $$47;
                  $$95 = $$47 + 1.0F;
                  $$96 = $$49 + 0.001F;
                  $$97 = $$49 + 0.001F;
                  $$98 = $$25;
                  break;
               case SOUTH:
                  $$92 = $$37;
                  $$93 = $$38;
                  $$94 = $$47 + 1.0F;
                  $$95 = $$47;
                  $$96 = $$49 + 1.0F - 0.001F;
                  $$97 = $$49 + 1.0F - 0.001F;
                  $$98 = $$26;
                  break;
               case WEST:
                  $$92 = $$38;
                  $$93 = $$36;
                  $$94 = $$47 + 0.001F;
                  $$95 = $$47 + 0.001F;
                  $$96 = $$49 + 1.0F;
                  $$97 = $$49;
                  $$98 = $$27;
                  break;
               default:
                  $$92 = $$35;
                  $$93 = $$37;
                  $$94 = $$47 + 1.0F - 0.001F;
                  $$95 = $$47 + 1.0F - 0.001F;
                  $$96 = $$49;
                  $$97 = $$49 + 1.0F;
                  $$98 = $$28;
            }

            if ($$98 && !isFaceOccludedByNeighbor($$91, Math.max($$92, $$93), $$0.getBlockState($$1.relative($$91)))) {
               BlockPos $$120 = $$1.relative($$91);
               TextureAtlasSprite $$121 = $$6[1];
               if (!$$5) {
                  Block $$122 = $$0.getBlockState($$120).getBlock();
                  if ($$122 instanceof HalfTransparentBlock || $$122 instanceof LeavesBlock) {
                     $$121 = this.waterOverlay;
                  }
               }

               float $$123 = $$121.getU(0.0F);
               float $$124 = $$121.getU(0.5F);
               float $$125 = $$121.getV((1.0F - $$92) * 0.5F);
               float $$126 = $$121.getV((1.0F - $$93) * 0.5F);
               float $$127 = $$121.getV(0.5F);
               float $$128 = $$91.getAxis() == Direction.Axis.Z ? $$31 : $$32;
               float $$129 = $$30 * $$128 * $$8;
               float $$130 = $$30 * $$128 * $$9;
               float $$131 = $$30 * $$128 * $$10;
               this.vertex($$2, $$94, $$48 + $$92, $$96, $$129, $$130, $$131, $$123, $$125, $$90);
               this.vertex($$2, $$95, $$48 + $$93, $$97, $$129, $$130, $$131, $$124, $$126, $$90);
               this.vertex($$2, $$95, $$48 + $$51, $$97, $$129, $$130, $$131, $$124, $$127, $$90);
               this.vertex($$2, $$94, $$48 + $$51, $$96, $$129, $$130, $$131, $$123, $$127, $$90);
               if ($$121 != this.waterOverlay) {
                  this.vertex($$2, $$94, $$48 + $$51, $$96, $$129, $$130, $$131, $$123, $$127, $$90);
                  this.vertex($$2, $$95, $$48 + $$51, $$97, $$129, $$130, $$131, $$124, $$127, $$90);
                  this.vertex($$2, $$95, $$48 + $$93, $$97, $$129, $$130, $$131, $$124, $$126, $$90);
                  this.vertex($$2, $$94, $$48 + $$92, $$96, $$129, $$130, $$131, $$123, $$125, $$90);
               }
            }
         }
      }
   }

   private float calculateAverageHeight(BlockAndTintGetter $$0, Fluid $$1, float $$2, float $$3, float $$4, BlockPos $$5) {
      if (!($$4 >= 1.0F) && !($$3 >= 1.0F)) {
         float[] $$6 = new float[2];
         if ($$4 > 0.0F || $$3 > 0.0F) {
            float $$7 = this.getHeight($$0, $$1, $$5);
            if ($$7 >= 1.0F) {
               return 1.0F;
            }

            this.addWeightedHeight($$6, $$7);
         }

         this.addWeightedHeight($$6, $$2);
         this.addWeightedHeight($$6, $$4);
         this.addWeightedHeight($$6, $$3);
         return $$6[0] / $$6[1];
      } else {
         return 1.0F;
      }
   }

   private void addWeightedHeight(float[] $$0, float $$1) {
      if ($$1 >= 0.8F) {
         $$0[0] += $$1 * 10.0F;
         $$0[1] += 10.0F;
      } else if ($$1 >= 0.0F) {
         $$0[0] += $$1;
         $$0[1]++;
      }
   }

   private float getHeight(BlockAndTintGetter $$0, Fluid $$1, BlockPos $$2) {
      BlockState $$3 = $$0.getBlockState($$2);
      return this.getHeight($$0, $$1, $$2, $$3, $$3.getFluidState());
   }

   private float getHeight(BlockAndTintGetter $$0, Fluid $$1, BlockPos $$2, BlockState $$3, FluidState $$4) {
      if ($$1.isSame($$4.getType())) {
         BlockState $$5 = $$0.getBlockState($$2.above());
         return $$1.isSame($$5.getFluidState().getType()) ? 1.0F : $$4.getOwnHeight();
      } else {
         return !$$3.isSolid() ? 0.0F : -1.0F;
      }
   }

   private void vertex(VertexConsumer $$0, float $$1, float $$2, float $$3, float $$4, float $$5, float $$6, float $$7, float $$8, int $$9) {
      $$0.addVertex($$1, $$2, $$3).setColor($$4, $$5, $$6, 1.0F).setUv($$7, $$8).setLight($$9).setNormal(0.0F, 1.0F, 0.0F);
   }

   private int getLightColor(BlockAndTintGetter $$0, BlockPos $$1) {
      int $$2 = LevelRenderer.getLightColor($$0, $$1);
      int $$3 = LevelRenderer.getLightColor($$0, $$1.above());
      int $$4 = $$2 & 0xFF;
      int $$5 = $$3 & 0xFF;
      int $$6 = $$2 >> 16 & 0xFF;
      int $$7 = $$3 >> 16 & 0xFF;
      return ($$4 > $$5 ? $$4 : $$5) | ($$6 > $$7 ? $$6 : $$7) << 16;
   }
}
