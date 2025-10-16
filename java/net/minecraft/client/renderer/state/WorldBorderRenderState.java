package net.minecraft.client.renderer.state;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Direction;

public class WorldBorderRenderState {
   public double minX;
   public double maxX;
   public double minZ;
   public double maxZ;
   public int tint;
   public double alpha;

   public List<WorldBorderRenderState.DistancePerDirection> closestBorder(double $$0, double $$1) {
      WorldBorderRenderState.DistancePerDirection[] $$2 = new WorldBorderRenderState.DistancePerDirection[]{
         new WorldBorderRenderState.DistancePerDirection(Direction.NORTH, $$1 - this.minZ),
         new WorldBorderRenderState.DistancePerDirection(Direction.SOUTH, this.maxZ - $$1),
         new WorldBorderRenderState.DistancePerDirection(Direction.WEST, $$0 - this.minX),
         new WorldBorderRenderState.DistancePerDirection(Direction.EAST, this.maxX - $$0)
      };
      return Arrays.stream($$2).sorted(Comparator.comparingDouble($$0x -> $$0x.distance)).toList();
   }

   public void reset() {
      this.alpha = 0.0;
   }

   public static record DistancePerDirection(Direction direction, double distance) {
      final double distance;
   }
}
