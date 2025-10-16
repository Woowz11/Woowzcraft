package net.minecraft.client.sounds;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.Library;
import com.mojang.blaze3d.audio.Listener;
import com.mojang.blaze3d.audio.ListenerTransform;
import com.mojang.blaze3d.audio.SoundBuffer;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class SoundEngine {
   private static final Marker MARKER = MarkerFactory.getMarker("SOUNDS");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float PITCH_MIN = 0.5F;
   private static final float PITCH_MAX = 2.0F;
   private static final float VOLUME_MIN = 0.0F;
   private static final float VOLUME_MAX = 1.0F;
   private static final int MIN_SOURCE_LIFETIME = 20;
   private static final Set<ResourceLocation> ONLY_WARN_ONCE = Sets.<ResourceLocation>newHashSet();
   private static final long DEFAULT_DEVICE_CHECK_INTERVAL_MS = 1000L;
   public static final String MISSING_SOUND = "FOR THE DEBUG!";
   public static final String OPEN_AL_SOFT_PREFIX = "OpenAL Soft on ";
   public static final int OPEN_AL_SOFT_PREFIX_LENGTH = "OpenAL Soft on ".length();
   private final MusicManager musicManager;
   private final SoundManager soundManager;
   private final Options options;
   private boolean loaded;
   private final Library library = new Library();
   private final Listener listener = this.library.getListener();
   private final SoundBufferLibrary soundBuffers;
   private final SoundEngineExecutor executor = new SoundEngineExecutor();
   private final ChannelAccess channelAccess = new ChannelAccess(this.library, this.executor);
   private int tickCount;
   private long lastDeviceCheckTime;
   private final AtomicReference<SoundEngine.DeviceCheckState> devicePoolState = new AtomicReference(SoundEngine.DeviceCheckState.NO_CHANGE);
   private final Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel = Maps.<SoundInstance, ChannelAccess.ChannelHandle>newHashMap();
   private final Multimap<SoundSource, SoundInstance> instanceBySource = HashMultimap.create();
   private final List<TickableSoundInstance> tickingSounds = Lists.<TickableSoundInstance>newArrayList();
   private final Map<SoundInstance, Integer> queuedSounds = Maps.newHashMap();
   private final Map<SoundInstance, Integer> soundDeleteTime = Maps.newHashMap();
   private final List<SoundEventListener> listeners = Lists.<SoundEventListener>newArrayList();
   private final List<TickableSoundInstance> queuedTickableSounds = Lists.<TickableSoundInstance>newArrayList();
   private final List<Sound> preloadQueue = Lists.<Sound>newArrayList();

   public SoundEngine(MusicManager $$0, SoundManager $$1, Options $$2, ResourceProvider $$3) {
      this.musicManager = $$0;
      this.soundManager = $$1;
      this.options = $$2;
      this.soundBuffers = new SoundBufferLibrary($$3);
   }

   public void reload() {
      ONLY_WARN_ONCE.clear();

      for(SoundEvent $$0 : BuiltInRegistries.SOUND_EVENT) {
         if ($$0 != SoundEvents.EMPTY) {
            ResourceLocation $$1 = $$0.location();
            if (this.soundManager.getSoundEvent($$1) == null) {
               LOGGER.warn("Missing sound for event: {}", BuiltInRegistries.SOUND_EVENT.getKey($$0));
               ONLY_WARN_ONCE.add($$1);
            }
         }
      }

      this.destroy();
      this.loadLibrary();
   }

   private synchronized void loadLibrary() {
      if (!this.loaded) {
         try {
            String $$0 = (String)this.options.soundDevice().get();
            this.library.init("".equals($$0) ? null : $$0, this.options.directionalAudio().get());
            this.listener.reset();
            this.soundBuffers.preload(this.preloadQueue).thenRun(this.preloadQueue::clear);
            this.loaded = true;
            LOGGER.info(MARKER, "Sound engine started");
         } catch (RuntimeException var2) {
            LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", var2);
         }
      }
   }

   public void updateCategoryVolume(SoundSource $$0) {
      if (this.loaded) {
         if (($$0 == SoundSource.MASTER || $$0 == SoundSource.MUSIC) && this.options.getFinalSoundSourceVolume(SoundSource.MUSIC) > 0.0F) {
            this.musicManager.showNowPlayingToastIfNeeded();
         }

         this.instanceToChannel.forEach(($$0x, $$1) -> {
            float $$2 = this.calculateVolume($$0x);
            $$1.execute($$1x -> $$1x.setVolume($$2));
         });
      }
   }

   public void destroy() {
      if (this.loaded) {
         this.stopAll();
         this.soundBuffers.clear();
         this.library.cleanup();
         this.loaded = false;
      }
   }

   public void emergencyShutdown() {
      if (this.loaded) {
         this.library.cleanup();
      }
   }

   public void stop(SoundInstance $$0) {
      if (this.loaded) {
         ChannelAccess.ChannelHandle $$1 = (ChannelAccess.ChannelHandle)this.instanceToChannel.get($$0);
         if ($$1 != null) {
            $$1.execute(Channel::stop);
         }
      }
   }

   public void setVolume(SoundInstance $$0, float $$1) {
      if (this.loaded) {
         ChannelAccess.ChannelHandle $$2 = (ChannelAccess.ChannelHandle)this.instanceToChannel.get($$0);
         if ($$2 != null) {
            $$2.execute($$2x -> $$2x.setVolume($$1 * this.calculateVolume($$0)));
         }
      }
   }

   public void stopAll() {
      if (this.loaded) {
         this.executor.shutDown();
         this.instanceToChannel.clear();
         this.channelAccess.clear();
         this.queuedSounds.clear();
         this.tickingSounds.clear();
         this.instanceBySource.clear();
         this.soundDeleteTime.clear();
         this.queuedTickableSounds.clear();
         this.executor.startUp();
      }
   }

   public void addEventListener(SoundEventListener $$0) {
      this.listeners.add($$0);
   }

   public void removeEventListener(SoundEventListener $$0) {
      this.listeners.remove($$0);
   }

   private boolean shouldChangeDevice() {
      if (this.library.isCurrentDeviceDisconnected()) {
         LOGGER.info("Audio device was lost!");
         return true;
      } else {
         long $$0 = Util.getMillis();
         boolean $$1 = $$0 - this.lastDeviceCheckTime >= 1000L;
         if ($$1) {
            this.lastDeviceCheckTime = $$0;
            if (this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.NO_CHANGE, SoundEngine.DeviceCheckState.ONGOING)) {
               String $$2 = (String)this.options.soundDevice().get();
               Util.ioPool().execute(() -> {
                  if ("".equals($$2)) {
                     if (this.library.hasDefaultDeviceChanged()) {
                        LOGGER.info("System default audio device has changed!");
                        this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.ONGOING, SoundEngine.DeviceCheckState.CHANGE_DETECTED);
                     }
                  } else if (!this.library.getCurrentDeviceName().equals($$2) && this.library.getAvailableSoundDevices().contains($$2)) {
                     LOGGER.info("Preferred audio device has become available!");
                     this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.ONGOING, SoundEngine.DeviceCheckState.CHANGE_DETECTED);
                  }

                  this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.ONGOING, SoundEngine.DeviceCheckState.NO_CHANGE);
               });
            }
         }

         return this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.CHANGE_DETECTED, SoundEngine.DeviceCheckState.NO_CHANGE);
      }
   }

   public void tick(boolean $$0) {
      if (this.shouldChangeDevice()) {
         this.reload();
      }

      if (!$$0) {
         this.tickInGameSound();
      } else {
         this.tickMusicWhenPaused();
      }

      this.channelAccess.scheduleTick();
   }

   private void tickInGameSound() {
      ++this.tickCount;
      this.queuedTickableSounds.stream().filter(SoundInstance::canPlaySound).forEach(this::play);
      this.queuedTickableSounds.clear();

      for(TickableSoundInstance $$0 : this.tickingSounds) {
         if (!$$0.canPlaySound()) {
            this.stop($$0);
         }

         $$0.tick();
         if ($$0.isStopped()) {
            this.stop($$0);
         } else {
            float $$1 = this.calculateVolume($$0);
            float $$2 = this.calculatePitch($$0);
            Vec3 $$3 = new Vec3($$0.getX(), $$0.getY(), $$0.getZ());
            ChannelAccess.ChannelHandle $$4 = (ChannelAccess.ChannelHandle)this.instanceToChannel.get($$0);
            if ($$4 != null) {
               $$4.execute($$3 -> {
                  $$3.setVolume($$1);
                  $$3.setPitch($$2);
                  $$3.setSelfPosition($$3);
               });
            }
         }
      }

      Iterator<Entry<SoundInstance, ChannelAccess.ChannelHandle>> $$5 = this.instanceToChannel.entrySet().iterator();

      while($$5.hasNext()) {
         Entry<SoundInstance, ChannelAccess.ChannelHandle> $$6 = (Entry)$$5.next();
         ChannelAccess.ChannelHandle $$7 = (ChannelAccess.ChannelHandle)$$6.getValue();
         SoundInstance $$8 = (SoundInstance)$$6.getKey();
         if ($$7.isStopped()) {
            int $$9 = this.soundDeleteTime.get($$8);
            if ($$9 <= this.tickCount) {
               if (shouldLoopManually($$8)) {
                  this.queuedSounds.put($$8, this.tickCount + $$8.getDelay());
               }

               $$5.remove();
               LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", $$7);
               this.soundDeleteTime.remove($$8);

               try {
                  this.instanceBySource.remove($$8.getSource(), $$8);
               } catch (RuntimeException var7) {
               }

               if ($$8 instanceof TickableSoundInstance) {
                  this.tickingSounds.remove($$8);
               }
            }
         }
      }

      Iterator<Entry<SoundInstance, Integer>> $$10 = this.queuedSounds.entrySet().iterator();

      while($$10.hasNext()) {
         Entry<SoundInstance, Integer> $$11 = (Entry)$$10.next();
         if (this.tickCount >= $$11.getValue()) {
            SoundInstance $$12 = (SoundInstance)$$11.getKey();
            if ($$12 instanceof TickableSoundInstance) {
               ((TickableSoundInstance)$$12).tick();
            }

            this.play($$12);
            $$10.remove();
         }
      }
   }

   private void tickMusicWhenPaused() {
      Iterator<Entry<SoundInstance, ChannelAccess.ChannelHandle>> $$0 = this.instanceToChannel.entrySet().iterator();

      while($$0.hasNext()) {
         Entry<SoundInstance, ChannelAccess.ChannelHandle> $$1 = (Entry)$$0.next();
         ChannelAccess.ChannelHandle $$2 = (ChannelAccess.ChannelHandle)$$1.getValue();
         SoundInstance $$3 = (SoundInstance)$$1.getKey();
         if ($$3.getSource() == SoundSource.MUSIC && $$2.isStopped()) {
            $$0.remove();
            LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", $$2);
            this.soundDeleteTime.remove($$3);
            this.instanceBySource.remove($$3.getSource(), $$3);
         }
      }
   }

   private static boolean requiresManualLooping(SoundInstance $$0) {
      return $$0.getDelay() > 0;
   }

   private static boolean shouldLoopManually(SoundInstance $$0) {
      return $$0.isLooping() && requiresManualLooping($$0);
   }

   private static boolean shouldLoopAutomatically(SoundInstance $$0) {
      return $$0.isLooping() && !requiresManualLooping($$0);
   }

   public boolean isActive(SoundInstance $$0) {
      if (!this.loaded) {
         return false;
      } else {
         return this.soundDeleteTime.containsKey($$0) && this.soundDeleteTime.get($$0) <= this.tickCount ? true : this.instanceToChannel.containsKey($$0);
      }
   }

   public SoundEngine.PlayResult play(SoundInstance $$0) {
      if (!this.loaded) {
         return SoundEngine.PlayResult.NOT_STARTED;
      } else if (!$$0.canPlaySound()) {
         return SoundEngine.PlayResult.NOT_STARTED;
      } else {
         WeighedSoundEvents $$1 = $$0.resolve(this.soundManager);
         ResourceLocation $$2 = $$0.getLocation();
         if ($$1 == null) {
            if (ONLY_WARN_ONCE.add($$2)) {
               LOGGER.warn(MARKER, "Unable to play unknown soundEvent: {}", $$2);
            }

            if (!SharedConstants.DEBUG_SUBTITLES) {
               return SoundEngine.PlayResult.NOT_STARTED;
            }

            $$1 = new WeighedSoundEvents($$2, "FOR THE DEBUG!");
         }

         Sound $$3 = $$0.getSound();
         if ($$3 == SoundManager.INTENTIONALLY_EMPTY_SOUND) {
            return SoundEngine.PlayResult.NOT_STARTED;
         } else if ($$3 == SoundManager.EMPTY_SOUND) {
            if (ONLY_WARN_ONCE.add($$2)) {
               LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", $$2);
            }

            return SoundEngine.PlayResult.NOT_STARTED;
         } else {
            float $$4 = $$0.getVolume();
            float $$5 = Math.max($$4, 1.0F) * (float)$$3.getAttenuationDistance();
            SoundSource $$6 = $$0.getSource();
            float $$7 = this.calculateVolume($$4, $$6);
            float $$8 = this.calculatePitch($$0);
            SoundInstance.Attenuation $$9 = $$0.getAttenuation();
            boolean $$10 = $$0.isRelative();
            if (!this.listeners.isEmpty()) {
               float $$11 = !$$10 && $$9 != SoundInstance.Attenuation.NONE ? $$5 : Float.POSITIVE_INFINITY;

               for(SoundEventListener $$12 : this.listeners) {
                  $$12.onPlaySound($$0, $$1, $$11);
               }
            }

            boolean $$13 = false;
            if ($$7 == 0.0F) {
               if (!$$0.canStartSilent() && $$6 != SoundSource.MUSIC) {
                  LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", $$3.getLocation());
                  return SoundEngine.PlayResult.NOT_STARTED;
               }

               $$13 = true;
            }

            Vec3 $$14 = new Vec3($$0.getX(), $$0.getY(), $$0.getZ());
            boolean $$15 = shouldLoopAutomatically($$0);
            boolean $$16 = $$3.shouldStream();
            CompletableFuture<ChannelAccess.ChannelHandle> $$17 = this.channelAccess
               .createHandle($$3.shouldStream() ? Library.Pool.STREAMING : Library.Pool.STATIC);
            ChannelAccess.ChannelHandle $$18 = (ChannelAccess.ChannelHandle)$$17.join();
            if ($$18 == null) {
               if (SharedConstants.IS_RUNNING_IN_IDE) {
                  LOGGER.warn("Failed to create new sound handle");
               }

               return SoundEngine.PlayResult.NOT_STARTED;
            } else {
               LOGGER.debug(MARKER, "Playing sound {} for event {}", $$3.getLocation(), $$2);
               this.soundDeleteTime.put($$0, this.tickCount + 20);
               this.instanceToChannel.put($$0, $$18);
               this.instanceBySource.put($$6, $$0);
               $$18.execute($$8x -> {
                  $$8x.setPitch($$8);
                  $$8x.setVolume($$7);
                  if ($$9 == SoundInstance.Attenuation.LINEAR) {
                     $$8x.linearAttenuation($$5);
                  } else {
                     $$8x.disableAttenuation();
                  }

                  $$8x.setLooping($$15 && !$$16);
                  $$8x.setSelfPosition($$14);
                  $$8x.setRelative($$10);
               });
               if (!$$16) {
                  this.soundBuffers.getCompleteBuffer($$3.getPath()).thenAccept($$1x -> $$18.execute($$1xx -> {
                        $$1xx.attachStaticBuffer($$1x);
                        $$1xx.play();
                     }));
               } else {
                  this.soundBuffers.getStream($$3.getPath(), $$15).thenAccept($$1x -> $$18.execute($$1xx -> {
                        $$1xx.attachBufferStream($$1x);
                        $$1xx.play();
                     }));
               }

               if ($$0 instanceof TickableSoundInstance) {
                  this.tickingSounds.add((TickableSoundInstance)$$0);
               }

               return $$13 ? SoundEngine.PlayResult.STARTED_SILENTLY : SoundEngine.PlayResult.STARTED;
            }
         }
      }
   }

   public void queueTickingSound(TickableSoundInstance $$0) {
      this.queuedTickableSounds.add($$0);
   }

   public void requestPreload(Sound $$0) {
      this.preloadQueue.add($$0);
   }

   private float calculatePitch(SoundInstance $$0) {
      return Mth.clamp($$0.getPitch(), 0.5F, 2.0F);
   }

   private float calculateVolume(SoundInstance $$0) {
      return this.calculateVolume($$0.getVolume(), $$0.getSource());
   }

   private float calculateVolume(float $$0, SoundSource $$1) {
      return Mth.clamp($$0, 0.0F, 1.0F) * Mth.clamp(this.options.getFinalSoundSourceVolume($$1), 0.0F, 1.0F);
   }

   public void pauseAllExcept(SoundSource... $$0) {
      if (this.loaded) {
         for(Entry<SoundInstance, ChannelAccess.ChannelHandle> $$1 : this.instanceToChannel.entrySet()) {
            if (!List.of($$0).contains(((SoundInstance)$$1.getKey()).getSource())) {
               ((ChannelAccess.ChannelHandle)$$1.getValue()).execute(Channel::pause);
            }
         }
      }
   }

   public void resume() {
      if (this.loaded) {
         this.channelAccess.executeOnChannels($$0 -> $$0.forEach(Channel::unpause));
      }
   }

   public void playDelayed(SoundInstance $$0, int $$1) {
      this.queuedSounds.put($$0, this.tickCount + $$1);
   }

   public void updateSource(Camera $$0) {
      if (this.loaded && $$0.isInitialized()) {
         ListenerTransform $$1 = new ListenerTransform($$0.getPosition(), new Vec3($$0.getLookVector()), new Vec3($$0.getUpVector()));
         this.executor.execute(() -> this.listener.setTransform($$1));
      }
   }

   public void stop(@Nullable ResourceLocation $$0, @Nullable SoundSource $$1) {
      if ($$1 != null) {
         for(SoundInstance $$2 : this.instanceBySource.get($$1)) {
            if ($$0 == null || $$2.getLocation().equals($$0)) {
               this.stop($$2);
            }
         }
      } else if ($$0 == null) {
         this.stopAll();
      } else {
         for(SoundInstance $$3 : this.instanceToChannel.keySet()) {
            if ($$3.getLocation().equals($$0)) {
               this.stop($$3);
            }
         }
      }
   }

   public String getDebugString() {
      return this.library.getDebugString();
   }

   public List<String> getAvailableSoundDevices() {
      return this.library.getAvailableSoundDevices();
   }

   public ListenerTransform getListenerTransform() {
      return this.listener.getTransform();
   }

   static enum DeviceCheckState {
      ONGOING,
      CHANGE_DETECTED,
      NO_CHANGE;
   }

   public static enum PlayResult {
      STARTED,
      STARTED_SILENTLY,
      NOT_STARTED;
   }
}
