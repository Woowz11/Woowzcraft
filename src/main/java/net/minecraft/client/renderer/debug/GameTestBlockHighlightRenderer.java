package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;

public class GameTestBlockHighlightRenderer {
   private static final int SHOW_POS_DURATION_MS = 10000;
   private static final float PADDING = 0.02F;
   private final Map<BlockPos, GameTestBlockHighlightRenderer.Marker> markers = Maps.newHashMap();

   public void highlightPos(BlockPos $$0, BlockPos $$1) {
      String $$2 = $$1.toShortString();
      this.markers.put($$0, new GameTestBlockHighlightRenderer.Marker(-2147418368, $$2, Util.getMillis() + 10000L));
   }

   public void clear() {
      this.markers.clear();
   }

   public void render(PoseStack $$0, MultiBufferSource $$1) {
      long $$2 = Util.getMillis();
      this.markers.entrySet().removeIf($$1x -> $$2 > ((GameTestBlockHighlightRenderer.Marker)$$1x.getValue()).removeAtTime);
      this.markers.forEach(($$2x, $$3) -> this.renderMarker($$0, $$1, $$2x, $$3));
   }

   private void renderMarker(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, GameTestBlockHighlightRenderer.Marker $$3) {
      DebugRenderer.renderFilledBox($$0, $$1, $$2, 0.02F, $$3.getR(), $$3.getG(), $$3.getB(), $$3.getA() * 0.75F);
      if (!$$3.text.isEmpty()) {
         double $$4 = (double)$$2.getX() + 0.5;
         double $$5 = (double)$$2.getY() + 1.2;
         double $$6 = (double)$$2.getZ() + 0.5;
         DebugRenderer.renderFloatingText($$0, $$1, $$3.text, $$4, $$5, $$6, -1, 0.01F, true, 0.0F, true);
      }
   }

   static record Marker(int color, String text, long removeAtTime) {
      final String text;
      final long removeAtTime;

      public float getR() {
         return ARGB.redFloat(this.color);
      }

      public float getG() {
         return ARGB.greenFloat(this.color);
      }

      public float getB() {
         return ARGB.blueFloat(this.color);
      }

      public float getA() {
         return ARGB.alphaFloat(this.color);
      }
   }
}
