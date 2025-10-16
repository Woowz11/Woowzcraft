package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

public class GoalSelectorDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final int MAX_RENDER_DIST = 160;
   private final Minecraft minecraft;

   public GoalSelectorDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      Camera $$7 = this.minecraft.gameRenderer.getMainCamera();
      BlockPos $$8 = BlockPos.containing($$7.getPosition().x, 0.0, $$7.getPosition().z);
      $$5.forEachEntity(DebugSubscriptions.GOAL_SELECTORS, ($$3x, $$4x) -> {
         if ($$8.closerThan($$3x.blockPosition(), 160.0)) {
            for(int $$5xx = 0; $$5xx < $$4x.goals().size(); ++$$5xx) {
               DebugGoalInfo.DebugGoal $$6xx = (DebugGoalInfo.DebugGoal)$$4x.goals().get($$5xx);
               double $$7xx = (double)$$3x.getBlockX() + 0.5;
               double $$8xx = $$3x.getY() + 2.0 + (double)$$5xx * 0.25;
               double $$9 = (double)$$3x.getBlockZ() + 0.5;
               int $$10 = $$6xx.isRunning() ? -16711936 : -3355444;
               DebugRenderer.renderFloatingText($$0, $$1, $$6xx.name(), $$7xx, $$8xx, $$9, $$10);
            }
         }
      });
   }
}
