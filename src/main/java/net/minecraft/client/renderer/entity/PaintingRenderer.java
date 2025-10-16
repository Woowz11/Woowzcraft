package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.Level;

public class PaintingRenderer extends EntityRenderer<Painting, PaintingRenderState> {
   private static final ResourceLocation BACK_SPRITE_LOCATION = ResourceLocation.withDefaultNamespace("back");
   private final TextureAtlas paintingsAtlas;

   public PaintingRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.paintingsAtlas = $$0.getAtlas(AtlasIds.PAINTINGS);
   }

   public void submit(PaintingRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      PaintingVariant $$4 = $$0.variant;
      if ($$4 != null) {
         $$1.pushPose();
         $$1.mulPose(Axis.YP.rotationDegrees((float)(180 - $$0.direction.get2DDataValue() * 90)));
         TextureAtlasSprite $$5 = this.paintingsAtlas.getSprite($$4.assetId());
         TextureAtlasSprite $$6 = this.paintingsAtlas.getSprite(BACK_SPRITE_LOCATION);
         this.renderPainting($$1, $$2, RenderType.entitySolidZOffsetForward($$6.atlasLocation()), $$0.lightCoordsPerBlock, $$4.width(), $$4.height(), $$5, $$6);
         $$1.popPose();
         super.submit($$0, $$1, $$2, $$3);
      }
   }

   public PaintingRenderState createRenderState() {
      return new PaintingRenderState();
   }

   public void extractRenderState(Painting $$0, PaintingRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      Direction $$3 = $$0.getDirection();
      PaintingVariant $$4 = (PaintingVariant)$$0.getVariant().value();
      $$1.direction = $$3;
      $$1.variant = $$4;
      int $$5 = $$4.width();
      int $$6 = $$4.height();
      if ($$1.lightCoordsPerBlock.length != $$5 * $$6) {
         $$1.lightCoordsPerBlock = new int[$$5 * $$6];
      }

      float $$7 = (float)(-$$5) / 2.0F;
      float $$8 = (float)(-$$6) / 2.0F;
      Level $$9 = $$0.level();

      for(int $$10 = 0; $$10 < $$6; ++$$10) {
         for(int $$11 = 0; $$11 < $$5; ++$$11) {
            float $$12 = (float)$$11 + $$7 + 0.5F;
            float $$13 = (float)$$10 + $$8 + 0.5F;
            int $$14 = $$0.getBlockX();
            int $$15 = Mth.floor($$0.getY() + (double)$$13);
            int $$16 = $$0.getBlockZ();
            switch($$3) {
               case NORTH:
                  $$14 = Mth.floor($$0.getX() + (double)$$12);
                  break;
               case WEST:
                  $$16 = Mth.floor($$0.getZ() - (double)$$12);
                  break;
               case SOUTH:
                  $$14 = Mth.floor($$0.getX() - (double)$$12);
                  break;
               case EAST:
                  $$16 = Mth.floor($$0.getZ() + (double)$$12);
            }

            $$1.lightCoordsPerBlock[$$11 + $$10 * $$5] = LevelRenderer.getLightColor($$9, new BlockPos($$14, $$15, $$16));
         }
      }
   }

   private void renderPainting(
      PoseStack $$0, SubmitNodeCollector $$1, RenderType $$2, int[] $$3, int $$4, int $$5, TextureAtlasSprite $$6, TextureAtlasSprite $$7
   ) {
      $$1.submitCustomGeometry($$0, $$2, ($$5x, $$6x) -> {
         float $$7xx = (float)(-$$4) / 2.0F;
         float $$8 = (float)(-$$5) / 2.0F;
         float $$9 = 0.03125F;
         float $$10 = $$7.getU0();
         float $$11 = $$7.getU1();
         float $$12 = $$7.getV0();
         float $$13 = $$7.getV1();
         float $$14 = $$7.getU0();
         float $$15 = $$7.getU1();
         float $$16 = $$7.getV0();
         float $$17 = $$7.getV(0.0625F);
         float $$18 = $$7.getU0();
         float $$19 = $$7.getU(0.0625F);
         float $$20 = $$7.getV0();
         float $$21 = $$7.getV1();
         double $$22 = 1.0 / (double)$$4;
         double $$23 = 1.0 / (double)$$5;

         for(int $$24 = 0; $$24 < $$4; ++$$24) {
            for(int $$25 = 0; $$25 < $$5; ++$$25) {
               float $$26 = $$7xx + (float)($$24 + 1);
               float $$27 = $$7xx + (float)$$24;
               float $$28 = $$8 + (float)($$25 + 1);
               float $$29 = $$8 + (float)$$25;
               int $$30 = $$3[$$24 + $$25 * $$4];
               float $$31 = $$6.getU((float)($$22 * (double)($$4 - $$24)));
               float $$32 = $$6.getU((float)($$22 * (double)($$4 - ($$24 + 1))));
               float $$33 = $$6.getV((float)($$23 * (double)($$5 - $$25)));
               float $$34 = $$6.getV((float)($$23 * (double)($$5 - ($$25 + 1))));
               this.vertex($$5x, $$6x, $$26, $$29, $$32, $$33, -0.03125F, 0, 0, -1, $$30);
               this.vertex($$5x, $$6x, $$27, $$29, $$31, $$33, -0.03125F, 0, 0, -1, $$30);
               this.vertex($$5x, $$6x, $$27, $$28, $$31, $$34, -0.03125F, 0, 0, -1, $$30);
               this.vertex($$5x, $$6x, $$26, $$28, $$32, $$34, -0.03125F, 0, 0, -1, $$30);
               this.vertex($$5x, $$6x, $$26, $$28, $$11, $$12, 0.03125F, 0, 0, 1, $$30);
               this.vertex($$5x, $$6x, $$27, $$28, $$10, $$12, 0.03125F, 0, 0, 1, $$30);
               this.vertex($$5x, $$6x, $$27, $$29, $$10, $$13, 0.03125F, 0, 0, 1, $$30);
               this.vertex($$5x, $$6x, $$26, $$29, $$11, $$13, 0.03125F, 0, 0, 1, $$30);
               this.vertex($$5x, $$6x, $$26, $$28, $$14, $$16, -0.03125F, 0, 1, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$28, $$15, $$16, -0.03125F, 0, 1, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$28, $$15, $$17, 0.03125F, 0, 1, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$28, $$14, $$17, 0.03125F, 0, 1, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$29, $$14, $$16, 0.03125F, 0, -1, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$29, $$15, $$16, 0.03125F, 0, -1, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$29, $$15, $$17, -0.03125F, 0, -1, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$29, $$14, $$17, -0.03125F, 0, -1, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$28, $$19, $$20, 0.03125F, -1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$29, $$19, $$21, 0.03125F, -1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$29, $$18, $$21, -0.03125F, -1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$26, $$28, $$18, $$20, -0.03125F, -1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$28, $$19, $$20, -0.03125F, 1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$29, $$19, $$21, -0.03125F, 1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$29, $$18, $$21, 0.03125F, 1, 0, 0, $$30);
               this.vertex($$5x, $$6x, $$27, $$28, $$18, $$20, 0.03125F, 1, 0, 0, $$30);
            }
         }
      });
   }

   private void vertex(PoseStack.Pose $$0, VertexConsumer $$1, float $$2, float $$3, float $$4, float $$5, float $$6, int $$7, int $$8, int $$9, int $$10) {
      $$1.addVertex($$0, $$2, $$3, $$6)
         .setColor(-1)
         .setUv($$4, $$5)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight($$10)
         .setNormal($$0, (float)$$7, (float)$$8, (float)$$9);
   }
}
