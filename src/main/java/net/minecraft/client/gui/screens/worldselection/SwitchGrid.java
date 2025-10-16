package net.minecraft.client.gui.screens.worldselection;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

class SwitchGrid {
   private static final int DEFAULT_SWITCH_BUTTON_WIDTH = 44;
   private final List<SwitchGrid.LabeledSwitch> switches;
   private final Layout layout;

   SwitchGrid(List<SwitchGrid.LabeledSwitch> $$0, Layout $$1) {
      this.switches = $$0;
      this.layout = $$1;
   }

   public Layout layout() {
      return this.layout;
   }

   public void refreshStates() {
      this.switches.forEach(SwitchGrid.LabeledSwitch::refreshState);
   }

   public static SwitchGrid.Builder builder(int $$0) {
      return new SwitchGrid.Builder($$0);
   }

   public static class Builder {
      final int width;
      private final List<SwitchGrid.SwitchBuilder> switchBuilders = new ArrayList();
      int paddingLeft;
      int rowSpacing = 4;
      int rowCount;
      Optional<SwitchGrid.InfoUnderneathSettings> infoUnderneath = Optional.empty();

      public Builder(int $$0) {
         this.width = $$0;
      }

      void increaseRow() {
         ++this.rowCount;
      }

      public SwitchGrid.SwitchBuilder addSwitch(Component $$0, BooleanSupplier $$1, Consumer<Boolean> $$2) {
         SwitchGrid.SwitchBuilder $$3 = new SwitchGrid.SwitchBuilder($$0, $$1, $$2, 44);
         this.switchBuilders.add($$3);
         return $$3;
      }

      public SwitchGrid.Builder withPaddingLeft(int $$0) {
         this.paddingLeft = $$0;
         return this;
      }

      public SwitchGrid.Builder withRowSpacing(int $$0) {
         this.rowSpacing = $$0;
         return this;
      }

      public SwitchGrid build() {
         GridLayout $$0 = new GridLayout().rowSpacing(this.rowSpacing);
         $$0.addChild(SpacerElement.width(this.width - 44), 0, 0);
         $$0.addChild(SpacerElement.width(44), 0, 1);
         List<SwitchGrid.LabeledSwitch> $$1 = new ArrayList();
         this.rowCount = 0;

         for(SwitchGrid.SwitchBuilder $$2 : this.switchBuilders) {
            $$1.add($$2.build(this, $$0, 0));
         }

         $$0.arrangeElements();
         SwitchGrid $$3 = new SwitchGrid($$1, $$0);
         $$3.refreshStates();
         return $$3;
      }

      public SwitchGrid.Builder withInfoUnderneath(int $$0, boolean $$1) {
         this.infoUnderneath = Optional.of(new SwitchGrid.InfoUnderneathSettings($$0, $$1));
         return this;
      }
   }

   static record InfoUnderneathSettings(int maxInfoRows, boolean alwaysMaxHeight) {
      final int maxInfoRows;
      final boolean alwaysMaxHeight;
   }

   static record LabeledSwitch(CycleButton<Boolean> button, BooleanSupplier stateSupplier, @Nullable BooleanSupplier isActiveCondition) {
      public void refreshState() {
         this.button.setValue(this.stateSupplier.getAsBoolean());
         if (this.isActiveCondition != null) {
            this.button.active = this.isActiveCondition.getAsBoolean();
         }
      }
   }

   public static class SwitchBuilder {
      private final Component label;
      private final BooleanSupplier stateSupplier;
      private final Consumer<Boolean> onClicked;
      @Nullable
      private Component info;
      @Nullable
      private BooleanSupplier isActiveCondition;
      private final int buttonWidth;

      SwitchBuilder(Component $$0, BooleanSupplier $$1, Consumer<Boolean> $$2, int $$3) {
         this.label = $$0;
         this.stateSupplier = $$1;
         this.onClicked = $$2;
         this.buttonWidth = $$3;
      }

      public SwitchGrid.SwitchBuilder withIsActiveCondition(BooleanSupplier $$0) {
         this.isActiveCondition = $$0;
         return this;
      }

      public SwitchGrid.SwitchBuilder withInfo(Component $$0) {
         this.info = $$0;
         return this;
      }

      SwitchGrid.LabeledSwitch build(SwitchGrid.Builder $$0, GridLayout $$1, int $$2) {
         $$0.increaseRow();
         StringWidget $$3 = new StringWidget(this.label, Minecraft.getInstance().font);
         $$1.addChild($$3, $$0.rowCount, $$2, $$1.newCellSettings().align(0.0F, 0.5F).paddingLeft($$0.paddingLeft));
         Optional<SwitchGrid.InfoUnderneathSettings> $$4 = $$0.infoUnderneath;
         CycleButton.Builder<Boolean> $$5 = CycleButton.onOffBuilder(this.stateSupplier.getAsBoolean());
         $$5.displayOnlyValue();
         boolean $$6 = this.info != null && $$4.isEmpty();
         if ($$6) {
            Tooltip $$7 = Tooltip.create(this.info);
            $$5.withTooltip($$1x -> $$7);
         }

         if (this.info != null && !$$6) {
            $$5.withCustomNarration($$0x -> CommonComponents.joinForNarration(this.label, $$0x.createDefaultNarrationMessage(), this.info));
         } else {
            $$5.withCustomNarration($$0x -> CommonComponents.joinForNarration(this.label, $$0x.createDefaultNarrationMessage()));
         }

         CycleButton<Boolean> $$8 = $$5.create(0, 0, this.buttonWidth, 20, Component.empty(), ($$0x, $$1x) -> this.onClicked.accept($$1x));
         if (this.isActiveCondition != null) {
            $$8.active = this.isActiveCondition.getAsBoolean();
         }

         $$1.addChild($$8, $$0.rowCount, $$2 + 1, $$1.newCellSettings().alignHorizontallyRight());
         if (this.info != null) {
            $$4.ifPresent($$3x -> {
               Component $$4xx = this.info.copy().withStyle(ChatFormatting.GRAY);
               Font $$5xx = Minecraft.getInstance().font;
               MultiLineTextWidget $$6xx = new MultiLineTextWidget($$4xx, $$5xx);
               $$6xx.setMaxWidth($$0.width - $$0.paddingLeft - this.buttonWidth);
               $$6xx.setMaxRows($$3x.maxInfoRows());
               $$0.increaseRow();
               int $$7 = $$3x.alwaysMaxHeight ? 9 * $$3x.maxInfoRows - $$6xx.getHeight() : 0;
               $$1.addChild($$6xx, $$0.rowCount, $$2, $$1.newCellSettings().paddingTop(-$$0.rowSpacing).paddingBottom($$7));
            });
         }

         return new SwitchGrid.LabeledSwitch($$8, this.stateSupplier, this.isActiveCondition);
      }
   }
}
