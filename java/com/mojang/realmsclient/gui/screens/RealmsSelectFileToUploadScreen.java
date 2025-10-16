package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import javax.annotation.Nullable;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

public class RealmsSelectFileToUploadScreen extends RealmsScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Component TITLE = Component.translatable("mco.upload.select.world.title");
   private static final Component UNABLE_TO_LOAD_WORLD = Component.translatable("selectWorld.unable_to_load");
   @Nullable
   private final RealmCreationTask realmCreationTask;
   private final RealmsResetWorldScreen lastScreen;
   private final long realmId;
   private final int slotId;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 8 + 9 + 8 + 20 + 4, 33);
   @Nullable
   protected EditBox searchBox;
   @Nullable
   private WorldSelectionList list;
   @Nullable
   private Button uploadButton;

   public RealmsSelectFileToUploadScreen(@Nullable RealmCreationTask $$0, long $$1, int $$2, RealmsResetWorldScreen $$3) {
      super(TITLE);
      this.realmCreationTask = $$0;
      this.lastScreen = $$3;
      this.realmId = $$1;
      this.slotId = $$2;
   }

   @Override
   public void init() {
      LinearLayout $$0 = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.title, this.font));
      this.searchBox = $$0.addChild(new EditBox(this.font, this.width / 2 - 100, 22, 200, 20, this.searchBox, Component.translatable("selectWorld.search")));
      this.searchBox.setResponder($$0x -> {
         if (this.list != null) {
            this.list.updateFilter($$0x);
         }
      });

      try {
         this.list = this.layout
            .addToContents(
               new WorldSelectionList.Builder(this.minecraft, this)
                  .width(this.width)
                  .height(this.layout.getContentHeight())
                  .filter(this.searchBox.getValue())
                  .oldList(this.list)
                  .uploadWorld()
                  .onEntrySelect(this::updateButtonState)
                  .onEntryInteract(this::upload)
                  .build()
            );
      } catch (Exception var3) {
         LOGGER.error("Couldn't load level list", var3);
         this.minecraft.setScreen(new RealmsGenericErrorScreen(UNABLE_TO_LOAD_WORLD, Component.nullToEmpty(var3.getMessage()), this.lastScreen));
         return;
      }

      LinearLayout $$2 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      $$2.defaultCellSetting().alignHorizontallyCenter();
      this.uploadButton = $$2.addChild(
         Button.builder(Component.translatable("mco.upload.button.name"), $$0x -> this.list.getSelectedOpt().ifPresent(this::upload)).build()
      );
      $$2.addChild(Button.builder(CommonComponents.GUI_BACK, $$0x -> this.onClose()).build());
      this.updateButtonState(null);
      this.layout.visitWidgets($$1 -> {
      });
      this.repositionElements();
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
      this.setInitialFocus(this.searchBox);
   }

   private void updateButtonState(@Nullable LevelSummary $$0) {
      if (this.list != null && this.uploadButton != null) {
         this.uploadButton.active = this.list.getSelected() != null;
      }
   }

   private void upload(WorldSelectionList.WorldListEntry $$0) {
      this.minecraft.setScreen(new RealmsUploadScreen(this.realmCreationTask, this.realmId, this.slotId, this.lastScreen, $$0.getLevelSummary()));
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(this.getTitle(), this.createLabelNarration());
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }
}
