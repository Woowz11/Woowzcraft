package net.minecraft.client.multiplayer;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.phys.Vec3;

public class ClientExplosionTracker {
   private static final int MAX_PARTICLES_PER_TICK = 512;
   private final List<ClientExplosionTracker.ExplosionInfo> explosions = new ArrayList();

   public void track(Vec3 $$0, float $$1, int $$2, WeightedList<ExplosionParticleInfo> $$3) {
      if (!$$3.isEmpty()) {
         this.explosions.add(new ClientExplosionTracker.ExplosionInfo($$0, $$1, $$2, $$3));
      }
   }

   public void tick(ClientLevel $$0) {
      if (Minecraft.getInstance().options.particles().get() != ParticleStatus.ALL) {
         this.explosions.clear();
      } else {
         int $$1 = WeightedRandom.getTotalWeight(this.explosions, ClientExplosionTracker.ExplosionInfo::blockCount);
         int $$2 = Math.min($$1, 512);

         for(int $$3 = 0; $$3 < $$2; ++$$3) {
            WeightedRandom.getRandomItem($$0.getRandom(), this.explosions, $$1, ClientExplosionTracker.ExplosionInfo::blockCount)
               .ifPresent($$1x -> this.addParticle($$0, $$1x));
         }

         this.explosions.clear();
      }
   }

   private void addParticle(ClientLevel $$0, ClientExplosionTracker.ExplosionInfo $$1) {
      RandomSource $$2 = $$0.getRandom();
      Vec3 $$3 = $$1.center();
      Vec3 $$4 = new Vec3((double)($$2.nextFloat() * 2.0F - 1.0F), (double)($$2.nextFloat() * 2.0F - 1.0F), (double)($$2.nextFloat() * 2.0F - 1.0F))
         .normalize();
      float $$5 = (float)Math.cbrt((double)$$2.nextFloat()) * $$1.radius();
      Vec3 $$6 = $$4.scale((double)$$5);
      Vec3 $$7 = $$3.add($$6);
      if ($$0.getBlockState(BlockPos.containing($$7)).isAir()) {
         float $$8 = 0.5F / ($$5 / $$1.radius() + 0.1F) * $$2.nextFloat() * $$2.nextFloat() + 0.3F;
         ExplosionParticleInfo $$9 = (ExplosionParticleInfo)$$1.blockParticles.getRandomOrThrow($$2);
         Vec3 $$10 = $$3.add($$6.scale((double)$$9.scaling()));
         Vec3 $$11 = $$4.scale((double)($$8 * $$9.speed()));
         $$0.addParticle($$9.particle(), $$10.x(), $$10.y(), $$10.z(), $$11.x(), $$11.y(), $$11.z());
      }
   }

   static record ExplosionInfo(Vec3 center, float radius, int blockCount, WeightedList<ExplosionParticleInfo> blockParticles) {
      final WeightedList<ExplosionParticleInfo> blockParticles;
   }
}
