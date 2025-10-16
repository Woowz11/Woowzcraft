package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.model.PiglinHeadModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.dragon.DragonHeadModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.SkullBlockRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;

public class SkullBlockRenderer implements BlockEntityRenderer<SkullBlockEntity, SkullBlockRenderState> {
   private final Function<SkullBlock.Type, SkullModelBase> modelByType;
   private static final Map<SkullBlock.Type, ResourceLocation> SKIN_BY_TYPE = Util.make(Maps.<SkullBlock.Type, ResourceLocation>newHashMap(), $$0 -> {
      $$0.put(SkullBlock.Types.SKELETON, ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png"));
      $$0.put(SkullBlock.Types.WITHER_SKELETON, ResourceLocation.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png"));
      $$0.put(SkullBlock.Types.ZOMBIE, ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png"));
      $$0.put(SkullBlock.Types.CREEPER, ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png"));
      $$0.put(SkullBlock.Types.DRAGON, ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon.png"));
      $$0.put(SkullBlock.Types.PIGLIN, ResourceLocation.withDefaultNamespace("textures/entity/piglin/piglin.png"));
      $$0.put(SkullBlock.Types.PLAYER, DefaultPlayerSkin.getDefaultTexture());
   });
   private final PlayerSkinRenderCache playerSkinRenderCache;

   @Nullable
   public static SkullModelBase createModel(EntityModelSet $$0, SkullBlock.Type $$1) {
      if ($$1 instanceof SkullBlock.Types $$2) {
         return (SkullModelBase)(switch($$2) {
            case SKELETON -> new SkullModel($$0.bakeLayer(ModelLayers.SKELETON_SKULL));
            case WITHER_SKELETON -> new SkullModel($$0.bakeLayer(ModelLayers.WITHER_SKELETON_SKULL));
            case PLAYER -> new SkullModel($$0.bakeLayer(ModelLayers.PLAYER_HEAD));
            case ZOMBIE -> new SkullModel($$0.bakeLayer(ModelLayers.ZOMBIE_HEAD));
            case CREEPER -> new SkullModel($$0.bakeLayer(ModelLayers.CREEPER_HEAD));
            case DRAGON -> new DragonHeadModel($$0.bakeLayer(ModelLayers.DRAGON_SKULL));
            case PIGLIN -> new PiglinHeadModel($$0.bakeLayer(ModelLayers.PIGLIN_HEAD));
            default -> throw new MatchException(null, null);
         });
      } else {
         return null;
      }
   }

   public SkullBlockRenderer(BlockEntityRendererProvider.Context $$0) {
      EntityModelSet $$1 = $$0.entityModelSet();
      this.playerSkinRenderCache = $$0.playerSkinRenderCache();
      this.modelByType = Util.memoize((Function<SkullBlock.Type, SkullModelBase>)($$1x -> createModel($$1, $$1x)));
   }

   public SkullBlockRenderState createRenderState() {
      return new SkullBlockRenderState();
   }

   public void extractRenderState(SkullBlockEntity $$0, SkullBlockRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.animationProgress = $$0.getAnimation($$2);
      BlockState $$5 = $$0.getBlockState();
      boolean $$6 = $$5.getBlock() instanceof WallSkullBlock;
      $$1.direction = $$6 ? $$5.getValue(WallSkullBlock.FACING) : null;
      int $$7 = $$6 ? RotationSegment.convertToSegment($$1.direction.getOpposite()) : $$5.getValue(SkullBlock.ROTATION);
      $$1.rotationDegrees = RotationSegment.convertToDegrees($$7);
      $$1.skullType = ((AbstractSkullBlock)$$5.getBlock()).getType();
      $$1.renderType = this.resolveSkullRenderType($$1.skullType, $$0);
   }

   public void submit(SkullBlockRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      SkullModelBase $$4 = (SkullModelBase)this.modelByType.apply($$0.skullType);
      submitSkull($$0.direction, $$0.rotationDegrees, $$0.animationProgress, $$1, $$2, $$0.lightCoords, $$4, $$0.renderType, 0, $$0.breakProgress);
   }

   public static void submitSkull(
      @Nullable Direction $$0,
      float $$1,
      float $$2,
      PoseStack $$3,
      SubmitNodeCollector $$4,
      int $$5,
      SkullModelBase $$6,
      RenderType $$7,
      int $$8,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$9
   ) {
      $$3.pushPose();
      if ($$0 == null) {
         $$3.translate(0.5F, 0.0F, 0.5F);
      } else {
         float $$10 = 0.25F;
         $$3.translate(0.5F - (float)$$0.getStepX() * 0.25F, 0.25F, 0.5F - (float)$$0.getStepZ() * 0.25F);
      }

      $$3.scale(-1.0F, -1.0F, 1.0F);
      SkullModelBase.State $$11 = new SkullModelBase.State();
      $$11.animationPos = $$2;
      $$11.yRot = $$1;
      $$4.submitModel($$6, $$11, $$3, $$7, $$5, OverlayTexture.NO_OVERLAY, $$8, $$9);
      $$3.popPose();
   }

   private RenderType resolveSkullRenderType(SkullBlock.Type $$0, SkullBlockEntity $$1) {
      if ($$0 == SkullBlock.Types.PLAYER) {
         ResolvableProfile $$2 = $$1.getOwnerProfile();
         if ($$2 != null) {
            return this.playerSkinRenderCache.getOrDefault($$2).renderType();
         }
      }

      return getSkullRenderType($$0, null);
   }

   public static RenderType getSkullRenderType(SkullBlock.Type $$0, @Nullable ResourceLocation $$1) {
      return RenderType.entityCutoutNoCullZOffset($$1 != null ? $$1 : (ResourceLocation)SKIN_BY_TYPE.get($$0));
   }

   public static RenderType getPlayerSkinRenderType(ResourceLocation $$0) {
      return RenderType.entityTranslucent($$0);
   }
}
