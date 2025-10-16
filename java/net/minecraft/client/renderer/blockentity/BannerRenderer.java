package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.BannerFlagModel;
import net.minecraft.client.model.BannerModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BannerRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class BannerRenderer implements BlockEntityRenderer<BannerBlockEntity, BannerRenderState> {
   private static final int MAX_PATTERNS = 16;
   private static final float SIZE = 0.6666667F;
   private final MaterialSet materials;
   private final BannerModel standingModel;
   private final BannerModel wallModel;
   private final BannerFlagModel standingFlagModel;
   private final BannerFlagModel wallFlagModel;

   public BannerRenderer(BlockEntityRendererProvider.Context $$0) {
      this($$0.entityModelSet(), $$0.materials());
   }

   public BannerRenderer(SpecialModelRenderer.BakingContext $$0) {
      this($$0.entityModelSet(), $$0.materials());
   }

   public BannerRenderer(EntityModelSet $$0, MaterialSet $$1) {
      this.materials = $$1;
      this.standingModel = new BannerModel($$0.bakeLayer(ModelLayers.STANDING_BANNER));
      this.wallModel = new BannerModel($$0.bakeLayer(ModelLayers.WALL_BANNER));
      this.standingFlagModel = new BannerFlagModel($$0.bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
      this.wallFlagModel = new BannerFlagModel($$0.bakeLayer(ModelLayers.WALL_BANNER_FLAG));
   }

   public BannerRenderState createRenderState() {
      return new BannerRenderState();
   }

   public void extractRenderState(BannerBlockEntity $$0, BannerRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.baseColor = $$0.getBaseColor();
      $$1.patterns = $$0.getPatterns();
      BlockState $$5 = $$0.getBlockState();
      if ($$5.getBlock() instanceof BannerBlock) {
         $$1.angle = -RotationSegment.convertToDegrees($$5.getValue(BannerBlock.ROTATION));
         $$1.standing = true;
      } else {
         $$1.angle = -((Direction)$$5.getValue(WallBannerBlock.FACING)).toYRot();
         $$1.standing = false;
      }

      long $$6 = $$0.getLevel() != null ? $$0.getLevel().getGameTime() : 0L;
      BlockPos $$7 = $$0.getBlockPos();
      $$1.phase = ((float)Math.floorMod((long)($$7.getX() * 7 + $$7.getY() * 9 + $$7.getZ() * 13) + $$6, 100L) + $$2) / 100.0F;
   }

   public void submit(BannerRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      BannerModel $$4;
      BannerFlagModel $$5;
      if ($$0.standing) {
         $$4 = this.standingModel;
         $$5 = this.standingFlagModel;
      } else {
         $$4 = this.wallModel;
         $$5 = this.wallFlagModel;
      }

      submitBanner(
         this.materials,
         $$1,
         $$2,
         $$0.lightCoords,
         OverlayTexture.NO_OVERLAY,
         $$0.angle,
         $$4,
         $$5,
         $$0.phase,
         $$0.baseColor,
         $$0.patterns,
         $$0.breakProgress,
         0
      );
   }

   public void submitSpecial(PoseStack $$0, SubmitNodeCollector $$1, int $$2, int $$3, DyeColor $$4, BannerPatternLayers $$5, int $$6) {
      submitBanner(this.materials, $$0, $$1, $$2, $$3, 0.0F, this.standingModel, this.standingFlagModel, 0.0F, $$4, $$5, null, $$6);
   }

   private static void submitBanner(
      MaterialSet $$0,
      PoseStack $$1,
      SubmitNodeCollector $$2,
      int $$3,
      int $$4,
      float $$5,
      BannerModel $$6,
      BannerFlagModel $$7,
      float $$8,
      DyeColor $$9,
      BannerPatternLayers $$10,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$11,
      int $$12
   ) {
      $$1.pushPose();
      $$1.translate(0.5F, 0.0F, 0.5F);
      $$1.mulPose(Axis.YP.rotationDegrees($$5));
      $$1.scale(0.6666667F, -0.6666667F, -0.6666667F);
      Material $$13 = ModelBakery.BANNER_BASE;
      $$2.submitModel($$6, Unit.INSTANCE, $$1, $$13.renderType(RenderType::entitySolid), $$3, $$4, -1, $$0.get($$13), $$12, $$11);
      submitPatterns($$0, $$1, $$2, $$3, $$4, $$7, $$8, $$13, true, $$9, $$10, false, $$11, $$12);
      $$1.popPose();
   }

   public static <S> void submitPatterns(
      MaterialSet $$0,
      PoseStack $$1,
      SubmitNodeCollector $$2,
      int $$3,
      int $$4,
      Model<S> $$5,
      S $$6,
      Material $$7,
      boolean $$8,
      DyeColor $$9,
      BannerPatternLayers $$10,
      boolean $$11,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$12,
      int $$13
   ) {
      $$2.submitModel($$5, $$6, $$1, $$7.renderType(RenderType::entitySolid), $$3, $$4, -1, $$0.get($$7), $$13, $$12);
      if ($$11) {
         $$2.submitModel($$5, $$6, $$1, RenderType.entityGlint(), $$3, $$4, -1, $$0.get($$7), 0, $$12);
      }

      submitPatternLayer($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$8 ? Sheets.BANNER_BASE : Sheets.SHIELD_BASE, $$9, $$12);

      for(int $$14 = 0; $$14 < 16 && $$14 < $$10.layers().size(); ++$$14) {
         BannerPatternLayers.Layer $$15 = (BannerPatternLayers.Layer)$$10.layers().get($$14);
         Material $$16 = $$8 ? Sheets.getBannerMaterial($$15.pattern()) : Sheets.getShieldMaterial($$15.pattern());
         submitPatternLayer($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$16, $$15.color(), null);
      }
   }

   private static <S> void submitPatternLayer(
      MaterialSet $$0,
      PoseStack $$1,
      SubmitNodeCollector $$2,
      int $$3,
      int $$4,
      Model<S> $$5,
      S $$6,
      Material $$7,
      DyeColor $$8,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$9
   ) {
      int $$10 = $$8.getTextureDiffuseColor();
      $$2.submitModel($$5, $$6, $$1, $$7.renderType(RenderType::entityNoOutline), $$3, $$4, $$10, $$0.get($$7), 0, $$9);
   }

   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      $$1.translate(0.5F, 0.0F, 0.5F);
      $$1.scale(0.6666667F, -0.6666667F, -0.6666667F);
      this.standingModel.root().getExtentsForGui($$1, $$0);
      this.standingFlagModel.setupAnim(0.0F);
      this.standingFlagModel.root().getExtentsForGui($$1, $$0);
   }
}
