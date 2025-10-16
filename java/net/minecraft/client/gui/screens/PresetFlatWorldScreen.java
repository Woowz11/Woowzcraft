package net.minecraft.client.gui.screens;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FlatLevelGeneratorPresetTags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.slf4j.Logger;

public class PresetFlatWorldScreen extends Screen {
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int SLOT_BG_SIZE = 18;
   private static final int SLOT_STAT_HEIGHT = 20;
   private static final int SLOT_BG_X = 1;
   private static final int SLOT_BG_Y = 1;
   private static final int SLOT_FG_X = 2;
   private static final int SLOT_FG_Y = 2;
   private static final ResourceKey<Biome> DEFAULT_BIOME = Biomes.PLAINS;
   public static final Component UNKNOWN_PRESET = Component.translatable("flat_world_preset.unknown");
   private final CreateFlatWorldScreen parent;
   private Component shareText;
   private Component listText;
   private PresetFlatWorldScreen.PresetsList list;
   private Button selectButton;
   EditBox export;
   FlatLevelGeneratorSettings settings;

   public PresetFlatWorldScreen(CreateFlatWorldScreen $$0) {
      super(Component.translatable("createWorld.customize.presets.title"));
      this.parent = $$0;
   }

   @Nullable
   private static FlatLayerInfo getLayerInfoFromString(HolderGetter<Block> $$0, String $$1, int $$2) {
      List<String> $$3 = Splitter.on('*').limit(2).splitToList($$1);
      int $$5;
      String $$4;
      if ($$3.size() == 2) {
         $$4 = (String)$$3.get(1);

         try {
            $$5 = Math.max(Integer.parseInt((String)$$3.get(0)), 0);
         } catch (NumberFormatException var11) {
            LOGGER.error("Error while parsing flat world string", var11);
            return null;
         }
      } else {
         $$4 = (String)$$3.get(0);
         $$5 = 1;
      }

      int $$9 = Math.min($$2 + $$5, DimensionType.Y_SIZE);
      int $$10 = $$9 - $$2;

      Optional<Holder.Reference<Block>> $$11;
      try {
         $$11 = $$0.get(ResourceKey.create(Registries.BLOCK, ResourceLocation.parse($$4)));
      } catch (Exception var10) {
         LOGGER.error("Error while parsing flat world string", var10);
         return null;
      }

      if ($$11.isEmpty()) {
         LOGGER.error("Error while parsing flat world string => Unknown block, {}", $$4);
         return null;
      } else {
         return new FlatLayerInfo($$10, (Block)((Holder.Reference)$$11.get()).value());
      }
   }

   private static List<FlatLayerInfo> getLayersInfoFromString(HolderGetter<Block> $$0, String $$1) {
      List<FlatLayerInfo> $$2 = Lists.<FlatLayerInfo>newArrayList();
      String[] $$3 = $$1.split(",");
      int $$4 = 0;

      for(String $$5 : $$3) {
         FlatLayerInfo $$6 = getLayerInfoFromString($$0, $$5, $$4);
         if ($$6 == null) {
            return Collections.emptyList();
         }

         int $$7 = DimensionType.Y_SIZE - $$4;
         if ($$7 > 0) {
            $$2.add($$6.heightLimited($$7));
            $$4 += $$6.getHeight();
         }
      }

      return $$2;
   }

