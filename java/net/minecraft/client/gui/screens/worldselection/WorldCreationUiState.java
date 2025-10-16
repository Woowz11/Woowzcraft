package net.minecraft.client.gui.screens.worldselection;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

public class WorldCreationUiState {
   private static final Component DEFAULT_WORLD_NAME = Component.translatable("selectWorld.newWorld");
   private final List<Consumer<WorldCreationUiState>> listeners = new ArrayList();
   private String name = DEFAULT_WORLD_NAME.getString();
   private WorldCreationUiState.SelectedGameMode gameMode = WorldCreationUiState.SelectedGameMode.SURVIVAL;
   private Difficulty difficulty = Difficulty.NORMAL;
   @Nullable
   private Boolean allowCommands;
   private String seed;
   private boolean generateStructures;
   private boolean bonusChest;
   private final Path savesFolder;
   private String targetFolder;
   private WorldCreationContext settings;
   private WorldCreationUiState.WorldTypeEntry worldType;
   private final List<WorldCreationUiState.WorldTypeEntry> normalPresetList = new ArrayList();
   private final List<WorldCreationUiState.WorldTypeEntry> altPresetList = new ArrayList();
   private GameRules gameRules;

   public WorldCreationUiState(Path $$0, WorldCreationContext $$1, Optional<ResourceKey<WorldPreset>> $$2, OptionalLong $$3) {
      this.savesFolder = $$0;
      this.settings = $$1;
      this.worldType = new WorldCreationUiState.WorldTypeEntry((Holder<WorldPreset>)findPreset($$1, $$2).orElse(null));
      this.updatePresetLists();
      this.seed = $$3.isPresent() ? Long.toString($$3.getAsLong()) : "";
      this.generateStructures = $$1.options().generateStructures();
      this.bonusChest = $$1.options().generateBonusChest();
      this.targetFolder = this.findResultFolder(this.name);
      this.gameMode = $$1.initialWorldCreationOptions().selectedGameMode();
      this.gameRules = new GameRules($$1.dataConfiguration().enabledFeatures());
      $$1.initialWorldCreationOptions().disabledGameRules().forEach($$0x -> this.gameRules.<GameRules.BooleanValue>getRule($$0x).set(false, null));
      Optional.ofNullable($$1.initialWorldCreationOptions().flatLevelPreset())
         .flatMap($$1x -> $$1.worldgenLoadContext().lookup(Registries.FLAT_LEVEL_GENERATOR_PRESET).flatMap($$1xx -> $$1xx.get($$1x)))
         .map($$0x -> ((FlatLevelGeneratorPreset)$$0x.value()).settings())
         .ifPresent($$0x -> this.updateDimensions(PresetEditor.flatWorldConfigurator($$0x)));
   }

   public void addListener(Consumer<WorldCreationUiState> $$0) {
      this.listeners.add($$0);
   }

   public void onChanged() {
      boolean $$0 = this.isBonusChest();
      if ($$0 != this.settings.options().generateBonusChest()) {
         this.settings = this.settings.withOptions($$1x -> $$1x.withBonusChest($$0));
      }

      boolean $$1 = this.isGenerateStructures();
      if ($$1 != this.settings.options().generateStructures()) {
         this.settings = this.settings.withOptions($$1x -> $$1x.withStructures($$1));
      }

      for(Consumer<WorldCreationUiState> $$2 : this.listeners) {
         $$2.accept(this);
      }
   }

   public void setName(String $$0) {
      this.name = $$0;
      this.targetFolder = this.findResultFolder($$0);
      this.onChanged();
   }

   private String findResultFolder(String $$0) {
      String $$1 = $$0.trim();

      try {
         return FileUtil.findAvailableName(this.savesFolder, !$$1.isEmpty() ? $$1 : DEFAULT_WORLD_NAME.getString(), "");
      } catch (Exception var5) {
         try {
            return FileUtil.findAvailableName(this.savesFolder, "World", "");
         } catch (IOException var4) {
            throw new RuntimeException("Could not create save folder", var4);
         }
      }
   }

