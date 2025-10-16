package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractSignRenderer implements BlockEntityRenderer<SignBlockEntity, SignRenderState> {
   private static final int BLACK_TEXT_OUTLINE_COLOR = -988212;
   private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);
   private final Font font;
   private final MaterialSet materials;

   public AbstractSignRenderer(BlockEntityRendererProvider.Context $$0) {
      this.font = $$0.font();
      this.materials = $$0.materials();
   }

   protected abstract Model.Simple getSignModel(BlockState var1, WoodType var2);

   protected abstract Material getSignMaterial(WoodType var1);

   protected abstract float getSignModelRenderScale();

   protected abstract float getSignTextRenderScale();

   protected abstract Vec3 getTextOffset();

   protected abstract void translateSign(PoseStack var1, float var2, BlockState var3);

   public void submit(SignRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      BlockState $$4 = $$0.blockState;
      SignBlock $$5 = (SignBlock)$$4.getBlock();
      Model.Simple $$6 = this.getSignModel($$4, $$5.type());
      this.submitSignWithText($$0, $$1, $$4, $$5, $$5.type(), $$6, $$0.breakProgress, $$2);
   }

   private void submitSignWithText(
      SignRenderState $$0,
      PoseStack $$1,
      BlockState $$2,
      SignBlock $$3,
      WoodType $$4,
      Model.Simple $$5,
      @Nullable ModelFeatureRenderer.CrumblingOverlay $$6,
      SubmitNodeCollector $$7
   ) {
      $$1.pushPose();
      this.translateSign($$1, -$$3.getYRotationDegrees($$2), $$2);
      this.submitSign($$1, $$0.lightCoords, $$4, $$5, $$6, $$7);
      this.submitSignText($$0, $$1, $$7, true);
      this.submitSignText($$0, $$1, $$7, false);
      $$1.popPose();
   }

   protected void submitSign(
      PoseStack $$0, int $$1, WoodType $$2, Model.Simple $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4, SubmitNodeCollector $$5
   ) {
      $$0.pushPose();
      float $$6 = this.getSignModelRenderScale();
      $$0.scale($$6, -$$6, -$$6);
      Material $$7 = this.getSignMaterial($$2);
      RenderType $$8 = $$7.renderType($$3::renderType);
      $$5.submitModel($$3, Unit.INSTANCE, $$0, $$8, $$1, OverlayTexture.NO_OVERLAY, -1, this.materials.get($$7), 0, $$4);
      $$0.popPose();
   }

   private void submitSignText(SignRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, boolean $$3) {
      SignText $$4 = $$3 ? $$0.frontText : $$0.backText;
      if ($$4 != null) {
         $$1.pushPose();
         this.translateSignText($$1, $$3, this.getTextOffset());
         int $$5 = getDarkColor($$4);
         int $$6 = 4 * $$0.textLineHeight / 2;
         FormattedCharSequence[] $$7 = $$4.getRenderMessages($$0.isTextFilteringEnabled, $$1x -> {
            List<FormattedCharSequence> $$2xx = this.font.split($$1x, $$0.maxTextLineWidth);
            return $$2xx.isEmpty() ? FormattedCharSequence.EMPTY : (FormattedCharSequence)$$2xx.get(0);
         });
         int $$8;
         boolean $$9;
         int $$10;
         if ($$4.hasGlowingText()) {
            $$8 = $$4.getColor().getTextColor();
            $$9 = $$8 == DyeColor.BLACK.getTextColor() || $$0.drawOutline;
            $$10 = 15728880;
         } else {
            $$8 = $$5;
            $$9 = false;
            $$10 = $$0.lightCoords;
         }

         for(int $$14 = 0; $$14 < 4; ++$$14) {
            FormattedCharSequence $$15 = $$7[$$14];
            float $$16 = (float)(-this.font.width($$15) / 2);
            $$2.submitText($$1, $$16, (float)($$14 * $$0.textLineHeight - $$6), $$15, false, Font.DisplayMode.POLYGON_OFFSET, $$10, $$8, 0, $$9 ? $$5 : 0);
         }

         $$1.popPose();
      }
   }

   private void translateSignText(PoseStack $$0, boolean $$1, Vec3 $$2) {
      if (!$$1) {
         $$0.mulPose(Axis.YP.rotationDegrees(180.0F));
      }

      float $$3 = 0.015625F * this.getSignTextRenderScale();
      $$0.translate($$2);
      $$0.scale($$3, -$$3, $$3);
   }

   private static boolean isOutlineVisible(BlockPos $$0) {
      Minecraft $$1 = Minecraft.getInstance();
      LocalPlayer $$2 = $$1.player;
      if ($$2 != null && $$1.options.getCameraType().isFirstPerson() && $$2.isScoping()) {
         return true;
      } else {
         Entity $$3 = $$1.getCameraEntity();
         return $$3 != null && $$3.distanceToSqr(Vec3.atCenterOf($$0)) < (double)OUTLINE_RENDER_DISTANCE;
      }
   }

   public static int getDarkColor(SignText $$0) {
      int $$1 = $$0.getColor().getTextColor();
      return $$1 == DyeColor.BLACK.getTextColor() && $$0.hasGlowingText() ? -988212 : ARGB.scaleRGB($$1, 0.4F);
   }

   public SignRenderState createRenderState() {
      return new SignRenderState();
   }

   public void extractRenderState(SignBlockEntity $$0, SignRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.maxTextLineWidth = $$0.getMaxTextLineWidth();
      $$1.textLineHeight = $$0.getTextLineHeight();
      $$1.frontText = $$0.getFrontText();
      $$1.backText = $$0.getBackText();
      $$1.isTextFilteringEnabled = Minecraft.getInstance().isTextFilteringEnabled();
      $$1.drawOutline = isOutlineVisible($$0.getBlockPos());
   }
}
