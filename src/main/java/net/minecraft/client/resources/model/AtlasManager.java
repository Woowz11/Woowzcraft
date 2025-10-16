package net.minecraft.client.resources.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;

public class AtlasManager implements PreparableReloadListener, MaterialSet, AutoCloseable {
   private static final List<AtlasManager.AtlasConfig> KNOWN_ATLASES = List.of(
      new AtlasManager.AtlasConfig(Sheets.ARMOR_TRIMS_SHEET, AtlasIds.ARMOR_TRIMS, false),
      new AtlasManager.AtlasConfig(Sheets.BANNER_SHEET, AtlasIds.BANNER_PATTERNS, false),
      new AtlasManager.AtlasConfig(Sheets.BED_SHEET, AtlasIds.BEDS, false),
      new AtlasManager.AtlasConfig(TextureAtlas.LOCATION_BLOCKS, AtlasIds.BLOCKS, true),
      new AtlasManager.AtlasConfig(Sheets.CHEST_SHEET, AtlasIds.CHESTS, false),
      new AtlasManager.AtlasConfig(Sheets.DECORATED_POT_SHEET, AtlasIds.DECORATED_POT, false),
      new AtlasManager.AtlasConfig(Sheets.GUI_SHEET, AtlasIds.GUI, false, Set.of(GuiMetadataSection.TYPE)),
      new AtlasManager.AtlasConfig(Sheets.MAP_DECORATIONS_SHEET, AtlasIds.MAP_DECORATIONS, false),
      new AtlasManager.AtlasConfig(Sheets.PAINTINGS_SHEET, AtlasIds.PAINTINGS, false),
      new AtlasManager.AtlasConfig(TextureAtlas.LOCATION_PARTICLES, AtlasIds.PARTICLES, false),
      new AtlasManager.AtlasConfig(Sheets.SHIELD_SHEET, AtlasIds.SHIELD_PATTERNS, false),
      new AtlasManager.AtlasConfig(Sheets.SHULKER_SHEET, AtlasIds.SHULKER_BOXES, false),
      new AtlasManager.AtlasConfig(Sheets.SIGN_SHEET, AtlasIds.SIGNS, false)
   );
   public static final PreparableReloadListener.StateKey<AtlasManager.PendingStitchResults> PENDING_STITCH = new PreparableReloadListener.StateKey<>();
   private final Map<ResourceLocation, AtlasManager.AtlasEntry> atlasByTexture = new HashMap();
   private final Map<ResourceLocation, AtlasManager.AtlasEntry> atlasById = new HashMap();
   private Map<Material, TextureAtlasSprite> materialLookup = Map.of();
   private int maxMipmapLevels;

   public AtlasManager(TextureManager $$0, int $$1) {
      for(AtlasManager.AtlasConfig $$2 : KNOWN_ATLASES) {
         TextureAtlas $$3 = new TextureAtlas($$2.textureId);
         $$0.register($$2.textureId, $$3);
         AtlasManager.AtlasEntry $$4 = new AtlasManager.AtlasEntry($$3, $$2);
         this.atlasByTexture.put($$2.textureId, $$4);
         this.atlasById.put($$2.definitionLocation, $$4);
      }

      this.maxMipmapLevels = $$1;
   }

   public TextureAtlas getAtlasOrThrow(ResourceLocation $$0) {
      AtlasManager.AtlasEntry $$1 = (AtlasManager.AtlasEntry)this.atlasById.get($$0);
      if ($$1 == null) {
         throw new IllegalArgumentException("Invalid atlas id: " + $$0);
      } else {
         return $$1.atlas();
      }
   }

   public void forEach(BiConsumer<ResourceLocation, TextureAtlas> $$0) {
      this.atlasById.forEach(($$1, $$2) -> $$0.accept($$1, $$2.atlas));
   }

   public void updateMaxMipLevel(int $$0) {
      this.maxMipmapLevels = $$0;
   }

   public void close() {
      this.materialLookup = Map.of();
      this.atlasById.values().forEach(AtlasManager.AtlasEntry::close);
      this.atlasById.clear();
      this.atlasByTexture.clear();
   }

   @Override
   public TextureAtlasSprite get(Material $$0) {
      TextureAtlasSprite $$1 = (TextureAtlasSprite)this.materialLookup.get($$0);
      if ($$1 != null) {
         return $$1;
      } else {
         ResourceLocation $$2 = $$0.atlasLocation();
         AtlasManager.AtlasEntry $$3 = (AtlasManager.AtlasEntry)this.atlasByTexture.get($$2);
         if ($$3 == null) {
            throw new IllegalArgumentException("Invalid atlas texture id: " + $$2);
         } else {
            return $$3.atlas().missingSprite();
         }
      }
   }

