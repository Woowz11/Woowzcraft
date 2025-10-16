package net.minecraft.client.multiplayer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.lang.runtime.SwitchBootstraps;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.sounds.DirectionalSoundInstance;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.TransientEntitySectionManager;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;
import org.slf4j.Logger;

public class ClientLevel extends Level implements CacheSlot.Cleaner<ClientLevel> {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Component DEFAULT_QUIT_MESSAGE = Component.translatable("multiplayer.status.quitting");
   private static final double FLUID_PARTICLE_SPAWN_OFFSET = 0.05;
   private static final int NORMAL_LIGHT_UPDATES_PER_FRAME = 10;
   private static final int LIGHT_UPDATE_QUEUE_SIZE_THRESHOLD = 1000;
   final EntityTickList tickingEntities = new EntityTickList();
   private final TransientEntitySectionManager<Entity> entityStorage = new TransientEntitySectionManager<>(Entity.class, new ClientLevel.EntityCallbacks());
   private final ClientPacketListener connection;
   private final LevelRenderer levelRenderer;
   private final LevelEventHandler levelEventHandler;
   private final ClientLevel.ClientLevelData clientLevelData;
   private final DimensionSpecialEffects effects;
   private final TickRateManager tickRateManager;
   @Nullable
   private final EndFlashState endFlashState;
   private final Minecraft minecraft = Minecraft.getInstance();
   final List<AbstractClientPlayer> players = Lists.<AbstractClientPlayer>newArrayList();
   final List<EnderDragonPart> dragonParts = Lists.<EnderDragonPart>newArrayList();
   private final Map<MapId, MapItemSavedData> mapData = Maps.<MapId, MapItemSavedData>newHashMap();
   private static final int CLOUD_COLOR = -1;
   private int skyFlashTime;
   private final Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches = Util.make(new Object2ObjectArrayMap<>(3), $$0x -> {
      $$0x.put(BiomeColors.GRASS_COLOR_RESOLVER, new BlockTintCache($$0xx -> this.calculateBlockTint($$0xx, BiomeColors.GRASS_COLOR_RESOLVER)));
      $$0x.put(BiomeColors.FOLIAGE_COLOR_RESOLVER, new BlockTintCache($$0xx -> this.calculateBlockTint($$0xx, BiomeColors.FOLIAGE_COLOR_RESOLVER)));
      $$0x.put(BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER, new BlockTintCache($$0xx -> this.calculateBlockTint($$0xx, BiomeColors.DRY_FOLIAGE_COLOR_RESOLVER)));
      $$0x.put(BiomeColors.WATER_COLOR_RESOLVER, new BlockTintCache($$0xx -> this.calculateBlockTint($$0xx, BiomeColors.WATER_COLOR_RESOLVER)));
   });
   private final ClientChunkCache chunkSource;
   private final Deque<Runnable> lightUpdateQueue = Queues.newArrayDeque();
   private int serverSimulationDistance;
   private final BlockStatePredictionHandler blockStatePredictionHandler = new BlockStatePredictionHandler();
   private final Set<BlockEntity> globallyRenderedBlockEntities = new ReferenceOpenHashSet<>();
   private final ClientExplosionTracker explosionTracker = new ClientExplosionTracker();
   private final WorldBorder worldBorder = new WorldBorder();
   private final int seaLevel;
   private boolean tickDayTime;
   private static final Set<Item> MARKER_PARTICLE_ITEMS = Set.of(Items.BARRIER, Items.LIGHT);

   public void handleBlockChangedAck(int $$0) {
      if (SharedConstants.DEBUG_BLOCK_BREAK) {
         LOGGER.debug("ACK {}", $$0);
      }

      this.blockStatePredictionHandler.endPredictionsUpTo($$0, this);
   }

   @Override
   public void onBlockEntityAdded(BlockEntity $$0) {
      BlockEntityRenderer<BlockEntity, ?> $$1 = this.minecraft.getBlockEntityRenderDispatcher().getRenderer($$0);
      if ($$1 != null && $$1.shouldRenderOffScreen()) {
         this.globallyRenderedBlockEntities.add($$0);
      }
   }

   public Set<BlockEntity> getGloballyRenderedBlockEntities() {
      return this.globallyRenderedBlockEntities;
   }

   public void setServerVerifiedBlockState(BlockPos $$0, BlockState $$1, int $$2) {
      if (!this.blockStatePredictionHandler.updateKnownServerState($$0, $$1)) {
         super.setBlock($$0, $$1, $$2, 512);
      }
   }

   public void syncBlockState(BlockPos $$0, BlockState $$1, Vec3 $$2) {
      BlockState $$3 = this.getBlockState($$0);
      if ($$3 != $$1) {
         this.setBlock($$0, $$1, 19);
         Player $$4 = this.minecraft.player;
         if (this == $$4.level() && $$4.isColliding($$0, $$1)) {
            $$4.absSnapTo($$2.x, $$2.y, $$2.z);
         }
      }
   }

   BlockStatePredictionHandler getBlockStatePredictionHandler() {
      return this.blockStatePredictionHandler;
   }

   @Override
   public boolean setBlock(BlockPos $$0, BlockState $$1, int $$2, int $$3) {
      if (this.blockStatePredictionHandler.isPredicting()) {
         BlockState $$4 = this.getBlockState($$0);
         boolean $$5 = super.setBlock($$0, $$1, $$2, $$3);
         if ($$5) {
            this.blockStatePredictionHandler.retainKnownServerState($$0, $$4, this.minecraft.player);
         }

         return $$5;
      } else {
         return super.setBlock($$0, $$1, $$2, $$3);
      }
   }

