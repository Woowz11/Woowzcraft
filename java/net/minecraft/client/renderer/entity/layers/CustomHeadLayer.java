package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;

public class CustomHeadLayer<S extends LivingEntityRenderState, M extends EntityModel<S> & HeadedModel> extends RenderLayer<S, M> {
   private static final float ITEM_SCALE = 0.625F;
   private static final float SKULL_SCALE = 1.1875F;
   private final CustomHeadLayer.Transforms transforms;
   private final Function<SkullBlock.Type, SkullModelBase> skullModels;
   private final PlayerSkinRenderCache playerSkinRenderCache;

   public CustomHeadLayer(RenderLayerParent<S, M> $$0, EntityModelSet $$1, PlayerSkinRenderCache $$2) {
      this($$0, $$1, $$2, CustomHeadLayer.Transforms.DEFAULT);
   }

   public CustomHeadLayer(RenderLayerParent<S, M> $$0, EntityModelSet $$1, PlayerSkinRenderCache $$2, CustomHeadLayer.Transforms $$3) {
      super($$0);
      this.transforms = $$3;
      this.skullModels = Util.memoize((Function<SkullBlock.Type, SkullModelBase>)($$1x -> SkullBlockRenderer.createModel($$1, $$1x)));
      this.playerSkinRenderCache = $$2;
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, S $$3, float $$4, float $$5) {
      if (!$$3.headItem.isEmpty() || $$3.wornHeadType != null) {
         $$0.pushPose();
         $$0.scale(this.transforms.horizontalScale(), 1.0F, this.transforms.horizontalScale());
         M $$6 = this.getParentModel();
         $$6.root().translateAndRotate($$0);
         $$6.translateToHead($$0);
         if ($$3.wornHeadType != null) {
            $$0.translate(0.0F, this.transforms.skullYOffset(), 0.0F);
            $$0.scale(1.1875F, -1.1875F, -1.1875F);
            $$0.translate(-0.5, 0.0, -0.5);
            SkullBlock.Type $$7 = $$3.wornHeadType;
            SkullModelBase $$8 = (SkullModelBase)this.skullModels.apply($$7);
            RenderType $$9 = this.resolveSkullRenderType($$3, $$7);
            SkullBlockRenderer.submitSkull(null, 180.0F, $$3.wornHeadAnimationPos, $$0, $$1, $$2, $$8, $$9, $$3.outlineColor, null);
         } else {
            translateToHead($$0, this.transforms);
            $$3.headItem.submit($$0, $$1, $$2, OverlayTexture.NO_OVERLAY, $$3.outlineColor);
         }

         $$0.popPose();
      }
   }

   private RenderType resolveSkullRenderType(LivingEntityRenderState $$0, SkullBlock.Type $$1) {
      if ($$1 == SkullBlock.Types.PLAYER) {
         ResolvableProfile $$2 = $$0.wornHeadProfile;
         if ($$2 != null) {
            return this.playerSkinRenderCache.getOrDefault($$2).renderType();
         }
      }

      return SkullBlockRenderer.getSkullRenderType($$1, null);
   }

   public static void translateToHead(PoseStack $$0, CustomHeadLayer.Transforms $$1) {
      $$0.translate(0.0F, -0.25F + $$1.yOffset(), 0.0F);
      $$0.mulPose(Axis.YP.rotationDegrees(180.0F));
      $$0.scale(0.625F, -0.625F, -0.625F);
   }

   public static record Transforms(float yOffset, float skullYOffset, float horizontalScale) {
      public static final CustomHeadLayer.Transforms DEFAULT = new CustomHeadLayer.Transforms(0.0F, 0.0F, 1.0F);
   }
}
