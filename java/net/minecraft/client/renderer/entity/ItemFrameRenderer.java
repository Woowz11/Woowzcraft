package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BlockStateDefinitions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;

public class ItemFrameRenderer<T extends ItemFrame> extends EntityRenderer<T, ItemFrameRenderState> {
   public static final int GLOW_FRAME_BRIGHTNESS = 5;
   public static final int BRIGHT_MAP_LIGHT_ADJUSTMENT = 30;
   private final ItemModelResolver itemModelResolver;
   private final MapRenderer mapRenderer;
   private final BlockRenderDispatcher blockRenderer;

   public ItemFrameRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.itemModelResolver = $$0.getItemModelResolver();
      this.mapRenderer = $$0.getMapRenderer();
      this.blockRenderer = $$0.getBlockRenderDispatcher();
   }

   protected int getBlockLightLevel(T $$0, BlockPos $$1) {
      return $$0.getType() == EntityType.GLOW_ITEM_FRAME ? Math.max(5, super.getBlockLightLevel($$0, $$1)) : super.getBlockLightLevel($$0, $$1);
   }

   public void submit(ItemFrameRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      super.submit($$0, $$1, $$2, $$3);
      $$1.pushPose();
      Direction $$4 = $$0.direction;
      Vec3 $$5 = this.getRenderOffset($$0);
      $$1.translate(-$$5.x(), -$$5.y(), -$$5.z());
      double $$6 = 0.46875;
      $$1.translate((double)$$4.getStepX() * 0.46875, (double)$$4.getStepY() * 0.46875, (double)$$4.getStepZ() * 0.46875);
      float $$7;
      float $$8;
      if ($$4.getAxis().isHorizontal()) {
         $$7 = 0.0F;
         $$8 = 180.0F - $$4.toYRot();
      } else {
         $$7 = (float)(-90 * $$4.getAxisDirection().getStep());
         $$8 = 180.0F;
      }

      $$1.mulPose(Axis.XP.rotationDegrees($$7));
      $$1.mulPose(Axis.YP.rotationDegrees($$8));
      if (!$$0.isInvisible) {
         BlockState $$11 = BlockStateDefinitions.getItemFrameFakeState($$0.isGlowFrame, $$0.mapId != null);
         BlockStateModel $$12 = this.blockRenderer.getBlockModel($$11);
         $$1.pushPose();
         $$1.translate(-0.5F, -0.5F, -0.5F);
         $$2.submitBlockModel(
            $$1,
            RenderType.entitySolidZOffsetForward(TextureAtlas.LOCATION_BLOCKS),
            $$12,
            1.0F,
            1.0F,
            1.0F,
            $$0.lightCoords,
            OverlayTexture.NO_OVERLAY,
            $$0.outlineColor
         );
         $$1.popPose();
      }

      if ($$0.isInvisible) {
         $$1.translate(0.0F, 0.0F, 0.5F);
      } else {
         $$1.translate(0.0F, 0.0F, 0.4375F);
      }

      if ($$0.mapId != null) {
         int $$13 = $$0.rotation % 4 * 2;
         $$1.mulPose(Axis.ZP.rotationDegrees((float)$$13 * 360.0F / 8.0F));
         $$1.mulPose(Axis.ZP.rotationDegrees(180.0F));
         float $$14 = 0.0078125F;
         $$1.scale(0.0078125F, 0.0078125F, 0.0078125F);
         $$1.translate(-64.0F, -64.0F, 0.0F);
         $$1.translate(0.0F, 0.0F, -1.0F);
         int $$15 = this.getLightCoords($$0.isGlowFrame, 15728850, $$0.lightCoords);
         this.mapRenderer.render($$0.mapRenderState, $$1, $$2, true, $$15);
      } else if (!$$0.item.isEmpty()) {
         $$1.mulPose(Axis.ZP.rotationDegrees((float)$$0.rotation * 360.0F / 8.0F));
         int $$16 = this.getLightCoords($$0.isGlowFrame, 15728880, $$0.lightCoords);
         $$1.scale(0.5F, 0.5F, 0.5F);
         $$0.item.submit($$1, $$2, $$16, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
      }

      $$1.popPose();
   }

   private int getLightCoords(boolean $$0, int $$1, int $$2) {
      return $$0 ? $$1 : $$2;
   }

   public Vec3 getRenderOffset(ItemFrameRenderState $$0) {
      return new Vec3((double)((float)$$0.direction.getStepX() * 0.3F), -0.25, (double)((float)$$0.direction.getStepZ() * 0.3F));
   }

   protected boolean shouldShowName(T $$0, double $$1) {
      return Minecraft.renderNames() && this.entityRenderDispatcher.crosshairPickEntity == $$0 && $$0.getItem().getCustomName() != null;
   }

   protected Component getNameTag(T $$0) {
      return $$0.getItem().getHoverName();
   }

   public ItemFrameRenderState createRenderState() {
      return new ItemFrameRenderState();
   }

   public void extractRenderState(T $$0, ItemFrameRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.direction = $$0.getDirection();
      ItemStack $$3 = $$0.getItem();
      this.itemModelResolver.updateForNonLiving($$1.item, $$3, ItemDisplayContext.FIXED, $$0);
      $$1.rotation = $$0.getRotation();
      $$1.isGlowFrame = $$0.getType() == EntityType.GLOW_ITEM_FRAME;
      $$1.mapId = null;
      if (!$$3.isEmpty()) {
         MapId $$4 = $$0.getFramedMapId($$3);
         if ($$4 != null) {
            MapItemSavedData $$5 = $$0.level().getMapData($$4);
            if ($$5 != null) {
               this.mapRenderer.extractRenderState($$4, $$5, $$1.mapRenderState);
               $$1.mapId = $$4;
            }
         }
      }
   }
}
