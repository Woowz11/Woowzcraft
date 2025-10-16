package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.math.MatrixUtil;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;

public class ItemRenderer {
   public static final ResourceLocation ENCHANTED_GLINT_ARMOR = ResourceLocation.withDefaultNamespace("textures/misc/enchanted_glint_armor.png");
   public static final ResourceLocation ENCHANTED_GLINT_ITEM = ResourceLocation.withDefaultNamespace("textures/misc/enchanted_glint_item.png");
   public static final float SPECIAL_FOIL_UI_SCALE = 0.5F;
   public static final float SPECIAL_FOIL_FIRST_PERSON_SCALE = 0.75F;
   public static final float SPECIAL_FOIL_TEXTURE_SCALE = 0.0078125F;
   public static final int NO_TINT = -1;

   public static void renderItem(
      ItemDisplayContext $$0,
      PoseStack $$1,
      MultiBufferSource $$2,
      int $$3,
      int $$4,
      int[] $$5,
      List<BakedQuad> $$6,
      RenderType $$7,
      ItemStackRenderState.FoilType $$8
   ) {
      VertexConsumer $$10;
      if ($$8 == ItemStackRenderState.FoilType.SPECIAL) {
         PoseStack.Pose $$9 = $$1.last().copy();
         if ($$0 == ItemDisplayContext.GUI) {
            MatrixUtil.mulComponentWise($$9.pose(), 0.5F);
         } else if ($$0.firstPerson()) {
            MatrixUtil.mulComponentWise($$9.pose(), 0.75F);
         }

         $$10 = getSpecialFoilBuffer($$2, $$7, $$9);
      } else {
         $$10 = getFoilBuffer($$2, $$7, true, $$8 != ItemStackRenderState.FoilType.NONE);
      }

      renderQuadList($$1, $$10, $$6, $$5, $$3, $$4);
   }

   private static VertexConsumer getSpecialFoilBuffer(MultiBufferSource $$0, RenderType $$1, PoseStack.Pose $$2) {
      return VertexMultiConsumer.create(
         new SheetedDecalTextureGenerator($$0.getBuffer(useTransparentGlint($$1) ? RenderType.glintTranslucent() : RenderType.glint()), $$2, 0.0078125F),
         $$0.getBuffer($$1)
      );
   }

   public static VertexConsumer getFoilBuffer(MultiBufferSource $$0, RenderType $$1, boolean $$2, boolean $$3) {
      if ($$3) {
         return useTransparentGlint($$1)
            ? VertexMultiConsumer.create($$0.getBuffer(RenderType.glintTranslucent()), $$0.getBuffer($$1))
            : VertexMultiConsumer.create($$0.getBuffer($$2 ? RenderType.glint() : RenderType.entityGlint()), $$0.getBuffer($$1));
      } else {
         return $$0.getBuffer($$1);
      }
   }

   public static List<RenderType> getFoilRenderTypes(RenderType $$0, boolean $$1, boolean $$2) {
      if ($$2) {
         return useTransparentGlint($$0) ? List.of($$0, RenderType.glintTranslucent()) : List.of($$0, $$1 ? RenderType.glint() : RenderType.entityGlint());
      } else {
         return List.of($$0);
      }
   }

   private static boolean useTransparentGlint(RenderType $$0) {
      return Minecraft.useShaderTransparency() && $$0 == Sheets.translucentItemSheet();
   }

   private static int getLayerColorSafe(int[] $$0, int $$1) {
      return $$1 >= 0 && $$1 < $$0.length ? $$0[$$1] : -1;
   }

   private static void renderQuadList(PoseStack $$0, VertexConsumer $$1, List<BakedQuad> $$2, int[] $$3, int $$4, int $$5) {
      PoseStack.Pose $$6 = $$0.last();

      for(BakedQuad $$7 : $$2) {
         float $$9;
         float $$10;
         float $$11;
         float $$12;
         if ($$7.isTinted()) {
            int $$8 = getLayerColorSafe($$3, $$7.tintIndex());
            $$9 = (float)ARGB.alpha($$8) / 255.0F;
            $$10 = (float)ARGB.red($$8) / 255.0F;
            $$11 = (float)ARGB.green($$8) / 255.0F;
            $$12 = (float)ARGB.blue($$8) / 255.0F;
         } else {
            $$9 = 1.0F;
            $$10 = 1.0F;
            $$11 = 1.0F;
            $$12 = 1.0F;
         }

         $$1.putBulkData($$6, $$7, $$10, $$11, $$12, $$9, $$4, $$5);
      }
   }
}