   public ClientLevel(
      ClientPacketListener $$0,
      ClientLevel.ClientLevelData $$1,
      ResourceKey<Level> $$2,
      Holder<DimensionType> $$3,
      int $$4,
      int $$5,
      LevelRenderer $$6,
      boolean $$7,
      long $$8,
      int $$9
   ) {
      super($$1, $$2, $$0.registryAccess(), $$3, true, $$7, $$8, 1000000);
      this.connection = $$0;
      this.chunkSource = new ClientChunkCache(this, $$4);
      this.tickRateManager = new TickRateManager();
      this.clientLevelData = $$1;
      this.levelRenderer = $$6;
      this.seaLevel = $$9;
      this.levelEventHandler = new LevelEventHandler(this.minecraft, this);
      this.effects = DimensionSpecialEffects.forType((DimensionType)$$3.value());
      this.endFlashState = this.effects.hasEndFlashes() ? new EndFlashState() : null;
      this.setRespawnData(LevelData.RespawnData.of($$2, new BlockPos(8, 64, 8), 0.0F, 0.0F));
      this.serverSimulationDistance = $$5;
      this.updateSkyBrightness();
      this.prepareWeather();
   }

   public void queueLightUpdate(Runnable $$0) {
      this.lightUpdateQueue.add($$0);
   }

   public void pollLightUpdates() {
      int $$0 = this.lightUpdateQueue.size();
      int $$1 = $$0 < 1000 ? Math.max(10, $$0 / 10) : $$0;

      for(int $$2 = 0; $$2 < $$1; ++$$2) {
         Runnable $$3 = (Runnable)this.lightUpdateQueue.poll();
         if ($$3 == null) {
            break;
         }

         $$3.run();
      }
   }

   public DimensionSpecialEffects effects() {
      return this.effects;
   }

   @Nullable
   public EndFlashState endFlashState() {
      return this.endFlashState;
   }

   public void tick(BooleanSupplier $$0) {
      this.getWorldBorder().tick();
      this.updateSkyBrightness();
      if (this.tickRateManager().runsNormally()) {
         this.tickTime();
      }

      if (this.skyFlashTime > 0) {
         this.setSkyFlashTime(this.skyFlashTime - 1);
      }

      if (this.endFlashState != null) {
         this.endFlashState.tick(this.getGameTime());
         if (this.endFlashState.flashStartedThisTick() && !(this.minecraft.screen instanceof WinScreen)) {
            this.minecraft
               .getSoundManager()
               .playDelayed(
                  new DirectionalSoundInstance(
                     SoundEvents.WEATHER_END_FLASH,
                     SoundSource.WEATHER,
                     this.random,
                     this.minecraft.gameRenderer.getMainCamera(),
                     this.endFlashState.getXAngle(),
                     this.endFlashState.getYAngle()
                  ),
                  30
               );
         }
      }

      this.explosionTracker.tick(this);

      try (Zone $$1 = Profiler.get().zone("blocks")) {
         this.chunkSource.tick($$0, true);
      }
   }

   private void tickTime() {
      this.clientLevelData.setGameTime(this.clientLevelData.getGameTime() + 1L);
      if (this.tickDayTime) {
         this.clientLevelData.setDayTime(this.clientLevelData.getDayTime() + 1L);
      }
   }

   public void setTimeFromServer(long $$0, long $$1, boolean $$2) {
      this.clientLevelData.setGameTime($$0);
      this.clientLevelData.setDayTime($$1);
      this.tickDayTime = $$2;
   }

   public Iterable<Entity> entitiesForRendering() {
      return this.getEntities().getAll();
   }

   public void tickEntities() {
      this.tickingEntities.forEach($$0 -> {
         if (!$$0.isRemoved() && !$$0.isPassenger() && !this.tickRateManager.isEntityFrozen($$0)) {
            this.guardEntityTick(this::tickNonPassenger, $$0);
         }
      });
   }

   public boolean isTickingEntity(Entity $$0) {
      return this.tickingEntities.contains($$0);
   }

   @Override
   public boolean shouldTickDeath(Entity $$0) {
      return $$0.chunkPosition().getChessboardDistance(this.minecraft.player.chunkPosition()) <= this.serverSimulationDistance;
   }

   public void tickNonPassenger(Entity $$0) {
      $$0.setOldPosAndRot();
      ++$$0.tickCount;
      Profiler.get().push((Supplier<String>)(() -> BuiltInRegistries.ENTITY_TYPE.getKey($$0.getType()).toString()));
      $$0.tick();
      Profiler.get().pop();

      for(Entity $$1 : $$0.getPassengers()) {
         this.tickPassenger($$0, $$1);
      }
   }

   private void tickPassenger(Entity $$0, Entity $$1) {
      if ($$1.isRemoved() || $$1.getVehicle() != $$0) {
         $$1.stopRiding();
      } else if ($$1 instanceof Player || this.tickingEntities.contains($$1)) {
         $$1.setOldPosAndRot();
         ++$$1.tickCount;
         $$1.rideTick();

         for(Entity $$2 : $$1.getPassengers()) {
            this.tickPassenger($$1, $$2);
         }
      }
   }

   public void unload(LevelChunk $$0) {
      $$0.clearAllBlockEntities();
      this.chunkSource.getLightEngine().setLightEnabled($$0.getPos(), false);
      this.entityStorage.stopTicking($$0.getPos());
   }

   public void onChunkLoaded(ChunkPos $$0) {
      this.tintCaches.forEach(($$1, $$2) -> $$2.invalidateForChunk($$0.x, $$0.z));
      this.entityStorage.startTicking($$0);
   }

