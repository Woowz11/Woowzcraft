package net.minecraft.client.gui.contextualbar;

import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.PartialTickSupplier;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;

public class LocatorBarRenderer implements ContextualBarRenderer {
   private static final ResourceLocation LOCATOR_BAR_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/locator_bar_background");
   private static final ResourceLocation LOCATOR_BAR_ARROW_UP = ResourceLocation.withDefaultNamespace("hud/locator_bar_arrow_up");
   private static final ResourceLocation LOCATOR_BAR_ARROW_DOWN = ResourceLocation.withDefaultNamespace("hud/locator_bar_arrow_down");
   private static final int DOT_SIZE = 9;
   private static final int VISIBLE_DEGREE_RANGE = 60;
   private static final int ARROW_WIDTH = 7;
   private static final int ARROW_HEIGHT = 5;
   private static final int ARROW_LEFT = 1;
   private static final int ARROW_PADDING = 1;
   private final Minecraft minecraft;

   public LocatorBarRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void renderBackground(GuiGraphics $$0, DeltaTracker $$1) {
      $$0.blitSprite(RenderPipelines.GUI_TEXTURED, LOCATOR_BAR_BACKGROUND, this.left(this.minecraft.getWindow()), this.top(this.minecraft.getWindow()), 182, 5);
   }

   @Override
   public void render(GuiGraphics $$0, DeltaTracker $$1) {
      int $$2 = this.top(this.minecraft.getWindow());
      Entity $$3 = this.minecraft.getCameraEntity();
      if ($$3 != null) {
         Level $$4 = $$3.level();
         TickRateManager $$5 = $$4.tickRateManager();
         PartialTickSupplier $$6 = $$2x -> $$1.getGameTimeDeltaPartialTick(!$$5.isEntityFrozen($$2x));
         this.minecraft
            .player
            .connection
            .getWaypointManager()
            .forEachWaypoint(
               $$3,
               $$5x -> {
                  if (!$$5x.id().left().map($$1xx -> $$1xx.equals($$3.getUUID())).orElse(false)) {
                     double $$6xx = $$5x.yawAngleToCamera($$4, this.minecraft.gameRenderer.getMainCamera(), $$6);
                     if (!($$6xx <= -60.0) && !($$6xx > 60.0)) {
                        int $$7 = Mth.ceil((float)($$0.guiWidth() - 9) / 2.0F);
                        Waypoint.Icon $$8 = $$5x.icon();
                        WaypointStyle $$9 = this.minecraft.getWaypointStyles().get($$8.style);
                        float $$10 = Mth.sqrt((float)$$5x.distanceSquared($$3));
                        ResourceLocation $$11 = $$9.sprite($$10);
                        int $$12 = $$8.color
                           .orElseGet(
                              () -> $$5x.id()
                                    .map(
                                       $$0xxx -> ARGB.setBrightness(ARGB.color(255, $$0xxx.hashCode()), 0.9F),
                                       $$0xxx -> ARGB.setBrightness(ARGB.color(255, $$0xxx.hashCode()), 0.9F)
                                    )
                           );
                        int $$13 = Mth.floor($$6xx * 173.0 / 2.0 / 60.0);
                        $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$11, $$7 + $$13, $$2 - 2, 9, 9, $$12);
                        TrackedWaypoint.PitchDirection $$14 = $$5x.pitchDirectionToCamera($$4, this.minecraft.gameRenderer, $$6);
                        if ($$14 != TrackedWaypoint.PitchDirection.NONE) {
                           int $$15;
                           ResourceLocation $$16;
                           if ($$14 == TrackedWaypoint.PitchDirection.DOWN) {
                              $$15 = 6;
                              $$16 = LOCATOR_BAR_ARROW_DOWN;
                           } else {
                              $$15 = -6;
                              $$16 = LOCATOR_BAR_ARROW_UP;
                           }
      
                           $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$16, $$7 + $$13 + 1, $$2 + $$15, 7, 5);
                        }
                     }
                  }
               }
            );
      }
   }
}
