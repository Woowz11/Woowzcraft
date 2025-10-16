package net.minecraft.client.waypoints;

import com.mojang.datafixers.util.Either;
import java.util.Comparator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.TrackedWaypointManager;

public class ClientWaypointManager implements TrackedWaypointManager {
   private final Map<Either<UUID, String>, TrackedWaypoint> waypoints = new ConcurrentHashMap();

   public void trackWaypoint(TrackedWaypoint $$0) {
      this.waypoints.put($$0.id(), $$0);
   }

   public void updateWaypoint(TrackedWaypoint $$0) {
      ((TrackedWaypoint)this.waypoints.get($$0.id())).update($$0);
   }

   public void untrackWaypoint(TrackedWaypoint $$0) {
      this.waypoints.remove($$0.id());
   }

   public boolean hasWaypoints() {
      return !this.waypoints.isEmpty();
   }

   public void forEachWaypoint(Entity $$0, Consumer<TrackedWaypoint> $$1) {
      this.waypoints.values().stream().sorted(Comparator.comparingDouble($$1x -> $$1x.distanceSquared($$0)).reversed()).forEachOrdered($$1);
   }
}