   public String getName() {
      return this.name;
   }

   public String getTargetFolder() {
      return this.targetFolder;
   }

   public void setGameMode(WorldCreationUiState.SelectedGameMode $$0) {
      this.gameMode = $$0;
      this.onChanged();
   }

   public WorldCreationUiState.SelectedGameMode getGameMode() {
      return this.isDebug() ? WorldCreationUiState.SelectedGameMode.DEBUG : this.gameMode;
   }

   public void setDifficulty(Difficulty $$0) {
      this.difficulty = $$0;
      this.onChanged();
   }

   public Difficulty getDifficulty() {
      return this.isHardcore() ? Difficulty.HARD : this.difficulty;
   }

   public boolean isHardcore() {
      return this.getGameMode() == WorldCreationUiState.SelectedGameMode.HARDCORE;
   }

   public void setAllowCommands(boolean $$0) {
      this.allowCommands = $$0;
      this.onChanged();
   }

   public boolean isAllowCommands() {
      if (this.isDebug()) {
         return true;
      } else if (this.isHardcore()) {
         return false;
      } else if (this.allowCommands == null) {
         return this.getGameMode() == WorldCreationUiState.SelectedGameMode.CREATIVE;
      } else {
         return this.allowCommands;
      }
   }

   public void setSeed(String $$0) {
      this.seed = $$0;
      this.settings = this.settings.withOptions($$0x -> $$0x.withSeed(WorldOptions.parseSeed(this.getSeed())));
      this.onChanged();
   }

   public String getSeed() {
      return this.seed;
   }

   public void setGenerateStructures(boolean $$0) {
      this.generateStructures = $$0;
      this.onChanged();
   }

   public boolean isGenerateStructures() {
      return this.isDebug() ? false : this.generateStructures;
   }

   public void setBonusChest(boolean $$0) {
      this.bonusChest = $$0;
      this.onChanged();
   }

   public boolean isBonusChest() {
      return !this.isDebug() && !this.isHardcore() ? this.bonusChest : false;
   }

   public void setSettings(WorldCreationContext $$0) {
      this.settings = $$0;
      this.updatePresetLists();
      this.onChanged();
   }

   public WorldCreationContext getSettings() {
      return this.settings;
   }

   public void updateDimensions(WorldCreationContext.DimensionsUpdater $$0) {
      this.settings = this.settings.withDimensions($$0);
      this.onChanged();
   }

   protected boolean tryUpdateDataConfiguration(WorldDataConfiguration $$0) {
      WorldDataConfiguration $$1 = this.settings.dataConfiguration();
      if ($$1.dataPacks().getEnabled().equals($$0.dataPacks().getEnabled()) && $$1.enabledFeatures().equals($$0.enabledFeatures())) {
         this.settings = new WorldCreationContext(
            this.settings.options(),
            this.settings.datapackDimensions(),
            this.settings.selectedDimensions(),
            this.settings.worldgenRegistries(),
            this.settings.dataPackResources(),
            $$0,
            this.settings.initialWorldCreationOptions()
         );
         return true;
      } else {
         return false;
      }
   }

   public boolean isDebug() {
      return this.settings.selectedDimensions().isDebug();
   }

   public void setWorldType(WorldCreationUiState.WorldTypeEntry $$0) {
      this.worldType = $$0;
      Holder<WorldPreset> $$1 = $$0.preset();
      if ($$1 != null) {
         this.updateDimensions(($$1x, $$2) -> $$1.value().createWorldDimensions());
      }
   }

   public WorldCreationUiState.WorldTypeEntry getWorldType() {
      return this.worldType;
   }

   @Nullable
   public PresetEditor getPresetEditor() {
      Holder<WorldPreset> $$0 = this.getWorldType().preset();
      return $$0 != null ? (PresetEditor)PresetEditor.EDITORS.get($$0.unwrapKey()) : null;
   }

