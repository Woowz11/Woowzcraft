package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;

public class NeighborsUpdateRenderer implements DebugRenderer.SimpleDebugRenderer {
   @Override
   public void render(PoseStack $$0, MultiBufferSource $$1, double $$2, double $$3, double $$4, DebugValueAccess $$5, Frustum $$6) {
      int $$7 = DebugSubscriptions.NEIGHBOR_UPDATES.expireAfterTicks();
      double $$8 = 1.0 / (double)($$7 * 2);
      Map<BlockPos, NeighborsUpdateRenderer.LastUpdate> $$9 = new HashMap();
      $$5.forEachEvent(DebugSubscriptions.NEIGHBOR_UPDATES, ($$1x, $$2x, $$3x) -> {
         long $$4xx = (long)($$3x - $$2x);
         NeighborsUpdateRenderer.LastUpdate $$5xx = (NeighborsUpdateRenderer.LastUpdate)$$9.getOrDefault($$1x, NeighborsUpdateRenderer.LastUpdate.NONE);
         $$9.put($$1x, $$5xx.tryCount((int)$$4xx));
      });
      VertexConsumer $$10 = $$1.getBuffer(RenderType.lines());

      for(Entry<BlockPos, NeighborsUpdateRenderer.LastUpdate> $$11 : $$9.entrySet()) {
         BlockPos $$12 = (BlockPos)$$11.getKey();
         NeighborsUpdateRenderer.LastUpdate $$13 = (NeighborsUpdateRenderer.LastUpdate)$$11.getValue();
         AABB $$14 = new AABB(BlockPos.ZERO)
            .inflate(0.002)
            .deflate($$8 * (double)$$13.age)
            .move((double)$$12.getX(), (double)$$12.getY(), (double)$$12.getZ())
            .move(-$$2, -$$3, -$$4);
         ShapeRenderer.renderLineBox($$0.last(), $$10, $$14.minX, $$14.minY, $$14.minZ, $$14.maxX, $$14.maxY, $$14.maxZ, 1.0F, 1.0F, 1.0F, 1.0F);
      }

      for(Entry<BlockPos, NeighborsUpdateRenderer.LastUpdate> $$15 : $$9.entrySet()) {
         BlockPos $$16 = (BlockPos)$$15.getKey();
         NeighborsUpdateRenderer.LastUpdate $$17 = (NeighborsUpdateRenderer.LastUpdate)$$15.getValue();
         DebugRenderer.renderFloatingText($$0, $$1, String.valueOf($$17.count), $$16.getX(), $$16.getY(), $$16.getZ(), -1);
      }
   }

   static record LastUpdate(int count, int age) {
      final int count;
      final int age;
      static final NeighborsUpdateRenderer.LastUpdate NONE = new NeighborsUpdateRenderer.LastUpdate(0, Integer.MAX_VALUE);

      public NeighborsUpdateRenderer.LastUpdate tryCount(int $$0) {
         if ($$0 == this.age) {
            return new NeighborsUpdateRenderer.LastUpdate(this.count + 1, $$0);
         } else {
            return $$0 < this.age ? new NeighborsUpdateRenderer.LastUpdate(1, $$0) : this;
         }
      }
   }
}