   public void onSectionBecomingNonEmpty(long $$0) {
      this.levelRenderer.onSectionBecomingNonEmpty($$0);
   }

   public void clearTintCaches() {
      this.tintCaches.forEach(($$0, $$1) -> $$1.invalidateAll());
   }

   @Override
   public boolean hasChunk(int $$0, int $$1) {
      return true;
   }

   public int getEntityCount() {
      return this.entityStorage.count();
   }

   public void addEntity(Entity $$0) {
      this.removeEntity($$0.getId(), Entity.RemovalReason.DISCARDED);
      this.entityStorage.addEntity($$0);
   }

   public void removeEntity(int $$0, Entity.RemovalReason $$1) {
      Entity $$2 = this.getEntities().get($$0);
      if ($$2 != null) {
         $$2.setRemoved($$1);
         $$2.onClientRemoval();
      }
   }

   @Override
   public List<Entity> getPushableEntities(Entity $$0, AABB $$1) {
      LocalPlayer $$2 = this.minecraft.player;
      return $$2 != null && $$2 != $$0 && $$2.getBoundingBox().intersects($$1) && EntitySelector.pushableBy($$0).test($$2) ? List.of($$2) : List.of();
   }

   @Nullable
   @Override
   public Entity getEntity(int $$0) {
      return this.getEntities().get($$0);
   }

   public void disconnect(Component $$0) {
      this.connection.getConnection().disconnect($$0);
   }

   public void animateTick(int $$0, int $$1, int $$2) {
      int $$3 = 32;
      RandomSource $$4 = RandomSource.create();
      Block $$5 = this.getMarkerParticleTarget();
      BlockPos.MutableBlockPos $$6 = new BlockPos.MutableBlockPos();

      for(int $$7 = 0; $$7 < 667; ++$$7) {
         this.doAnimateTick($$0, $$1, $$2, 16, $$4, $$5, $$6);
         this.doAnimateTick($$0, $$1, $$2, 32, $$4, $$5, $$6);
      }
   }

   @Nullable
   private Block getMarkerParticleTarget() {
      if (this.minecraft.gameMode.getPlayerMode() == GameType.CREATIVE) {
         ItemStack $$0 = this.minecraft.player.getMainHandItem();
         Item $$1 = $$0.getItem();
         if (MARKER_PARTICLE_ITEMS.contains($$1) && $$1 instanceof BlockItem $$2) {
            return $$2.getBlock();
         }
      }

      return null;
   }

   public void doAnimateTick(int $$0, int $$1, int $$2, int $$3, RandomSource $$4, @Nullable Block $$5, BlockPos.MutableBlockPos $$6) {
      int $$7 = $$0 + this.random.nextInt($$3) - this.random.nextInt($$3);
      int $$8 = $$1 + this.random.nextInt($$3) - this.random.nextInt($$3);
      int $$9 = $$2 + this.random.nextInt($$3) - this.random.nextInt($$3);
      $$6.set($$7, $$8, $$9);
      BlockState $$10 = this.getBlockState($$6);
      $$10.getBlock().animateTick($$10, this, $$6, $$4);
      FluidState $$11 = this.getFluidState($$6);
      if (!$$11.isEmpty()) {
         $$11.animateTick(this, $$6, $$4);
         ParticleOptions $$12 = $$11.getDripParticle();
         if ($$12 != null && this.random.nextInt(10) == 0) {
            boolean $$13 = $$10.isFaceSturdy(this, $$6, Direction.DOWN);
            BlockPos $$14 = $$6.below();
            this.trySpawnDripParticles($$14, this.getBlockState($$14), $$12, $$13);
         }
      }

      if ($$5 == $$10.getBlock()) {
         this.addParticle(new BlockParticleOption(ParticleTypes.BLOCK_MARKER, $$10), (double)$$7 + 0.5, (double)$$8 + 0.5, (double)$$9 + 0.5, 0.0, 0.0, 0.0);
      }

      if (!$$10.isCollisionShapeFullBlock(this, $$6)) {
         this.getBiome($$6)
            .value()
            .getAmbientParticle()
            .ifPresent(
               $$1x -> {
                  if ($$1x.canSpawn(this.random)) {
                     this.addParticle(
                        $$1x.getOptions(),
                        (double)$$6.getX() + this.random.nextDouble(),
                        (double)$$6.getY() + this.random.nextDouble(),
                        (double)$$6.getZ() + this.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                     );
                  }
               }
            );
      }
   }

   private void trySpawnDripParticles(BlockPos $$0, BlockState $$1, ParticleOptions $$2, boolean $$3) {
      if ($$1.getFluidState().isEmpty()) {
         VoxelShape $$4 = $$1.getCollisionShape(this, $$0);
         double $$5 = $$4.max(Direction.Axis.Y);
         if ($$5 < 1.0) {
            if ($$3) {
               this.spawnFluidParticle(
                  (double)$$0.getX(), (double)($$0.getX() + 1), (double)$$0.getZ(), (double)($$0.getZ() + 1), (double)($$0.getY() + 1) - 0.05, $$2
               );
            }
         } else if (!$$1.is(BlockTags.IMPERMEABLE)) {
            double $$6 = $$4.min(Direction.Axis.Y);
            if ($$6 > 0.0) {
               this.spawnParticle($$0, $$2, $$4, (double)$$0.getY() + $$6 - 0.05);
            } else {
               BlockPos $$7 = $$0.below();
               BlockState $$8 = this.getBlockState($$7);
               VoxelShape $$9 = $$8.getCollisionShape(this, $$7);
               double $$10 = $$9.max(Direction.Axis.Y);
               if ($$10 < 1.0 && $$8.getFluidState().isEmpty()) {
                  this.spawnParticle($$0, $$2, $$4, (double)$$0.getY() - 0.05);
               }
            }
         }
      }
   }

