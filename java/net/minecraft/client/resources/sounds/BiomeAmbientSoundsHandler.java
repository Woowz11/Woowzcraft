package net.minecraft.client.resources.sounds;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.AmbientAdditionsSettings;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;

public class BiomeAmbientSoundsHandler implements AmbientSoundHandler {
   private static final int LOOP_SOUND_CROSS_FADE_TIME = 40;
   private static final float SKY_MOOD_RECOVERY_RATE = 0.001F;
   private final LocalPlayer player;
   private final SoundManager soundManager;
   private final BiomeManager biomeManager;
   private final RandomSource random;
   private final Object2ObjectArrayMap<Biome, BiomeAmbientSoundsHandler.LoopSoundInstance> loopSounds = new Object2ObjectArrayMap<>();
   private Optional<AmbientMoodSettings> moodSettings = Optional.empty();
   private Optional<AmbientAdditionsSettings> additionsSettings = Optional.empty();
   private float moodiness;
   @Nullable
   private Biome previousBiome;

   public BiomeAmbientSoundsHandler(LocalPlayer $$0, SoundManager $$1, BiomeManager $$2) {
      this.random = $$0.level().getRandom();
      this.player = $$0;
      this.soundManager = $$1;
      this.biomeManager = $$2;
   }

   public float getMoodiness() {
      return this.moodiness;
   }

   @Override
   public void tick() {
      this.loopSounds.values().removeIf(AbstractTickableSoundInstance::isStopped);
      Biome $$0 = this.biomeManager.getNoiseBiomeAtPosition(this.player.getX(), this.player.getY(), this.player.getZ()).value();
      if ($$0 != this.previousBiome) {
         this.previousBiome = $$0;
         this.moodSettings = $$0.getAmbientMood();
         this.additionsSettings = $$0.getAmbientAdditions();
         this.loopSounds.values().forEach(BiomeAmbientSoundsHandler.LoopSoundInstance::fadeOut);
         $$0.getAmbientLoop().ifPresent($$1 -> this.loopSounds.compute($$0, ($$1x, $$2) -> {
               if ($$2 == null) {
                  $$2 = new BiomeAmbientSoundsHandler.LoopSoundInstance((SoundEvent)$$1.value());
                  this.soundManager.play($$2);
               }

               $$2.fadeIn();
               return $$2;
            }));
      }

      this.additionsSettings.ifPresent($$0x -> {
         if (this.random.nextDouble() < $$0x.getTickChance()) {
            this.soundManager.play(SimpleSoundInstance.forAmbientAddition((SoundEvent)$$0x.getSoundEvent().value()));
         }
      });
      this.moodSettings
         .ifPresent(
            $$0x -> {
               Level $$1 = this.player.level();
               int $$2 = $$0x.getBlockSearchExtent() * 2 + 1;
               BlockPos $$3 = BlockPos.containing(
                  this.player.getX() + (double)this.random.nextInt($$2) - (double)$$0x.getBlockSearchExtent(),
                  this.player.getEyeY() + (double)this.random.nextInt($$2) - (double)$$0x.getBlockSearchExtent(),
                  this.player.getZ() + (double)this.random.nextInt($$2) - (double)$$0x.getBlockSearchExtent()
               );
               int $$4 = $$1.getBrightness(LightLayer.SKY, $$3);
               if ($$4 > 0) {
                  this.moodiness -= (float)$$4 / 15.0F * 0.001F;
               } else {
                  this.moodiness -= (float)($$1.getBrightness(LightLayer.BLOCK, $$3) - 1) / (float)$$0x.getTickDelay();
               }
      
               if (this.moodiness >= 1.0F) {
                  double $$5 = (double)$$3.getX() + 0.5;
                  double $$6 = (double)$$3.getY() + 0.5;
                  double $$7 = (double)$$3.getZ() + 0.5;
                  double $$8 = $$5 - this.player.getX();
                  double $$9 = $$6 - this.player.getEyeY();
                  double $$10 = $$7 - this.player.getZ();
                  double $$11 = Math.sqrt($$8 * $$8 + $$9 * $$9 + $$10 * $$10);
                  double $$12 = $$11 + $$0x.getSoundPositionOffset();
                  SimpleSoundInstance $$13 = SimpleSoundInstance.forAmbientMood(
                     (SoundEvent)$$0x.getSoundEvent().value(),
                     this.random,
                     this.player.getX() + $$8 / $$11 * $$12,
                     this.player.getEyeY() + $$9 / $$11 * $$12,
                     this.player.getZ() + $$10 / $$11 * $$12
                  );
                  this.soundManager.play($$13);
                  this.moodiness = 0.0F;
               } else {
                  this.moodiness = Math.max(this.moodiness, 0.0F);
               }
            }
         );
   }

   public static class LoopSoundInstance extends AbstractTickableSoundInstance {
      private int fadeDirection;
      private int fade;

      public LoopSoundInstance(SoundEvent $$0) {
         super($$0, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
         this.looping = true;
         this.delay = 0;
         this.volume = 1.0F;
         this.relative = true;
      }

      @Override
      public void tick() {
         if (this.fade < 0) {
            this.stop();
         }

         this.fade += this.fadeDirection;
         this.volume = Mth.clamp((float)this.fade / 40.0F, 0.0F, 1.0F);
      }

      public void fadeOut() {
         this.fade = Math.min(this.fade, 40);
         this.fadeDirection = -1;
      }

      public void fadeIn() {
         this.fade = Math.max(0, this.fade);
         this.fadeDirection = 1;
      }
   }
}
