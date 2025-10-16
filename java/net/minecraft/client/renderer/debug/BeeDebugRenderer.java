package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.util.debug.DebugBeeInfo;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugHiveInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

public class BeeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private static final boolean SHOW_GOAL_FOR_ALL_BEES = true;
   private static final boolean SHOW_NAME_FOR_ALL_BEES = true;
   private static final boolean SHOW_HIVE_FOR_ALL_BEES = true;
   private static final boolean SHOW_FLOWER_POS_FOR_ALL_BEES = true;
   private static final boolean SHOW_TRAVEL_TICKS_FOR_ALL_BEES = true;
   private static final boolean SHOW_GOAL_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_NAME_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_HIVE_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_FLOWER_POS_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE = true;
   private static final boolean SHOW_HIVE_MEMBERS = true;
   private static final boolean SHOW_BLACKLISTS = true;
   private static final int MAX_RENDER_DIST_FOR_HIVE_OVERLAY = 30;
   private static final int MAX_RENDER_DIST_FOR_BEE_OVERLAY = 30;
   private static final int MAX_TARGETING_DIST = 8;
   private static final float TEXT_SCALE = 0.02F;
   private static final int ORANGE = -23296;
   private static final int GRAY = -3355444;
   private static final int PINK = -98404;
   private final Minecraft minecraft;
   @Nullable
   private UUID lastLookedAtUuid;

   public BeeDebugRenderer(Minecraft $$0) {
      this.minecraft = $$0;
   }

   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      this.doRender($$0, $$1, $$5);
      if (!this.minecraft.player.isSpectator()) {
         this.updateLastLookedAtUuid();
      }
   }

   private void doRender(PoseStack $$0, MultiBufferSource $$1, DebugValueAccess $$2) {
      BlockPos $$3 = this.getCamera().getBlockPosition();
      $$2.forEachEntity(DebugSubscriptions.BEES, ($$3x, $$4x) -> {
         if (this.minecraft.player.closerThan($$3x, 30.0)) {
            DebugGoalInfo $$5 = $$2.getEntityValue(DebugSubscriptions.GOAL_SELECTORS, $$3x);
            this.renderBeeInfo($$0, $$1, $$3x, $$4x, $$5);
         }
      });
      this.renderFlowerInfos($$0, $$1, $$2);
      Map<BlockPos, Set<UUID>> $$4 = this.createHiveBlacklistMap($$2);
      $$2.forEachBlock(DebugSubscriptions.BEE_HIVES, ($$5, $$6) -> {
         if ($$3.closerThan($$5, 30.0)) {
            highlightHive($$0, $$1, $$5);
            Set<UUID> $$7 = (Set)$$4.getOrDefault($$5, Set.of());
            this.renderHiveInfo($$0, $$1, $$5, $$6, $$7, $$2);
         }
      });
      this.getGhostHives($$2).forEach(($$3x, $$4x) -> {
         if ($$3.closerThan($$3x, 30.0)) {
            this.renderGhostHive($$0, $$1, $$3x, $$4x);
         }
      });
   }

   private Map<BlockPos, Set<UUID>> createHiveBlacklistMap(DebugValueAccess $$0) {
      Map<BlockPos, Set<UUID>> $$1 = new HashMap();
      $$0.forEachEntity(DebugSubscriptions.BEES, ($$1x, $$2) -> {
         for(BlockPos $$3 : $$2.blacklistedHives()) {
            ((Set)$$1.computeIfAbsent($$3, $$0xx -> new HashSet())).add($$1x.getUUID());
         }
      });
      return $$1;
   }

   private void renderFlowerInfos(PoseStack $$0, MultiBufferSource $$1, DebugValueAccess $$2) {
      Map<BlockPos, Set<UUID>> $$3 = new HashMap();
      $$2.forEachEntity(DebugSubscriptions.BEES, ($$1x, $$2x) -> {
         if ($$2x.flowerPos().isPresent()) {
            ((Set)$$3.computeIfAbsent((BlockPos)$$2x.flowerPos().get(), $$0xx -> new HashSet())).add($$1x.getUUID());
         }
      });
      $$3.forEach(($$2x, $$3x) -> {
         Set<String> $$4 = (Set)$$3x.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
         int $$5 = 1;
         DebugRenderer.renderTextOverBlock($$0, $$1, $$4.toString(), $$2x, $$5++, -256, 0.02F);
         DebugRenderer.renderTextOverBlock($$0, $$1, "Flower", $$2x, $$5++, -1, 0.02F);
         float $$6 = 0.05F;
         DebugRenderer.renderFilledBox($$0, $$1, $$2x, 0.05F, 0.8F, 0.8F, 0.0F, 0.3F);
      });
   }

   private static String getBeeUuidsAsString(Collection<UUID> $$0) {
      if ($$0.isEmpty()) {
         return "-";
      } else {
         return $$0.size() > 3
            ? $$0.size() + " bees"
            : ((Set)$$0.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet())).toString();
      }
   }

   private static void highlightHive(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2) {
      float $$3 = 0.05F;
      DebugRenderer.renderFilledBox($$0, $$1, $$2, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
   }

   private void renderGhostHive(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, List<String> $$3) {
      float $$4 = 0.05F;
      DebugRenderer.renderFilledBox($$0, $$1, $$2, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
      DebugRenderer.renderTextOverBlock($$0, $$1, $$3.toString(), $$2, 0, -256, 0.02F);
      DebugRenderer.renderTextOverBlock($$0, $$1, "Ghost Hive", $$2, 1, -65536, 0.02F);
   }

   private void renderHiveInfo(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, DebugHiveInfo $$3, Collection<UUID> $$4, DebugValueAccess $$5) {
      int $$6 = 0;
      if (!$$4.isEmpty()) {
         renderTextOverHive($$0, $$1, "Blacklisted by " + getBeeUuidsAsString($$4), $$2, $$3, $$6++, -65536);
      }

      renderTextOverHive($$0, $$1, "Out: " + getBeeUuidsAsString(this.getHiveMembers($$2, $$5)), $$2, $$3, $$6++, -3355444);
      if ($$3.occupantCount() == 0) {
         renderTextOverHive($$0, $$1, "In: -", $$2, $$3, $$6++, -256);
      } else if ($$3.occupantCount() == 1) {
         renderTextOverHive($$0, $$1, "In: 1 bee", $$2, $$3, $$6++, -256);
      } else {
         renderTextOverHive($$0, $$1, "In: " + $$3.occupantCount() + " bees", $$2, $$3, $$6++, -256);
      }

      renderTextOverHive($$0, $$1, "Honey: " + $$3.honeyLevel(), $$2, $$3, $$6++, -23296);
      renderTextOverHive($$0, $$1, $$3.type().getName().getString() + ($$3.sedated() ? " (sedated)" : ""), $$2, $$3, $$6++, -1);
   }

   private void renderBeeInfo(PoseStack $$0, MultiBufferSource $$1, Entity $$2, DebugBeeInfo $$3, @Nullable DebugGoalInfo $$4) {
      boolean $$5 = this.isBeeSelected($$2);
      int $$6 = 0;
      DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, $$3.toString(), -1, 0.03F);
      if ($$3.hivePos().isEmpty()) {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, "No hive", -98404, 0.02F);
      } else {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, "Hive: " + this.getPosDescription($$2, (BlockPos)$$3.hivePos().get()), -256, 0.02F);
      }

      if ($$3.flowerPos().isEmpty()) {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, "No flower", -98404, 0.02F);
      } else {
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, "Flower: " + this.getPosDescription($$2, (BlockPos)$$3.flowerPos().get()), -256, 0.02F);
      }

      if ($$4 != null) {
         for(DebugGoalInfo.DebugGoal $$7 : $$4.goals()) {
            if ($$7.isRunning()) {
               DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, $$7.name(), -16711936, 0.02F);
            }
         }
      }

      if ($$3.travelTicks() > 0) {
         int $$8 = $$3.travelTicks() < 2400 ? -3355444 : -23296;
         DebugRenderer.renderTextOverMob($$0, $$1, $$2, $$6++, "Travelling: " + $$3.travelTicks() + " ticks", $$8, 0.02F);
      }
   }

   private static void renderTextOverHive(PoseStack $$0, MultiBufferSource $$1, String $$2, BlockPos $$3, DebugHiveInfo $$4, int $$5, int $$6) {
      DebugRenderer.renderTextOverBlock($$0, $$1, $$2, $$3, $$5, $$6, 0.02F);
   }

   private Camera getCamera() {
      return this.minecraft.gameRenderer.getMainCamera();
   }

   private String getPosDescription(Entity $$0, BlockPos $$1) {
      double $$2 = $$1.distToCenterSqr($$0.position());
      double $$3 = (double)Math.round($$2 * 10.0) / 10.0;
      return $$1.toShortString() + " (dist " + $$3 + ")";
   }

   private boolean isBeeSelected(Entity $$0) {
      return Objects.equals(this.lastLookedAtUuid, $$0.getUUID());
   }

   private Collection<UUID> getHiveMembers(BlockPos $$0, DebugValueAccess $$1) {
      Set<UUID> $$2 = new HashSet();
      $$1.forEachEntity(DebugSubscriptions.BEES, ($$2x, $$3) -> {
         if ($$3.hasHive($$0)) {
            $$2.add($$2x.getUUID());
         }
      });
      return $$2;
   }

   private Map<BlockPos, List<String>> getGhostHives(DebugValueAccess $$0) {
      Map<BlockPos, List<String>> $$1 = new HashMap();
      $$0.forEachEntity(DebugSubscriptions.BEES, ($$2, $$3) -> {
         if ($$3.hivePos().isPresent() && $$0.getBlockValue(DebugSubscriptions.BEE_HIVES, (BlockPos)$$3.hivePos().get()) == null) {
            ((List)$$1.computeIfAbsent((BlockPos)$$3.hivePos().get(), $$0xx -> Lists.newArrayList())).add(DebugEntityNameGenerator.getEntityName($$2));
         }
      });
      return $$1;
   }

   private void updateLastLookedAtUuid() {
      DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8).ifPresent($$0 -> this.lastLookedAtUuid = $$0.getUUID());
   }
}
