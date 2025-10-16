package net.minecraft.client.particle;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.ParticlesRenderState;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.Entity;

public class ParticleEngine {
   private static final List<ParticleRenderType> RENDER_ORDER = List.of(
      ParticleRenderType.SINGLE_QUADS, ParticleRenderType.ITEM_PICKUP, ParticleRenderType.ELDER_GUARDIANS
   );
   protected ClientLevel level;
   private final Map<ParticleRenderType, ParticleGroup<?>> particles = Maps.newIdentityHashMap();
   private final Queue<TrackingEmitter> trackingEmitters = Queues.<TrackingEmitter>newArrayDeque();
   private final Queue<Particle> particlesToAdd = Queues.<Particle>newArrayDeque();
   private final Object2IntOpenHashMap<ParticleLimit> trackedParticleCounts = new Object2IntOpenHashMap();
   private final ParticleResources resourceManager;
   private final RandomSource random = RandomSource.create();

   public ParticleEngine(ClientLevel $$0, ParticleResources $$1) {
      this.level = $$0;
      this.resourceManager = $$1;
   }

   public void createTrackingEmitter(Entity $$0, ParticleOptions $$1) {
      this.trackingEmitters.add(new TrackingEmitter(this.level, $$0, $$1));
   }

   public void createTrackingEmitter(Entity $$0, ParticleOptions $$1, int $$2) {
      this.trackingEmitters.add(new TrackingEmitter(this.level, $$0, $$1, $$2));
   }

   @Nullable
   public Particle createParticle(ParticleOptions $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6) {
      Particle $$7 = this.makeParticle($$0, $$1, $$2, $$3, $$4, $$5, $$6);
      if ($$7 != null) {
         this.add($$7);
         return $$7;
      } else {
         return null;
      }
   }

   @Nullable
   private <T extends ParticleOptions> Particle makeParticle(T $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6) {
      ParticleProvider<T> $$7 = (ParticleProvider)this.resourceManager.getProviders().get(BuiltInRegistries.PARTICLE_TYPE.getId($$0.getType()));
      return $$7 == null ? null : $$7.createParticle($$0, this.level, $$1, $$2, $$3, $$4, $$5, $$6, this.random);
   }

   public void add(Particle $$0) {
      Optional<ParticleLimit> $$1 = $$0.getParticleLimit();
      if ($$1.isPresent()) {
         if (this.hasSpaceInParticleLimit((ParticleLimit)$$1.get())) {
            this.particlesToAdd.add($$0);
            this.updateCount((ParticleLimit)$$1.get(), 1);
         }
      } else {
         this.particlesToAdd.add($$0);
      }
   }

   public void tick() {
      this.particles.forEach(($$0, $$1x) -> {
         Profiler.get().push($$0.name());
         $$1x.tickParticles();
         Profiler.get().pop();
      });
      if (!this.trackingEmitters.isEmpty()) {
         List<TrackingEmitter> $$0 = Lists.<TrackingEmitter>newArrayList();

         for(TrackingEmitter $$1 : this.trackingEmitters) {
            $$1.tick();
            if (!$$1.isAlive()) {
               $$0.add($$1);
            }
         }

         this.trackingEmitters.removeAll($$0);
      }

      Particle $$2;
      if (!this.particlesToAdd.isEmpty()) {
         while(($$2 = (Particle)this.particlesToAdd.poll()) != null) {
            ((ParticleGroup)this.particles.computeIfAbsent($$2.getGroup(), this::createParticleGroup)).add($$2);
         }
      }
   }

   private ParticleGroup<?> createParticleGroup(ParticleRenderType $$0) {
      if ($$0 == ParticleRenderType.ITEM_PICKUP) {
         return new ItemPickupParticleGroup(this);
      } else if ($$0 == ParticleRenderType.ELDER_GUARDIANS) {
         return new ElderGuardianParticleGroup(this);
      } else {
         return (ParticleGroup<?>)($$0 == ParticleRenderType.NO_RENDER ? new NoRenderParticleGroup(this) : new QuadParticleGroup(this, $$0));
      }
   }

   protected void updateCount(ParticleLimit $$0, int $$1) {
      this.trackedParticleCounts.addTo($$0, $$1);
   }

   public void extract(ParticlesRenderState $$0, Frustum $$1, Camera $$2, float $$3) {
      for(ParticleRenderType $$4 : RENDER_ORDER) {
         ParticleGroup<?> $$5 = (ParticleGroup)this.particles.get($$4);
         if ($$5 != null && !$$5.isEmpty()) {
            $$0.add($$5.extractRenderState($$1, $$2, $$3));
         }
      }
   }

   public void setLevel(@Nullable ClientLevel $$0) {
      this.level = $$0;
      this.clearParticles();
      this.trackingEmitters.clear();
   }

   public String countParticles() {
      return String.valueOf(this.particles.values().stream().mapToInt(ParticleGroup::size).sum());
   }

   private boolean hasSpaceInParticleLimit(ParticleLimit $$0) {
      return this.trackedParticleCounts.getInt($$0) < $$0.limit();
   }

   public void clearParticles() {
      this.particles.clear();
      this.particlesToAdd.clear();
      this.trackingEmitters.clear();
      this.trackedParticleCounts.clear();
   }
}
