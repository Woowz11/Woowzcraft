package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SpellParticle extends SingleQuadParticle {
   private static final RandomSource RANDOM = RandomSource.create();
   private final SpriteSet sprites;
   private float originalAlpha = 1.0F;

   SpellParticle(ClientLevel $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6, SpriteSet $$7) {
      super($$0, $$1, $$2, $$3, 0.5 - RANDOM.nextDouble(), $$5, 0.5 - RANDOM.nextDouble(), $$7.first());
      this.friction = 0.96F;
      this.gravity = -0.1F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = $$7;
      this.yd *= 0.2F;
      if ($$4 == 0.0 && $$6 == 0.0) {
         this.xd *= 0.1F;
         this.zd *= 0.1F;
      }

      this.quadSize *= 0.75F;
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
      this.hasPhysics = false;
      this.setSpriteFromAge($$7);
      if (this.isCloseToScopingPlayer()) {
         this.setAlpha(0.0F);
      }
   }

   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.TRANSLUCENT;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      if (this.isCloseToScopingPlayer()) {
         this.alpha = 0.0F;
      } else {
         this.alpha = Mth.lerp(0.05F, this.alpha, this.originalAlpha);
      }
   }

   @Override
   protected void setAlpha(float $$0) {
      super.setAlpha($$0);
      this.originalAlpha = $$0;
   }

   private boolean isCloseToScopingPlayer() {
      Minecraft $$0 = Minecraft.getInstance();
      LocalPlayer $$1 = $$0.player;
      return $$1 != null
         && $$1.getEyePosition().distanceToSqr(this.x, this.y, this.z) <= 9.0
         && $$0.options.getCameraType().isFirstPerson()
         && $$1.isScoping();
   }

   public static class InstantProvider implements ParticleProvider<SpellParticleOption> {
      private final SpriteSet sprite;

      public InstantProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SpellParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SpellParticle $$9 = new SpellParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         $$9.setColor($$0.getRed(), $$0.getGreen(), $$0.getBlue());
         $$9.setPower($$0.getPower());
         return $$9;
      }
   }

   public static class MobEffectProvider implements ParticleProvider<ColorParticleOption> {
      private final SpriteSet sprite;

      public MobEffectProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         ColorParticleOption $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SpellParticle $$9 = new SpellParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         $$9.setColor($$0.getRed(), $$0.getGreen(), $$0.getBlue());
         $$9.setAlpha($$0.getAlpha());
         return $$9;
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         return new SpellParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
      }
   }

   public static class WitchProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public WitchProvider(SpriteSet $$0) {
         this.sprite = $$0;
      }

      public Particle createParticle(
         SimpleParticleType $$0, ClientLevel $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7, RandomSource $$8
      ) {
         SpellParticle $$9 = new SpellParticle($$1, $$2, $$3, $$4, $$5, $$6, $$7, this.sprite);
         float $$10 = $$8.nextFloat() * 0.5F + 0.35F;
         $$9.setColor(1.0F * $$10, 0.0F * $$10, 1.0F * $$10);
         return $$9;
      }
   }
}
