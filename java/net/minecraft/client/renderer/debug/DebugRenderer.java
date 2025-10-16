package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DebugRenderer {
   private final List<DebugRenderer.SimpleDebugRenderer> opaqueRenderers = new ArrayList();
   private final List<DebugRenderer.SimpleDebugRenderer> translucentRenderers = new ArrayList();
   private long lastDebugEntriesVersion;

   public DebugRenderer() {
      this.refreshRendererList();
   }

   public void refreshRendererList() {
      Minecraft $$0 = Minecraft.getInstance();
      this.opaqueRenderers.clear();
      this.translucentRenderers.clear();
      if ($$0.debugEntries.isCurrentlyEnabled(DebugScreenEntries.CHUNK_BORDERS) && !$$0.showOnlyReducedInfo()) {
         this.opaqueRenderers.add(new ChunkBorderRenderer($$0));
      }

      if ($$0.debugEntries.isCurrentlyEnabled(DebugScreenEntries.CHUNK_SECTION_OCTREE)) {
         this.opaqueRenderers.add(new OctreeDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_PATHFINDING) {
         this.opaqueRenderers.add(new PathfindingRenderer());
      }

      if (SharedConstants.DEBUG_WATER) {
         this.opaqueRenderers.add(new WaterDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_HEIGHTMAP) {
         this.opaqueRenderers.add(new HeightMapRenderer($$0));
      }

      if (SharedConstants.DEBUG_COLLISION) {
         this.opaqueRenderers.add(new CollisionBoxRenderer($$0));
      }

      if (SharedConstants.DEBUG_SUPPORT_BLOCKS) {
         this.opaqueRenderers.add(new SupportBlockRenderer($$0));
      }

      if (SharedConstants.DEBUG_NEIGHBORSUPDATE) {
         this.opaqueRenderers.add(new NeighborsUpdateRenderer());
      }

      if (SharedConstants.DEBUG_EXPERIMENTAL_REDSTONEWIRE_UPDATE_ORDER) {
         this.opaqueRenderers.add(new RedstoneWireOrientationsRenderer());
      }

      if (SharedConstants.DEBUG_STRUCTURES) {
         this.opaqueRenderers.add(new StructureRenderer());
      }

      if (SharedConstants.DEBUG_LIGHT) {
         this.opaqueRenderers.add(new LightDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_SOLID_FACE) {
         this.opaqueRenderers.add(new SolidFaceRenderer($$0));
      }

      if (SharedConstants.DEBUG_VILLAGE_SECTIONS) {
         this.opaqueRenderers.add(new VillageSectionsDebugRenderer());
      }

      if (SharedConstants.DEBUG_BRAIN) {
         this.opaqueRenderers.add(new BrainDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_POI) {
         this.opaqueRenderers.add(new PoiDebugRenderer(new BrainDebugRenderer($$0)));
      }

      if (SharedConstants.DEBUG_BEES) {
         this.opaqueRenderers.add(new BeeDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_RAIDS) {
         this.opaqueRenderers.add(new RaidDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_GOAL_SELECTOR) {
         this.opaqueRenderers.add(new GoalSelectorDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_CHUNKS) {
         this.opaqueRenderers.add(new ChunkDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_GAME_EVENT_LISTENERS) {
         this.opaqueRenderers.add(new GameEventListenerRenderer());
      }

      if (SharedConstants.DEBUG_SKY_LIGHT_SECTIONS) {
         this.opaqueRenderers.add(new LightSectionDebugRenderer($$0, LightLayer.SKY));
      }

      if (SharedConstants.DEBUG_BREEZE_MOB) {
         this.opaqueRenderers.add(new BreezeDebugRenderer($$0));
      }

      if (SharedConstants.DEBUG_ENTITY_BLOCK_INTERSECTION) {
         this.opaqueRenderers.add(new EntityBlockIntersectionDebugRenderer());
      }

      this.translucentRenderers.add(new ChunkCullingDebugRenderer($$0));
   }

   public void render(PoseStack $$0, Frustum $$1, MultiBufferSource.BufferSource $$2, double $$3, double $$4, double $$5, boolean $$6) {
      Minecraft $$7 = Minecraft.getInstance();
      DebugValueAccess $$8 = $$7.getConnection().createDebugValueAccess();
      if ($$7.debugEntries.getCurrentlyEnabledVersion() != this.lastDebugEntriesVersion) {
         this.lastDebugEntriesVersion = $$7.debugEntries.getCurrentlyEnabledVersion();
         this.refreshRendererList();
      }

      for(DebugRenderer.SimpleDebugRenderer $$10 : $$6 ? this.translucentRenderers : this.opaqueRenderers) {
         $$10.render($$0, $$2, $$3, $$4, $$5, $$8, $$1);
      }
   }

   public static Optional<Entity> getTargetedEntity(@Nullable Entity $$0, int $$1) {
      if ($$0 == null) {
         return Optional.empty();
      } else {
         Vec3 $$2 = $$0.getEyePosition();
         Vec3 $$3 = $$0.getViewVector(1.0F).scale((double)$$1);
         Vec3 $$4 = $$2.add($$3);
         AABB $$5 = $$0.getBoundingBox().expandTowards($$3).inflate(1.0);
         int $$6 = $$1 * $$1;
         EntityHitResult $$7 = ProjectileUtil.getEntityHitResult($$0, $$2, $$4, $$5, EntitySelector.CAN_BE_PICKED, (double)$$6);
         if ($$7 == null) {
            return Optional.empty();
         } else {
            return $$2.distanceToSqr($$7.getLocation()) > (double)$$6 ? Optional.empty() : Optional.of($$7.getEntity());
         }
      }
   }

   public static void renderFilledUnitCube(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, float $$3, float $$4, float $$5, float $$6) {
      renderFilledBox($$0, $$1, $$2, $$2.offset(1, 1, 1), $$3, $$4, $$5, $$6);
   }

   public static void renderFilledBox(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, BlockPos $$3, float $$4, float $$5, float $$6, float $$7) {
      Camera $$8 = Minecraft.getInstance().gameRenderer.getMainCamera();
      if ($$8.isInitialized()) {
         Vec3 $$9 = $$8.getPosition().reverse();
         AABB $$10 = AABB.encapsulatingFullBlocks($$2, $$3).move($$9);
         renderFilledBox($$0, $$1, $$10, $$4, $$5, $$6, $$7);
      }
   }

   public static void renderFilledBox(PoseStack $$0, MultiBufferSource $$1, BlockPos $$2, float $$3, float $$4, float $$5, float $$6, float $$7) {
      Camera $$8 = Minecraft.getInstance().gameRenderer.getMainCamera();
      if ($$8.isInitialized()) {
         Vec3 $$9 = $$8.getPosition().reverse();
         AABB $$10 = new AABB($$2).move($$9).inflate((double)$$3);
         renderFilledBox($$0, $$1, $$10, $$4, $$5, $$6, $$7);
      }
   }

   public static void renderFilledBox(PoseStack $$0, MultiBufferSource $$1, AABB $$2, float $$3, float $$4, float $$5, float $$6) {
      renderFilledBox($$0, $$1, $$2.minX, $$2.minY, $$2.minZ, $$2.maxX, $$2.maxY, $$2.maxZ, $$3, $$4, $$5, $$6);
   }

   public static void renderFilledBox(
      PoseStack $$0,
      MultiBufferSource $$1,
      double $$2,
      double $$3,
      double $$4,
      double $$5,
      double $$6,
      double $$7,
      float $$8,
      float $$9,
      float $$10,
      float $$11
   ) {
      VertexConsumer $$12 = $$1.getBuffer(RenderType.debugFilledBox());
      ShapeRenderer.addChainedFilledBoxVertices($$0, $$12, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10, $$11);
   }

   public static void renderTextOverBlock(PoseStack $$0, MultiBufferSource $$1, String $$2, BlockPos $$3, int $$4, int $$5, float $$6) {
      double $$7 = 1.3;
      double $$8 = 0.2;
      double $$9 = (double)$$3.getX() + 0.5;
      double $$10 = (double)$$3.getY() + 1.3 + (double)$$4 * 0.2;
      double $$11 = (double)$$3.getZ() + 0.5;
      renderFloatingText($$0, $$1, $$2, $$9, $$10, $$11, $$5, $$6, true, 0.0F, true);
   }

   public static void renderTextOverMob(PoseStack $$0, MultiBufferSource $$1, Entity $$2, int $$3, String $$4, int $$5, float $$6) {
      double $$7 = 2.4;
      double $$8 = 0.25;
      double $$9 = (double)$$2.getBlockX() + 0.5;
      double $$10 = $$2.getY() + 2.4 + (double)$$3 * 0.25;
      double $$11 = (double)$$2.getBlockZ() + 0.5;
      float $$12 = 0.5F;
      renderFloatingText($$0, $$1, $$4, $$9, $$10, $$11, $$5, $$6, false, 0.5F, true);
   }

   public static void renderFloatingText(PoseStack $$0, MultiBufferSource $$1, String $$2, int $$3, int $$4, int $$5, int $$6) {
      renderFloatingText($$0, $$1, $$2, (double)$$3 + 0.5, (double)$$4 + 0.5, (double)$$5 + 0.5, $$6);
   }

   public static void renderFloatingText(PoseStack $$0, MultiBufferSource $$1, String $$2, double $$3, double $$4, double $$5, int $$6) {
      renderFloatingText($$0, $$1, $$2, $$3, $$4, $$5, $$6, 0.02F);
   }

   public static void renderFloatingText(PoseStack $$0, MultiBufferSource $$1, String $$2, double $$3, double $$4, double $$5, int $$6, float $$7) {
      renderFloatingText($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, true, 0.0F, false);
   }

   public static void renderFloatingText(
      PoseStack $$0, MultiBufferSource $$1, String $$2, double $$3, double $$4, double $$5, int $$6, float $$7, boolean $$8, float $$9, boolean $$10
   ) {
      Minecraft $$11 = Minecraft.getInstance();
      Camera $$12 = $$11.gameRenderer.getMainCamera();
      if ($$12.isInitialized() && $$11.getEntityRenderDispatcher().options != null) {
         Font $$13 = $$11.font;
         double $$14 = $$12.getPosition().x;
         double $$15 = $$12.getPosition().y;
         double $$16 = $$12.getPosition().z;
         $$0.pushPose();
         $$0.translate((float)($$3 - $$14), (float)($$4 - $$15) + 0.07F, (float)($$5 - $$16));
         $$0.mulPose($$12.rotation());
         $$0.scale($$7, -$$7, $$7);
         float $$17 = $$8 ? (float)(-$$13.width($$2)) / 2.0F : 0.0F;
         $$17 -= $$9 / $$7;
         $$13.drawInBatch($$2, $$17, 0.0F, $$6, false, $$0.last().pose(), $$1, $$10 ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, 0, 15728880);
         $$0.popPose();
      }
   }

   private static Vec3 mixColor(float $$0) {
      float $$1 = 5.99999F;
      int $$2 = (int)(Mth.clamp($$0, 0.0F, 1.0F) * 5.99999F);
      float $$3 = $$0 * 5.99999F - (float)$$2;

      return switch($$2) {
         case 0 -> new Vec3(1.0, (double)$$3, 0.0);
         case 1 -> new Vec3((double)(1.0F - $$3), 1.0, 0.0);
         case 2 -> new Vec3(0.0, 1.0, (double)$$3);
         case 3 -> new Vec3(0.0, 1.0 - (double)$$3, 1.0);
         case 4 -> new Vec3((double)$$3, 0.0, 1.0);
         case 5 -> new Vec3(1.0, 0.0, 1.0 - (double)$$3);
         default -> throw new IllegalStateException("Unexpected value: " + $$2);
      };
   }

   private static Vec3 shiftHue(float $$0, float $$1, float $$2, float $$3) {
      Vec3 $$4 = mixColor($$3).scale((double)$$0);
      Vec3 $$5 = mixColor(($$3 + 0.33333334F) % 1.0F).scale((double)$$1);
      Vec3 $$6 = mixColor(($$3 + 0.6666667F) % 1.0F).scale((double)$$2);
      Vec3 $$7 = $$4.add($$5).add($$6);
      double $$8 = Math.max(Math.max(1.0, $$7.x), Math.max($$7.y, $$7.z));
      return new Vec3($$7.x / $$8, $$7.y / $$8, $$7.z / $$8);
   }

   public static void renderVoxelShape(
      PoseStack $$0, VertexConsumer $$1, VoxelShape $$2, double $$3, double $$4, double $$5, float $$6, float $$7, float $$8, float $$9, boolean $$10
   ) {
      List<AABB> $$11 = $$2.toAabbs();
      if (!$$11.isEmpty()) {
         int $$12 = $$10 ? $$11.size() : $$11.size() * 8;
         ShapeRenderer.renderShape($$0, $$1, Shapes.create((AABB)$$11.get(0)), $$3, $$4, $$5, ARGB.colorFromFloat($$9, $$6, $$7, $$8));

         for(int $$13 = 1; $$13 < $$11.size(); ++$$13) {
            AABB $$14 = (AABB)$$11.get($$13);
            float $$15 = (float)$$13 / (float)$$12;
            Vec3 $$16 = shiftHue($$6, $$7, $$8, $$15);
            ShapeRenderer.renderShape($$0, $$1, Shapes.create($$14), $$3, $$4, $$5, ARGB.colorFromFloat($$9, (float)$$16.x, (float)$$16.y, (float)$$16.z));
         }
      }
   }

   public interface SimpleDebugRenderer {
      void render(PoseStack var1, MultiBufferSource var2, double var3, double var5, double var7, DebugValueAccess var9, Frustum var10);
   }
}
