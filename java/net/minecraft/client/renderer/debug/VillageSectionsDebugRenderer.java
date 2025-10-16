package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Unit;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;

public class VillageSectionsDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      $$5.forEachBlock(DebugSubscriptions.VILLAGE_SECTIONS, ($$2x, $$3x) -> {
         SectionPos $$4xx = SectionPos.of($$2x);
         DebugRenderer.renderFilledUnitCube($$0, $$1, $$4xx.center(), 0.2F, 1.0F, 0.2F, 0.15F);
      });
   }
}