   private void spawnParticle(BlockPos $$0, ParticleOptions $$1, VoxelShape $$2, double $$3) {
      this.spawnFluidParticle(
         (double)$$0.getX() + $$2.min(Direction.Axis.X),
         (double)$$0.getX() + $$2.max(Direction.Axis.X),
         (double)$$0.getZ() + $$2.min(Direction.Axis.Z),
         (double)$$0.getZ() + $$2.max(Direction.Axis.Z),
         $$3,
         $$1
      );
   }

   private void spawnFluidParticle(double $$0, double $$1, double $$2, double $$3, double $$4, ParticleOptions $$5) {
      this.addParticle($$5, Mth.lerp(this.random.nextDouble(), $$0, $$1), $$4, Mth.lerp(this.random.nextDouble(), $$2, $$3), 0.0, 0.0, 0.0);
   }

   @Override
   public CrashReportCategory fillReportDetails(CrashReport $$0) {
      CrashReportCategory $$1 = super.fillReportDetails($$0);
      $$1.setDetail("Server brand", (CrashReportDetail<String>)(() -> this.minecraft.player.connection.serverBrand()));
      $$1.setDetail(
         "Server type",
         (CrashReportDetail<String>)(() -> this.minecraft.getSingleplayerServer() == null
               ? "Non-integrated multiplayer server"
               : "Integrated singleplayer server")
      );
      $$1.setDetail("Tracked entity count", (CrashReportDetail<String>)(() -> String.valueOf(this.getEntityCount())));
      return $$1;
   }

   @Override
   public void playSeededSound(
      @Nullable Entity $$0, double $$1, double $$2, double $$3, Holder<SoundEvent> $$4, SoundSource $$5, float $$6, float $$7, long $$8
   ) {
      if ($$0 == this.minecraft.player) {
         this.playSound($$1, $$2, $$3, (SoundEvent)$$4.value(), $$5, $$6, $$7, false, $$8);
      }
   }

   @Override
   public void playSeededSound(@Nullable Entity $$0, Entity $$1, Holder<SoundEvent> $$2, SoundSource $$3, float $$4, float $$5, long $$6) {
      if ($$0 == this.minecraft.player) {
         this.minecraft.getSoundManager().play(new EntityBoundSoundInstance((SoundEvent)$$2.value(), $$3, $$4, $$5, $$1, $$6));
      }
   }

   @Override
   public void playLocalSound(Entity $$0, SoundEvent $$1, SoundSource $$2, float $$3, float $$4) {
      this.minecraft.getSoundManager().play(new EntityBoundSoundInstance($$1, $$2, $$3, $$4, $$0, this.random.nextLong()));
   }

   @Override
   public void playPlayerSound(SoundEvent $$0, SoundSource $$1, float $$2, float $$3) {
      if (this.minecraft.player != null) {
         this.minecraft.getSoundManager().play(new EntityBoundSoundInstance($$0, $$1, $$2, $$3, this.minecraft.player, this.random.nextLong()));
      }
   }

   @Override
   public void playLocalSound(double $$0, double $$1, double $$2, SoundEvent $$3, SoundSource $$4, float $$5, float $$6, boolean $$7) {
      this.playSound($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, this.random.nextLong());
   }

   private void playSound(double $$0, double $$1, double $$2, SoundEvent $$3, SoundSource $$4, float $$5, float $$6, boolean $$7, long $$8) {
      double $$9 = this.minecraft.gameRenderer.getMainCamera().getPosition().distanceToSqr($$0, $$1, $$2);
      SimpleSoundInstance $$10 = new SimpleSoundInstance($$3, $$4, $$5, $$6, RandomSource.create($$8), $$0, $$1, $$2);
      if ($$7 && $$9 > 100.0) {
         double $$11 = Math.sqrt($$9) / 40.0;
         this.minecraft.getSoundManager().playDelayed($$10, (int)($$11 * 20.0));
      } else {
         this.minecraft.getSoundManager().play($$10);
      }
   }

   @Override
   public void createFireworks(double $$0, double $$1, double $$2, double $$3, double $$4, double $$5, List<FireworkExplosion> $$6) {
      if ($$6.isEmpty()) {
         for(int $$7 = 0; $$7 < this.random.nextInt(3) + 2; ++$$7) {
            this.addParticle(ParticleTypes.POOF, $$0, $$1, $$2, this.random.nextGaussian() * 0.05, 0.005, this.random.nextGaussian() * 0.05);
         }
      } else {
         this.minecraft.particleEngine.add(new FireworkParticles.Starter(this, $$0, $$1, $$2, $$3, $$4, $$5, this.minecraft.particleEngine, $$6));
      }
   }

   @Override
   public void sendPacketToServer(Packet<?> $$0) {
      this.connection.send($$0);
   }

   @Override
   public WorldBorder getWorldBorder() {
      return this.worldBorder;
   }

   @Override
   public RecipeAccess recipeAccess() {
      return this.connection.recipes();
   }

   @Override
   public TickRateManager tickRateManager() {
      return this.tickRateManager;
   }

   @Override
   public LevelTickAccess<Block> getBlockTicks() {
      return BlackholeTickAccess.emptyLevelList();
   }

   @Override
   public LevelTickAccess<Fluid> getFluidTicks() {
      return BlackholeTickAccess.emptyLevelList();
   }

   public ClientChunkCache getChunkSource() {
      return this.chunkSource;
   }

