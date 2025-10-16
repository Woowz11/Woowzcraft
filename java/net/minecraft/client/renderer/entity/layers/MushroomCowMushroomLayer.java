package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.level.block.state.BlockState;

public class MushroomCowMushroomLayer extends RenderLayer<MushroomCowRenderState, CowModel> {
   private final BlockRenderDispatcher blockRenderer;

   public MushroomCowMushroomLayer(RenderLayerParent<MushroomCowRenderState, CowModel> $$0, BlockRenderDispatcher $$1) {
      super($$0);
      this.blockRenderer = $$1;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, MushroomCowRenderState $$3, float $$4, float $$5) {
      if (!$$3.isBaby) {
         boolean $$6 = $$3.appearsGlowing() && $$3.isInvisible;
         if (!$$3.isInvisible || $$6) {
            BlockState $$7 = $$3.variant.getBlockState();
            int $$8 = LivingEntityRenderer.getOverlayCoords($$3, 0.0F);
            BlockStateModel $$9 = this.blockRenderer.getBlockModel($$7);
            $$0.pushPose();
            $$0.translate(0.2F, -0.35F, 0.5F);
            $$0.mulPose(Axis.YP.rotationDegrees(-48.0F));
            $$0.scale(-1.0F, -1.0F, 1.0F);
            $$0.translate(-0.5F, -0.5F, -0.5F);
            this.submitMushroomBlock($$0, $$1, $$2, $$6, $$3.outlineColor, $$7, $$8, $$9);
            $$0.popPose();
            $$0.pushPose();
            $$0.translate(0.2F, -0.35F, 0.5F);
            $$0.mulPose(Axis.YP.rotationDegrees(42.0F));
            $$0.translate(0.1F, 0.0F, -0.6F);
            $$0.mulPose(Axis.YP.rotationDegrees(-48.0F));
            $$0.scale(-1.0F, -1.0F, 1.0F);
            $$0.translate(-0.5F, -0.5F, -0.5F);
            this.submitMushroomBlock($$0, $$1, $$2, $$6, $$3.outlineColor, $$7, $$8, $$9);
            $$0.popPose();
            $$0.pushPose();
            this.getParentModel().getHead().translateAndRotate($$0);
            $$0.translate(0.0F, -0.7F, -0.2F);
            $$0.mulPose(Axis.YP.rotationDegrees(-78.0F));
            $$0.scale(-1.0F, -1.0F, 1.0F);
            $$0.translate(-0.5F, -0.5F, -0.5F);
            this.submitMushroomBlock($$0, $$1, $$2, $$6, $$3.outlineColor, $$7, $$8, $$9);
            $$0.popPose();
         }
      }
   }

   private void submitMushroomBlock(PoseStack $$0, SubmitNodeCollector $$1, int $$2, boolean $$3, int $$4, BlockState $$5, int $$6, BlockStateModel $$7) {
      if ($$3) {
         $$1.submitBlockModel($$0, RenderType.outline(TextureAtlas.LOCATION_BLOCKS), $$7, 0.0F, 0.0F, 0.0F, $$2, $$6, $$4);
      } else {
         $$1.submitBlock($$0, $$5, $$2, $$6, $$4);
      }
   }
}
