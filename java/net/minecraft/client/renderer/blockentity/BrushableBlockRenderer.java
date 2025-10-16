package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BrushableBlockRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class BrushableBlockRenderer implements BlockEntityRenderer<BrushableBlockEntity, BrushableBlockRenderState> {
   private final ItemModelResolver itemModelResolver;

   public BrushableBlockRenderer(BlockEntityRendererProvider.Context $$0) {
      this.itemModelResolver = $$0.itemModelResolver();
   }

   public BrushableBlockRenderState createRenderState() {
      return new BrushableBlockRenderState();
   }

   public void extractRenderState(
      BrushableBlockEntity $$0, BrushableBlockRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.hitDirection = $$0.getHitDirection();
      $$1.dustProgress = $$0.getBlockState().getValue(BlockStateProperties.DUSTED);
      if ($$0.getLevel() != null && $$0.getHitDirection() != null) {
         $$1.lightCoords = LevelRenderer.getLightColor(
            LevelRenderer.BrightnessGetter.DEFAULT, $$0.getLevel(), $$0.getBlockState(), $$0.getBlockPos().relative($$0.getHitDirection())
         );
      }

      this.itemModelResolver.updateForTopItem($$1.itemState, $$0.getItem(), ItemDisplayContext.FIXED, $$0.getLevel(), null, 0);
   }

   public void submit(BrushableBlockRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.dustProgress > 0 && $$0.hitDirection != null && !$$0.itemState.isEmpty()) {
         $$1.pushPose();
         $$1.translate(0.0F, 0.5F, 0.0F);
         float[] $$4 = this.translations($$0.hitDirection, $$0.dustProgress);
         $$1.translate($$4[0], $$4[1], $$4[2]);
         $$1.mulPose(Axis.YP.rotationDegrees(75.0F));
         boolean $$5 = $$0.hitDirection == Direction.EAST || $$0.hitDirection == Direction.WEST;
         $$1.mulPose(Axis.YP.rotationDegrees((float)(($$5 ? 90 : 0) + 11)));
         $$1.scale(0.5F, 0.5F, 0.5F);
         $$0.itemState.submit($$1, $$2, $$0.lightCoords, OverlayTexture.NO_OVERLAY, 0);
         $$1.popPose();
      }
   }

   private float[] translations(Direction $$0, int $$1) {
      float[] $$2 = new float[]{0.5F, 0.0F, 0.5F};
      float $$3 = (float)$$1 / 10.0F * 0.75F;
      switch($$0) {
         case EAST:
            $$2[0] = 0.73F + $$3;
            break;
         case WEST:
            $$2[0] = 0.25F - $$3;
            break;
         case UP:
            $$2[1] = 0.25F + $$3;
            break;
         case DOWN:
            $$2[1] = -0.23F - $$3;
            break;
         case NORTH:
            $$2[2] = 0.25F - $$3;
            break;
         case SOUTH:
            $$2[2] = 0.73F + $$3;
      }

      return $$2;
   }
}