   public List<WorldCreationUiState.WorldTypeEntry> getNormalPresetList() {
      return this.normalPresetList;
   }

   public List<WorldCreationUiState.WorldTypeEntry> getAltPresetList() {
      return this.altPresetList;
   }

   private void updatePresetLists() {
      Registry<WorldPreset> $$0 = this.getSettings().worldgenLoadContext().lookupOrThrow(Registries.WORLD_PRESET);
      this.normalPresetList.clear();
      this.normalPresetList
         .addAll(
            (Collection)getNonEmptyList($$0, WorldPresetTags.NORMAL)
               .orElseGet(() -> $$0.listElements().map(WorldCreationUiState.WorldTypeEntry::new).toList())
         );
      this.altPresetList.clear();
      this.altPresetList.addAll((Collection)getNonEmptyList($$0, WorldPresetTags.EXTENDED).orElse(this.normalPresetList));
      Holder<WorldPreset> $$1 = this.worldType.preset();
      if ($$1 != null) {
         WorldCreationUiState.WorldTypeEntry $$2 = (WorldCreationUiState.WorldTypeEntry)findPreset(this.getSettings(), $$1.unwrapKey())
            .map(WorldCreationUiState.WorldTypeEntry::new)
            .orElse((WorldCreationUiState.WorldTypeEntry)this.normalPresetList.getFirst());
         boolean $$3 = PresetEditor.EDITORS.get($$1.unwrapKey()) != null;
         if ($$3) {
            this.worldType = $$2;
         } else {
            this.setWorldType($$2);
         }
      }
   }

   private static Optional<Holder<WorldPreset>> findPreset(WorldCreationContext $$0, Optional<ResourceKey<WorldPreset>> $$1) {
      return $$1.flatMap($$1x -> $$0.worldgenLoadContext().lookupOrThrow(Registries.WORLD_PRESET).get($$1x));
   }

   private static Optional<List<WorldCreationUiState.WorldTypeEntry>> getNonEmptyList(Registry<WorldPreset> $$0, TagKey<WorldPreset> $$1) {
      return $$0.get($$1).map($$0x -> $$0x.stream().map(WorldCreationUiState.WorldTypeEntry::new).toList()).filter($$0x -> !$$0x.isEmpty());
   }

   public void setGameRules(GameRules $$0) {
      this.gameRules = $$0;
      this.onChanged();
   }

   public GameRules getGameRules() {
      return this.gameRules;
   }

   public static enum SelectedGameMode {
      SURVIVAL("survival", GameType.SURVIVAL),
      HARDCORE("hardcore", GameType.SURVIVAL),
      CREATIVE("creative", GameType.CREATIVE),
      DEBUG("spectator", GameType.SPECTATOR);

      public final GameType gameType;
      public final Component displayName;
      private final Component info;

      private SelectedGameMode(final String param3, final GameType param4) {
         this.gameType = $$1;
         this.displayName = Component.translatable("selectWorld.gameMode." + $$0);
         this.info = Component.translatable("selectWorld.gameMode." + $$0 + ".info");
      }

      public Component getInfo() {
         return this.info;
      }
   }

   public static record WorldTypeEntry(@Nullable Holder<WorldPreset> preset) {
      private static final Component CUSTOM_WORLD_DESCRIPTION = Component.translatable("generator.custom");

      public Component describePreset() {
         return (Component)Optional.ofNullable(this.preset)
            .flatMap(Holder::unwrapKey)
            .map($$0 -> Component.translatable($$0.location().toLanguageKey("generator")))
            .orElse(CUSTOM_WORLD_DESCRIPTION);
      }

      public boolean isAmplified() {
         return Optional.ofNullable(this.preset).flatMap(Holder::unwrapKey).filter($$0 -> $$0.equals(WorldPresets.AMPLIFIED)).isPresent();
      }
   }
}
