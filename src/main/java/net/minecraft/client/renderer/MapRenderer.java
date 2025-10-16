package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapRenderer {
   private static final float MAP_Z_OFFSET = -0.01F;
   private static final float DECORATION_Z_OFFSET = -0.001F;
   public static final int WIDTH = 128;
   public static final int HEIGHT = 128;
   private final TextureAtlas decorationSprites;
   private final MapTextureManager mapTextureManager;

   public MapRenderer(AtlasManager $$0, MapTextureManager $$1) {
      this.decorationSprites = $$0.getAtlasOrThrow(AtlasIds.MAP_DECORATIONS);
      this.mapTextureManager = $$1;
   }

   public void render(MapRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, boolean $$3, int $$4) {
      $$2.submitCustomGeometry($$1, RenderType.text($$0.texture), ($$1x, $$2x) -> {
         $$2x.addVertex($$1x, 0.0F, 128.0F, -0.01F).setColor(-1).setUv(0.0F, 1.0F).setLight($$4);
         $$2x.addVertex($$1x, 128.0F, 128.0F, -0.01F).setColor(-1).setUv(1.0F, 1.0F).setLight($$4);
         $$2x.addVertex($$1x, 128.0F, 0.0F, -0.01F).setColor(-1).setUv(1.0F, 0.0F).setLight($$4);
         $$2x.addVertex($$1x, 0.0F, 0.0F, -0.01F).setColor(-1).setUv(0.0F, 0.0F).setLight($$4);
      });
      int $$5 = 0;

      for(MapRenderState.MapDecorationRenderState $$6 : $$0.decorations) {
         if (!$$3 || $$6.renderOnFrame) {
            $$1.pushPose();
            $$1.translate((float)$$6.x / 2.0F + 64.0F, (float)$$6.y / 2.0F + 64.0F, -0.02F);
            $$1.mulPose(Axis.ZP.rotationDegrees((float)($$6.rot * 360) / 16.0F));
            $$1.scale(4.0F, 4.0F, 3.0F);
            $$1.translate(-0.125F, 0.125F, 0.0F);
            TextureAtlasSprite $$7 = $$6.atlasSprite;
            if ($$7 != null) {
               float $$8 = (float)$$5 * -0.001F;
               $$2.submitCustomGeometry($$1, RenderType.text($$7.atlasLocation()), ($$3x, $$4x) -> {
                  $$4x.addVertex($$3x, -1.0F, 1.0F, $$8).setColor(-1).setUv($$7.getU0(), $$7.getV0()).setLight($$4);
                  $$4x.addVertex($$3x, 1.0F, 1.0F, $$8).setColor(-1).setUv($$7.getU1(), $$7.getV0()).setLight($$4);
                  $$4x.addVertex($$3x, 1.0F, -1.0F, $$8).setColor(-1).setUv($$7.getU1(), $$7.getV1()).setLight($$4);
                  $$4x.addVertex($$3x, -1.0F, -1.0F, $$8).setColor(-1).setUv($$7.getU0(), $$7.getV1()).setLight($$4);
               });
               $$1.popPose();
            }

            if ($$6.name != null) {
               Font $$9 = Minecraft.getInstance().font;
               float $$10 = (float)$$9.width($$6.name);
               float $$11 = Mth.clamp(25.0F / $$10, 0.0F, 6.0F / 9.0F);
               $$1.pushPose();
               $$1.translate((float)$$6.x / 2.0F + 64.0F - $$10 * $$11 / 2.0F, (float)$$6.y / 2.0F + 64.0F + 4.0F, -0.025F);
               $$1.scale($$11, $$11, -1.0F);
               $$1.translate(0.0F, 0.0F, 0.1F);
               $$2.order(1).submitText($$1, 0.0F, 0.0F, $$6.name.getVisualOrderText(), false, Font.DisplayMode.NORMAL, $$4, -1, Integer.MIN_VALUE, 0);
               $$1.popPose();
            }

            ++$$5;
         }
      }
   }

   public void extractRenderState(MapId $$0, MapItemSavedData $$1, MapRenderState $$2) {
      $$2.texture = this.mapTextureManager.prepareMapTexture($$0, $$1);
      $$2.decorations.clear();

      for(MapDecoration $$3 : $$1.getDecorations()) {
         $$2.decorations.add(this.extractDecorationRenderState($$3));
      }
   }

   private MapRenderState.MapDecorationRenderState extractDecorationRenderState(MapDecoration $$0) {
      MapRenderState.MapDecorationRenderState $$1 = new MapRenderState.MapDecorationRenderState();
      $$1.atlasSprite = this.decorationSprites.getSprite($$0.getSpriteLocation());
      $$1.x = $$0.x();
      $$1.y = $$0.y();
      $$1.rot = $$0.rot();
      $$1.name = (Component)$$0.name().orElse(null);
      $$1.renderOnFrame = $$0.renderOnFrame();
      return $$1;
   }
}
