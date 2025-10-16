package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.FallingBlockRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class FallingBlockRenderer extends EntityRenderer<FallingBlockEntity, FallingBlockRenderState> {
   public FallingBlockRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.shadowRadius = 0.5F;
   }

   public boolean shouldRender(FallingBlockEntity $$0, Frustum $$1, double $$2, double $$3, double $$4) {
      if (!super.shouldRender($$0, $$1, $$2, $$3, $$4)) {
         return false;
      } else {
         return $$0.getBlockState() != $$0.level().getBlockState($$0.blockPosition());
      }
   }

   public void submit(FallingBlockRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      BlockState $$4 = $$0.movingBlockRenderState.blockState;
      if ($$4.getRenderShape() == RenderShape.MODEL) {
         $$1.pushPose();
         $$1.translate(-0.5, 0.0, -0.5);
         $$2.submitMovingBlock($$1, $$0.movingBlockRenderState);
         $$1.popPose();
         super.submit($$0, $$1, $$2, $$3);
      }
   }

   public FallingBlockRenderState createRenderState() {
      return new FallingBlockRenderState();
   }

   public void extractRenderState(FallingBlockEntity $$0, FallingBlockRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      BlockPos $$3 = BlockPos.containing($$0.getX(), $$0.getBoundingBox().maxY, $$0.getZ());
      $$1.movingBlockRenderState.randomSeedPos = $$0.getStartPos();
      $$1.movingBlockRenderState.blockPos = $$3;
      $$1.movingBlockRenderState.blockState = $$0.getBlockState();
      $$1.movingBlockRenderState.biome = $$0.level().getBiome($$3);
      $$1.movingBlockRenderState.level = $$0.level();
   }
}
