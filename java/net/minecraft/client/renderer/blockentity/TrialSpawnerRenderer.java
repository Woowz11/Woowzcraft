package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.SpawnerRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import net.minecraft.world.phys.Vec3;

public class TrialSpawnerRenderer implements BlockEntityRenderer<TrialSpawnerBlockEntity, SpawnerRenderState> {
   private final EntityRenderDispatcher entityRenderer;

   public TrialSpawnerRenderer(BlockEntityRendererProvider.Context $$0) {
      this.entityRenderer = $$0.entityRenderer();
   }

   public SpawnerRenderState createRenderState() {
      return new SpawnerRenderState();
   }

   public void extractRenderState(
      TrialSpawnerBlockEntity $$0, SpawnerRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      if ($$0.getLevel() != null) {
         TrialSpawner $$5 = $$0.getTrialSpawner();
         TrialSpawnerStateData $$6 = $$5.getStateData();
         Entity $$7 = $$6.getOrCreateDisplayEntity($$5, $$0.getLevel(), $$5.getState());
         extractSpawnerData($$1, $$2, $$7, this.entityRenderer, $$6.getOSpin(), $$6.getSpin());
      }
   }

   static void extractSpawnerData(SpawnerRenderState $$0, float $$1, @Nullable Entity $$2, EntityRenderDispatcher $$3, double $$4, double $$5) {
      if ($$2 != null) {
         $$0.displayEntity = $$3.extractEntity($$2, $$1);
         $$0.displayEntity.lightCoords = $$0.lightCoords;
         $$0.spin = (float)Mth.lerp((double)$$1, $$4, $$5) * 10.0F;
         $$0.scale = 0.53125F;
         float $$6 = Math.max($$2.getBbWidth(), $$2.getBbHeight());
         if ((double)$$6 > 1.0) {
            $$0.scale /= $$6;
         }
      }
   }

   public void submit(SpawnerRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if ($$0.displayEntity != null) {
         SpawnerRenderer.submitEntityInSpawner($$1, $$2, $$0.displayEntity, this.entityRenderer, $$0.spin, $$0.scale, $$3);
      }
   }
}
