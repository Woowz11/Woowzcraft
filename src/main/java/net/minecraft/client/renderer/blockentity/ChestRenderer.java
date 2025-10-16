package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Calendar;
import javax.annotation.Nullable;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

public class ChestRenderer<T extends BlockEntity & LidBlockEntity> implements BlockEntityRenderer<T, ChestRenderState> {
   private final MaterialSet materials;
   private final ChestModel singleModel;
   private final ChestModel doubleLeftModel;
   private final ChestModel doubleRightModel;
   private final boolean xmasTextures;

   public ChestRenderer(BlockEntityRendererProvider.Context $$0) {
      this.materials = $$0.materials();
      this.xmasTextures = xmasTextures();
      this.singleModel = new ChestModel($$0.bakeLayer(ModelLayers.CHEST));
      this.doubleLeftModel = new ChestModel($$0.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT));
      this.doubleRightModel = new ChestModel($$0.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT));
   }

   public static boolean xmasTextures() {
      Calendar $$0 = Calendar.getInstance();
      return $$0.get(2) + 1 == 12 && $$0.get(5) >= 24 && $$0.get(5) <= 26;
   }

   public ChestRenderState createRenderState() {
      return new ChestRenderState();
   }

   public void extractRenderState(T $$0, ChestRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> $$8;
      label30: {
         BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
         boolean $$5 = $$0.getLevel() != null;
         BlockState $$6 = $$5 ? $$0.getBlockState() : Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
         $$1.type = $$6.hasProperty(ChestBlock.TYPE) ? $$6.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
         $$1.angle = ((Direction)$$6.getValue(ChestBlock.FACING)).toYRot();
         $$1.material = this.getChestMaterial($$0, this.xmasTextures);
         if ($$5) {
            Block var10 = $$6.getBlock();
            if (var10 instanceof ChestBlock $$7) {
               $$8 = $$7.combine($$6, $$0.getLevel(), $$0.getBlockPos(), true);
               break label30;
            }
         }

         $$8 = DoubleBlockCombiner.Combiner::acceptNone;
      }

      $$1.open = $$8.<Float2FloatFunction>apply(ChestBlock.opennessCombiner($$0)).get($$2);
      if ($$1.type != ChestType.SINGLE) {
         $$1.lightCoords = $$8.<Int2IntFunction>apply(new BrightnessCombiner<>()).applyAsInt($$1.lightCoords);
      }
   }

   public void submit(ChestRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.translate(0.5F, 0.5F, 0.5F);
      $$1.mulPose(Axis.YP.rotationDegrees(-$$0.angle));
      $$1.translate(-0.5F, -0.5F, -0.5F);
      float $$4 = $$0.open;
      $$4 = 1.0F - $$4;
      $$4 = 1.0F - $$4 * $$4 * $$4;
      Material $$5 = Sheets.chooseMaterial($$0.material, $$0.type);
      RenderType $$6 = $$5.renderType(RenderType::entityCutout);
      TextureAtlasSprite $$7 = this.materials.get($$5);
      if ($$0.type != ChestType.SINGLE) {
         if ($$0.type == ChestType.LEFT) {
            $$2.submitModel(this.doubleLeftModel, Float.valueOf($$4), $$1, $$6, $$0.lightCoords, OverlayTexture.NO_OVERLAY, -1, $$7, 0, $$0.breakProgress);
         } else {
            $$2.submitModel(this.doubleRightModel, Float.valueOf($$4), $$1, $$6, $$0.lightCoords, OverlayTexture.NO_OVERLAY, -1, $$7, 0, $$0.breakProgress);
         }
      } else {
         $$2.submitModel(this.singleModel, Float.valueOf($$4), $$1, $$6, $$0.lightCoords, OverlayTexture.NO_OVERLAY, -1, $$7, 0, $$0.breakProgress);
      }

      $$1.popPose();
   }

   private ChestRenderState.ChestMaterialType getChestMaterial(BlockEntity $$0, boolean $$1) {
      if ($$0 instanceof EnderChestBlockEntity) {
         return ChestRenderState.ChestMaterialType.ENDER_CHEST;
      } else if ($$1) {
         return ChestRenderState.ChestMaterialType.CHRISTMAS;
      } else if ($$0 instanceof TrappedChestBlockEntity) {
         return ChestRenderState.ChestMaterialType.TRAPPED;
      } else {
         Block var4 = $$0.getBlockState().getBlock();
         if (var4 instanceof CopperChestBlock $$2) {
            return switch($$2.getState()) {
               case UNAFFECTED -> ChestRenderState.ChestMaterialType.COPPER_UNAFFECTED;
               case EXPOSED -> ChestRenderState.ChestMaterialType.COPPER_EXPOSED;
               case WEATHERED -> ChestRenderState.ChestMaterialType.COPPER_WEATHERED;
               case OXIDIZED -> ChestRenderState.ChestMaterialType.COPPER_OXIDIZED;
               default -> throw new MatchException(null, null);
            };
         } else {
            return ChestRenderState.ChestMaterialType.REGULAR;
         }
      }
   }
}
