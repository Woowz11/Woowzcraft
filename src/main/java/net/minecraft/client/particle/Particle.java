package net.minecraft.client.particle;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class Particle {
   private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   private static final double MAXIMUM_COLLISION_VELOCITY_SQUARED = Mth.square(100.0);
   protected final ClientLevel level;
   protected double xo;
   protected double yo;
   protected double zo;
   protected double x;
   protected double y;
   protected double z;
   protected double xd;
   protected double yd;
   protected double zd;
   private AABB bb = INITIAL_AABB;
   protected boolean onGround;
   protected boolean hasPhysics = true;
   private boolean stoppedByCollision;
   protected boolean removed;
   protected float bbWidth = 0.6F;
   protected float bbHeight = 1.8F;
   protected final RandomSource random = RandomSource.create();
   protected int age;
   protected int lifetime;
   protected float gravity;
   protected float friction = 0.98F;
   protected boolean speedUpWhenYMotionIsBlocked = false;

   protected Particle(ClientLevel $$0, double $$1, double $$2, double $$3) {
      this.level = $$0;
      this.setSize(0.2F, 0.2F);
      this.setPos($$1, $$2, $$3);
      this.xo = $$1;
      this.yo = $$2;
      this.zo = $$3;
      this.lifetime = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
   }

   public Particle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6) {
      this($$0, $$1, $$2, $$3);
      this.xd = $$4 + (Math.random() * 2.0 - 1.0) * 0.4F;
      this.yd = $$5 + (Math.random() * 2.0 - 1.0) * 0.4F;
      this.zd = $$6 + (Math.random() * 2.0 - 1.0) * 0.4F;
      double $$7 = (Math.random() + Math.random() + 1.0) * 0.15F;
      double $$8 = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
      this.xd = this.xd / $$8 * $$7 * 0.4F;
      this.yd = this.yd / $$8 * $$7 * 0.4F + 0.1F;
      this.zd = this.zd / $$8 * $$7 * 0.4F;
   }

   public Particle setPower(float $$0) {
      this.xd *= (double)$$0;
      this.yd = (this.yd - 0.1F) * (double)$$0 + 0.1F;
      this.zd *= (double)$$0;
      return this;
   }

   public void setParticleSpeed(double $$0, double $$1, double $$2) {
      this.xd = $$0;
      this.yd = $$1;
      this.zd = $$2;
   }

   public Particle scale(float $$0) {
      this.setSize(0.2F * $$0, 0.2F * $$0);
      return this;
   }

   public void setLifetime(int $$0) {
      this.lifetime = $$0;
   }

   public int getLifetime() {
      return this.lifetime;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.yd -= 0.04 * (double)this.gravity;
         this.move(this.xd, this.yd, this.zd);
         if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
         }

         this.xd *= (double)this.friction;
         this.yd *= (double)this.friction;
         this.zd *= (double)this.friction;
         if (this.onGround) {
            this.xd *= 0.7F;
            this.zd *= 0.7F;
         }
      }
   }

   public abstract ParticleRenderType getGroup();

   public String toString() {
      return this.getClass().getSimpleName() + ", Pos (" + this.x + "," + this.y + "," + this.z + "), Age " + this.age;
   }

   public void remove() {
      this.removed = true;
   }

   protected void setSize(float $$0, float $$1) {
      if ($$0 != this.bbWidth || $$1 != this.bbHeight) {
         this.bbWidth = $$0;
         this.bbHeight = $$1;
         AABB $$2 = this.getBoundingBox();
         double $$3 = ($$2.minX + $$2.maxX - (double)$$0) / 2.0;
         double $$4 = ($$2.minZ + $$2.maxZ - (double)$$0) / 2.0;
         this.setBoundingBox(new AABB($$3, $$2.minY, $$4, $$3 + (double)this.bbWidth, $$2.minY + (double)this.bbHeight, $$4 + (double)this.bbWidth));
      }
   }

   public void setPos(double $$0, double $$1, double $$2) {
      this.x = $$0;
      this.y = $$1;
      this.z = $$2;
      float $$3 = this.bbWidth / 2.0F;
      float $$4 = this.bbHeight;
      this.setBoundingBox(new AABB($$0 - (double)$$3, $$1, $$2 - (double)$$3, $$0 + (double)$$3, $$1 + (double)$$4, $$2 + (double)$$3));
   }

   public void move(double $$0, double $$1, double $$2) {
      if (!this.stoppedByCollision) {
         double $$3 = $$0;
         double $$4 = $$1;
         double $$5 = $$2;
         if (this.hasPhysics && ($$0 != 0.0 || $$1 != 0.0 || $$2 != 0.0) && $$0 * $$0 + $$1 * $$1 + $$2 * $$2 < MAXIMUM_COLLISION_VELOCITY_SQUARED) {
            Vec3 $$6 = Entity.collideBoundingBox(null, new Vec3($$0, $$1, $$2), this.getBoundingBox(), this.level, List.of());
            $$0 = $$6.x;
            $$1 = $$6.y;
            $$2 = $$6.z;
         }

         if ($$0 != 0.0 || $$1 != 0.0 || $$2 != 0.0) {
            this.setBoundingBox(this.getBoundingBox().move($$0, $$1, $$2));
            this.setLocationFromBoundingbox();
         }

         if (Math.abs($$4) >= 1.0E-5F && Math.abs($$1) < 1.0E-5F) {
            this.stoppedByCollision = true;
         }

         this.onGround = $$4 != $$1 && $$4 < 0.0;
         if ($$3 != $$0) {
            this.xd = 0.0;
         }

         if ($$5 != $$2) {
            this.zd = 0.0;
         }
      }
   }

   protected void setLocationFromBoundingbox() {
      AABB $$0 = this.getBoundingBox();
      this.x = ($$0.minX + $$0.maxX) / 2.0;
      this.y = $$0.minY;
      this.z = ($$0.minZ + $$0.maxZ) / 2.0;
   }

   protected int getLightColor(float $$0) {
      BlockPos $$1 = BlockPos.containing(this.x, this.y, this.z);
      return this.level.hasChunkAt($$1) ? LevelRenderer.getLightColor(this.level, $$1) : 0;
   }

   public boolean isAlive() {
      return !this.removed;
   }

   public AABB getBoundingBox() {
      return this.bb;
   }

   public void setBoundingBox(AABB $$0) {
      this.bb = $$0;
   }

   public Optional<ParticleLimit> getParticleLimit() {
      return Optional.empty();
   }

   public static record LifetimeAlpha(float startAlpha, float endAlpha, float startAtNormalizedAge, float endAtNormalizedAge) {
      public static final Particle.LifetimeAlpha ALWAYS_OPAQUE = new Particle.LifetimeAlpha(1.0F, 1.0F, 0.0F, 1.0F);

      public boolean isOpaque() {
         return this.startAlpha >= 1.0F && this.endAlpha >= 1.0F;
      }

      public float currentAlphaForAge(int $$0, int $$1, float $$2) {
         if (Mth.equal(this.startAlpha, this.endAlpha)) {
            return this.startAlpha;
         } else {
            float $$3 = Mth.inverseLerp(((float)$$0 + $$2) / (float)$$1, this.startAtNormalizedAge, this.endAtNormalizedAge);
            return Mth.clampedLerp(this.startAlpha, this.endAlpha, $$3);
         }
      }
   }
}
