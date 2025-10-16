package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.SpawnerRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.Vec3;

public class SpawnerRenderer implements BlockEntityRenderer<SpawnerBlockEntity, SpawnerRenderState> {
   private final EntityRenderDispatcher entityRenderer;

   public SpawnerRenderer(BlockEntityRendererProvider.Context $$0) {
      this.entityRenderer = $$0.entityRenderer();
   }

   public SpawnerRenderState createRenderState() {
      return new SpawnerRenderState();
   }

   public void extractRenderState(SpawnerBlockEntity $$0, SpawnerRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      if ($$0.getLevel() != null) {
         BaseSpawner $$5 = $$0.getSpawner();
         Entity $$6 = $$5.getOrCreateDisplayEntity($$0.getLevel(), $$0.getBlockPos());
         TrialSpawnerRenderer.extractSpawnerData($$1, $$2, $$6, this.entityRenderer, $$5.getOSpin(), $$5.getSpin());
      }
   }

   public void submit(SpawnerRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.displayEntity != null) {
         submitEntityInSpawner($$1, $$2, $$0.displayEntity, this.entityRenderer, $$0.spin, $$0.scale, $$3);
      }
   }

   public static void submitEntityInSpawner(
      PoseStack $$0, SubmitNodeCollector $$1, EntityRenderState $$2, EntityRenderDispatcher $$3, float $$4, float $$5, CameraRenderState $$6
   ) {
      $$0.pushPose();
      $$0.translate(0.5F, 0.4F, 0.5F);
      $$0.mulPose(Axis.YP.rotationDegrees($$4));
      $$0.translate(0.0F, -0.2F, 0.0F);
      $$0.mulPose(Axis.XP.rotationDegrees(-30.0F));
      $$0.scale($$5, $$5, $$5);
      $$3.submit($$2, $$6, 0.0, 0.0, 0.0, $$0, $$1);
      $$0.popPose();
   }
}
