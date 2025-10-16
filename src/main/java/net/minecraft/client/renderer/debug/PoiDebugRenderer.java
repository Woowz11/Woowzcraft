package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.util.debug.DebugBrainDump;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

public class PoiDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int MAX_RENDER_DIST_FOR_POI_INFO = 30;
   private static final float TEXT_SCALE = 0.02F;
   private static final int ORANGE = -23296;
   private final BrainDebugRenderer brainRenderer;

   public PoiDebugRenderer(BrainDebugRenderer $$0) {
      this.brainRenderer = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      BlockPos $$7 = BlockPos.containing($$2, $$3, $$4);
      $$5.forEachBlock(DebugSubscriptions.POIS, ($$4x, $$5x) -> {
         if ($$7.closerThan($$4x, 30.0)) {
            highlightPoi($$0, $$1, $$4x);
            this.renderPoiInfo($$0, $$1, $$5x, $$5);
         }
      });
      this.brainRenderer.getGhostPois($$5).forEach(($$4x, $$5x) -> {
         if ($$5.getBlockValue(DebugSubscriptions.POIS, $$4x) == null) {
            if ($$7.closerThan($$4x, 30.0)) {
               this.renderGhostPoi($$0, $$1, $$4x, $$5x);
            }
         }
      });
   }

   private static void highlightPoi(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2) {
      float $$3 = 0.05F;
      DebugRenderer.renderFilledBox($$0, $$1, $$2, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
   }

   private void renderGhostPoi(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, List<String> $$3) {
      float $$4 = 0.05F;
      DebugRenderer.renderFilledBox($$0, $$1, $$2, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
      DebugRenderer.renderTextOverBlock($$0, $$1, $$3.toString(), $$2, 0, -256, 0.02F);
      DebugRenderer.renderTextOverBlock($$0, $$1, "Ghost POI", $$2, 1, -65536, 0.02F);
   }

   private void renderPoiInfo(PoseStack $$0, MultiBufferSource $$1, DebugPoiInfo $$2, DebugValueAccess $$3) {
      int $$4 = 0;
      if (SharedConstants.DEBUG_BRAIN) {
         List<String> $$5 = this.getTicketHolderNames($$2, false, $$3);
         if ($$5.size() < 4) {
            renderTextOverPoi($$0, $$1, "Owners: " + $$5, $$2, $$4, -256);
         } else {
            renderTextOverPoi($$0, $$1, $$5.size() + " ticket holders", $$2, $$4, -256);
         }

         ++$$4;
         List<String> $$6 = this.getTicketHolderNames($$2, true, $$3);
         if ($$6.size() < 4) {
            renderTextOverPoi($$0, $$1, "Candidates: " + $$6, $$2, $$4, -23296);
         } else {
            renderTextOverPoi($$0, $$1, $$6.size() + " potential owners", $$2, $$4, -23296);
         }

         ++$$4;
      }

      renderTextOverPoi($$0, $$1, "Free tickets: " + $$2.freeTicketCount(), $$2, $$4, -256);
      renderTextOverPoi($$0, $$1, $$2.poiType().getRegisteredName(), $$2, ++$$4, -1);
   }

   private static void renderTextOverPoi(PoseStack $$0, MultiBufferSource $$1, String $$2, DebugPoiInfo $$3, int $$4, int $$5) {
      DebugRenderer.renderTextOverBlock($$0, $$1, $$2, $$3.pos(), $$4, $$5, 0.02F);
   }

   private List<String> getTicketHolderNames(DebugPoiInfo $$0, boolean $$1, DebugValueAccess $$2) {
      List<String> $$3 = new ArrayList();
      $$2.forEachEntity(DebugSubscriptions.BRAINS, ($$3x, $$4) -> {
         boolean $$5 = $$1 ? $$4.hasPotentialPoi($$0.pos()) : $$4.hasPoi($$0.pos());
         if ($$5) {
            $$3.add(DebugEntityNameGenerator.getEntityName($$3x.getUUID()));
         }
      });
      return $$3;
   }
}