   public static FlatLevelGeneratorSettings fromString(
      HolderGetter<Block> $$0,
      HolderGetter<Biome> $$1,
      HolderGetter<StructureSet> $$2,
      HolderGetter<PlacedFeature> $$3,
      String $$4,
      FlatLevelGeneratorSettings $$5
   ) {
      Iterator<String> $$6 = Splitter.on(';').split($$4).iterator();
      if (!$$6.hasNext()) {
         return FlatLevelGeneratorSettings.getDefault($$1, $$2, $$3);
      } else {
         List<FlatLayerInfo> $$7 = getLayersInfoFromString($$0, (String)$$6.next());
         if ($$7.isEmpty()) {
            return FlatLevelGeneratorSettings.getDefault($$1, $$2, $$3);
         } else {
            Holder.Reference<Biome> $$8 = $$1.getOrThrow(DEFAULT_BIOME);
            Holder<Biome> $$9 = $$8;
            if ($$6.hasNext()) {
               String $$10 = (String)$$6.next();
               $$9 = (Holder)Optional.ofNullable(ResourceLocation.tryParse($$10))
                  .map($$0x -> ResourceKey.create(Registries.BIOME, $$0x))
                  .flatMap($$1::get)
                  .orElseGet(() -> {
                     LOGGER.warn("Invalid biome: {}", $$10);
                     return $$8;
                  });
            }

            return $$5.withBiomeAndLayers($$7, $$5.structureOverrides(), $$9);
         }
      }
   }

   static String save(FlatLevelGeneratorSettings $$0) {
      StringBuilder $$1 = new StringBuilder();

      for(int $$2 = 0; $$2 < $$0.getLayersInfo().size(); ++$$2) {
         if ($$2 > 0) {
            $$1.append(",");
         }

         $$1.append($$0.getLayersInfo().get($$2));
      }

      $$1.append(";");
      $$1.append($$0.getBiome().unwrapKey().map(ResourceKey::location).orElseThrow(() -> new IllegalStateException("Biome not registered")));
      return $$1.toString();
   }

