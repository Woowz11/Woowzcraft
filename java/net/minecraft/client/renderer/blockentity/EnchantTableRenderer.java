package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.EnchantTableRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.phys.Vec3;

public class EnchantTableRenderer implements BlockEntityRenderer<EnchantingTableBlockEntity, EnchantTableRenderState> {
   public static final Material BOOK_LOCATION = Sheets.BLOCK_ENTITIES_MAPPER.defaultNamespaceApply("enchanting_table_book");
   private final MaterialSet materials;
   private final BookModel bookModel;

   public EnchantTableRenderer(BlockEntityRendererProvider.Context $$0) {
      this.materials = $$0.materials();
      this.bookModel = new BookModel($$0.bakeLayer(ModelLayers.BOOK));
   }

   public EnchantTableRenderState createRenderState() {
      return new EnchantTableRenderState();
   }

   public void extractRenderState(
      EnchantingTableBlockEntity $$0, EnchantTableRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.flip = Mth.lerp($$2, $$0.oFlip, $$0.flip);
      $$1.open = Mth.lerp($$2, $$0.oOpen, $$0.open);
      $$1.time = (float)$$0.time + $$2;
      float $$5 = $$0.rot - $$0.oRot;

      while($$5 >= (float) Math.PI) {
         $$5 -= (float) (Math.PI * 2);
      }

      while($$5 < (float) -Math.PI) {
         $$5 += (float) (Math.PI * 2);
      }

      $$1.yRot = $$0.oRot + $$5 * $$2;
   }

   public void submit(EnchantTableRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.translate(0.5F, 0.75F, 0.5F);
      $$1.translate(0.0F, 0.1F + Mth.sin($$0.time * 0.1F) * 0.01F, 0.0F);
      float $$4 = $$0.yRot;
      $$1.mulPose(Axis.YP.rotation(-$$4));
      $$1.mulPose(Axis.ZP.rotationDegrees(80.0F));
      float $$5 = Mth.frac($$0.flip + 0.25F) * 1.6F - 0.3F;
      float $$6 = Mth.frac($$0.flip + 0.75F) * 1.6F - 0.3F;
      BookModel.State $$7 = new BookModel.State($$0.time, Mth.clamp($$5, 0.0F, 1.0F), Mth.clamp($$6, 0.0F, 1.0F), $$0.open);
      $$2.submitModel(
         this.bookModel,
         $$7,
         $$1,
         BOOK_LOCATION.renderType(RenderType::entitySolid),
         $$0.lightCoords,
         OverlayTexture.NO_OVERLAY,
         -1,
         this.materials.get(BOOK_LOCATION),
         0,
         $$0.breakProgress
      );
      $$1.popPose();
   }
}
