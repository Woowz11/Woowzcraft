package net.minecraft.client.data;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.MaterialMapper;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BellRenderer;
import net.minecraft.client.renderer.blockentity.ConduitRenderer;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.equipment.trim.MaterialAssetGroup;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;

public class AtlasProvider implements DataProvider {
   private static final ResourceLocation TRIM_PALETTE_KEY = ResourceLocation.withDefaultNamespace("trims/color_palettes/trim_palette");
   private static final Map<String, ResourceLocation> TRIM_PALETTE_VALUES = (Map<String, ResourceLocation>)extractAllMaterialAssets()
      .collect(Collectors.toMap(MaterialAssetGroup.AssetInfo::suffix, $$0 -> ResourceLocation.withDefaultNamespace("trims/color_palettes/" + $$0.suffix())));
   private static final List<ResourceKey<TrimPattern>> VANILLA_PATTERNS = List.of(
      TrimPatterns.SENTRY,
      TrimPatterns.DUNE,
      TrimPatterns.COAST,
      TrimPatterns.WILD,
      TrimPatterns.WARD,
      TrimPatterns.EYE,
      TrimPatterns.VEX,
      TrimPatterns.TIDE,
      TrimPatterns.SNOUT,
      TrimPatterns.RIB,
      TrimPatterns.SPIRE,
      TrimPatterns.WAYFINDER,
      TrimPatterns.SHAPER,
      TrimPatterns.SILENCE,
      TrimPatterns.RAISER,
      TrimPatterns.HOST,
      TrimPatterns.FLOW,
      TrimPatterns.BOLT
   );
   private static final List<EquipmentClientInfo.LayerType> HUMANOID_LAYERS = List.of(
      EquipmentClientInfo.LayerType.HUMANOID, EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS
   );
   private final PackOutput.PathProvider pathProvider;

   public AtlasProvider(PackOutput $$0) {
      this.pathProvider = $$0.createPathProvider(PackOutput.Target.RESOURCE_PACK, "atlases");
   }

   private static List<ResourceLocation> patternTextures() {
      List<ResourceLocation> $$0 = new ArrayList(VANILLA_PATTERNS.size() * HUMANOID_LAYERS.size());

      for(ResourceKey<TrimPattern> $$1 : VANILLA_PATTERNS) {
         ResourceLocation $$2 = TrimPatterns.defaultAssetId($$1);

         for(EquipmentClientInfo.LayerType $$3 : HUMANOID_LAYERS) {
            $$0.add($$2.withPath((UnaryOperator<String>)($$1x -> $$3.trimAssetPrefix() + "/" + $$1x)));
         }
      }

      return $$0;
   }

   private static SpriteSource forMaterial(Material $$0) {
      return new SingleFile($$0.texture());
   }

   private static SpriteSource forMapper(MaterialMapper $$0) {
      return new DirectoryLister($$0.prefix(), $$0.prefix() + "/");
   }

   private static List<SpriteSource> simpleMapper(MaterialMapper $$0) {
      return List.of(forMapper($$0));
   }

   private static List<SpriteSource> noPrefixMapper(String $$0) {
      return List.of(new DirectoryLister($$0, ""));
   }

   private static Stream<MaterialAssetGroup.AssetInfo> extractAllMaterialAssets() {
      return ItemModelGenerators.TRIM_MATERIAL_MODELS
         .stream()
         .map(ItemModelGenerators.TrimMaterialData::assets)
         .flatMap($$0 -> Stream.concat(Stream.of($$0.base()), $$0.overrides().values().stream()))
         .sorted(Comparator.comparing(MaterialAssetGroup.AssetInfo::suffix));
   }

   private static List<SpriteSource> armorTrims() {
      return List.of(new PalettedPermutations(patternTextures(), TRIM_PALETTE_KEY, TRIM_PALETTE_VALUES));
   }

   private static List<SpriteSource> blocksList() {
      return List.of(
         forMapper(Sheets.BLOCKS_MAPPER),
         forMapper(Sheets.ITEMS_MAPPER),
         forMapper(ConduitRenderer.MAPPER),
         forMaterial(BellRenderer.BELL_RESOURCE_LOCATION),
         forMaterial(Sheets.DECORATED_POT_SIDE),
         forMaterial(EnchantTableRenderer.BOOK_LOCATION),
         new PalettedPermutations(
            List.of(
               ItemModelGenerators.TRIM_PREFIX_HELMET,
               ItemModelGenerators.TRIM_PREFIX_CHESTPLATE,
               ItemModelGenerators.TRIM_PREFIX_LEGGINGS,
               ItemModelGenerators.TRIM_PREFIX_BOOTS
            ),
            TRIM_PALETTE_KEY,
            TRIM_PALETTE_VALUES
         )
      );
   }

   private static List<SpriteSource> bannerPatterns() {
      return List.of(forMaterial(ModelBakery.BANNER_BASE), forMapper(Sheets.BANNER_MAPPER));
   }

   private static List<SpriteSource> shieldPatterns() {
      return List.of(forMaterial(ModelBakery.SHIELD_BASE), forMaterial(ModelBakery.NO_PATTERN_SHIELD), forMapper(Sheets.SHIELD_MAPPER));
   }

   private static List<SpriteSource> guiSprites() {
      return List.of(new DirectoryLister("gui/sprites", ""), new DirectoryLister("mob_effect", "mob_effect/"));
   }

   @Override
   public CompletableFuture<?> run(CachedOutput $$0) {
      return CompletableFuture.allOf(
         this.storeAtlas($$0, AtlasIds.ARMOR_TRIMS, armorTrims()),
         this.storeAtlas($$0, AtlasIds.BANNER_PATTERNS, bannerPatterns()),
         this.storeAtlas($$0, AtlasIds.BEDS, simpleMapper(Sheets.BED_MAPPER)),
         this.storeAtlas($$0, AtlasIds.BLOCKS, blocksList()),
         this.storeAtlas($$0, AtlasIds.CHESTS, simpleMapper(Sheets.CHEST_MAPPER)),
         this.storeAtlas($$0, AtlasIds.DECORATED_POT, simpleMapper(Sheets.DECORATED_POT_MAPPER)),
         this.storeAtlas($$0, AtlasIds.GUI, guiSprites()),
         this.storeAtlas($$0, AtlasIds.MAP_DECORATIONS, noPrefixMapper("map/decorations")),
         this.storeAtlas($$0, AtlasIds.PAINTINGS, noPrefixMapper("painting")),
         this.storeAtlas($$0, AtlasIds.PARTICLES, noPrefixMapper("particle")),
         this.storeAtlas($$0, AtlasIds.SHIELD_PATTERNS, shieldPatterns()),
         this.storeAtlas($$0, AtlasIds.SHULKER_BOXES, simpleMapper(Sheets.SHULKER_MAPPER)),
         this.storeAtlas($$0, AtlasIds.SIGNS, simpleMapper(Sheets.SIGN_MAPPER))
      );
   }

   private CompletableFuture<?> storeAtlas(CachedOutput $$0, ResourceLocation $$1, List<SpriteSource> $$2) {
      return DataProvider.saveStable($$0, SpriteSources.FILE_CODEC, $$2, this.pathProvider.json($$1));
   }

   @Override
   public String getName() {
      return "Atlas Definitions";
   }
}
