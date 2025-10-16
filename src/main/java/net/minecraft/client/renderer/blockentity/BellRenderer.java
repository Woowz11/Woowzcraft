package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.model.BellModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BellRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.Vec3;

public class BellRenderer implements BlockEntityRenderer<BellBlockEntity, BellRenderState> {
   public static final Material BELL_RESOURCE_LOCATION = Sheets.BLOCK_ENTITIES_MAPPER.defaultNamespaceApply("bell/bell_body");
   private final MaterialSet materials;
   private final BellModel model;

   public BellRenderer(BlockEntityRendererProvider.Context $$0) {
      this.materials = $$0.materials();
      this.model = new BellModel($$0.bakeLayer(ModelLayers.BELL));
   }

   public BellRenderState createRenderState() {
      return new BellRenderState();
   }

   public void extractRenderState(BellBlockEntity $$0, BellRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.ticks = (float)$$0.ticks + $$2;
      $$1.shakeDirection = $$0.shaking ? $$0.clickDirection : null;
   }

   public void submit(BellRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      BellModel.State $$4 = new BellModel.State($$0.ticks, $$0.shakeDirection);
      this.model.setupAnim($$4);
      RenderType $$5 = BELL_RESOURCE_LOCATION.renderType(RenderType::entitySolid);
      $$2.submitModel(
         this.model, $$4, $$1, $$5, $$0.lightCoords, OverlayTexture.NO_OVERLAY, -1, this.materials.get(BELL_RESOURCE_LOCATION), 0, $$0.breakProgress
      );
   }
}
