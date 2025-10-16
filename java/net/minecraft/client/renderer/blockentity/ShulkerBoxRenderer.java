package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ShulkerBoxRenderer implements BlockEntityRenderer<ShulkerBoxBlockEntity, ShulkerBoxRenderState> {
   private final MaterialSet materials;
   private final ShulkerBoxRenderer.ShulkerBoxModel model;

   public ShulkerBoxRenderer(BlockEntityRendererProvider.Context $$0) {
      this($$0.entityModelSet(), $$0.materials());
   }

   public ShulkerBoxRenderer(SpecialModelRenderer.BakingContext $$0) {
      this($$0.entityModelSet(), $$0.materials());
   }

   public ShulkerBoxRenderer(EntityModelSet $$0, MaterialSet $$1) {
      this.materials = $$1;
      this.model = new ShulkerBoxRenderer.ShulkerBoxModel($$0.bakeLayer(ModelLayers.SHULKER_BOX));
   }

   public ShulkerBoxRenderState createRenderState() {
      return new ShulkerBoxRenderState();
   }

   public void extractRenderState(
      ShulkerBoxBlockEntity $$0, ShulkerBoxRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.direction = $$0.getBlockState().getValueOrElse(ShulkerBoxBlock.FACING, Direction.UP);
      $$1.color = $$0.getColor();
      $$1.progress = $$0.getProgress($$2);
   }

   public void submit(ShulkerBoxRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      DyeColor $$4 = $$0.color;
      Material $$5;
      if ($$4 == null) {
         $$5 = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION;
      } else {
         $$5 = Sheets.getShulkerBoxMaterial($$4);
      }

      this.submit($$1, $$2, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.direction, $$0.progress, $$0.breakProgress, $$5, 0);
   }

   public void submit(
      PoseStack $$0,
      SubmitNodeCollector $$1,
      int $$2,
      int $$3,
      Direction $$4,
      float $$5,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$6,
      Material $$7,
      int $$8
   ) {
      $$0.pushPose();
      this.prepareModel($$0, $$4, $$5);
      $$1.submitModel(this.model, Float.valueOf($$5), $$0, $$7.renderType(this.model::renderType), $$2, $$3, -1, this.materials.get($$7), $$8, $$6);
      $$0.popPose();
   }

   private void prepareModel(PoseStack $$0, Direction $$1, float $$2) {
      $$0.translate(0.5F, 0.5F, 0.5F);
      float $$3 = 0.9995F;
      $$0.scale(0.9995F, 0.9995F, 0.9995F);
      $$0.mulPose($$1.getRotation());
      $$0.scale(1.0F, -1.0F, -1.0F);
      $$0.translate(0.0F, -1.0F, 0.0F);
      this.model.setupAnim($$2);
   }

   public void getExtents(Direction $$0, float $$1, Set<Vector3f> $$2) {
      PoseStack $$3 = new PoseStack();
      this.prepareModel($$3, $$0, $$1);
      this.model.root().getExtentsForGui($$3, $$2);
   }

   static class ShulkerBoxModel extends Model<Float> {
      private final ModelPart lid;

      public ShulkerBoxModel(ModelPart $$0) {
         super($$0, RenderType::entityCutoutNoCull);
         this.lid = $$0.getChild("lid");
      }

      public void setupAnim(Float $$0) {
         super.setupAnim($$0);
         this.lid.setPos(0.0F, 24.0F - $$0 * 0.5F * 16.0F, 0.0F);
         this.lid.yRot = 270.0F * $$0 * (float) (Math.PI / 180.0);
      }
   }
}