   @Nullable
   @Override
   public MapItemSavedData getMapData(MapId $$0) {
      return (MapItemSavedData)this.mapData.get($$0);
   }

   public void overrideMapData(MapId $$0, MapItemSavedData $$1) {
      this.mapData.put($$0, $$1);
   }

   @Override
   public Scoreboard getScoreboard() {
      return this.connection.scoreboard();
   }

   @Override
   public void sendBlockUpdated(BlockPos $$0, BlockState $$1, BlockState $$2, int $$3) {
      this.levelRenderer.blockChanged(this, $$0, $$1, $$2, $$3);
   }

   @Override
   public void setBlocksDirty(BlockPos $$0, BlockState $$1, BlockState $$2) {
      this.levelRenderer.setBlockDirty($$0, $$1, $$2);
   }

   public void setSectionDirtyWithNeighbors(int $$0, int $$1, int $$2) {
      this.levelRenderer.setSectionDirtyWithNeighbors($$0, $$1, $$2);
   }

   public void setSectionRangeDirty(int $$0, int $$1, int $$2, int $$3, int $$4, int $$5) {
      this.levelRenderer.setSectionRangeDirty($$0, $$1, $$2, $$3, $$4, $$5);
   }

   @Override
   public void destroyBlockProgress(int $$0, BlockPos $$1, int $$2) {
      this.levelRenderer.destroyBlockProgress($$0, $$1, $$2);
   }

   @Override
   public void globalLevelEvent(int $$0, BlockPos $$1, int $$2) {
      this.levelEventHandler.globalLevelEvent($$0, $$1, $$2);
   }

   @Override
   public void levelEvent(@Nullable Entity $$0, int $$1, BlockPos $$2, int $$3) {
      try {
         this.levelEventHandler.levelEvent($$1, $$2, $$3);
      } catch (Throwable var8) {
         CrashReport $$5 = CrashReport.forThrowable(var8, "Playing level event");
         CrashReportCategory $$6 = $$5.addCategory("Level event being played");
         $$6.setDetail("Block coordinates", CrashReportCategory.formatLocation(this, $$2));
         $$6.setDetail("Event source", $$0);
         $$6.setDetail("Event type", $$1);
         $$6.setDetail("Event data", $$3);
         throw new ReportedException($$5);
      }
   }

   @Override
   public void addParticle(ParticleOptions $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6) {
      this.doAddParticle($$0, $$0.getType().getOverrideLimiter(), false, $$1, $$2, $$3, $$4, $$5, $$6);
   }

   @Override
   public void addParticle(ParticleOptions $$0, boolean $$1, boolean $$2, double $$3, double $$4, double $$5, double $$6, double $$7, double $$8) {
      this.doAddParticle($$0, $$0.getType().getOverrideLimiter() || $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8);
   }

   @Override
   public void addAlwaysVisibleParticle(ParticleOptions $$0, double $$1, double $$2, double $$3, double $$4, double $$5, double $$6) {
      this.doAddParticle($$0, false, true, $$1, $$2, $$3, $$4, $$5, $$6);
   }

   @Override
   public void addAlwaysVisibleParticle(ParticleOptions $$0, boolean $$1, double $$2, double $$3, double $$4, double $$5, double $$6, double $$7) {
      this.doAddParticle($$0, $$0.getType().getOverrideLimiter() || $$1, true, $$2, $$3, $$4, $$5, $$6, $$7);
   }

