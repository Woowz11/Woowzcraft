package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.BlockDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public abstract class DisplayRenderer<T extends Display, S, ST extends DisplayEntityRenderState> extends EntityRenderer<T, ST> {
   private final EntityRenderDispatcher entityRenderDispatcher;

   protected DisplayRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.entityRenderDispatcher = $$0.getEntityRenderDispatcher();
   }

   protected AABB getBoundingBoxForCulling(T $$0) {
      return $$0.getBoundingBoxForCulling();
   }

   protected boolean affectedByCulling(T $$0) {
      return $$0.affectedByCulling();
   }

   private static int getBrightnessOverride(Display $$0) {
      Display.RenderState $$1 = $$0.renderState();
      return $$1 != null ? $$1.brightnessOverride() : -1;
   }

   protected int getSkyLightLevel(T $$0, BlockPos $$1) {
      int $$2 = getBrightnessOverride($$0);
      return $$2 != -1 ? LightTexture.sky($$2) : super.getSkyLightLevel($$0, $$1);
   }

   protected int getBlockLightLevel(T $$0, BlockPos $$1) {
      int $$2 = getBrightnessOverride($$0);
      return $$2 != -1 ? LightTexture.block($$2) : super.getBlockLightLevel($$0, $$1);
   }

   protected float getShadowRadius(ST $$0) {
      Display.RenderState $$1 = $$0.renderState;
      return $$1 == null ? 0.0F : $$1.shadowRadius().get($$0.interpolationProgress);
   }

   protected float getShadowStrength(ST $$0) {
      Display.RenderState $$1 = $$0.renderState;
      return $$1 == null ? 0.0F : $$1.shadowStrength().get($$0.interpolationProgress);
   }

   public void submit(ST $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      Display.RenderState $$4 = $$0.renderState;
      if ($$4 != null && $$0.hasSubState()) {
         float $$5 = $$0.interpolationProgress;
         super.submit($$0, $$1, $$2, $$3);
         $$1.pushPose();
         $$1.mulPose(this.calculateOrientation($$4, $$0, new Quaternionf()));
         Transformation $$6 = $$4.transformation().get($$5);
         $$1.mulPose($$6.getMatrix());
         this.submitInner($$0, $$1, $$2, $$0.lightCoords, $$5);
         $$1.popPose();
      }
   }

   private Quaternionf calculateOrientation(Display.RenderState $$0, ST $$1, Quaternionf $$2) {
      return switch($$0.billboardConstraints()) {
         case FIXED -> $$2.rotationYXZ((float) (-Math.PI / 180.0) * $$1.entityYRot, (float) (Math.PI / 180.0) * $$1.entityXRot, 0.0F);
         case HORIZONTAL -> $$2.rotationYXZ((float) (-Math.PI / 180.0) * $$1.entityYRot, (float) (Math.PI / 180.0) * transformXRot($$1.cameraXRot), 0.0F);
         case VERTICAL -> $$2.rotationYXZ((float) (-Math.PI / 180.0) * transformYRot($$1.cameraYRot), (float) (Math.PI / 180.0) * $$1.entityXRot, 0.0F);
         case CENTER -> $$2.rotationYXZ(
         (float) (-Math.PI / 180.0) * transformYRot($$1.cameraYRot), (float) (Math.PI / 180.0) * transformXRot($$1.cameraXRot), 0.0F
      );
         default -> throw new MatchException(null, null);
      };
   }

   private static float transformYRot(float $$0) {
      return $$0 - 180.0F;
   }

   private static float transformXRot(float $$0) {
      return -$$0;
   }

   private static <T extends Display> float entityYRot(T $$0, float $$1) {
      return $$0.getYRot($$1);
   }

   private static <T extends Display> float entityXRot(T $$0, float $$1) {
      return $$0.getXRot($$1);
   }

   protected abstract void submitInner(ST var1, PoseStack var2, SubmitNodeCollector var3, int var4, float var5);

   public void extractRenderState(T $$0, ST $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.renderState = $$0.renderState();
      $$1.interpolationProgress = $$0.calculateInterpolationProgress($$2);
      $$1.entityYRot = entityYRot($$0, $$2);
      $$1.entityXRot = entityXRot($$0, $$2);
      Camera $$3 = this.entityRenderDispatcher.camera;
      $$1.cameraXRot = $$3.getXRot();
      $$1.cameraYRot = $$3.getYRot();
   }

   public static class BlockDisplayRenderer
      extends DisplayRenderer<Display.BlockDisplay, Display.BlockDisplay.BlockRenderState, BlockDisplayEntityRenderState> {
      protected BlockDisplayRenderer(EntityRendererProvider.Context $$0) {
         super($$0);
      }

      public BlockDisplayEntityRenderState createRenderState() {
         return new BlockDisplayEntityRenderState();
      }

      public void extractRenderState(Display.BlockDisplay $$0, BlockDisplayEntityRenderState $$1, float $$2) {
         super.extractRenderState($$0, $$1, $$2);
         $$1.blockRenderState = $$0.blockRenderState();
      }

      public void submitInner(BlockDisplayEntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, float $$4) {
         $$2.submitBlock($$1, $$0.blockRenderState.blockState(), $$3, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
      }
   }

   public static class ItemDisplayRenderer extends DisplayRenderer<Display.ItemDisplay, Display.ItemDisplay.ItemRenderState, ItemDisplayEntityRenderState> {
      private final ItemModelResolver itemModelResolver;

      protected ItemDisplayRenderer(EntityRendererProvider.Context $$0) {
         super($$0);
         this.itemModelResolver = $$0.getItemModelResolver();
      }

      public ItemDisplayEntityRenderState createRenderState() {
         return new ItemDisplayEntityRenderState();
      }

      public void extractRenderState(Display.ItemDisplay $$0, ItemDisplayEntityRenderState $$1, float $$2) {
         super.extractRenderState($$0, $$1, $$2);
         Display.ItemDisplay.ItemRenderState $$3 = $$0.itemRenderState();
         if ($$3 != null) {
            this.itemModelResolver.updateForNonLiving($$1.item, $$3.itemStack(), $$3.itemTransform(), $$0);
         } else {
            $$1.item.clear();
         }
      }

      public void submitInner(ItemDisplayEntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, float $$4) {
         if (!$$0.item.isEmpty()) {
            $$1.mulPose(Axis.YP.rotation((float) Math.PI));
            $$0.item.submit($$1, $$2, $$3, OverlayTexture.NO_OVERLAY, $$0.outlineColor);
         }
      }
   }

   public static class TextDisplayRenderer extends DisplayRenderer<Display.TextDisplay, Display.TextDisplay.TextRenderState, TextDisplayEntityRenderState> {
      private final Font font;

      protected TextDisplayRenderer(EntityRendererProvider.Context $$0) {
         super($$0);
         this.font = $$0.getFont();
      }

      public TextDisplayEntityRenderState createRenderState() {
         return new TextDisplayEntityRenderState();
      }

      public void extractRenderState(Display.TextDisplay $$0, TextDisplayEntityRenderState $$1, float $$2) {
         super.extractRenderState($$0, $$1, $$2);
         $$1.textRenderState = $$0.textRenderState();
         $$1.cachedInfo = $$0.cacheDisplay(this::splitLines);
      }

      private Display.TextDisplay.CachedInfo splitLines(Component $$0, int $$1) {
         List<FormattedCharSequence> $$2 = this.font.split($$0, $$1);
         List<Display.TextDisplay.CachedLine> $$3 = new ArrayList($$2.size());
         int $$4 = 0;

         for(FormattedCharSequence $$5 : $$2) {
            int $$6 = this.font.width($$5);
            $$4 = Math.max($$4, $$6);
            $$3.add(new Display.TextDisplay.CachedLine($$5, $$6));
         }

         return new Display.TextDisplay.CachedInfo($$3, $$4);
      }

      public void submitInner(TextDisplayEntityRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, float $$4) {
         Display.TextDisplay.TextRenderState $$5 = $$0.textRenderState;
         byte $$6 = $$5.flags();
         boolean $$7 = ($$6 & 2) != 0;
         boolean $$8 = ($$6 & 4) != 0;
         boolean $$9 = ($$6 & 1) != 0;
         Display.TextDisplay.Align $$10 = Display.TextDisplay.getAlign($$6);
         byte $$11 = (byte)$$5.textOpacity().get($$4);
         int $$13;
         if ($$8) {
            float $$12 = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
            $$13 = (int)($$12 * 255.0F) << 24;
         } else {
            $$13 = $$5.backgroundColor().get($$4);
         }

         float $$15 = 0.0F;
         Matrix4f $$16 = $$1.last().pose();
         $$16.rotate((float) Math.PI, 0.0F, 1.0F, 0.0F);
         $$16.scale(-0.025F, -0.025F, -0.025F);
         Display.TextDisplay.CachedInfo $$17 = $$0.cachedInfo;
         int $$18 = 1;
         int $$19 = 9 + 1;
         int $$20 = $$17.width();
         int $$21 = $$17.lines().size() * $$19 - 1;
         $$16.translate(1.0F - (float)$$20 / 2.0F, (float)(-$$21), 0.0F);
         if ($$13 != 0) {
            $$2.submitCustomGeometry($$1, $$7 ? RenderType.textBackgroundSeeThrough() : RenderType.textBackground(), ($$4x, $$5x) -> {
               $$5x.addVertex($$4x, -1.0F, -1.0F, 0.0F).setColor($$13).setLight($$3);
               $$5x.addVertex($$4x, -1.0F, (float)$$21, 0.0F).setColor($$13).setLight($$3);
               $$5x.addVertex($$4x, (float)$$20, (float)$$21, 0.0F).setColor($$13).setLight($$3);
               $$5x.addVertex($$4x, (float)$$20, -1.0F, 0.0F).setColor($$13).setLight($$3);
            });
         }

         OrderedSubmitNodeCollector $$22 = $$2.order($$13 != 0 ? 1 : 0);

         for(Display.TextDisplay.CachedLine $$23 : $$17.lines()) {
            float $$24 = switch($$10) {
               case LEFT -> 0.0F;
               case RIGHT -> (float)($$20 - $$23.width());
               case CENTER -> (float)$$20 / 2.0F - (float)$$23.width() / 2.0F;
               default -> throw new MatchException(null, null);
            };
            $$22.submitText(
               $$1, $$24, $$15, $$23.contents(), $$9, $$7 ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET, $$3, $$11 << 24 | 16777215, 0, 0
            );
            $$15 += (float)$$19;
         }
      }
   }
}
