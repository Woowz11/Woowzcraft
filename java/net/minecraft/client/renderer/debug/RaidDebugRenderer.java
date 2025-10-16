package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.ChunkPos;

public class RaidDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int MAX_RENDER_DIST = 160;
   private static final float TEXT_SCALE = 0.04F;
   private final Minecraft minecraft;

   public RaidDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      BlockPos $$7 = this.getCamera().getBlockPosition();
      $$5.forEachChunk(DebugSubscriptions.RAIDS, ($$3x, $$4x) -> {
         for(BlockPos $$5xx : $$4x) {
            if ($$7.closerThan($$5xx, 160.0)) {
               highlightRaidCenter($$0, $$1, $$5xx);
            }
         }
      });
   }

   private static void highlightRaidCenter(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2) {
      DebugRenderer.renderFilledUnitCube($$0, $$1, $$2, 1.0F, 0.0F, 0.0F, 0.15F);
      renderTextOverBlock($$0, $$1, "Raid center", $$2, -65536);
   }

   private static void renderTextOverBlock(PoseStack $$0, MultiBufferSource $$1, String $$2, BlockPos $$3, int $$4) {
      double $$5 = (double)$$3.getX() + 0.5;
      double $$6 = (double)$$3.getY() + 1.3;
      double $$7 = (double)$$3.getZ() + 0.5;
      DebugRenderer.renderFloatingText($$0, $$1, $$2, $$5, $$6, $$7, $$4, 0.04F, true, 0.0F, true);
   }

   private Camera getCamera() {
      return this.minecraft.gameRenderer.getMainCamera();
   }
}
