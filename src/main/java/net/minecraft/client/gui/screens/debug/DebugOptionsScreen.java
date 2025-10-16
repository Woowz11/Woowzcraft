package net.minecraft.client.gui.screens.debug;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.floats.FloatComparators;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class DebugOptionsScreen extends Screen {
   private static final Component TITLE = Component.translatable("debug.options.title");
   private static final Component SUBTITLE = Component.translatable("debug.options.warning");
   static final Component ENABLED_TEXT = Component.translatable("debug.entry.always");
   static final Component IN_F3_TEXT = Component.translatable("debug.entry.f3");
   static final Component DISABLED_TEXT = CommonComponents.OPTION_OFF;
   static final Component NOT_ALLOWED_TOOLTIP = Component.translatable("debug.options.notAllowed.tooltip");
   private static final Component SEARCH = Component.translatable("debug.options.search").withStyle(EditBox.SEARCH_HINT_STYLE);
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 61, 33);
   @Nullable
   private DebugOptionsScreen.OptionList optionList;
   private EditBox searchBox;
   final List<Button> profileButtons = new ArrayList();

   public DebugOptionsScreen() {
      super(TITLE);
   }

   @Override
   protected void init() {
      LinearLayout $$0 = this.layout.addToHeader(LinearLayout.vertical().spacing(8));
      this.optionList = new DebugOptionsScreen.OptionList();
      int $$1 = this.optionList.getRowWidth();
      LinearLayout $$2 = LinearLayout.horizontal().spacing(8);
      $$2.addChild(new SpacerElement($$1 / 3, 1));
      $$2.addChild(new StringWidget(TITLE, this.font), $$2.newCellSettings().alignVerticallyMiddle());
      this.searchBox = new EditBox(this.font, 0, 0, $$1 / 3, 20, this.searchBox, SEARCH);
      this.searchBox.setResponder($$0x -> this.optionList.updateSearch($$0x));
      this.searchBox.setHint(SEARCH);
      $$2.addChild(this.searchBox);
      $$0.addChild($$2, LayoutSettings::alignHorizontallyCenter);
      $$0.addChild(new MultiLineTextWidget(SUBTITLE, this.font).setMaxWidth($$1).setCentered(true).setColor(-2142128), LayoutSettings::alignHorizontallyCenter);
      this.layout.addToContents(this.optionList);
      LinearLayout $$3 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.addProfileButton(DebugScreenProfile.DEFAULT, $$3);
      this.addProfileButton(DebugScreenProfile.PERFORMANCE, $$3);
      $$3.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.onClose()).width(60).build());
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
   }

   @Override
   public void renderBlurredBackground(GuiGraphics $$0) {
      this.minecraft.gui.renderDebugOverlay($$0);
      super.renderBlurredBackground($$0);
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.searchBox);
   }

   private void addProfileButton(DebugScreenProfile $$0, LinearLayout $$1) {
      Button $$2 = Button.builder(Component.translatable($$0.translationKey()), $$1x -> {
         this.minecraft.debugEntries.loadProfile($$0);
         this.minecraft.debugEntries.save();
         this.optionList.refreshEntries();

         for(Button $$2xx : this.profileButtons) {
            $$2xx.active = true;
         }

         $$1x.active = false;
      }).width(120).build();
      $$2.active = !this.minecraft.debugEntries.isUsingProfile($$0);
      this.profileButtons.add($$2);
      $$1.addChild($$2);
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.optionList != null) {
         this.optionList.updateSize(this.width, this.layout);
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
   }

   public abstract static class AbstractOptionEntry extends ContainerObjectSelectionList.Entry<DebugOptionsScreen.AbstractOptionEntry> {
      public abstract void refreshEntry();
   }

   class CategoryEntry extends DebugOptionsScreen.AbstractOptionEntry {
      final Component category;

      public CategoryEntry(final Component param2) {
         this.category = $$0;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         $$0.drawCenteredString(
            DebugOptionsScreen.this.minecraft.font, this.category, this.getContentX() + this.getContentWidth() / 2, this.getContentY() + 5, -1
         );
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return ImmutableList.of();
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(new NarratableEntry() {
            @Override
            public NarratableEntry.NarrationPriority narrationPriority() {
               return NarratableEntry.NarrationPriority.HOVERED;
            }

            @Override
            public void updateNarration(NarrationElementOutput $$0) {
               $$0.add(NarratedElementType.TITLE, CategoryEntry.this.category);
            }
         });
      }

      @Override
      public void refreshEntry() {
      }
   }

   class OptionEntry extends DebugOptionsScreen.AbstractOptionEntry {
      private final ResourceLocation location;
      protected final List<AbstractWidget> children = Lists.<AbstractWidget>newArrayList();
      private final CycleButton<Boolean> always;
      private final CycleButton<Boolean> f3;
      private final CycleButton<Boolean> never;
      private final String name;
      private final boolean isAllowed;

      public OptionEntry(final ResourceLocation param2) {
         this.location = $$0;
         DebugScreenEntry $$1 = DebugScreenEntries.getEntry($$0);
         this.isAllowed = $$1 != null && $$1.isAllowed(DebugOptionsScreen.this.minecraft.showOnlyReducedInfo());
         String $$2 = $$0.getPath();
         if (this.isAllowed) {
            this.name = $$2;
         } else {
            this.name = ChatFormatting.ITALIC + $$2;
         }

         this.always = CycleButton.booleanBuilder(
               DebugOptionsScreen.ENABLED_TEXT.copy().withColor(-2142128), DebugOptionsScreen.ENABLED_TEXT.copy().withColor(-4539718)
            )
            .displayOnlyValue()
            .withCustomNarration(this::narrateButton)
            .create(10, 5, 44, 16, Component.literal($$2), ($$1x, $$2x) -> this.setValue($$0, DebugScreenEntryStatus.ALWAYS_ON));
         this.f3 = CycleButton.booleanBuilder(DebugOptionsScreen.IN_F3_TEXT.copy().withColor(-171), DebugOptionsScreen.IN_F3_TEXT.copy().withColor(-4539718))
            .displayOnlyValue()
            .withCustomNarration(this::narrateButton)
            .create(10, 5, 44, 16, Component.literal($$2), ($$1x, $$2x) -> this.setValue($$0, DebugScreenEntryStatus.IN_F3));
         this.never = CycleButton.booleanBuilder(
               DebugOptionsScreen.DISABLED_TEXT.copy().withColor(-1), DebugOptionsScreen.DISABLED_TEXT.copy().withColor(-4539718)
            )
            .displayOnlyValue()
            .withCustomNarration(this::narrateButton)
            .create(10, 5, 44, 16, Component.literal($$2), ($$1x, $$2x) -> this.setValue($$0, DebugScreenEntryStatus.NEVER));
         this.children.add(this.never);
         this.children.add(this.f3);
         this.children.add(this.always);
         this.refreshEntry();
      }

      private MutableComponent narrateButton(CycleButton<Boolean> $$0) {
         DebugScreenEntryStatus $$1 = DebugOptionsScreen.this.minecraft.debugEntries.getStatus(this.location);
         MutableComponent $$2 = Component.translatable("debug.entry.currently." + $$1.getSerializedName(), this.name);
         return CommonComponents.optionNameValue($$2, $$0.getMessage());
      }

      private void setValue(ResourceLocation $$0, DebugScreenEntryStatus $$1) {
         DebugOptionsScreen.this.minecraft.debugEntries.setStatus($$0, $$1);

         for(Button $$2 : DebugOptionsScreen.this.profileButtons) {
            $$2.active = true;
         }

         this.refreshEntry();
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5 = this.getContentX();
         int $$6 = this.getContentY();
         $$0.drawString(DebugOptionsScreen.this.minecraft.font, this.name, $$5, $$6 + 5, this.isAllowed ? -1 : -8355712);
         int $$7 = $$5 + this.getContentWidth() - this.never.getWidth() - this.f3.getWidth() - this.always.getWidth();
         if (!this.isAllowed && $$3 && $$1 < $$7) {
            $$0.setTooltipForNextFrame(DebugOptionsScreen.NOT_ALLOWED_TOOLTIP, $$1, $$2);
         }

         this.never.setX($$7);
         this.f3.setX(this.never.getX() + this.never.getWidth());
         this.always.setX(this.f3.getX() + this.f3.getWidth());
         this.always.setY($$6);
         this.f3.setY($$6);
         this.never.setY($$6);
         this.always.render($$0, $$1, $$2, $$4);
         this.f3.render($$0, $$1, $$2, $$4);
         this.never.render($$0, $$1, $$2, $$4);
      }

      @Override
      public void refreshEntry() {
         DebugScreenEntryStatus $$0 = DebugOptionsScreen.this.minecraft.debugEntries.getStatus(this.location);
         this.always.setValue($$0 == DebugScreenEntryStatus.ALWAYS_ON);
         this.f3.setValue($$0 == DebugScreenEntryStatus.IN_F3);
         this.never.setValue($$0 == DebugScreenEntryStatus.NEVER);
         this.always.active = !this.always.getValue();
         this.f3.active = !this.f3.getValue();
         this.never.active = !this.never.getValue();
      }
   }

   class OptionList extends ContainerObjectSelectionList<DebugOptionsScreen.AbstractOptionEntry> {
      private static final Comparator<java.util.Map.Entry<ResourceLocation, DebugScreenEntry>> COMPARATOR = ($$0, $$1) -> {
         int $$2 = FloatComparators.NATURAL_COMPARATOR
            .compare(((DebugScreenEntry)$$0.getValue()).category().sortKey(), ((DebugScreenEntry)$$1.getValue()).category().sortKey());
         return $$2 != 0 ? $$2 : ((ResourceLocation)$$0.getKey()).compareTo((ResourceLocation)$$1.getKey());
      };
      private static final int ITEM_HEIGHT = 20;

      public OptionList() {
         super(
            Minecraft.getInstance(),
            DebugOptionsScreen.this.width,
            DebugOptionsScreen.this.layout.getContentHeight(),
            DebugOptionsScreen.this.layout.getHeaderHeight(),
            20
         );
         this.updateSearch("");
      }

      @Override
      public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
         super.renderWidget($$0, $$1, $$2, $$3);
      }

      @Override
      public int getRowWidth() {
         return 310;
      }

      public void refreshEntries() {
         this.children().forEach(DebugOptionsScreen.AbstractOptionEntry::refreshEntry);
      }

      public void updateSearch(String $$0) {
         this.clearEntries();
         List<java.util.Map.Entry<ResourceLocation, DebugScreenEntry>> $$1 = new ArrayList(DebugScreenEntries.allEntries().entrySet());
         $$1.sort(COMPARATOR);
         DebugEntryCategory $$2 = null;

         for(java.util.Map.Entry<ResourceLocation, DebugScreenEntry> $$3 : $$1) {
            if (((ResourceLocation)$$3.getKey()).getPath().contains($$0)) {
               DebugEntryCategory $$4 = ((DebugScreenEntry)$$3.getValue()).category();
               if (!$$4.equals($$2)) {
                  this.addEntry(DebugOptionsScreen.this.new CategoryEntry($$4.label()));
                  $$2 = $$4;
               }

               this.addEntry(DebugOptionsScreen.this.new OptionEntry((ResourceLocation)$$3.getKey()));
            }
         }

         this.notifyListUpdated();
      }

      private void notifyListUpdated() {
         this.refreshScrollAmount();
         DebugOptionsScreen.this.triggerImmediateNarration(true);
      }
   }
}
