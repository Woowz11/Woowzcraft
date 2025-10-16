package net.minecraft.client.gui.screens.worldselection;

import java.util.Map;
import java.util.Optional;
import net.minecraft.client.gui.screens.CreateBuffetWorldScreen;
import net.minecraft.client.gui.screens.CreateFlatWorldScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public interface PresetEditor {
   Map<Optional<ResourceKey<WorldPreset>>, PresetEditor> EDITORS = Map.of(
      Optional.of(WorldPresets.FLAT),
      (PresetEditor)($$0, $$1) -> {
         ChunkGenerator $$2 = $$1.selectedDimensions().overworld();
         RegistryAccess $$3 = $$1.worldgenLoadContext();
         HolderGetter<Biome> $$4 = $$3.lookupOrThrow(Registries.BIOME);
         HolderGetter<StructureSet> $$5 = $$3.lookupOrThrow(Registries.STRUCTURE_SET);
         HolderGetter<PlacedFeature> $$6 = $$3.lookupOrThrow(Registries.PLACED_FEATURE);
         return new CreateFlatWorldScreen(
            $$0,
            $$1x -> $$0.getUiState().updateDimensions(flatWorldConfigurator($$1x)),
            $$2 instanceof FlatLevelSource ? ((FlatLevelSource)$$2).settings() : FlatLevelGeneratorSettings.getDefault($$4, $$5, $$6)
         );
      },
      Optional.of(WorldPresets.SINGLE_BIOME_SURFACE),
      (PresetEditor)($$0, $$1) -> new CreateBuffetWorldScreen($$0, $$1, $$1x -> $$0.getUiState().updateDimensions(fixedBiomeConfigurator($$1x)))
   );

   Screen createEditScreen(CreateWorldScreen var1, WorldCreationContext var2);

   static WorldCreationContext.DimensionsUpdater flatWorldConfigurator(FlatLevelGeneratorSettings $$0) {
      return ($$1, $$2) -> {
         ChunkGenerator $$3 = new FlatLevelSource($$0);
         return $$2.replaceOverworldGenerator($$1, $$3);
      };
   }

   private static WorldCreationContext.DimensionsUpdater fixedBiomeConfigurator(Holder<Biome> $$0) {
      return ($$1, $$2) -> {
         Registry<NoiseGeneratorSettings> $$3 = $$1.lookupOrThrow(Registries.NOISE_SETTINGS);
         Holder<NoiseGeneratorSettings> $$4 = $$3.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
         BiomeSource $$5 = new FixedBiomeSource($$0);
         ChunkGenerator $$6 = new NoiseBasedChunkGenerator($$5, $$4);
         return $$2.replaceOverworldGenerator($$1, $$6);
      };
   }
}
