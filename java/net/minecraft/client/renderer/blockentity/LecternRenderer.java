package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.LecternRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.Vec3;

public class LecternRenderer implements BlockEntityRenderer<LecternBlockEntity, LecternRenderState> {
   private final MaterialSet materials;
   private final BookModel bookModel;
   private final BookModel.State bookState = new BookModel.State(0.0F, 0.1F, 0.9F, 1.2F);

   public LecternRenderer(BlockEntityRendererProvider.Context $$0) {
      this.materials = $$0.materials();
      this.bookModel = new BookModel($$0.bakeLayer(ModelLayers.BOOK));
   }

   public LecternRenderState createRenderState() {
      return new LecternRenderState();
   }

   public void extractRenderState(LecternBlockEntity $$0, LecternRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.hasBook = $$0.getBlockState().getValue(LecternBlock.HAS_BOOK);
      $$1.yRot = ((Direction)$$0.getBlockState().getValue(LecternBlock.FACING)).getClockWise().toYRot();
   }

   public void submit(LecternRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.hasBook) {
         $$1.pushPose();
         $$1.translate(0.5F, 1.0625F, 0.5F);
         $$1.mulPose(Axis.YP.rotationDegrees(-$$0.yRot));
         $$1.mulPose(Axis.ZP.rotationDegrees(67.5F));
         $$1.translate(0.0F, -0.125F, 0.0F);
         $$2.submitModel(
            this.bookModel,
            this.bookState,
            $$1,
            EnchantTableRenderer.BOOK_LOCATION.renderType(RenderType::entitySolid),
            $$0.lightCoords,
            OverlayTexture.NO_OVERLAY,
            -1,
            this.materials.get(EnchantTableRenderer.BOOK_LOCATION),
            0,
            $$0.breakProgress
         );
         $$1.popPose();
      }
   }
}