   private void doAddParticle(ParticleOptions $$0, boolean $$1, boolean $$2, double $$3, double $$4, double $$5, double $$6, double $$7, double $$8) {
      try {
         Camera $$9 = this.minecraft.gameRenderer.getMainCamera();
         ParticleStatus $$10 = this.calculateParticleLevel($$2);
         if ($$1) {
            this.minecraft.particleEngine.createParticle($$0, $$3, $$4, $$5, $$6, $$7, $$8);
         } else if (!($$9.getPosition().distanceToSqr($$3, $$4, $$5) > 1024.0)) {
            if ($$10 != ParticleStatus.MINIMAL) {
               this.minecraft.particleEngine.createParticle($$0, $$3, $$4, $$5, $$6, $$7, $$8);
            }
         }
      } catch (Throwable var19) {
         CrashReport $$12 = CrashReport.forThrowable(var19, "Exception while adding particle");
         CrashReportCategory $$13 = $$12.addCategory("Particle being added");
         $$13.setDetail("ID", BuiltInRegistries.PARTICLE_TYPE.getKey($$0.getType()));
         $$13.setDetail(
            "Parameters",
            (CrashReportDetail<String>)(() -> ParticleTypes.CODEC
                  .encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), $$0)
                  .toString())
         );
         $$13.setDetail("Position", (CrashReportDetail<String>)(() -> CrashReportCategory.formatLocation(this, $$3, $$4, $$5)));
         throw new ReportedException($$12);
      }
   }

   private ParticleStatus calculateParticleLevel(boolean $$0) {
      ParticleStatus $$1 = this.minecraft.options.particles().get();
      if ($$0 && $$1 == ParticleStatus.MINIMAL && this.random.nextInt(10) == 0) {
         $$1 = ParticleStatus.DECREASED;
      }

      if ($$1 == ParticleStatus.DECREASED && this.random.nextInt(3) == 0) {
         $$1 = ParticleStatus.MINIMAL;
      }

      return $$1;
   }

   @Override
   public List<AbstractClientPlayer> players() {
      return this.players;
   }

   public List<EnderDragonPart> dragonParts() {
      return this.dragonParts;
   }

   @Override
   public Holder<Biome> getUncachedNoiseBiome(int $$0, int $$1, int $$2) {
      return this.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
   }

   public float getSkyDarken(float $$0) {
      float $$1 = this.getTimeOfDay($$0);
      float $$2 = 1.0F - (Mth.cos($$1 * (float) (Math.PI * 2)) * 2.0F + 0.2F);
      $$2 = Mth.clamp($$2, 0.0F, 1.0F);
      $$2 = 1.0F - $$2;
      $$2 *= 1.0F - this.getRainLevel($$0) * 5.0F / 16.0F;
      $$2 *= 1.0F - this.getThunderLevel($$0) * 5.0F / 16.0F;
      return $$2 * 0.8F + 0.2F;
   }

   public int getSkyColor(Vec3 $$0, float $$1) {
      float $$2 = this.getTimeOfDay($$1);
      Vec3 $$3 = $$0.subtract(2.0, 2.0, 2.0).scale(0.25);
      Vec3 $$4 = CubicSampler.gaussianSampleVec3(
         $$3, ($$0x, $$1x, $$2x) -> Vec3.fromRGB24(this.getBiomeManager().getNoiseBiomeAtQuart($$0x, $$1x, $$2x).value().getSkyColor())
      );
      float $$5 = Mth.cos($$2 * (float) (Math.PI * 2)) * 2.0F + 0.5F;
      $$5 = Mth.clamp($$5, 0.0F, 1.0F);
      $$4 = $$4.scale((double)$$5);
      int $$6 = ARGB.color($$4);
      float $$7 = this.getRainLevel($$1);
      if ($$7 > 0.0F) {
         float $$8 = 0.6F;
         float $$9 = $$7 * 0.75F;
         int $$10 = ARGB.scaleRGB(ARGB.greyscale($$6), 0.6F);
         $$6 = ARGB.lerp($$9, $$6, $$10);
      }

      float $$11 = this.getThunderLevel($$1);
      if ($$11 > 0.0F) {
         float $$12 = 0.2F;
         float $$13 = $$11 * 0.75F;
         int $$14 = ARGB.scaleRGB(ARGB.greyscale($$6), 0.2F);
         $$6 = ARGB.lerp($$13, $$6, $$14);
      }

      int $$15 = this.getSkyFlashTime();
      if ($$15 > 0) {
         float $$16 = Math.min((float)$$15 - $$1, 1.0F);
         $$16 *= 0.45F;
         $$6 = ARGB.lerp($$16, $$6, ARGB.color(204, 204, 255));
      }

      return $$6;
   }

   public int getCloudColor(float $$0) {
      int $$1 = -1;
      float $$2 = this.getRainLevel($$0);
      if ($$2 > 0.0F) {
         int $$3 = ARGB.scaleRGB(ARGB.greyscale($$1), 0.6F);
         $$1 = ARGB.lerp($$2 * 0.95F, $$1, $$3);
      }

      float $$4 = this.getTimeOfDay($$0);
      float $$5 = Mth.cos($$4 * (float) (Math.PI * 2)) * 2.0F + 0.5F;
      $$5 = Mth.clamp($$5, 0.0F, 1.0F);
      $$1 = ARGB.multiply($$1, ARGB.colorFromFloat(1.0F, $$5 * 0.9F + 0.1F, $$5 * 0.9F + 0.1F, $$5 * 0.85F + 0.15F));
      float $$6 = this.getThunderLevel($$0);
      if ($$6 > 0.0F) {
         int $$7 = ARGB.scaleRGB(ARGB.greyscale($$1), 0.2F);
         $$1 = ARGB.lerp($$6 * 0.95F, $$1, $$7);
      }

      return $$1;
   }

   public float getStarBrightness(float $$0) {
      float $$1 = this.getTimeOfDay($$0);
      float $$2 = 1.0F - (Mth.cos($$1 * (float) (Math.PI * 2)) * 2.0F + 0.25F);
      $$2 = Mth.clamp($$2, 0.0F, 1.0F);
      return $$2 * $$2 * 0.5F;
   }

   public int getSkyFlashTime() {
      return this.minecraft.options.hideLightningFlash().get() ? 0 : this.skyFlashTime;
   }

   @Override
   public void setSkyFlashTime(int $$0) {
      this.skyFlashTime = $$0;
   }

   @Override
   public float getShade(Direction $$0, boolean $$1) {
      boolean $$2 = this.effects().constantAmbientLight();
      if (!$$1) {
         return $$2 ? 0.9F : 1.0F;
      } else {
         switch($$0) {
            case DOWN:
               return $$2 ? 0.9F : 0.5F;
            case UP:
               return $$2 ? 0.9F : 1.0F;
            case NORTH:
            case SOUTH:
               return 0.8F;
            case WEST:
            case EAST:
               return 0.6F;
            default:
               return 1.0F;
         }
      }
   }

   @Override
   public int getBlockTint(BlockPos $$0, ColorResolver $$1) {
      BlockTintCache $$2 = this.tintCaches.get($$1);
      return $$2.getColor($$0);
   }

   public int calculateBlockTint(BlockPos $$0, ColorResolver $$1) {
      int $$2 = Minecraft.getInstance().options.biomeBlendRadius().get();
      if ($$2 == 0) {
         return $$1.getColor(this.getBiome($$0).value(), (double)$$0.getX(), (double)$$0.getZ());
      } else {
         int $$3 = ($$2 * 2 + 1) * ($$2 * 2 + 1);
         int $$4 = 0;
         int $$5 = 0;
         int $$6 = 0;
         Cursor3D $$7 = new Cursor3D($$0.getX() - $$2, $$0.getY(), $$0.getZ() - $$2, $$0.getX() + $$2, $$0.getY(), $$0.getZ() + $$2);

         int $$9;
         for(BlockPos.MutableBlockPos $$8 = new BlockPos.MutableBlockPos(); $$7.advance(); $$6 += $$9 & 0xFF) {
            $$8.set($$7.nextX(), $$7.nextY(), $$7.nextZ());
            $$9 = $$1.getColor(this.getBiome($$8).value(), (double)$$8.getX(), (double)$$8.getZ());
            $$4 += ($$9 & 0xFF0000) >> 16;
            $$5 += ($$9 & 0xFF00) >> 8;
         }

         return ($$4 / $$3 & 0xFF) << 16 | ($$5 / $$3 & 0xFF) << 8 | $$6 / $$3 & 0xFF;
      }
   }

   @Override
   public void setRespawnData(LevelData.RespawnData $$0) {
      this.levelData.setSpawn(this.getWorldBorderAdjustedRespawnData($$0));
   }

   @Override
   public LevelData.RespawnData getRespawnData() {
      return this.levelData.getRespawnData();
   }

   public String toString() {
      return "ClientLevel";
   }

   public ClientLevel.ClientLevelData getLevelData() {
      return this.clientLevelData;
   }

   @Override
   public void gameEvent(Holder<GameEvent> $$0, Vec3 $$1, GameEvent.Context $$2) {
   }

   protected Map<MapId, MapItemSavedData> getAllMapData() {
      return ImmutableMap.copyOf(this.mapData);
   }

   protected void addMapData(Map<MapId, MapItemSavedData> $$0) {
      this.mapData.putAll($$0);
   }

   @Override
   protected LevelEntityGetter<Entity> getEntities() {
      return this.entityStorage.getEntityGetter();
   }

   @Override
   public String gatherChunkSourceStats() {
      return "Chunks[C] W: " + this.chunkSource.gatherStats() + " E: " + this.entityStorage.gatherStats();
   }

   @Override
   public void addDestroyBlockEffect(BlockPos $$0, BlockState $$1) {
      if (!$$1.isAir() && $$1.shouldSpawnTerrainParticles()) {
         VoxelShape $$2 = $$1.getShape(this, $$0);
         double $$3 = 0.25;
         $$2.forAllBoxes(
            ($$2x, $$3x, $$4, $$5, $$6, $$7) -> {
               double $$8 = Math.min(1.0, $$5 - $$2x);
               double $$9 = Math.min(1.0, $$6 - $$3x);
               double $$10 = Math.min(1.0, $$7 - $$4);
               int $$11 = Math.max(2, Mth.ceil($$8 / 0.25));
               int $$12 = Math.max(2, Mth.ceil($$9 / 0.25));
               int $$13 = Math.max(2, Mth.ceil($$10 / 0.25));
   
               for(int $$14 = 0; $$14 < $$11; ++$$14) {
                  for(int $$15 = 0; $$15 < $$12; ++$$15) {
                     for(int $$16 = 0; $$16 < $$13; ++$$16) {
                        double $$17 = ((double)$$14 + 0.5) / (double)$$11;
                        double $$18 = ((double)$$15 + 0.5) / (double)$$12;
                        double $$19 = ((double)$$16 + 0.5) / (double)$$13;
                        double $$20 = $$17 * $$8 + $$2x;
                        double $$21 = $$18 * $$9 + $$3x;
                        double $$22 = $$19 * $$10 + $$4;
                        this.minecraft
                           .particleEngine
                           .add(
                              new TerrainParticle(
                                 this,
                                 (double)$$0.getX() + $$20,
                                 (double)$$0.getY() + $$21,
                                 (double)$$0.getZ() + $$22,
                                 $$17 - 0.5,
                                 $$18 - 0.5,
                                 $$19 - 0.5,
                                 $$1,
                                 $$0
                              )
                           );
                     }
                  }
               }
            }
         );
      }
   }

   public void addBreakingBlockEffect(BlockPos $$0, Direction $$1) {
      BlockState $$2 = this.getBlockState($$0);
      if ($$2.getRenderShape() != RenderShape.INVISIBLE && $$2.shouldSpawnTerrainParticles()) {
         int $$3 = $$0.getX();
         int $$4 = $$0.getY();
         int $$5 = $$0.getZ();
         float $$6 = 0.1F;
         AABB $$7 = $$2.getShape(this, $$0).bounds();
         double $$8 = (double)$$3 + this.random.nextDouble() * ($$7.maxX - $$7.minX - 0.2F) + 0.1F + $$7.minX;
         double $$9 = (double)$$4 + this.random.nextDouble() * ($$7.maxY - $$7.minY - 0.2F) + 0.1F + $$7.minY;
         double $$10 = (double)$$5 + this.random.nextDouble() * ($$7.maxZ - $$7.minZ - 0.2F) + 0.1F + $$7.minZ;
         if ($$1 == Direction.DOWN) {
            $$9 = (double)$$4 + $$7.minY - 0.1F;
         }

         if ($$1 == Direction.UP) {
            $$9 = (double)$$4 + $$7.maxY + 0.1F;
         }

         if ($$1 == Direction.NORTH) {
            $$10 = (double)$$5 + $$7.minZ - 0.1F;
         }

         if ($$1 == Direction.SOUTH) {
            $$10 = (double)$$5 + $$7.maxZ + 0.1F;
         }

         if ($$1 == Direction.WEST) {
            $$8 = (double)$$3 + $$7.minX - 0.1F;
         }

         if ($$1 == Direction.EAST) {
            $$8 = (double)$$3 + $$7.maxX + 0.1F;
         }

         this.minecraft.particleEngine.add(new TerrainParticle(this, $$8, $$9, $$10, 0.0, 0.0, 0.0, $$2, $$0).setPower(0.2F).scale(0.6F));
      }
   }

   public void setServerSimulationDistance(int $$0) {
      this.serverSimulationDistance = $$0;
   }

   public int getServerSimulationDistance() {
      return this.serverSimulationDistance;
   }

   @Override
   public FeatureFlagSet enabledFeatures() {
      return this.connection.enabledFeatures();
   }

   @Override
   public PotionBrewing potionBrewing() {
      return this.connection.potionBrewing();
   }

   @Override
   public FuelValues fuelValues() {
      return this.connection.fuelValues();
   }

   @Override
   public void explode(
      @Nullable Entity $$0,
      @Nullable DamageSource $$1,
      @Nullable ExplosionDamageCalculator $$2,
      double $$3,
      double $$4,
      double $$5,
      float $$6,
      boolean $$7,
      Level.ExplosionInteraction $$8,
      ParticleOptions $$9,
      ParticleOptions $$10,
      WeightedList<ExplosionParticleInfo> $$11,
      Holder<SoundEvent> $$12
   ) {
   }

   @Override
   public int getSeaLevel() {
      return this.seaLevel;
   }

   @Override
   public int getClientLeafTintColor(BlockPos $$0) {
      return Minecraft.getInstance().getBlockColors().getColor(this.getBlockState($$0), this, $$0, 0);
   }

   @Override
   public void registerForCleaning(CacheSlot<ClientLevel, ?> $$0) {
      this.connection.registerForCleaning($$0);
   }

   public void trackExplosionEffects(Vec3 $$0, float $$1, int $$2, WeightedList<ExplosionParticleInfo> $$3) {
      this.explosionTracker.track($$0, $$1, $$2, $$3);
   }

   public static class ClientLevelData implements WritableLevelData {
      private final boolean hardcore;
      private final boolean isFlat;
      private LevelData.RespawnData respawnData;
      private long gameTime;
      private long dayTime;
      private boolean raining;
      private Difficulty difficulty;
      private boolean difficultyLocked;

      public ClientLevelData(Difficulty $$0, boolean $$1, boolean $$2) {
         this.difficulty = $$0;
         this.hardcore = $$1;
         this.isFlat = $$2;
      }

      @Override
      public LevelData.RespawnData getRespawnData() {
         return this.respawnData;
      }

      @Override
      public long getGameTime() {
         return this.gameTime;
      }

      @Override
      public long getDayTime() {
         return this.dayTime;
      }

      public void setGameTime(long $$0) {
         this.gameTime = $$0;
      }

      public void setDayTime(long $$0) {
         this.dayTime = $$0;
      }

      @Override
      public void setSpawn(LevelData.RespawnData $$0) {
         this.respawnData = $$0;
      }

      @Override
      public boolean isThundering() {
         return false;
      }

      @Override
      public boolean isRaining() {
         return this.raining;
      }

      @Override
      public void setRaining(boolean $$0) {
         this.raining = $$0;
      }

      @Override
      public boolean isHardcore() {
         return this.hardcore;
      }

      @Override
      public Difficulty getDifficulty() {
         return this.difficulty;
      }

      @Override
      public boolean isDifficultyLocked() {
         return this.difficultyLocked;
      }

      @Override
      public void fillCrashReportCategory(CrashReportCategory $$0, LevelHeightAccessor $$1) {
         WritableLevelData.super.fillCrashReportCategory($$0, $$1);
      }

      public void setDifficulty(Difficulty $$0) {
         this.difficulty = $$0;
      }

      public void setDifficultyLocked(boolean $$0) {
         this.difficultyLocked = $$0;
      }

      public double getHorizonHeight(LevelHeightAccessor $$0) {
         return this.isFlat ? (double)$$0.getMinY() : 63.0;
      }

      public float voidDarknessOnsetRange() {
         return this.isFlat ? 1.0F : 32.0F;
      }
   }

   final class EntityCallbacks implements LevelCallback<Entity> {
      public void onCreated(Entity $$0) {
      }

      public void onDestroyed(Entity $$0) {
      }

      public void onTickingStart(Entity $$0) {
         ClientLevel.this.tickingEntities.add($$0);
      }

      public void onTickingEnd(Entity $$0) {
         ClientLevel.this.tickingEntities.remove($$0);
      }

      public void onTrackingStart(Entity $$0) {
         Objects.requireNonNull($$0);
         byte var3 = 0;
         switch(SwitchBootstraps.typeSwitch<"typeSwitch",AbstractClientPlayer,EnderDragon>($$0, var3)) {
            case 0:
               AbstractClientPlayer $$1 = (AbstractClientPlayer)$$0;
               ClientLevel.this.players.add($$1);
               break;
            case 1:
               EnderDragon $$2 = (EnderDragon)$$0;
               ClientLevel.this.dragonParts.addAll(Arrays.asList($$2.getSubEntities()));
         }
      }

      public void onTrackingEnd(Entity $$0) {
         $$0.unRide();
         Objects.requireNonNull($$0);
         byte var3 = 0;
         switch(SwitchBootstraps.typeSwitch<"typeSwitch",AbstractClientPlayer,EnderDragon>($$0, var3)) {
            case 0:
               AbstractClientPlayer $$1 = (AbstractClientPlayer)$$0;
               ClientLevel.this.players.remove($$1);
               break;
            case 1:
               EnderDragon $$2 = (EnderDragon)$$0;
               ClientLevel.this.dragonParts.removeAll(Arrays.asList($$2.getSubEntities()));
         }
      }

      public void onSectionChange(Entity $$0) {
      }
   }
}
