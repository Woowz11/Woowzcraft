package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BedRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Unit;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class BedRenderer implements BlockEntityRenderer<BedBlockEntity, BedRenderState> {
   private final MaterialSet materials;
   private final Model.Simple headModel;
   private final Model.Simple footModel;

   public BedRenderer(BlockEntityRendererProvider.Context $$0) {
      this($$0.materials(), $$0.entityModelSet());
   }

   public BedRenderer(SpecialModelRenderer.BakingContext $$0) {
      this($$0.materials(), $$0.entityModelSet());
   }

   public BedRenderer(MaterialSet $$0, EntityModelSet $$1) {
      this.materials = $$0;
      this.headModel = new Model.Simple($$1.bakeLayer(ModelLayers.BED_HEAD), RenderType::entitySolid);
      this.footModel = new Model.Simple($$1.bakeLayer(ModelLayers.BED_FOOT), RenderType::entitySolid);
   }

   public static LayerDefinition createHeadLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 6.0F), PartPose.ZERO);
      $$1.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(50, 6).addBox(0.0F, 6.0F, 0.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, (float) (Math.PI / 2))
      );
      $$1.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(50, 18).addBox(-16.0F, 6.0F, 0.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, (float) Math.PI)
      );
      return LayerDefinition.create($$0, 64, 64);
   }

   public static LayerDefinition createFootLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("main", CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 6.0F), PartPose.ZERO);
      $$1.addOrReplaceChild(
         "left_leg",
         CubeListBuilder.create().texOffs(50, 0).addBox(0.0F, 6.0F, -16.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, 0.0F)
      );
      $$1.addOrReplaceChild(
         "right_leg",
         CubeListBuilder.create().texOffs(50, 12).addBox(-16.0F, 6.0F, -16.0F, 3.0F, 3.0F, 3.0F),
         PartPose.rotation((float) (Math.PI / 2), 0.0F, (float) (Math.PI * 3.0 / 2.0))
      );
      return LayerDefinition.create($$0, 64, 64);
   }

   public BedRenderState createRenderState() {
      return new BedRenderState();
   }

   public void extractRenderState(BedBlockEntity $$0, BedRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.color = $$0.getColor();
      $$1.facing = $$0.getBlockState().getValue(BedBlock.FACING);
      $$1.isHead = $$0.getBlockState().getValue(BedBlock.PART) == BedPart.HEAD;
      if ($$0.getLevel() != null) {
         DoubleBlockCombiner.NeighborCombineResult<? extends BedBlockEntity> $$5 = DoubleBlockCombiner.combineWithNeigbour(
            BlockEntityType.BED,
            BedBlock::getBlockType,
            BedBlock::getConnectedDirection,
            ChestBlock.FACING,
            $$0.getBlockState(),
            $$0.getLevel(),
            $$0.getBlockPos(),
            ($$0x, $$1x) -> false
         );
         $$1.lightCoords = $$5.<Int2IntFunction>apply(new BrightnessCombiner<>()).get($$1.lightCoords);
      }
   }

   public void submit(BedRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      Material $$4 = Sheets.getBedMaterial($$0.color);
      this.submitPiece(
         $$1, $$2, $$0.isHead ? this.headModel : this.footModel, $$0.facing, $$4, $$0.lightCoords, OverlayTexture.NO_OVERLAY, false, $$0.breakProgress, 0
      );
   }

   public void submitSpecial(PoseStack $$0, SubmitNodeCollector $$1, int $$2, int $$3, Material $$4, int $$5) {
      this.submitPiece($$0, $$1, this.headModel, Direction.SOUTH, $$4, $$2, $$3, false, null, $$5);
      this.submitPiece($$0, $$1, this.footModel, Direction.SOUTH, $$4, $$2, $$3, true, null, $$5);
   }

   private void submitPiece(
      PoseStack $$0,
      SubmitNodeCollector $$1,
      Model.Simple $$2,
      Direction $$3,
      Material $$4,
      int $$5,
      int $$6,
      boolean $$7,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$8,
      int $$9
   ) {
      $$0.pushPose();
      preparePose($$0, $$7, $$3);
      $$1.submitModel($$2, Unit.INSTANCE, $$0, $$4.renderType(RenderType::entitySolid), $$5, $$6, -1, this.materials.get($$4), $$9, $$8);
      $$0.popPose();
   }

   private static void preparePose(PoseStack $$0, boolean $$1, Direction $$2) {
      $$0.translate(0.0F, 0.5625F, $$1 ? -1.0F : 0.0F);
      $$0.mulPose(Axis.XP.rotationDegrees(90.0F));
      $$0.translate(0.5F, 0.5F, 0.5F);
      $$0.mulPose(Axis.ZP.rotationDegrees(180.0F + $$2.toYRot()));
      $$0.translate(-0.5F, -0.5F, -0.5F);
   }

   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      preparePose($$1, false, Direction.SOUTH);
      this.headModel.root().getExtentsForGui($$1, $$0);
      $$1.setIdentity();
      preparePose($$1, true, Direction.SOUTH);
      this.footModel.root().getExtentsForGui($$1, $$0);
   }
}
