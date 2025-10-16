package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class LightDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int MAX_RENDER_DIST = 10;

   public LightDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      Level $$7 = this.minecraft.level;
      BlockPos $$8 = BlockPos.containing($$2, $$3, $$4);
      LongSet $$9 = new LongOpenHashSet();

      for(BlockPos $$10 : BlockPos.betweenClosed($$8.offset(-10, -10, -10), $$8.offset(10, 10, 10))) {
         int $$11 = $$7.getBrightness(LightLayer.SKY, $$10);
         float $$12 = (float)(15 - $$11) / 15.0F * 0.5F + 0.16F;
         int $$13 = Mth.hsvToRgb($$12, 0.9F, 0.9F);
         long $$14 = SectionPos.blockToSection($$10.asLong());
         if ($$9.add($$14)) {
            DebugRenderer.renderFloatingText(
               $$0,
               $$1,
               $$7.getChunkSource().getLightEngine().getDebugData(LightLayer.SKY, SectionPos.of($$14)),
               (double)SectionPos.sectionToBlockCoord(SectionPos.x($$14), 8),
               (double)SectionPos.sectionToBlockCoord(SectionPos.y($$14), 8),
               (double)SectionPos.sectionToBlockCoord(SectionPos.z($$14), 8),
               -65536,
               0.3F
            );
         }

         if ($$11 != 15) {
            DebugRenderer.renderFloatingText(
               $$0, $$1, String.valueOf($$11), (double)$$10.getX() + 0.5, (double)$$10.getY() + 0.25, (double)$$10.getZ() + 0.5, $$13
            );
         }
      }
   }
}
