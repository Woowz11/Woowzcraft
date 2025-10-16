package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityWithBoundingBoxRenderState;
import net.minecraft.client.renderer.blockentity.state.TestInstanceRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.phys.Vec3;

public class TestInstanceRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, TestInstanceRenderState> {
   private static final float ERROR_PADDING = 0.02F;
   private final BeaconRenderer<TestInstanceBlockEntity> beacon = new BeaconRenderer<>();
   private final BlockEntityWithBoundingBoxRenderer<TestInstanceBlockEntity> box = new BlockEntityWithBoundingBoxRenderer<>();
   private final Font font;
   private final EntityRenderDispatcher entityRenderer;

   public TestInstanceRenderer(BlockEntityRendererProvider.Context $$0) {
      this.font = $$0.font();
      this.entityRenderer = $$0.entityRenderer();
   }

   public TestInstanceRenderState createRenderState() {
      return new TestInstanceRenderState();
   }

   public void extractRenderState(
      TestInstanceBlockEntity $$0, TestInstanceRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.beaconRenderState = new BeaconRenderState();
      BlockEntityRenderState.extractBase($$0, $$1.beaconRenderState, $$4);
      BeaconRenderer.extract($$0, $$1.beaconRenderState, $$2, $$3);
      $$1.blockEntityWithBoundingBoxRenderState = new BlockEntityWithBoundingBoxRenderState();
      BlockEntityRenderState.extractBase($$0, $$1.blockEntityWithBoundingBoxRenderState, $$4);
      BlockEntityWithBoundingBoxRenderer.extract($$0, $$1.blockEntityWithBoundingBoxRenderState);
      $$1.errorMarkers.clear();

      for(TestInstanceBlockEntity.ErrorMarker $$5 : $$0.getErrorMarkers()) {
         $$1.errorMarkers.add(new TestInstanceBlockEntity.ErrorMarker($$5.pos().subtract($$0.getBlockPos()), $$5.text()));
      }
   }

   public void submit(TestInstanceRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      this.beacon.submit($$0.beaconRenderState, $$1, $$2, $$3);
      this.box.submit($$0.blockEntityWithBoundingBoxRenderState, $$1, $$2, $$3);

      for(TestInstanceBlockEntity.ErrorMarker $$4 : $$0.errorMarkers) {
         this.submitErrorMarker($$1, $$2, $$4, $$3);
      }
   }

   private void submitErrorMarker(PoseStack $$0, SubmitNodeCollector $$1, TestInstanceBlockEntity.ErrorMarker $$2, CameraRenderState $$3) {
      BlockPos $$4 = $$2.pos();
      $$1.order(1).submitCustomGeometry($$0, RenderType.debugFilledBox(), ($$1x, $$2x) -> {
         float $$3xx = (float)$$4.getX() - 0.02F;
         float $$4xx = (float)$$4.getY() - 0.02F;
         float $$5xx = (float)$$4.getZ() - 0.02F;
         float $$6xx = (float)$$4.getX() + 1.0F + 0.02F;
         float $$7xx = (float)$$4.getY() + 1.0F + 0.02F;
         float $$8 = (float)$$4.getZ() + 1.0F + 0.02F;
         PoseStack $$9 = new PoseStack();
         $$9.last().set($$1x);
         ShapeRenderer.addChainedFilledBoxVertices($$9, $$2x, $$3xx, $$4xx, $$5xx, $$6xx, $$7xx, $$8, 1.0F, 0.0F, 0.0F, 0.375F);
      });
      FormattedCharSequence $$5 = $$2.text().getVisualOrderText();
      int $$6 = this.font.width($$5);
      float $$7 = 0.01F;
      $$0.pushPose();
      $$0.translate((float)$$4.getX() + 0.5F, (float)$$4.getY() + 1.2F, (float)$$4.getZ() + 0.5F);
      $$0.mulPose($$3.orientation);
      $$0.scale(0.01F, -0.01F, 0.01F);
      $$1.order(2).submitText($$0, (float)(-$$6) / 2.0F, 0.0F, $$5, false, Font.DisplayMode.SEE_THROUGH, 15728880, -1, 0, 0);
      $$0.popPose();
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return this.beacon.shouldRenderOffScreen() || this.box.shouldRenderOffScreen();
   }

   @Override
   public int getViewDistance() {
      return Math.max(this.beacon.getViewDistance(), this.box.getViewDistance());
   }

   public boolean shouldRender(TestInstanceBlockEntity $$0, Vec3 $$1) {
      return this.beacon.shouldRender($$0, $$1) || this.box.shouldRender($$0, $$1);
   }
}
