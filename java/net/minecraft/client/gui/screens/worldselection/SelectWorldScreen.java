package net.minecraft.client.gui.screens.worldselection;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

public class SelectWorldScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final WorldOptions TEST_OPTIONS = new WorldOptions((long)"test1".hashCode(), true, false);
   protected final Screen lastScreen;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 8 + 9 + 8 + 20 + 4, 60);
   @Nullable
   private Button deleteButton;
   @Nullable
   private Button selectButton;
   @Nullable
   private Button renameButton;
   @Nullable
   private Button copyButton;
   @Nullable
   protected EditBox searchBox;
   @Nullable
   private WorldSelectionList list;

   public SelectWorldScreen(Screen $$0) {
      super(Component.translatable("selectWorld.title"));
      this.lastScreen = $$0;
   }

   @Override
   protected void init() {
      LinearLayout $$0 = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.title, this.font));
      LinearLayout $$1 = $$0.addChild(LinearLayout.horizontal().spacing(4));
      if (SharedConstants.DEBUG_WORLD_RECREATE) {
         $$1.addChild(this.createDebugWorldRecreateButton());
      }

      this.searchBox = $$1.addChild(new EditBox(this.font, this.width / 2 - 100, 22, 200, 20, this.searchBox, Component.translatable("selectWorld.search")));
      this.searchBox.setResponder($$0x -> {
         if (this.list != null) {
            this.list.updateFilter($$0x);
         }
      });
      Consumer<WorldSelectionList.WorldListEntry> $$2 = WorldSelectionList.WorldListEntry::joinWorld;
      this.list = this.layout
         .addToContents(
            new WorldSelectionList.Builder(this.minecraft, this)
               .width(this.width)
               .height(this.layout.getContentHeight())
               .filter(this.searchBox.getValue())
               .oldList(this.list)
               .onEntrySelect(this::updateButtonStatus)
               .onEntryInteract($$2)
               .build()
         );
      this.createFooterButtons($$2, this.list);
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
      this.updateButtonStatus(null);
   }

   private void createFooterButtons(Consumer<WorldSelectionList.WorldListEntry> $$0, WorldSelectionList $$1) {
      GridLayout $$2 = this.layout.addToFooter(new GridLayout().columnSpacing(8).rowSpacing(4));
      $$2.defaultCellSetting().alignHorizontallyCenter();
      GridLayout.RowHelper $$3 = $$2.createRowHelper(4);
      this.selectButton = $$3.addChild(Button.builder(LevelSummary.PLAY_WORLD, $$2x -> $$1.getSelectedOpt().ifPresent($$0)).build(), 2);
      $$3.addChild(
         Button.builder(Component.translatable("selectWorld.create"), $$1x -> CreateWorldScreen.openFresh(this.minecraft, $$1::returnToScreen)).build(), 2
      );
      this.renameButton = $$3.addChild(
         Button.builder(Component.translatable("selectWorld.edit"), $$1x -> $$1.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::editWorld))
            .width(71)
            .build()
      );
      this.deleteButton = $$3.addChild(
         Button.builder(Component.translatable("selectWorld.delete"), $$1x -> $$1.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::deleteWorld))
            .width(71)
            .build()
      );
      this.copyButton = $$3.addChild(
         Button.builder(
               Component.translatable("selectWorld.recreate"), $$1x -> $$1.getSelectedOpt().ifPresent(WorldSelectionList.WorldListEntry::recreateWorld)
            )
            .width(71)
            .build()
      );
      $$3.addChild(Button.builder(CommonComponents.GUI_BACK, $$0x -> this.minecraft.setScreen(this.lastScreen)).width(71).build());
   }

   private Button createDebugWorldRecreateButton() {
      return Button.builder(
            Component.literal("DEBUG recreate"),
            $$0 -> {
               try {
                  String $$1 = "DEBUG world";
                  if (this.list != null && !this.list.children().isEmpty()) {
                     WorldSelectionList.Entry $$2 = (WorldSelectionList.Entry)this.list.children().getFirst();
                     if ($$2 instanceof WorldSelectionList.WorldListEntry $$3 && $$3.getLevelName().equals("DEBUG world")) {
                        $$3.doDeleteWorld();
                     }
                  }
      
                  LevelSettings $$4 = new LevelSettings(
                     "DEBUG world",
                     GameType.SPECTATOR,
                     false,
                     Difficulty.NORMAL,
                     true,
                     new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()),
                     WorldDataConfiguration.DEFAULT
                  );
                  String $$5 = FileUtil.findAvailableName(this.minecraft.getLevelSource().getBaseDir(), "DEBUG world", "");
                  this.minecraft.createWorldOpenFlows().createFreshLevel($$5, $$4, TEST_OPTIONS, WorldPresets::createNormalWorldDimensions, this);
               } catch (IOException var5) {
                  LOGGER.error("Failed to recreate the debug world", var5);
               }
            }
         )
         .width(72)
         .build();
   }

   @Override
   protected void repositionElements() {
      if (this.list != null) {
         this.list.updateSize(this.width, this.layout);
      }

      this.layout.arrangeElements();
   }

   @Override
   protected void setInitialFocus() {
      if (this.searchBox != null) {
         this.setInitialFocus(this.searchBox);
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   public void updateButtonStatus(@Nullable LevelSummary $$0) {
      if (this.selectButton != null && this.renameButton != null && this.copyButton != null && this.deleteButton != null) {
         if ($$0 == null) {
            this.selectButton.setMessage(LevelSummary.PLAY_WORLD);
            this.selectButton.active = false;
            this.renameButton.active = false;
            this.copyButton.active = false;
            this.deleteButton.active = false;
         } else {
            this.selectButton.setMessage($$0.primaryActionMessage());
            this.selectButton.active = $$0.primaryActionActive();
            this.renameButton.active = $$0.canEdit();
            this.copyButton.active = $$0.canRecreate();
            this.deleteButton.active = $$0.canDelete();
         }
      }
   }

   @Override
   public void removed() {
      if (this.list != null) {
         this.list.children().forEach(WorldSelectionList.Entry::close);
      }
   }
}