   @Override
   protected void init() {
      this.shareText = Component.translatable("createWorld.customize.presets.share");
      this.listText = Component.translatable("createWorld.customize.presets.list");
      this.export = new EditBox(this.font, 50, 40, this.width - 100, 20, this.shareText);
      this.export.setMaxLength(1230);
      WorldCreationContext $$0 = this.parent.parent.getUiState().getSettings();
      RegistryAccess $$1 = $$0.worldgenLoadContext();
      FeatureFlagSet $$2 = $$0.dataConfiguration().enabledFeatures();
      HolderGetter<Biome> $$3 = $$1.lookupOrThrow(Registries.BIOME);
      HolderGetter<StructureSet> $$4 = $$1.lookupOrThrow(Registries.STRUCTURE_SET);
      HolderGetter<PlacedFeature> $$5 = $$1.lookupOrThrow(Registries.PLACED_FEATURE);
      HolderGetter<Block> $$6 = $$1.lookupOrThrow(Registries.BLOCK).filterFeatures($$2);
      this.export.setValue(save(this.parent.settings()));
      this.settings = this.parent.settings();
      this.addWidget(this.export);
      this.list = this.addRenderableWidget(new PresetFlatWorldScreen.PresetsList($$1, $$2));
      this.selectButton = this.addRenderableWidget(Button.builder(Component.translatable("createWorld.customize.presets.select"), $$4x -> {
         FlatLevelGeneratorSettings $$5xx = fromString($$6, $$3, $$4, $$5, this.export.getValue(), this.settings);
         this.parent.setConfig($$5xx);
         this.minecraft.setScreen(this.parent);
      }).bounds(this.width / 2 - 155, this.height - 28, 150, 20).build());
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.minecraft.setScreen(this.parent))
            .bounds(this.width / 2 + 5, this.height - 28, 150, 20)
            .build()
      );
      this.updateButtonValidity(this.list.getSelected() != null);
   }

   @Override
   public boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      return this.list.mouseScrolled($$0, $$1, $$2, $$3);
   }

   @Override
   public void resize(Minecraft $$0, int $$1, int $$2) {
      String $$3 = this.export.getValue();
      this.init($$0, $$1, $$2);
      this.export.setValue($$3);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.title, this.width / 2, 8, -1);
      $$0.drawString(this.font, this.shareText, 51, 30, -6250336);
      $$0.drawString(this.font, this.listText, 51, 68, -6250336);
      this.export.render($$0, $$1, $$2, $$3);
   }

   public void updateButtonValidity(boolean $$0) {
      this.selectButton.active = $$0 || this.export.getValue().length() > 1;
   }

   class PresetsList extends ObjectSelectionList<PresetFlatWorldScreen.PresetsList.Entry> {
      public PresetsList(final RegistryAccess param2, final FeatureFlagSet param3) {
         super(PresetFlatWorldScreen.this.minecraft, PresetFlatWorldScreen.this.width, PresetFlatWorldScreen.this.height - 117, 80, 24);

         for(Holder<FlatLevelGeneratorPreset> $$2 : $$0.lookupOrThrow(Registries.FLAT_LEVEL_GENERATOR_PRESET)
            .getTagOrEmpty(FlatLevelGeneratorPresetTags.VISIBLE)) {
            Set<Block> $$3 = (Set)((FlatLevelGeneratorPreset)$$2.value())
               .settings()
               .getLayersInfo()
               .stream()
               .map($$0x -> $$0x.getBlockState().getBlock())
               .filter($$1x -> !$$1x.isEnabled($$1))
               .collect(Collectors.toSet());
            if (!$$3.isEmpty()) {
               PresetFlatWorldScreen.LOGGER
                  .info(
                     "Discarding flat world preset {} since it contains experimental blocks {}",
                     $$2.unwrapKey().map($$0x -> $$0x.location().toString()).orElse("<unknown>"),
                     $$3
                  );
            } else {
               this.addEntry(new PresetFlatWorldScreen.PresetsList.Entry($$2));
            }
         }
      }

      public void setSelected(@Nullable PresetFlatWorldScreen.PresetsList.Entry $$0) {
         super.setSelected($$0);
         PresetFlatWorldScreen.this.updateButtonValidity($$0 != null);
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         if (super.keyPressed($$0)) {
            return true;
         } else {
            if ($$0.isSelection() && this.getSelected() != null) {
               this.getSelected().select();
            }

            return false;
         }
      }

      public class Entry extends ObjectSelectionList.Entry<PresetFlatWorldScreen.PresetsList.Entry> {
         private static final ResourceLocation STATS_ICON_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/stats_icons.png");
         private final FlatLevelGeneratorPreset preset;
         private final Component name;

         public Entry(final Holder<FlatLevelGeneratorPreset> param2) {
            this.preset = (FlatLevelGeneratorPreset)$$1.value();
            this.name = (Component)$$1.unwrapKey()
               .map($$0x -> Component.translatable($$0x.location().toLanguageKey("flat_world_preset")))
               .orElse(PresetFlatWorldScreen.UNKNOWN_PRESET);
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            this.blitSlot($$0, this.getContentX(), this.getContentY(), this.preset.displayItem().value());
            $$0.drawString(PresetFlatWorldScreen.this.font, this.name, this.getContentX() + 18 + 5, this.getContentY() + 6, -1);
         }

         @Override
         public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
            this.select();
            return super.mouseClicked($$0, $$1);
         }

         void select() {
            PresetsList.this.setSelected(this);
            PresetFlatWorldScreen.this.settings = this.preset.settings();
            PresetFlatWorldScreen.this.export.setValue(PresetFlatWorldScreen.save(PresetFlatWorldScreen.this.settings));
            PresetFlatWorldScreen.this.export.moveCursorToStart(false);
         }

         private void blitSlot(GuiGraphics $$0, int $$1, int $$2, Item $$3) {
            this.blitSlotBg($$0, $$1 + 1, $$2 + 1);
            $$0.renderFakeItem(new ItemStack($$3), $$1 + 2, $$2 + 2);
         }

         private void blitSlotBg(GuiGraphics $$0, int $$1, int $$2) {
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, PresetFlatWorldScreen.SLOT_SPRITE, $$1, $$2, 18, 18);
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.name);
         }
      }
   }
}
