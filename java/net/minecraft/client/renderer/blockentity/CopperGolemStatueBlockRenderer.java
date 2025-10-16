package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.model.CopperGolemStatueModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.CopperGolemStatueRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemOxidationLevels;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class CopperGolemStatueBlockRenderer implements BlockEntityRenderer<CopperGolemStatueBlockEntity, CopperGolemStatueRenderState> {
   private final Map<CopperGolemStatueBlock.Pose, CopperGolemStatueModel> models = new HashMap();

   public CopperGolemStatueBlockRenderer(BlockEntityRendererProvider.Context $$0) {
      EntityModelSet $$1 = $$0.entityModelSet();
      this.models.put(CopperGolemStatueBlock.Pose.STANDING, new CopperGolemStatueModel($$1.bakeLayer(ModelLayers.COPPER_GOLEM)));
      this.models.put(CopperGolemStatueBlock.Pose.RUNNING, new CopperGolemStatueModel($$1.bakeLayer(ModelLayers.COPPER_GOLEM_RUNNING)));
      this.models.put(CopperGolemStatueBlock.Pose.SITTING, new CopperGolemStatueModel($$1.bakeLayer(ModelLayers.COPPER_GOLEM_SITTING)));
      this.models.put(CopperGolemStatueBlock.Pose.STAR, new CopperGolemStatueModel($$1.bakeLayer(ModelLayers.COPPER_GOLEM_STAR)));
   }

   public CopperGolemStatueRenderState createRenderState() {
      return new CopperGolemStatueRenderState();
   }

   public void extractRenderState(
      CopperGolemStatueBlockEntity $$0, CopperGolemStatueRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.direction = $$0.getBlockState().getValue(CopperGolemStatueBlock.FACING);
      $$1.pose = $$0.getBlockState().getValue(BlockStateProperties.COPPER_GOLEM_POSE);
   }

   public void submit(CopperGolemStatueRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      Block $$5 = $$0.blockState.getBlock();
      if ($$5 instanceof CopperGolemStatueBlock $$4) {
         $$1.pushPose();
         $$1.translate(0.5F, 0.0F, 0.5F);
         CopperGolemStatueModel $$5x = (CopperGolemStatueModel)this.models.get($$0.pose);
         Direction $$6 = $$0.direction;
         RenderType $$7 = RenderType.entityCutoutNoCull(CopperGolemOxidationLevels.getOxidationLevel($$4.getWeatheringState()).texture());
         $$2.submitModel($$5x, $$6, $$1, $$7, $$0.lightCoords, OverlayTexture.NO_OVERLAY, 0, $$0.breakProgress);
         $$1.popPose();
      }
   }
}
