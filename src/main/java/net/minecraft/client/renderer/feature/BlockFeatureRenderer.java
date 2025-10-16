package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class BlockFeatureRenderer {
   private final PoseStack poseStack = new PoseStack();

   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1, BlockRenderDispatcher $$2, OutlineBufferSource $$3) {
      for(SubmitNodeStorage.MovingBlockSubmit $$4 : $$0.getMovingBlockSubmits()) {
         MovingBlockRenderState $$5 = $$4.movingBlockRenderState();
         BlockState $$6 = $$5.blockState;
         List<BlockModelPart> $$7 = $$2.getBlockModel($$6).collectParts(RandomSource.create($$6.getSeed($$5.randomSeedPos)));
         PoseStack $$8 = new PoseStack();
         $$8.mulPose($$4.pose());
         $$2.getModelRenderer()
            .tesselateBlock(
               $$5, $$7, $$6, $$5.blockPos, $$8, $$1.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType($$6)), false, OverlayTexture.NO_OVERLAY
            );
      }

      for(SubmitNodeStorage.BlockSubmit $$9 : $$0.getBlockSubmits()) {
         this.poseStack.pushPose();
         this.poseStack.last().set($$9.pose());
         $$2.renderSingleBlock($$9.state(), this.poseStack, $$1, $$9.lightCoords(), $$9.overlayCoords());
         if ($$9.outlineColor() != 0) {
            $$3.setColor($$9.outlineColor());
            $$2.renderSingleBlock($$9.state(), this.poseStack, $$3, $$9.lightCoords(), $$9.overlayCoords());
         }

         this.poseStack.popPose();
      }

      for(SubmitNodeStorage.BlockModelSubmit $$10 : $$0.getBlockModelSubmits()) {
         ModelBlockRenderer.renderModel(
            $$10.pose(), $$1.getBuffer($$10.renderType()), $$10.model(), $$10.r(), $$10.g(), $$10.b(), $$10.lightCoords(), $$10.overlayCoords()
         );
         if ($$10.outlineColor() != 0) {
            $$3.setColor($$10.outlineColor());
            ModelBlockRenderer.renderModel(
               $$10.pose(), $$3.getBuffer($$10.renderType()), $$10.model(), $$10.r(), $$10.g(), $$10.b(), $$10.lightCoords(), $$10.overlayCoords()
            );
         }
      }
   }
}
