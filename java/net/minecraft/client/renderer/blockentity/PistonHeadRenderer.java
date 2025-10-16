package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.PistonHeadRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.phys.Vec3;

public class PistonHeadRenderer implements BlockEntityRenderer<PistonMovingBlockEntity, PistonHeadRenderState> {
   public PistonHeadRenderState createRenderState() {
      return new PistonHeadRenderState();
   }

   public void extractRenderState(
      PistonMovingBlockEntity $$0, PistonHeadRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.xOffset = $$0.getXOff($$2);
      $$1.yOffset = $$0.getYOff($$2);
      $$1.zOffset = $$0.getZOff($$2);
      $$1.block = null;
      $$1.base = null;
      BlockState $$5 = $$0.getMovedState();
      Level $$6 = $$0.getLevel();
      if ($$6 != null && !$$5.isAir()) {
         BlockPos $$7 = $$0.getBlockPos().relative($$0.getMovementDirection().getOpposite());
         Holder<Biome> $$8 = $$6.getBiome($$7);
         if ($$5.is(Blocks.PISTON_HEAD) && $$0.getProgress($$2) <= 4.0F) {
            $$5 = $$5.setValue(PistonHeadBlock.SHORT, Boolean.valueOf($$0.getProgress($$2) <= 0.5F));
            $$1.block = createMovingBlock($$7, $$5, $$8, $$6);
         } else if ($$0.isSourcePiston() && !$$0.isExtending()) {
            PistonType $$9 = $$5.is(Blocks.STICKY_PISTON) ? PistonType.STICKY : PistonType.DEFAULT;
            BlockState $$10 = Blocks.PISTON_HEAD
               .defaultBlockState()
               .setValue(PistonHeadBlock.TYPE, $$9)
               .setValue(PistonHeadBlock.FACING, (Direction)$$5.getValue(PistonBaseBlock.FACING));
            $$10 = $$10.setValue(PistonHeadBlock.SHORT, Boolean.valueOf($$0.getProgress($$2) >= 0.5F));
            $$1.block = createMovingBlock($$7, $$10, $$8, $$6);
            BlockPos $$11 = $$7.relative($$0.getMovementDirection());
            $$5 = $$5.setValue(PistonBaseBlock.EXTENDED, Boolean.valueOf(true));
            $$1.base = createMovingBlock($$11, $$5, $$8, $$6);
         } else {
            $$1.block = createMovingBlock($$7, $$5, $$8, $$6);
         }
      }
   }

   public void submit(PistonHeadRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.block != null) {
         $$1.pushPose();
         $$1.translate($$0.xOffset, $$0.yOffset, $$0.zOffset);
         $$2.submitMovingBlock($$1, $$0.block);
         $$1.popPose();
         if ($$0.base != null) {
            $$2.submitMovingBlock($$1, $$0.base);
         }
      }
   }

   private static MovingBlockRenderState createMovingBlock(BlockPos $$0, BlockState $$1, Holder<Biome> $$2, Level $$3) {
      MovingBlockRenderState $$4 = new MovingBlockRenderState();
      $$4.randomSeedPos = $$0;
      $$4.blockPos = $$0;
      $$4.blockState = $$1;
      $$4.biome = $$2;
      $$4.level = $$3;
      return $$4;
   }

   @Override
   public int getViewDistance() {
      return 68;
   }
}
