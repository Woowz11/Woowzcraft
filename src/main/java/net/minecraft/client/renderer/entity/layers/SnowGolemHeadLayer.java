package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.SnowGolemRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SnowGolemHeadLayer extends RenderLayer<SnowGolemRenderState, SnowGolemModel> {
   private final BlockRenderDispatcher blockRenderer;

   public SnowGolemHeadLayer(RenderLayerParent<SnowGolemRenderState, SnowGolemModel> $$0, BlockRenderDispatcher $$1) {
      super($$0);
      this.blockRenderer = $$1;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, SnowGolemRenderState $$3, float $$4, float $$5) {
      if ($$3.hasPumpkin) {
         if (!$$3.isInvisible || $$3.appearsGlowing()) {
            $$0.pushPose();
            this.getParentModel().getHead().translateAndRotate($$0);
            float $$6 = 0.625F;
            $$0.translate(0.0F, -0.34375F, 0.0F);
            $$0.mulPose(Axis.YP.rotationDegrees(180.0F));
            $$0.scale(0.625F, -0.625F, -0.625F);
            BlockState $$7 = Blocks.CARVED_PUMPKIN.defaultBlockState();
            BlockStateModel $$8 = this.blockRenderer.getBlockModel($$7);
            int $$9 = LivingEntityRenderer.getOverlayCoords($$3, 0.0F);
            $$0.translate(-0.5F, -0.5F, -0.5F);
            RenderType $$10 = $$3.appearsGlowing() && $$3.isInvisible
               ? RenderType.outline(TextureAtlas.LOCATION_BLOCKS)
               : ItemBlockRenderTypes.getRenderType($$7);
            $$1.submitBlockModel($$0, $$10, $$8, 0.0F, 0.0F, 0.0F, $$2, $$9, $$3.outlineColor);
            $$0.popPose();
         }
      }
   }
}
