package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPresets;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public class CreateWorldScreen extends Screen {
   private static final int GROUP_BOTTOM = 1;
   private static final int TAB_COLUMN_WIDTH = 210;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TEMP_WORLD_PREFIX = "mcworld-";
   static final Component GAME_MODEL_LABEL = Component.translatable("selectWorld.gameMode");
   static final Component NAME_LABEL = Component.translatable("selectWorld.enterName");
   static final Component EXPERIMENTS_LABEL = Component.translatable("selectWorld.experiments");
   static final Component ALLOW_COMMANDS_INFO = Component.translatable("selectWorld.allowCommands.info");
   private static final Component PREPARING_WORLD_DATA = Component.translatable("createWorld.preparing");
   private static final int HORIZONTAL_BUTTON_SPACING = 10;
   private static final int VERTICAL_BUTTON_SPACING = 8;
   public static final ResourceLocation TAB_HEADER_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/tab_header_background.png");
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   final WorldCreationUiState uiState;
   private final TabManager tabManager = new TabManager($$1x -> {
   }, $$1x -> this.removeWidget($$1x));
   private boolean recreated;
   private final DirectoryValidator packValidator;
   private final CreateWorldCallback createWorldCallback;
   private final Runnable onClose;
   @Nullable
   private Path tempDataPackDir;
   @Nullable
   private PackRepository tempDataPackRepository;
   @Nullable
   private TabNavigationBar tabNavigationBar;

   public static void openFresh(Minecraft $$0, Runnable $$1) {
      openFresh($$0, $$1, ($$0x, $$1x, $$2, $$3) -> $$0x.createNewWorld($$1x, $$2));
   }

   public static void openFresh(Minecraft $$0, Runnable $$1, CreateWorldCallback $$2) {
      WorldCreationContextMapper $$3 = ($$0x, $$1x, $$2x) -> new WorldCreationContext($$2x.worldGenSettings(), $$1x, $$0x, $$2x.dataConfiguration());
      Function<WorldLoader.DataLoadContext, WorldGenSettings> $$4 = $$0x -> new WorldGenSettings(
            WorldOptions.defaultWithRandomSeed(), WorldPresets.createNormalWorldDimensions($$0x.datapackWorldgen())
         );
      openCreateWorldScreen($$0, $$1, $$4, $$3, WorldPresets.NORMAL, $$2);
   }

   public static void testWorld(Minecraft $$0, Runnable $$1) {
      WorldCreationContextMapper $$2 = ($$0x, $$1x, $$2x) -> new WorldCreationContext(
            $$2x.worldGenSettings().options(),
            $$2x.worldGenSettings().dimensions(),
            $$1x,
            $$0x,
            $$2x.dataConfiguration(),
            new InitialWorldCreationOptions(
               WorldCreationUiState.SelectedGameMode.CREATIVE,
               Set.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOMOBSPAWNING),
               FlatLevelGeneratorPresets.REDSTONE_READY
            )
         );
      Function<WorldLoader.DataLoadContext, WorldGenSettings> $$3 = $$0x -> new WorldGenSettings(
            WorldOptions.testWorldWithRandomSeed(), WorldPresets.createFlatWorldDimensions($$0x.datapackWorldgen())
         );
      openCreateWorldScreen($$0, $$1, $$3, $$2, WorldPresets.FLAT, ($$0x, $$1x, $$2x, $$3x) -> $$0x.createNewWorld($$1x, $$2x));
   }

   private static void openCreateWorldScreen(
      Minecraft $$0,
      Runnable $$1,
      Function<WorldLoader.DataLoadContext, WorldGenSettings> $$2,
      WorldCreationContextMapper $$3,
      ResourceKey<WorldPreset> $$4,
      CreateWorldCallback $$5
   ) {
      queueLoadScreen($$0, PREPARING_WORLD_DATA);
      PackRepository $$6 = new PackRepository(new ServerPacksSource($$0.directoryValidator()));
      WorldDataConfiguration $$7 = SharedConstants.IS_RUNNING_IN_IDE
         ? new WorldDataConfiguration(new DataPackConfig(List.of("vanilla", "tests"), List.of()), FeatureFlags.DEFAULT_FLAGS)
         : WorldDataConfiguration.DEFAULT;
      WorldLoader.InitConfig $$8 = createDefaultLoadConfig($$6, $$7);
      CompletableFuture<WorldCreationContext> $$9 = WorldLoader.load(
         $$8,
         $$1x -> new WorldLoader.DataLoadOutput(
               new DataPackReloadCookie((WorldGenSettings)$$2.apply($$1x), $$1x.dataConfiguration()), $$1x.datapackDimensions()
            ),
         ($$1x, $$2x, $$3x, $$4x) -> {
            $$1x.close();
            return $$3.apply($$2x, $$3x, $$4x);
         },
         Util.backgroundExecutor(),
         $$0
      );
      $$0.managedBlock($$9::isDone);
      $$0.setScreen(new CreateWorldScreen($$0, $$1, (WorldCreationContext)$$9.join(), Optional.of($$4), OptionalLong.empty(), $$5));
   }

   public static CreateWorldScreen createFromExisting(Minecraft $$0, Runnable $$1, LevelSettings $$2, WorldCreationContext $$3, @Nullable Path $$4) {
      CreateWorldScreen $$5 = new CreateWorldScreen(
         $$0,
         $$1,
         $$3,
         WorldPresets.fromSettings($$3.selectedDimensions()),
         OptionalLong.of($$3.options().seed()),
         ($$0x, $$1x, $$2x, $$3x) -> $$0x.createNewWorld($$1x, $$2x)
      );
      $$5.recreated = true;
      $$5.uiState.setName($$2.levelName());
      $$5.uiState.setAllowCommands($$2.allowCommands());
      $$5.uiState.setDifficulty($$2.difficulty());
      $$5.uiState.getGameRules().assignFrom($$2.gameRules(), null);
      if ($$2.hardcore()) {
         $$5.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.HARDCORE);
      } else if ($$2.gameType().isSurvival()) {
         $$5.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL);
      } else if ($$2.gameType().isCreative()) {
         $$5.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
      }

      $$5.tempDataPackDir = $$4;
      return $$5;
   }

   private CreateWorldScreen(
      Minecraft $$0, Runnable $$1, WorldCreationContext $$2, Optional<ResourceKey<WorldPreset>> $$3, OptionalLong $$4, CreateWorldCallback $$5
   ) {
      super(Component.translatable("selectWorld.create"));
      this.onClose = $$1;
      this.packValidator = $$0.directoryValidator();
      this.createWorldCallback = $$5;
      this.uiState = new WorldCreationUiState($$0.getLevelSource().getBaseDir(), $$2, $$3, $$4);
   }

   public WorldCreationUiState getUiState() {
      return this.uiState;
   }

   @Override
   protected void init() {
      this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
         .addTabs(new CreateWorldScreen.GameTab(), new CreateWorldScreen.WorldTab(), new CreateWorldScreen.MoreTab())
         .build();
      this.addRenderableWidget(this.tabNavigationBar);
      LinearLayout $$0 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      $$0.addChild(Button.builder(Component.translatable("selectWorld.create"), $$0x -> this.onCreate()).build());
      $$0.addChild(Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.popScreen()).build());
      this.layout.visitWidgets($$0x -> {
         $$0x.setTabOrderGroup(1);
         this.addRenderableWidget($$0x);
      });
      this.tabNavigationBar.selectTab(0, false);
      this.uiState.onChanged();
      this.repositionElements();
   }

   @Override
   protected void setInitialFocus() {
   }

   @Override
   public void repositionElements() {
      if (this.tabNavigationBar != null) {
         this.tabNavigationBar.setWidth(this.width);
         this.tabNavigationBar.arrangeElements();
         int $$0 = this.tabNavigationBar.getRectangle().bottom();
         ScreenRectangle $$1 = new ScreenRectangle(0, $$0, this.width, this.height - this.layout.getFooterHeight() - $$0);
         this.tabManager.setTabArea($$1);
         this.layout.setHeaderHeight($$0);
         this.layout.arrangeElements();
      }
   }

   private static void queueLoadScreen(Minecraft $$0, Component $$1) {
      $$0.setScreenAndShow(new GenericMessageScreen($$1));
   }

   private void onCreate() {
      WorldCreationContext $$0 = this.uiState.getSettings();
      WorldDimensions.Complete $$1 = $$0.selectedDimensions().bake($$0.datapackDimensions());
      LayeredRegistryAccess<RegistryLayer> $$2 = $$0.worldgenRegistries().replaceFrom(RegistryLayer.DIMENSIONS, $$1.dimensionsRegistryAccess());
      Lifecycle $$3 = FeatureFlags.isExperimental($$0.dataConfiguration().enabledFeatures()) ? Lifecycle.experimental() : Lifecycle.stable();
      Lifecycle $$4 = $$2.compositeAccess().allRegistriesLifecycle();
      Lifecycle $$5 = $$4.add($$3);
      boolean $$6 = !this.recreated && $$4 == Lifecycle.stable();
      LevelSettings $$7 = this.createLevelSettings($$1.specialWorldProperty() == PrimaryLevelData.SpecialWorldProperty.DEBUG);
      PrimaryLevelData $$8 = new PrimaryLevelData($$7, this.uiState.getSettings().options(), $$1.specialWorldProperty(), $$5);
      WorldOpenFlows.confirmWorldCreation(this.minecraft, this, $$5, () -> this.createWorldAndCleanup($$2, $$8), $$6);
   }

   private void createWorldAndCleanup(LayeredRegistryAccess<RegistryLayer> $$0, PrimaryLevelData $$1) {
      boolean $$2 = this.createWorldCallback.create(this, $$0, $$1, this.tempDataPackDir);
      this.removeTempDataPackDir();
      if (!$$2) {
         this.popScreen();
      }
   }

   private boolean createNewWorld(LayeredRegistryAccess<RegistryLayer> $$0, WorldData $$1) {
      String $$2 = this.uiState.getTargetFolder();
      WorldCreationContext $$3 = this.uiState.getSettings();
      queueLoadScreen(this.minecraft, PREPARING_WORLD_DATA);
      Optional<LevelStorageSource.LevelStorageAccess> $$4 = createNewWorldDirectory(this.minecraft, $$2, this.tempDataPackDir);
      if ($$4.isEmpty()) {
         SystemToast.onPackCopyFailure(this.minecraft, $$2);
         return false;
      } else {
         this.minecraft
            .createWorldOpenFlows()
            .createLevelFromExistingSettings((LevelStorageSource.LevelStorageAccess)$$4.get(), $$3.dataPackResources(), $$0, $$1);
         return true;
      }
   }

   private LevelSettings createLevelSettings(boolean $$0) {
      String $$1 = this.uiState.getName().trim();
      if ($$0) {
         GameRules $$2 = new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures());
         $$2.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
         return new LevelSettings($$1, GameType.SPECTATOR, false, Difficulty.PEACEFUL, true, $$2, WorldDataConfiguration.DEFAULT);
      } else {
         return new LevelSettings(
            $$1,
            this.uiState.getGameMode().gameType,
            this.uiState.isHardcore(),
            this.uiState.getDifficulty(),
            this.uiState.isAllowCommands(),
            this.uiState.getGameRules(),
            this.uiState.getSettings().dataConfiguration()
         );
      }
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if (this.tabNavigationBar.keyPressed($$0)) {
         return true;
      } else if (super.keyPressed($$0)) {
         return true;
      } else if ($$0.isConfirmation()) {
         this.onCreate();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onClose() {
      this.popScreen();
   }

   public void popScreen() {
      this.onClose.run();
      this.removeTempDataPackDir();
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.blit(RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
   }

   @Override
   protected void renderMenuBackground(GuiGraphics $$0) {
      $$0.blit(RenderPipelines.GUI_TEXTURED, TAB_HEADER_BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, this.layout.getHeaderHeight(), 16, 16);
      this.renderMenuBackground($$0, 0, this.layout.getHeaderHeight(), this.width, this.height);
   }

   @Nullable
   private Path getOrCreateTempDataPackDir() {
      if (this.tempDataPackDir == null) {
         try {
            this.tempDataPackDir = Files.createTempDirectory("mcworld-");
         } catch (IOException var2) {
            LOGGER.warn("Failed to create temporary dir", var2);
            SystemToast.onPackCopyFailure(this.minecraft, this.uiState.getTargetFolder());
            this.popScreen();
         }
      }

      return this.tempDataPackDir;
   }

   void openExperimentsScreen(WorldDataConfiguration $$0) {
      Pair<Path, PackRepository> $$1 = this.getDataPackSelectionSettings($$0);
      if ($$1 != null) {
         this.minecraft.setScreen(new ExperimentsScreen(this, $$1.getSecond(), $$0x -> this.tryApplyNewDataPacks($$0x, false, this::openExperimentsScreen)));
      }
   }

   void openDataPackSelectionScreen(WorldDataConfiguration $$0) {
      Pair<Path, PackRepository> $$1 = this.getDataPackSelectionSettings($$0);
      if ($$1 != null) {
         this.minecraft
            .setScreen(
               new PackSelectionScreen(
                  $$1.getSecond(),
                  $$0x -> this.tryApplyNewDataPacks($$0x, true, this::openDataPackSelectionScreen),
                  (Path)$$1.getFirst(),
                  Component.translatable("dataPack.title")
               )
            );
      }
   }

   private void tryApplyNewDataPacks(PackRepository $$0, boolean $$1, Consumer<WorldDataConfiguration> $$2) {
      List<String> $$3 = ImmutableList.copyOf($$0.getSelectedIds());
      List<String> $$4 = (List)$$0.getAvailableIds().stream().filter($$1x -> !$$3.contains($$1x)).collect(ImmutableList.toImmutableList());
      WorldDataConfiguration $$5 = new WorldDataConfiguration(new DataPackConfig($$3, $$4), this.uiState.getSettings().dataConfiguration().enabledFeatures());
      if (this.uiState.tryUpdateDataConfiguration($$5)) {
         this.minecraft.setScreen(this);
      } else {
         FeatureFlagSet $$6 = $$0.getRequestedFeatureFlags();
         if (FeatureFlags.isExperimental($$6) && $$1) {
            this.minecraft.setScreen(new ConfirmExperimentalFeaturesScreen($$0.getSelectedPacks(), $$3x -> {
               if ($$3x) {
                  this.applyNewPackConfig($$0, $$5, $$2);
               } else {
                  $$2.accept(this.uiState.getSettings().dataConfiguration());
               }
            }));
         } else {
            this.applyNewPackConfig($$0, $$5, $$2);
         }
      }
   }

   private void applyNewPackConfig(PackRepository $$0, WorldDataConfiguration $$1, Consumer<WorldDataConfiguration> $$2) {
      this.minecraft.setScreenAndShow(new GenericMessageScreen(Component.translatable("dataPack.validation.working")));
      WorldLoader.InitConfig $$3 = createDefaultLoadConfig($$0, $$1);
      WorldLoader.load(
            $$3,
            $$0x -> {
               if ($$0x.datapackWorldgen().lookupOrThrow(Registries.WORLD_PRESET).listElements().findAny().isEmpty()) {
                  throw new IllegalStateException("Needs at least one world preset to continue");
               } else if ($$0x.datapackWorldgen().lookupOrThrow(Registries.BIOME).listElements().findAny().isEmpty()) {
                  throw new IllegalStateException("Needs at least one biome continue");
               } else {
                  WorldCreationContext $$1xx = this.uiState.getSettings();
                  DynamicOps<JsonElement> $$2xx = $$1xx.worldgenLoadContext().createSerializationContext(JsonOps.INSTANCE);
                  DataResult<JsonElement> $$3xx = WorldGenSettings.encode($$2xx, $$1xx.options(), $$1xx.selectedDimensions()).setLifecycle(Lifecycle.stable());
                  DynamicOps<JsonElement> $$4 = $$0x.datapackWorldgen().createSerializationContext(JsonOps.INSTANCE);
                  WorldGenSettings $$5 = (WorldGenSettings)$$3xx.flatMap($$1xx -> WorldGenSettings.CODEC.parse($$4, $$1xx))
                     .getOrThrow($$0xx -> new IllegalStateException("Error parsing worldgen settings after loading data packs: " + $$0xx));
                  return new WorldLoader.DataLoadOutput(new DataPackReloadCookie($$5, $$0x.dataConfiguration()), $$0x.datapackDimensions());
               }
            },
            ($$0x, $$1x, $$2x, $$3x) -> {
               $$0x.close();
               return new WorldCreationContext($$3x.worldGenSettings(), $$2x, $$1x, $$3x.dataConfiguration());
            },
            Util.backgroundExecutor(),
            this.minecraft
         )
         .thenApply($$0x -> {
            $$0x.validate();
            return $$0x;
         })
         .thenAcceptAsync(this.uiState::setSettings, this.minecraft)
         .handleAsync(
            ($$1x, $$2x) -> {
               if ($$2x != null) {
                  LOGGER.warn("Failed to validate datapack", $$2x);
                  this.minecraft
                     .setScreen(
                        new ConfirmScreen(
                           $$1xx -> {
                              if ($$1xx) {
                                 $$2.accept(this.uiState.getSettings().dataConfiguration());
                              } else {
                                 $$2.accept(WorldDataConfiguration.DEFAULT);
                              }
                           },
                           Component.translatable("dataPack.validation.failed"),
                           CommonComponents.EMPTY,
                           Component.translatable("dataPack.validation.back"),
                           Component.translatable("dataPack.validation.reset")
                        )
                     );
               } else {
                  this.minecraft.setScreen(this);
               }
      
               return null;
            },
            this.minecraft
         );
   }

   private static WorldLoader.InitConfig createDefaultLoadConfig(PackRepository $$0, WorldDataConfiguration $$1) {
      WorldLoader.PackConfig $$2 = new WorldLoader.PackConfig($$0, $$1, false, true);
      return new WorldLoader.InitConfig($$2, Commands.CommandSelection.INTEGRATED, 2);
   }

   private void removeTempDataPackDir() {
      if (this.tempDataPackDir != null && Files.exists(this.tempDataPackDir, new LinkOption[0])) {
         try {
            Stream<Path> $$0 = Files.walk(this.tempDataPackDir);

            try {
               $$0.sorted(Comparator.reverseOrder()).forEach($$0 -> {
                  try {
                     Files.delete($$0);
                  } catch (IOException var2) {
                     LOGGER.warn("Failed to remove temporary file {}", $$0, var2);
                  }
               });
            } catch (Throwable var5) {
               if ($$0 != null) {
                  try {
                     $$0.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if ($$0 != null) {
               $$0.close();
            }
         } catch (IOException var6) {
            LOGGER.warn("Failed to list temporary dir {}", this.tempDataPackDir);
         }
      }

      this.tempDataPackDir = null;
   }

   private static void copyBetweenDirs(Path $$0, Path $$1, Path $$2) {
      try {
         Util.copyBetweenDirs($$0, $$1, $$2);
      } catch (IOException var4) {
         LOGGER.warn("Failed to copy datapack file from {} to {}", $$2, $$1);
         throw new UncheckedIOException(var4);
      }
   }

   private static Optional<LevelStorageSource.LevelStorageAccess> createNewWorldDirectory(Minecraft $$0, String $$1, @Nullable Path $$2) {
      try {
         LevelStorageSource.LevelStorageAccess $$3 = $$0.getLevelSource().createAccess($$1);
         if ($$2 == null) {
            return Optional.of($$3);
         }

         try {
            Stream<Path> $$4 = Files.walk($$2);

            Optional var6;
            try {
               Path $$5 = $$3.getLevelPath(LevelResource.DATAPACK_DIR);
               FileUtil.createDirectoriesSafe($$5);
               $$4.filter($$1x -> !$$1x.equals($$2)).forEach($$2x -> copyBetweenDirs($$2, $$5, $$2x));
               var6 = Optional.of($$3);
            } catch (Throwable var8) {
               if ($$4 != null) {
                  try {
                     $$4.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if ($$4 != null) {
               $$4.close();
            }

            return var6;
         } catch (UncheckedIOException | IOException var9) {
            LOGGER.warn("Failed to copy datapacks to world {}", $$1, var9);
            $$3.close();
         }
      } catch (UncheckedIOException | IOException var10) {
         LOGGER.warn("Failed to create access for {}", $$1, var10);
      }

      return Optional.empty();
   }

   @Nullable
   public static Path createTempDataPackDirFromExistingWorld(Path $$0, Minecraft $$1) {
      MutableObject<Path> $$2 = new MutableObject();

      try {
         Stream<Path> $$3 = Files.walk($$0);

         try {
            $$3.filter($$1x -> !$$1x.equals($$0)).forEach($$2x -> {
               Path $$3 = (Path)$$2.getValue();
               if ($$3 == null) {
                  try {
                     $$3 = Files.createTempDirectory("mcworld-");
                  } catch (IOException var5) {
                     LOGGER.warn("Failed to create temporary dir");
                     throw new UncheckedIOException(var5);
                  }

                  $$2.setValue($$3);
               }

               copyBetweenDirs($$0, $$3, $$2x);
            });
         } catch (Throwable var7) {
            if ($$3 != null) {
               try {
                  $$3.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if ($$3 != null) {
            $$3.close();
         }
      } catch (UncheckedIOException | IOException var8) {
         LOGGER.warn("Failed to copy datapacks from world {}", $$0, var8);
         SystemToast.onPackCopyFailure($$1, $$0.toString());
         return null;
      }

      return (Path)$$2.getValue();
   }

   @Nullable
   private Pair<Path, PackRepository> getDataPackSelectionSettings(WorldDataConfiguration $$0) {
      Path $$1 = this.getOrCreateTempDataPackDir();
      if ($$1 != null) {
         if (this.tempDataPackRepository == null) {
            this.tempDataPackRepository = ServerPacksSource.createPackRepository($$1, this.packValidator);
            this.tempDataPackRepository.reload();
         }

         this.tempDataPackRepository.setSelected($$0.dataPacks().getEnabled());
         return Pair.of($$1, this.tempDataPackRepository);
      } else {
         return null;
      }
   }

   class GameTab extends GridLayoutTab {
      private static final Component TITLE = Component.translatable("createWorld.tab.game.title");
      private static final Component ALLOW_COMMANDS = Component.translatable("selectWorld.allowCommands");
      private final EditBox nameEdit;

      GameTab() {
         super(TITLE);
         GridLayout.RowHelper $$0 = this.layout.rowSpacing(8).createRowHelper(1);
         LayoutSettings $$1 = $$0.newCellSettings();
         this.nameEdit = new EditBox(CreateWorldScreen.this.font, 208, 20, Component.translatable("selectWorld.enterName"));
         this.nameEdit.setValue(CreateWorldScreen.this.uiState.getName());
         this.nameEdit.setResponder(CreateWorldScreen.this.uiState::setName);
         CreateWorldScreen.this.uiState
            .addListener(
               $$0x -> this.nameEdit
                     .setTooltip(
                        Tooltip.create(
                           Component.translatable("selectWorld.targetFolder", Component.literal($$0x.getTargetFolder()).withStyle(ChatFormatting.ITALIC))
                        )
                     )
            );
         CreateWorldScreen.this.setInitialFocus(this.nameEdit);
         $$0.addChild(
            CommonLayouts.labeledElement(CreateWorldScreen.this.font, this.nameEdit, CreateWorldScreen.NAME_LABEL),
            $$0.newCellSettings().alignHorizontallyCenter()
         );
         CycleButton<WorldCreationUiState.SelectedGameMode> $$2 = $$0.addChild(
            CycleButton.builder($$0x -> $$0x.displayName)
               .withValues(
                  WorldCreationUiState.SelectedGameMode.SURVIVAL,
                  WorldCreationUiState.SelectedGameMode.HARDCORE,
                  WorldCreationUiState.SelectedGameMode.CREATIVE
               )
               .create(0, 0, 210, 20, CreateWorldScreen.GAME_MODEL_LABEL, ($$0x, $$1x) -> CreateWorldScreen.this.uiState.setGameMode($$1x)),
            $$1
         );
         CreateWorldScreen.this.uiState.addListener($$1x -> {
            $$2.setValue($$1x.getGameMode());
            $$2.active = !$$1x.isDebug();
            $$2.setTooltip(Tooltip.create($$1x.getGameMode().getInfo()));
         });
         CycleButton<Difficulty> $$3 = $$0.addChild(
            CycleButton.<Difficulty>builder(Difficulty::getDisplayName)
               .withValues(Difficulty.values())
               .create(0, 0, 210, 20, Component.translatable("options.difficulty"), ($$0x, $$1x) -> CreateWorldScreen.this.uiState.setDifficulty($$1x)),
            $$1
         );
         CreateWorldScreen.this.uiState.addListener($$1x -> {
            $$3.setValue(CreateWorldScreen.this.uiState.getDifficulty());
            $$3.active = !CreateWorldScreen.this.uiState.isHardcore();
            $$3.setTooltip(Tooltip.create(CreateWorldScreen.this.uiState.getDifficulty().getInfo()));
         });
         CycleButton<Boolean> $$4 = $$0.addChild(
            CycleButton.onOffBuilder()
               .withTooltip($$0x -> Tooltip.create(CreateWorldScreen.ALLOW_COMMANDS_INFO))
               .create(0, 0, 210, 20, ALLOW_COMMANDS, ($$0x, $$1x) -> CreateWorldScreen.this.uiState.setAllowCommands($$1x))
         );
         CreateWorldScreen.this.uiState.addListener($$1x -> {
            $$4.setValue(CreateWorldScreen.this.uiState.isAllowCommands());
            $$4.active = !CreateWorldScreen.this.uiState.isDebug() && !CreateWorldScreen.this.uiState.isHardcore();
         });
         if (!SharedConstants.getCurrentVersion().stable()) {
            $$0.addChild(
               Button.builder(
                     CreateWorldScreen.EXPERIMENTS_LABEL,
                     $$0x -> CreateWorldScreen.this.openExperimentsScreen(CreateWorldScreen.this.uiState.getSettings().dataConfiguration())
                  )
                  .width(210)
                  .build()
            );
         }
      }
   }

   class MoreTab extends GridLayoutTab {
      private static final Component TITLE = Component.translatable("createWorld.tab.more.title");
      private static final Component GAME_RULES_LABEL = Component.translatable("selectWorld.gameRules");
      private static final Component DATA_PACKS_LABEL = Component.translatable("selectWorld.dataPacks");

      MoreTab() {
         super(TITLE);
         GridLayout.RowHelper $$0 = this.layout.rowSpacing(8).createRowHelper(1);
         $$0.addChild(Button.builder(GAME_RULES_LABEL, $$0x -> this.openGameRulesScreen()).width(210).build());
         $$0.addChild(
            Button.builder(
                  CreateWorldScreen.EXPERIMENTS_LABEL,
                  $$0x -> CreateWorldScreen.this.openExperimentsScreen(CreateWorldScreen.this.uiState.getSettings().dataConfiguration())
               )
               .width(210)
               .build()
         );
         $$0.addChild(
            Button.builder(
                  DATA_PACKS_LABEL,
                  $$0x -> CreateWorldScreen.this.openDataPackSelectionScreen(CreateWorldScreen.this.uiState.getSettings().dataConfiguration())
               )
               .width(210)
               .build()
         );
      }

      private void openGameRulesScreen() {
         CreateWorldScreen.this.minecraft
            .setScreen(
               new EditGameRulesScreen(
                  CreateWorldScreen.this.uiState.getGameRules().copy(CreateWorldScreen.this.uiState.getSettings().dataConfiguration().enabledFeatures()),
                  $$0 -> {
                     CreateWorldScreen.this.minecraft.setScreen(CreateWorldScreen.this);
                     $$0.ifPresent(CreateWorldScreen.this.uiState::setGameRules);
                  }
               )
            );
      }
   }

   class WorldTab extends GridLayoutTab {
      private static final Component TITLE = Component.translatable("createWorld.tab.world.title");
      private static final Component AMPLIFIED_HELP_TEXT = Component.translatable("generator.minecraft.amplified.info");
      private static final Component GENERATE_STRUCTURES = Component.translatable("selectWorld.mapFeatures");
      private static final Component GENERATE_STRUCTURES_INFO = Component.translatable("selectWorld.mapFeatures.info");
      private static final Component BONUS_CHEST = Component.translatable("selectWorld.bonusItems");
      private static final Component SEED_LABEL = Component.translatable("selectWorld.enterSeed");
      static final Component SEED_EMPTY_HINT = Component.translatable("selectWorld.seedInfo");
      private static final int WORLD_TAB_WIDTH = 310;
      private final EditBox seedEdit;
      private final Button customizeTypeButton;

      WorldTab() {
         super(TITLE);
         GridLayout.RowHelper $$0 = this.layout.columnSpacing(10).rowSpacing(8).createRowHelper(2);
         CycleButton<WorldCreationUiState.WorldTypeEntry> $$1 = $$0.addChild(
            CycleButton.builder(WorldCreationUiState.WorldTypeEntry::describePreset)
               .withValues(this.createWorldTypeValueSupplier())
               .withCustomNarration(CreateWorldScreen.WorldTab::createTypeButtonNarration)
               .create(0, 0, 150, 20, Component.translatable("selectWorld.mapType"), ($$0x, $$1x) -> CreateWorldScreen.this.uiState.setWorldType($$1x))
         );
         $$1.setValue(CreateWorldScreen.this.uiState.getWorldType());
         CreateWorldScreen.this.uiState.addListener($$1x -> {
            WorldCreationUiState.WorldTypeEntry $$2xx = $$1x.getWorldType();
            $$1.setValue($$2xx);
            if ($$2xx.isAmplified()) {
               $$1.setTooltip(Tooltip.create(AMPLIFIED_HELP_TEXT));
            } else {
               $$1.setTooltip(null);
            }

            $$1.active = CreateWorldScreen.this.uiState.getWorldType().preset() != null;
         });
         this.customizeTypeButton = $$0.addChild(Button.builder(Component.translatable("selectWorld.customizeType"), $$0x -> this.openPresetEditor()).build());
         CreateWorldScreen.this.uiState.addListener($$0x -> this.customizeTypeButton.active = !$$0x.isDebug() && $$0x.getPresetEditor() != null);
         this.seedEdit = new EditBox(this, CreateWorldScreen.this.font, 308, 20, Component.translatable("selectWorld.enterSeed")) {
            @Override
            protected MutableComponent createNarrationMessage() {
               return super.createNarrationMessage().append(CommonComponents.NARRATION_SEPARATOR).append(CreateWorldScreen.WorldTab.SEED_EMPTY_HINT);
            }
         };
         this.seedEdit.setHint(SEED_EMPTY_HINT);
         this.seedEdit.setValue(CreateWorldScreen.this.uiState.getSeed());
         this.seedEdit.setResponder($$0x -> CreateWorldScreen.this.uiState.setSeed(this.seedEdit.getValue()));
         $$0.addChild(CommonLayouts.labeledElement(CreateWorldScreen.this.font, this.seedEdit, SEED_LABEL), 2);
         SwitchGrid.Builder $$2 = SwitchGrid.builder(310);
         $$2.addSwitch(GENERATE_STRUCTURES, CreateWorldScreen.this.uiState::isGenerateStructures, CreateWorldScreen.this.uiState::setGenerateStructures)
            .withIsActiveCondition(() -> !CreateWorldScreen.this.uiState.isDebug())
            .withInfo(GENERATE_STRUCTURES_INFO);
         $$2.addSwitch(BONUS_CHEST, CreateWorldScreen.this.uiState::isBonusChest, CreateWorldScreen.this.uiState::setBonusChest)
            .withIsActiveCondition(() -> !CreateWorldScreen.this.uiState.isHardcore() && !CreateWorldScreen.this.uiState.isDebug());
         SwitchGrid $$3 = $$2.build();
         $$0.addChild($$3.layout(), 2);
         CreateWorldScreen.this.uiState.addListener($$1x -> $$3.refreshStates());
      }

      private void openPresetEditor() {
         PresetEditor $$0 = CreateWorldScreen.this.uiState.getPresetEditor();
         if ($$0 != null) {
            CreateWorldScreen.this.minecraft.setScreen($$0.createEditScreen(CreateWorldScreen.this, CreateWorldScreen.this.uiState.getSettings()));
         }
      }

      private CycleButton.ValueListSupplier<WorldCreationUiState.WorldTypeEntry> createWorldTypeValueSupplier() {
         return new CycleButton.ValueListSupplier<WorldCreationUiState.WorldTypeEntry>() {
            @Override
            public List<WorldCreationUiState.WorldTypeEntry> getSelectedList() {
               return CycleButton.DEFAULT_ALT_LIST_SELECTOR.getAsBoolean()
                  ? CreateWorldScreen.this.uiState.getAltPresetList()
                  : CreateWorldScreen.this.uiState.getNormalPresetList();
            }

            @Override
            public List<WorldCreationUiState.WorldTypeEntry> getDefaultList() {
               return CreateWorldScreen.this.uiState.getNormalPresetList();
            }
         };
      }

      private static MutableComponent createTypeButtonNarration(CycleButton<WorldCreationUiState.WorldTypeEntry> $$0) {
         return ((WorldCreationUiState.WorldTypeEntry)$$0.getValue()).isAmplified()
            ? CommonComponents.joinForNarration($$0.createDefaultNarrationMessage(), AMPLIFIED_HELP_TEXT)
            : $$0.createDefaultNarrationMessage();
      }
   }
}
