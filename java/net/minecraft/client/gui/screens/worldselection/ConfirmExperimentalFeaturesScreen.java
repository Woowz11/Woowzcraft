package net.minecraft.client.gui.screens.worldselection;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.flag.FeatureFlags;

public class ConfirmExperimentalFeaturesScreen extends Screen {
   private static final Component TITLE = Component.translatable("selectWorld.experimental.title");
   private static final Component MESSAGE = Component.translatable("selectWorld.experimental.message");
   private static final Component DETAILS_BUTTON = Component.translatable("selectWorld.experimental.details");
   private static final int COLUMN_SPACING = 10;
   private static final int DETAILS_BUTTON_WIDTH = 100;
   private final BooleanConsumer callback;
   final Collection<Pack> enabledPacks;
   private final GridLayout layout = new GridLayout().columnSpacing(10).rowSpacing(20);

   public ConfirmExperimentalFeaturesScreen(Collection<Pack> $$0, BooleanConsumer $$1) {
      super(TITLE);
      this.enabledPacks = $$0;
      this.callback = $$1;
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), MESSAGE);
   }

   @Override
   protected void init() {
      super.init();
      GridLayout.RowHelper $$0 = this.layout.createRowHelper(2);
      LayoutSettings $$1 = $$0.newCellSettings().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.title, this.font), 2, $$1);
      MultiLineTextWidget $$2 = $$0.addChild(new MultiLineTextWidget(MESSAGE, this.font).setCentered(true), 2, $$1);
      $$2.setMaxWidth(310);
      $$0.addChild(
         Button.builder(DETAILS_BUTTON, $$0x -> this.minecraft.setScreen(new ConfirmExperimentalFeaturesScreen.DetailsScreen())).width(100).build(), 2, $$1
      );
      $$0.addChild(Button.builder(CommonComponents.GUI_PROCEED, $$0x -> this.callback.accept(true)).build());
      $$0.addChild(Button.builder(CommonComponents.GUI_BACK, $$0x -> this.callback.accept(false)).build());
      this.layout.visitWidgets($$1x -> {
      });
      this.layout.arrangeElements();
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      FrameLayout.alignInRectangle(this.layout, 0, 0, this.width, this.height, 0.5F, 0.5F);
   }

   @Override
   public void onClose() {
      this.callback.accept(false);
   }

   class DetailsScreen extends Screen {
      private static final Component TITLE = Component.translatable("selectWorld.experimental.details.title");
      final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
      @Nullable
      private ConfirmExperimentalFeaturesScreen.DetailsScreen.PackList list;

      DetailsScreen() {
         super(TITLE);
      }

      @Override
      protected void init() {
         this.layout.addTitleHeader(TITLE, this.font);
         this.list = this.layout
            .addToContents(
               new ConfirmExperimentalFeaturesScreen.DetailsScreen.PackList(this, this.minecraft, ConfirmExperimentalFeaturesScreen.this.enabledPacks)
            );
         this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, $$0 -> this.onClose()).build());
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
      public void onClose() {
         this.minecraft.setScreen(ConfirmExperimentalFeaturesScreen.this);
      }

      class PackList extends ObjectSelectionList<ConfirmExperimentalFeaturesScreen.DetailsScreen.PackListEntry> {
         public PackList(final Minecraft param1, final Collection<Pack> param2, final Collection param3) {
            super($$0, var1.width, var1.layout.getContentHeight(), var1.layout.getHeaderHeight(), (9 + 2) * 3);

            for(Pack $$2 : $$1) {
               String $$3 = FeatureFlags.printMissingFlags(FeatureFlags.VANILLA_SET, $$2.getRequestedFeatures());
               if (!$$3.isEmpty()) {
                  Component $$4 = ComponentUtils.mergeStyles($$2.getTitle().copy(), Style.EMPTY.withBold(true));
                  Component $$5 = Component.translatable("selectWorld.experimental.details.entry", $$3);
                  this.addEntry(var1.new PackListEntry($$4, $$5, MultiLineLabel.create(var1.font, $$5, this.getRowWidth())));
               }
            }
         }

         @Override
         public int getRowWidth() {
            return this.width * 3 / 4;
         }
      }

      class PackListEntry extends ObjectSelectionList.Entry<ConfirmExperimentalFeaturesScreen.DetailsScreen.PackListEntry> {
         private final Component packId;
         private final Component message;
         private final MultiLineLabel splitMessage;

         PackListEntry(final Component param2, final Component param3, final MultiLineLabel param4) {
            this.packId = $$0;
            this.message = $$1;
            this.splitMessage = $$2;
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            $$0.drawString(DetailsScreen.this.minecraft.font, this.packId, this.getContentX(), this.getContentY(), -1);
            this.splitMessage.render($$0, MultiLineLabel.Align.LEFT, this.getContentX(), this.getContentY() + 12, 9, true, -1);
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", CommonComponents.joinForNarration(this.packId, this.message));
         }
      }
   }
}
