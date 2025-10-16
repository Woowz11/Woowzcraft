package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityWithBoundingBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.joml.Matrix4f;

public class BlockEntityWithBoundingBoxRenderer<T extends BlockEntity & BoundingBoxRenderable>
   implements BlockEntityRenderer<T, BlockEntityWithBoundingBoxRenderState> {
   public BlockEntityWithBoundingBoxRenderState createRenderState() {
      return new BlockEntityWithBoundingBoxRenderState();
   }

   public void extractRenderState(T $$0, BlockEntityWithBoundingBoxRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      extract($$0, $$1);
   }

   public static <T extends BlockEntity & BoundingBoxRenderable> void extract(T $$0, BlockEntityWithBoundingBoxRenderState $$1) {
      LocalPlayer $$2 = Minecraft.getInstance().player;
      $$1.isVisible = $$2.canUseGameMasterBlocks() || $$2.isSpectator();
      $$1.box = $$0.getRenderableBox();
      $$1.mode = $$0.renderMode();
      BlockPos $$3 = $$1.box.localPos();
      Vec3i $$4 = $$1.box.size();
      BlockPos $$5 = $$1.blockPos;
      BlockPos $$6 = $$5.offset($$3);
      if ($$1.isVisible && $$0.getLevel() != null && $$1.mode == BoundingBoxRenderable.Mode.BOX_AND_INVISIBLE_BLOCKS) {
         $$1.invisibleBlocks = new BlockEntityWithBoundingBoxRenderState.InvisibleBlockType[$$4.getX() * $$4.getY() * $$4.getZ()];

         for(int $$7 = 0; $$7 < $$4.getX(); ++$$7) {
            for(int $$8 = 0; $$8 < $$4.getY(); ++$$8) {
               for(int $$9 = 0; $$9 < $$4.getZ(); ++$$9) {
                  int $$10 = $$9 * $$4.getX() * $$4.getY() + $$8 * $$4.getX() + $$7;
                  BlockState $$11 = $$0.getLevel().getBlockState($$6.offset($$7, $$8, $$9));
                  if ($$11.isAir()) {
                     $$1.invisibleBlocks[$$10] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR;
                  } else if ($$11.is(Blocks.STRUCTURE_VOID)) {
                     $$1.invisibleBlocks[$$10] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.STRUCUTRE_VOID;
                  } else if ($$11.is(Blocks.BARRIER)) {
                     $$1.invisibleBlocks[$$10] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.BARRIER;
                  } else if ($$11.is(Blocks.LIGHT)) {
                     $$1.invisibleBlocks[$$10] = BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.LIGHT;
                  }
               }
            }
         }
      } else {
         $$1.invisibleBlocks = null;
      }

      if ($$1.isVisible) {
      }

      $$1.structureVoids = null;
   }

   public void submit(BlockEntityWithBoundingBoxRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.isVisible) {
         BoundingBoxRenderable.Mode $$4 = $$0.mode;
         if ($$4 != BoundingBoxRenderable.Mode.NONE) {
            BoundingBoxRenderable.RenderableBox $$5 = $$0.box;
            BlockPos $$6 = $$5.localPos();
            Vec3i $$7 = $$5.size();
            if ($$7.getX() >= 1 && $$7.getY() >= 1 && $$7.getZ() >= 1) {
               float $$8 = 1.0F;
               float $$9 = 0.9F;
               float $$10 = 0.5F;
               BlockPos $$11 = $$6.offset($$7);
               $$2.submitCustomGeometry(
                  $$1,
                  RenderType.lines(),
                  ($$2x, $$3x) -> ShapeRenderer.renderLineBox(
                        $$2x,
                        $$3x,
                        (double)$$6.getX(),
                        (double)$$6.getY(),
                        (double)$$6.getZ(),
                        (double)$$11.getX(),
                        (double)$$11.getY(),
                        (double)$$11.getZ(),
                        0.9F,
                        0.9F,
                        0.9F,
                        1.0F,
                        0.5F,
                        0.5F,
                        0.5F
                     )
               );
               this.submitInvisibleBlocks($$0, $$6, $$7, $$2, $$1);
            }
         }
      }
   }

   private void submitInvisibleBlocks(BlockEntityWithBoundingBoxRenderState $$0, BlockPos $$1, Vec3i $$2, SubmitNodeCollector $$3, PoseStack $$4) {
      if ($$0.invisibleBlocks != null) {
         BlockPos $$5 = $$0.blockPos;
         BlockPos $$6 = $$5.offset($$1);
         $$3.submitCustomGeometry($$4, RenderType.lines(), ($$4x, $$5x) -> {
            for(int $$6xx = 0; $$6xx < $$2.getX(); ++$$6xx) {
               for(int $$7 = 0; $$7 < $$2.getY(); ++$$7) {
                  for(int $$8 = 0; $$8 < $$2.getZ(); ++$$8) {
                     int $$9 = $$8 * $$2.getX() * $$2.getY() + $$7 * $$2.getX() + $$6xx;
                     BlockEntityWithBoundingBoxRenderState.InvisibleBlockType $$10 = $$0.invisibleBlocks[$$9];
                     if ($$10 != null) {
                        float $$11 = $$10 == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR ? 0.05F : 0.0F;
                        double $$12 = (double)((float)($$6.getX() + $$6xx - $$5.getX()) + 0.45F - $$11);
                        double $$13 = (double)((float)($$6.getY() + $$7 - $$5.getY()) + 0.45F - $$11);
                        double $$14 = (double)((float)($$6.getZ() + $$8 - $$5.getZ()) + 0.45F - $$11);
                        double $$15 = (double)((float)($$6.getX() + $$6xx - $$5.getX()) + 0.55F + $$11);
                        double $$16 = (double)((float)($$6.getY() + $$7 - $$5.getY()) + 0.55F + $$11);
                        double $$17 = (double)((float)($$6.getZ() + $$8 - $$5.getZ()) + 0.55F + $$11);
                        if ($$10 == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.AIR) {
                           ShapeRenderer.renderLineBox($$4x, $$5x, $$12, $$13, $$14, $$15, $$16, $$17, 0.5F, 0.5F, 1.0F, 1.0F, 0.5F, 0.5F, 1.0F);
                        } else if ($$10 == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.STRUCUTRE_VOID) {
                           ShapeRenderer.renderLineBox($$4x, $$5x, $$12, $$13, $$14, $$15, $$16, $$17, 1.0F, 0.75F, 0.75F, 1.0F, 1.0F, 0.75F, 0.75F);
                        } else if ($$10 == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.BARRIER) {
                           ShapeRenderer.renderLineBox($$4x, $$5x, $$12, $$13, $$14, $$15, $$16, $$17, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F);
                        } else if ($$10 == BlockEntityWithBoundingBoxRenderState.InvisibleBlockType.LIGHT) {
                           ShapeRenderer.renderLineBox($$4x, $$5x, $$12, $$13, $$14, $$15, $$16, $$17, 1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F);
                        }
                     }
                  }
               }
            }
         });
      }
   }

   private void renderStructureVoids(BlockEntityWithBoundingBoxRenderState $$0, BlockPos $$1, Vec3i $$2, VertexConsumer $$3, Matrix4f $$4) {
      if ($$0.structureVoids != null) {
         BlockPos $$5 = $$0.blockPos;
         DiscreteVoxelShape $$6 = new BitSetDiscreteVoxelShape($$2.getX(), $$2.getY(), $$2.getZ());

         for(int $$7 = 0; $$7 < $$2.getX(); ++$$7) {
            for(int $$8 = 0; $$8 < $$2.getY(); ++$$8) {
               for(int $$9 = 0; $$9 < $$2.getZ(); ++$$9) {
                  int $$10 = $$9 * $$2.getX() * $$2.getY() + $$8 * $$2.getX() + $$7;
                  if ($$0.structureVoids[$$10]) {
                     $$6.fill($$7, $$8, $$9);
                  }
               }
            }
         }

         $$6.forAllFaces(($$4x, $$5x, $$6x, $$7x) -> {
            float $$8xx = 0.48F;
            float $$9xx = (float)($$5x + $$1.getX() - $$5.getX()) + 0.5F - 0.48F;
            float $$10xx = (float)($$6x + $$1.getY() - $$5.getY()) + 0.5F - 0.48F;
            float $$11 = (float)($$7x + $$1.getZ() - $$5.getZ()) + 0.5F - 0.48F;
            float $$12 = (float)($$5x + $$1.getX() - $$5.getX()) + 0.5F + 0.48F;
            float $$13 = (float)($$6x + $$1.getY() - $$5.getY()) + 0.5F + 0.48F;
            float $$14 = (float)($$7x + $$1.getZ() - $$5.getZ()) + 0.5F + 0.48F;
            ShapeRenderer.renderFace($$4, $$3, $$4x, $$9xx, $$10xx, $$11, $$12, $$13, $$14, 0.75F, 0.75F, 1.0F, 0.2F);
         });
      }
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return true;
   }

   @Override
   public int getViewDistance() {
      return 96;
   }
}
