package net.minecraft.client.renderer.debug;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugBrainDump;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

public class BrainDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final boolean SHOW_NAME_FOR_ALL = true;
   private static final boolean SHOW_PROFESSION_FOR_ALL = false;
   private static final boolean SHOW_BEHAVIORS_FOR_ALL = false;
   private static final boolean SHOW_ACTIVITIES_FOR_ALL = false;
   private static final boolean SHOW_INVENTORY_FOR_ALL = false;
   private static final boolean SHOW_GOSSIPS_FOR_ALL = false;
   private static final boolean SHOW_HEALTH_FOR_ALL = false;
   private static final boolean SHOW_WANTS_GOLEM_FOR_ALL = true;
   private static final boolean SHOW_ANGER_LEVEL_FOR_ALL = false;
   private static final boolean SHOW_NAME_FOR_SELECTED = true;
   private static final boolean SHOW_PROFESSION_FOR_SELECTED = true;
   private static final boolean SHOW_BEHAVIORS_FOR_SELECTED = true;
   private static final boolean SHOW_ACTIVITIES_FOR_SELECTED = true;
   private static final boolean SHOW_MEMORIES_FOR_SELECTED = true;
   private static final boolean SHOW_INVENTORY_FOR_SELECTED = true;
   private static final boolean SHOW_GOSSIPS_FOR_SELECTED = true;
   private static final boolean SHOW_HEALTH_FOR_SELECTED = true;
   private static final boolean SHOW_WANTS_GOLEM_FOR_SELECTED = true;
   private static final boolean SHOW_ANGER_LEVEL_FOR_SELECTED = true;
   private static final int MAX_RENDER_DIST_FOR_BRAIN_INFO = 30;
   private static final int MAX_TARGETING_DIST = 8;
   private static final float TEXT_SCALE = 0.02F;
   private static final int CYAN = -16711681;
   private static final int GRAY = -3355444;
   private static final int PINK = -98404;
   private static final int ORANGE = -23296;
   private final Minecraft minecraft;
   @Nullable
   private UUID lastLookedAtUuid;

   public BrainDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      this.doRender($$0, $$1, $$2, $$3, $$4, $$5);
      if (!this.minecraft.player.isSpectator()) {
         this.updateLastLookedAtUuid();
      }
   }

   private void doRender(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5) {
      $$5.forEachEntity(DebugSubscriptions.BRAINS, ($$5x, $$6) -> {
         if (this.minecraft.player.closerThan($$5x, 30.0)) {
            this.renderBrainInfo($$0, $$1, $$5x, $$6, $$2, $$3, $$4);
         }
      });
   }

   private void renderBrainInfo(PoseStack $$0, MultiBufferSource $$1, Entity $$2, DebugBrainDump $$3, double $$4, double $$5, double $$6) {
      boolean $$7 = this.isMobSelected($$2);
      int $$8 = 0;
      DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$3.name(), -1, 0.03F);
      ++$$8;
      if ($$7) {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$3.profession() + " " + $$3.xp() + " xp", -1, 0.02F);
         ++$$8;
      }

      if ($$7) {
         int $$9 = $$3.health() < $$3.maxHealth() ? -23296 : -1;
         DebugRenderer.renderTextOverMob(
            $$0,
            $$1,
            $$2,
            $$8,
            "health: " + String.format(Locale.ROOT, "%.1f", $$3.health()) + " / " + String.format(Locale.ROOT, "%.1f", $$3.maxHealth()),
            $$9,
            0.02F
         );
         ++$$8;
      }

      if ($$7 && !$$3.inventory().equals("")) {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$3.inventory(), -98404, 0.02F);
         ++$$8;
      }

      if ($$7) {
         for(String $$10 : $$3.behaviors()) {
            DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$10, -16711681, 0.02F);
            ++$$8;
         }
      }

      if ($$7) {
         for(String $$11 : $$3.activities()) {
            DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$11, -16711936, 0.02F);
            ++$$8;
         }
      }

      if ($$3.wantsGolem()) {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, "Wants Golem", -23296, 0.02F);
         ++$$8;
      }

      if ($$7 && $$3.angerLevel() != -1) {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, "Anger Level: " + $$3.angerLevel(), -98404, 0.02F);
         ++$$8;
      }

      if ($$7) {
         for(String $$12 : $$3.gossips()) {
            if ($$12.startsWith($$3.name())) {
               DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$12, -1, 0.02F);
            } else {
               DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$12, -23296, 0.02F);
            }

            ++$$8;
         }
      }

      if ($$7) {
         for(String $$13 : Lists.reverse($$3.memories())) {
            DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$8, $$13, -3355444, 0.02F);
            ++$$8;
         }
      }
   }

   private boolean isMobSelected(Entity $$0) {
      return Objects.equals(this.lastLookedAtUuid, $$0.getUUID());
   }

   public Map<BlockPos, List<String>> getGhostPois(DebugValueAccess $$0) {
      Map<BlockPos, List<String>> $$1 = Maps.newHashMap();
      $$0.forEachEntity(DebugSubscriptions.BRAINS, ($$1x, $$2) -> {
         for(BlockPos $$3 : Iterables.concat($$2.pois(), $$2.potentialPois())) {
            ((List)$$1.computeIfAbsent($$3, $$0xx -> Lists.newArrayList())).add($$2.name());
         }
      });
      return $$1;
   }

   private void updateLastLookedAtUuid() {
      DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8).ifPresent($$0 -> this.lastLookedAtUuid = $$0.getUUID());
   }
}