   @Override
   public void prepareSharedState(PreparableReloadListener.SharedState $$0) {
      int $$1 = this.atlasById.size();
      List<AtlasManager.PendingStitch> $$2 = new ArrayList($$1);
      Map<ResourceLocation, CompletableFuture<SpriteLoader.Preparations>> $$3 = new HashMap($$1);
      List<CompletableFuture<?>> $$4 = new ArrayList($$1);
      this.atlasById.forEach(($$3x, $$4x) -> {
         CompletableFuture<SpriteLoader.Preparations> $$5xx = new CompletableFuture();
         $$3.put($$3x, $$5xx);
         $$2.add(new AtlasManager.PendingStitch($$4x, $$5xx));
         $$4.add($$5xx.thenCompose(SpriteLoader.Preparations::readyForUpload));
      });
      CompletableFuture<?> $$5 = CompletableFuture.allOf((CompletableFuture[])$$4.toArray($$0x -> new CompletableFuture[$$0x]));
      $$0.set(PENDING_STITCH, new AtlasManager.PendingStitchResults($$2, $$3, $$5));
   }

   @Override
   public CompletableFuture<Void> reload(PreparableReloadListener.SharedState $$0, Executor $$1, PreparableReloadListener.PreparationBarrier $$2, Executor $$3) {
      AtlasManager.PendingStitchResults $$4 = $$0.get(PENDING_STITCH);
      ResourceManager $$5 = $$0.resourceManager();
      $$4.pendingStitches.forEach($$2x -> $$2x.entry.scheduleLoad($$5, $$1, this.maxMipmapLevels).whenComplete(($$1xx, $$2xx) -> {
            if ($$1xx != null) {
               $$2x.preparations.complete($$1xx);
            } else {
               $$2x.preparations.completeExceptionally($$2xx);
            }
         }));
      return $$4.allReadyToUpload.thenCompose($$2::wait).thenAcceptAsync($$1x -> this.materialLookup = $$4.joinAndUpload(), $$3);
   }

   public static record AtlasConfig(
      ResourceLocation textureId, ResourceLocation definitionLocation, boolean createMipmaps, Set<MetadataSectionType<?>> additionalMetadata
   ) {
      final ResourceLocation textureId;
      final ResourceLocation definitionLocation;
      final boolean createMipmaps;
      final Set<MetadataSectionType<?>> additionalMetadata;

      public AtlasConfig(ResourceLocation $$0, ResourceLocation $$1, boolean $$2) {
         this($$0, $$1, $$2, Set.of());
      }
   }

   static record AtlasEntry(TextureAtlas atlas, AtlasManager.AtlasConfig config) implements AutoCloseable {
      final TextureAtlas atlas;
      final AtlasManager.AtlasConfig config;

      public void close() {
         this.atlas.clearTextureData();
      }

      CompletableFuture<SpriteLoader.Preparations> scheduleLoad(ResourceManager $$0, Executor $$1, int $$2) {
         return SpriteLoader.create(this.atlas)
            .loadAndStitch($$0, this.config.definitionLocation, this.config.createMipmaps ? $$2 : 0, $$1, this.config.additionalMetadata);
      }
   }

   static record PendingStitch(AtlasManager.AtlasEntry entry, CompletableFuture<SpriteLoader.Preparations> preparations) {
      final AtlasManager.AtlasEntry entry;
      final CompletableFuture<SpriteLoader.Preparations> preparations;

      public void joinAndUpload(Map<Material, TextureAtlasSprite> $$0) {
         SpriteLoader.Preparations $$1 = (SpriteLoader.Preparations)this.preparations.join();
         this.entry.atlas.upload($$1);
         $$1.regions().forEach(($$1x, $$2) -> $$0.put(new Material(this.entry.config.textureId, $$1x), $$2));
      }
   }

   public static class PendingStitchResults {
      final List<AtlasManager.PendingStitch> pendingStitches;
      private final Map<ResourceLocation, CompletableFuture<SpriteLoader.Preparations>> stitchFuturesById;
      final CompletableFuture<?> allReadyToUpload;

      PendingStitchResults(
         List<AtlasManager.PendingStitch> $$0, Map<ResourceLocation, CompletableFuture<SpriteLoader.Preparations>> $$1, CompletableFuture<?> $$2
      ) {
         this.pendingStitches = $$0;
         this.stitchFuturesById = $$1;
         this.allReadyToUpload = $$2;
      }

      public Map<Material, TextureAtlasSprite> joinAndUpload() {
         Map<Material, TextureAtlasSprite> $$0 = new HashMap();
         this.pendingStitches.forEach($$1 -> $$1.joinAndUpload($$0));
         return $$0;
      }

      public CompletableFuture<SpriteLoader.Preparations> get(ResourceLocation $$0) {
         return (CompletableFuture<SpriteLoader.Preparations>)Objects.requireNonNull((CompletableFuture)this.stitchFuturesById.get($$0));
      }
   }
}
