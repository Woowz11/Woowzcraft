package net.minecraft.client.gui.font;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.Reader;
import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.gui.font.providers.GlyphProviderDefinition;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.AtlasManager;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.DependencySorter;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class FontManager implements PreparableReloadListener, AutoCloseable {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final String FONTS_PATH = "fonts.json";
   public static final ResourceLocation MISSING_FONT = ResourceLocation.withDefaultNamespace("missing");
   private static final FileToIdConverter FONT_DEFINITIONS = FileToIdConverter.json("font");
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   final FontSet missingFontSet;
   private final List<GlyphProvider> providersToClose = new ArrayList();
   private final Map<ResourceLocation, FontSet> fontSets = new HashMap();
   private final TextureManager textureManager;
   private final FontManager.CachedFontProvider anyGlyphs = new FontManager.CachedFontProvider(false);
   private final FontManager.CachedFontProvider nonFishyGlyphs = new FontManager.CachedFontProvider(true);
   private final AtlasManager atlasManager;
   private final Map<ResourceLocation, AtlasGlyphProvider> atlasProviders = new HashMap();
   final PlayerGlyphProvider playerProvider;

   public FontManager(TextureManager $$0, AtlasManager $$1, PlayerSkinRenderCache $$2) {
      this.textureManager = $$0;
      this.atlasManager = $$1;
      this.missingFontSet = this.createFontSet(MISSING_FONT, List.of(createFallbackProvider()), Set.of());
      this.playerProvider = new PlayerGlyphProvider($$2);
   }

   private FontSet createFontSet(ResourceLocation $$0, List<GlyphProvider.Conditional> $$1, Set<FontOption> $$2) {
      GlyphStitcher $$3 = new GlyphStitcher(this.textureManager, $$0);
      FontSet $$4 = new FontSet($$3);
      $$4.reload($$1, $$2);
      return $$4;
   }

   private static GlyphProvider.Conditional createFallbackProvider() {
      return new GlyphProvider.Conditional(new AllMissingGlyphProvider(), FontOption.Filter.ALWAYS_PASS);
   }

   @Override
   public CompletableFuture<Void> reload(PreparableReloadListener.SharedState $$0, Executor $$1, PreparableReloadListener.PreparationBarrier $$2, Executor $$3) {
      return this.prepare($$0.resourceManager(), $$1).thenCompose($$2::wait).thenAcceptAsync($$0x -> this.apply($$0x, Profiler.get()), $$3);
   }

   private CompletableFuture<FontManager.Preparation> prepare(ResourceManager $$0, Executor $$1) {
      List<CompletableFuture<FontManager.UnresolvedBuilderBundle>> $$2 = new ArrayList();

      for(Entry<ResourceLocation, List<Resource>> $$3 : FONT_DEFINITIONS.listMatchingResourceStacks($$0).entrySet()) {
         ResourceLocation $$4 = FONT_DEFINITIONS.fileToId((ResourceLocation)$$3.getKey());
         $$2.add(CompletableFuture.supplyAsync(() -> {
            List<Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional>> $$4xx = loadResourceStack((List<Resource>)$$3.getValue(), $$4);
            FontManager.UnresolvedBuilderBundle $$5 = new FontManager.UnresolvedBuilderBundle($$4);

            for(Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional> $$6 : $$4xx) {
               FontManager.BuilderId $$7 = (FontManager.BuilderId)$$6.getFirst();
               FontOption.Filter $$8 = ((GlyphProviderDefinition.Conditional)$$6.getSecond()).filter();
               ((GlyphProviderDefinition.Conditional)$$6.getSecond()).definition().unpack().ifLeft($$5x -> {
                  CompletableFuture<Optional<GlyphProvider>> $$6xx = this.safeLoad($$7, $$5x, $$0, $$1);
                  $$5.add($$7, $$8, $$6xx);
               }).ifRight($$3xx -> $$5.add($$7, $$8, $$3xx));
            }

            return $$5;
         }, $$1));
      }

      return Util.sequence($$2)
         .thenCompose(
            $$1x -> {
               List<CompletableFuture<Optional<GlyphProvider>>> $$2xx = (List)$$1x.stream()
                  .flatMap(FontManager.UnresolvedBuilderBundle::listBuilders)
                  .collect(Util.toMutableList());
               GlyphProvider.Conditional $$3xx = createFallbackProvider();
               $$2xx.add(CompletableFuture.completedFuture(Optional.of($$3xx.provider())));
               return Util.sequence($$2xx)
                  .thenCompose(
                     $$3xx -> {
                        Map<ResourceLocation, List<GlyphProvider.Conditional>> $$4xx = this.resolveProviders($$1x);
                        CompletableFuture<?>[] $$5 = (CompletableFuture[])$$4xx.values()
                           .stream()
                           .map($$2xxx -> CompletableFuture.runAsync(() -> this.finalizeProviderLoading($$2xxx, $$3x), $$1))
                           .toArray($$0xxx -> new CompletableFuture[$$0xxx]);
                        return CompletableFuture.allOf($$5).thenApply($$2xxx -> {
                           List<GlyphProvider> $$3xxxx = $$3xx.stream().flatMap(Optional::stream).toList();
                           return new FontManager.Preparation($$4x, $$3xxxx);
                        });
                     }
                  );
            }
         );
   }

   private CompletableFuture<Optional<GlyphProvider>> safeLoad(
      FontManager.BuilderId $$0, GlyphProviderDefinition.Loader $$1, ResourceManager $$2, Executor $$3
   ) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            return Optional.of($$1.load($$2));
         } catch (Exception var4xx) {
            LOGGER.warn("Failed to load builder {}, rejecting", $$0, var4xx);
            return Optional.empty();
         }
      }, $$3);
   }

   private Map<ResourceLocation, List<GlyphProvider.Conditional>> resolveProviders(List<FontManager.UnresolvedBuilderBundle> $$0) {
      Map<ResourceLocation, List<GlyphProvider.Conditional>> $$1 = new HashMap();
      DependencySorter<ResourceLocation, FontManager.UnresolvedBuilderBundle> $$2 = new DependencySorter<>();
      $$0.forEach($$1x -> $$2.addEntry($$1x.fontId, $$1x));
      $$2.orderByDependencies(($$1x, $$2x) -> $$2x.resolve($$1::get).ifPresent($$2xx -> $$1.put($$1x, $$2xx)));
      return $$1;
   }

   private void finalizeProviderLoading(List<GlyphProvider.Conditional> $$0, GlyphProvider.Conditional $$1) {
      $$0.add(0, $$1);
      IntSet $$2 = new IntOpenHashSet();

      for(GlyphProvider.Conditional $$3 : $$0) {
         $$2.addAll($$3.provider().getSupportedGlyphs());
      }

      $$2.forEach($$1x -> {
         if ($$1x != 32) {
            for(GlyphProvider.Conditional $$2xx : Lists.reverse($$0)) {
               if ($$2xx.provider().getGlyph($$1x) != null) {
                  break;
               }
            }
         }
      });
   }

   private static Set<FontOption> getFontOptions(Options $$0) {
      Set<FontOption> $$1 = EnumSet.noneOf(FontOption.class);
      if ($$0.forceUnicodeFont().get()) {
         $$1.add(FontOption.UNIFORM);
      }

      if ($$0.japaneseGlyphVariants().get()) {
         $$1.add(FontOption.JAPANESE_VARIANTS);
      }

      return $$1;
   }

   private void apply(FontManager.Preparation $$0, ProfilerFiller $$1) {
      $$1.push("closing");
      this.anyGlyphs.invalidate();
      this.nonFishyGlyphs.invalidate();
      this.fontSets.values().forEach(FontSet::close);
      this.fontSets.clear();
      this.providersToClose.forEach(GlyphProvider::close);
      this.providersToClose.clear();
      Set<FontOption> $$2 = getFontOptions(Minecraft.getInstance().options);
      $$1.popPush("reloading");
      $$0.fontSets().forEach(($$1x, $$2x) -> this.fontSets.put($$1x, this.createFontSet($$1x, Lists.reverse($$2x), $$2)));
      this.providersToClose.addAll($$0.allProviders);
      $$1.pop();
      if (!this.fontSets.containsKey(Minecraft.DEFAULT_FONT)) {
         throw new IllegalStateException("Default font failed to load");
      } else {
         this.atlasProviders.clear();
         this.atlasManager.forEach(($$0x, $$1x) -> this.atlasProviders.put($$0x, new AtlasGlyphProvider($$1x)));
      }
   }

   public void updateOptions(Options $$0) {
      Set<FontOption> $$1 = getFontOptions($$0);

      for(FontSet $$2 : this.fontSets.values()) {
         $$2.reload($$1);
      }
   }

   private static List<Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional>> loadResourceStack(List<Resource> $$0, ResourceLocation $$1) {
      List<Pair<FontManager.BuilderId, GlyphProviderDefinition.Conditional>> $$2 = new ArrayList();

      for(Resource $$3 : $$0) {
         try {
            Reader $$4 = $$3.openAsReader();

            try {
               JsonElement $$5 = GSON.fromJson($$4, JsonElement.class);
               FontManager.FontDefinitionFile $$6 = (FontManager.FontDefinitionFile)FontManager.FontDefinitionFile.CODEC
                  .parse(JsonOps.INSTANCE, $$5)
                  .getOrThrow(JsonParseException::new);
               List<GlyphProviderDefinition.Conditional> $$7 = $$6.providers;

               for(int $$8 = $$7.size() - 1; $$8 >= 0; --$$8) {
                  FontManager.BuilderId $$9 = new FontManager.BuilderId($$1, $$3.sourcePackId(), $$8);
                  $$2.add(Pair.of($$9, (GlyphProviderDefinition.Conditional)$$7.get($$8)));
               }
            } catch (Throwable var12) {
               if ($$4 != null) {
                  try {
                     $$4.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if ($$4 != null) {
               $$4.close();
            }
         } catch (Exception var13) {
            LOGGER.warn("Unable to load font '{}' in {} in resourcepack: '{}'", $$1, "fonts.json", $$3.sourcePackId(), var13);
         }
      }

      return $$2;
   }

   public Font createFont() {
      return new Font(this.anyGlyphs);
   }

   public Font createFontFilterFishy() {
      return new Font(this.nonFishyGlyphs);
   }

   FontSet getFontSetRaw(ResourceLocation $$0) {
      return (FontSet)this.fontSets.getOrDefault($$0, this.missingFontSet);
   }

   GlyphSource getSpriteFont(FontDescription.AtlasSprite $$0) {
      AtlasGlyphProvider $$1 = (AtlasGlyphProvider)this.atlasProviders.get($$0.atlasId());
      return $$1 == null ? this.missingFontSet.source(false) : $$1.sourceForSprite($$0.spriteId());
   }

   public void close() {
      this.anyGlyphs.close();
      this.nonFishyGlyphs.close();
      this.fontSets.values().forEach(FontSet::close);
      this.providersToClose.forEach(GlyphProvider::close);
      this.missingFontSet.close();
   }

   static record BuilderId(ResourceLocation fontId, String pack, int index) {
      public String toString() {
         return "(" + this.fontId + ": builder #" + this.index + " from pack " + this.pack + ")";
      }
   }

   static record BuilderResult(FontManager.BuilderId id, FontOption.Filter filter, Either<CompletableFuture<Optional<GlyphProvider>>, ResourceLocation> result) {
      final Either<CompletableFuture<Optional<GlyphProvider>>, ResourceLocation> result;

      public Optional<List<GlyphProvider.Conditional>> resolve(Function<ResourceLocation, List<GlyphProvider.Conditional>> $$0) {
         return this.result
            .map(
               $$0x -> ((Optional)$$0x.join()).map($$0xx -> List.of(new GlyphProvider.Conditional($$0xx, this.filter))),
               $$1 -> {
                  List<GlyphProvider.Conditional> $$2 = (List)$$0.apply($$1);
                  if ($$2 == null) {
                     FontManager.LOGGER
                        .warn(
                           "Can't find font {} referenced by builder {}, either because it's missing, failed to load or is part of loading cycle",
                           $$1,
                           this.id
                        );
                     return Optional.empty();
                  } else {
                     return Optional.of($$2.stream().map(this::mergeFilters).toList());
                  }
               }
            );
      }

      private GlyphProvider.Conditional mergeFilters(GlyphProvider.Conditional $$0) {
         return new GlyphProvider.Conditional($$0.provider(), this.filter.merge($$0.filter()));
      }
   }

   class CachedFontProvider implements Font.Provider, AutoCloseable {
      private final boolean nonFishyOnly;
      @Nullable
      private volatile FontManager.CachedFontProvider.CachedEntry lastEntry;
      @Nullable
      private volatile EffectGlyph whiteGlyph;

      CachedFontProvider(final boolean param2) {
         this.nonFishyOnly = $$0;
      }

      public void invalidate() {
         this.lastEntry = null;
         this.whiteGlyph = null;
      }

      public void close() {
         this.invalidate();
      }

      private GlyphSource getGlyphSource(FontDescription $$0) {
         Objects.requireNonNull($$0);
         byte var3 = 0;

         return switch(SwitchBootstraps.typeSwitch<"typeSwitch",FontDescription.Resource,FontDescription.AtlasSprite,FontDescription.PlayerSprite>($$0, var3)) {
            case 0 -> {
               FontDescription.Resource $$1 = (FontDescription.Resource)$$0;
               yield FontManager.this.getFontSetRaw($$1.id()).source(this.nonFishyOnly);
            }
            case 1 -> {
               FontDescription.AtlasSprite $$2 = (FontDescription.AtlasSprite)$$0;
               yield FontManager.this.getSpriteFont($$2);
            }
            case 2 -> {
               FontDescription.PlayerSprite $$3 = (FontDescription.PlayerSprite)$$0;
               yield FontManager.this.playerProvider.sourceForPlayer($$3);
            }
            default -> FontManager.this.missingFontSet.source(this.nonFishyOnly);
         };
      }

      @Override
      public GlyphSource glyphs(FontDescription $$0) {
         FontManager.CachedFontProvider.CachedEntry $$1 = this.lastEntry;
         if ($$1 != null && $$0.equals($$1.description)) {
            return $$1.source;
         } else {
            GlyphSource $$2 = this.getGlyphSource($$0);
            this.lastEntry = new FontManager.CachedFontProvider.CachedEntry($$0, $$2);
            return $$2;
         }
      }

      @Override
      public EffectGlyph effect() {
         EffectGlyph $$0 = this.whiteGlyph;
         if ($$0 == null) {
            $$0 = FontManager.this.getFontSetRaw(FontDescription.DEFAULT.id()).whiteGlyph();
            this.whiteGlyph = $$0;
         }

         return $$0;
      }

      static record CachedEntry(FontDescription description, GlyphSource source) {
         final FontDescription description;
         final GlyphSource source;
      }
   }

   static record FontDefinitionFile(List<GlyphProviderDefinition.Conditional> providers) {
      final List<GlyphProviderDefinition.Conditional> providers;
      public static final Codec<FontManager.FontDefinitionFile> CODEC = RecordCodecBuilder.create(
         $$0 -> $$0.group(GlyphProviderDefinition.Conditional.CODEC.listOf().fieldOf("providers").forGetter(FontManager.FontDefinitionFile::providers))
               .apply($$0, FontManager.FontDefinitionFile::new)
      );
   }

   static record Preparation(Map<ResourceLocation, List<GlyphProvider.Conditional>> fontSets, List<GlyphProvider> allProviders) {
      final List<GlyphProvider> allProviders;
   }

   static record UnresolvedBuilderBundle(ResourceLocation fontId, List<FontManager.BuilderResult> builders, Set<ResourceLocation> dependencies)
      implements DependencySorter.Entry<ResourceLocation> {
      final ResourceLocation fontId;

      public UnresolvedBuilderBundle(ResourceLocation $$0) {
         this($$0, new ArrayList(), new HashSet());
      }

      public void add(FontManager.BuilderId $$0, FontOption.Filter $$1, GlyphProviderDefinition.Reference $$2) {
         this.builders.add(new FontManager.BuilderResult($$0, $$1, Either.right($$2.id())));
         this.dependencies.add($$2.id());
      }

      public void add(FontManager.BuilderId $$0, FontOption.Filter $$1, CompletableFuture<Optional<GlyphProvider>> $$2) {
         this.builders.add(new FontManager.BuilderResult($$0, $$1, Either.left($$2)));
      }

      private Stream<CompletableFuture<Optional<GlyphProvider>>> listBuilders() {
         return this.builders.stream().flatMap($$0 -> $$0.result.left().stream());
      }

      public Optional<List<GlyphProvider.Conditional>> resolve(Function<ResourceLocation, List<GlyphProvider.Conditional>> $$0) {
         List<GlyphProvider.Conditional> $$1 = new ArrayList();

         for(FontManager.BuilderResult $$2 : this.builders) {
            Optional<List<GlyphProvider.Conditional>> $$3 = $$2.resolve($$0);
            if (!$$3.isPresent()) {
               return Optional.empty();
            }

            $$1.addAll((Collection)$$3.get());
         }

         return Optional.of($$1);
      }

      @Override
      public void visitRequiredDependencies(Consumer<ResourceLocation> $$0) {
         this.dependencies.forEach($$0);
      }

      @Override
      public void visitOptionalDependencies(Consumer<ResourceLocation> $$0) {
      }
   }
}
