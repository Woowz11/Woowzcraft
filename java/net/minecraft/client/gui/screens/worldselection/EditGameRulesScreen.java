package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.GameRules;

public class EditGameRulesScreen extends Screen {
   private static final Component TITLE = Component.translatable("editGamerule.title");
   private static final int SPACING = 8;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final Consumer<Optional<GameRules>> exitCallback;
   private final Set<EditGameRulesScreen.RuleEntry> invalidEntries = Sets.<EditGameRulesScreen.RuleEntry>newHashSet();
   private final GameRules gameRules;
   @Nullable
   private EditGameRulesScreen.RuleList ruleList;
   @Nullable
   private Button doneButton;

   public EditGameRulesScreen(GameRules $$0, Consumer<Optional<GameRules>> $$1) {
      super(TITLE);
      this.gameRules = $$0;
      this.exitCallback = $$1;
   }

   @Override
   protected void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.ruleList = this.layout.addToContents(new EditGameRulesScreen.RuleList(this.gameRules));
      LinearLayout $$0 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      this.doneButton = $$0.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.exitCallback.accept(Optional.of(this.gameRules))).build());
      $$0.addChild(Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.onClose()).build());
      this.layout.visitWidgets($$1 -> {
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.ruleList != null) {
         this.ruleList.updateSize(this.width, this.layout);
      }
   }

   @Override
   public void onClose() {
      this.exitCallback.accept(Optional.empty());
   }

   private void updateDoneButton() {
      if (this.doneButton != null) {
         this.doneButton.active = this.invalidEntries.isEmpty();
      }
   }

   void markInvalid(EditGameRulesScreen.RuleEntry $$0) {
      this.invalidEntries.add($$0);
      this.updateDoneButton();
   }

   void clearInvalid(EditGameRulesScreen.RuleEntry $$0) {
      this.invalidEntries.remove($$0);
      this.updateDoneButton();
   }

   public class BooleanRuleEntry extends EditGameRulesScreen.GameRuleEntry {
      private final CycleButton<Boolean> checkbox;

      public BooleanRuleEntry(
         final Component param1,
         final List<FormattedCharSequence> param2,
         final String param3,
         final GameRules.BooleanValue param4,
         final GameRules.BooleanValue param5
      ) {
         super($$2, $$1);
         this.checkbox = CycleButton.onOffBuilder($$4.get())
            .displayOnlyValue()
            .withCustomNarration($$1x -> $$1x.createDefaultNarrationMessage().append("\n").append($$3))
            .create(10, 5, 44, 20, $$1, ($$1x, $$2x) -> $$4.set($$2x, null));
         this.children.add(this.checkbox);
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.renderLabel($$0, this.getContentY(), this.getContentX());
         this.checkbox.setX(this.getContentRight() - 45);
         this.checkbox.setY(this.getContentY());
         this.checkbox.render($$0, $$1, $$2, $$4);
      }
   }

   public class CategoryRuleEntry extends EditGameRulesScreen.RuleEntry {
      final Component label;

      public CategoryRuleEntry(final Component param2) {
         super(null);
         this.label = $$1;
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         $$0.drawCenteredString(EditGameRulesScreen.this.minecraft.font, this.label, this.getContentXMiddle(), this.getContentY() + 5, -1);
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
               $$0.add(NarratedElementType.TITLE, CategoryRuleEntry.this.label);
            }
         });
      }
   }

   @FunctionalInterface
   interface EntryFactory<T extends GameRules.Value<T>> {
      EditGameRulesScreen.RuleEntry create(Component var1, List<FormattedCharSequence> var2, String var3, T var4);
   }

   public abstract class GameRuleEntry extends EditGameRulesScreen.RuleEntry {
      private final List<FormattedCharSequence> label;
      protected final List<AbstractWidget> children = Lists.<AbstractWidget>newArrayList();

      public GameRuleEntry(@Nullable final List<FormattedCharSequence> param2, final Component param3) {
         super($$1);
         this.label = EditGameRulesScreen.this.minecraft.font.split($$2, 175);
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }

      protected void renderLabel(GuiGraphics $$0, int $$1, int $$2) {
         if (this.label.size() == 1) {
            $$0.drawString(EditGameRulesScreen.this.minecraft.font, (FormattedCharSequence)this.label.get(0), $$2, $$1 + 5, -1);
         } else if (this.label.size() >= 2) {
            $$0.drawString(EditGameRulesScreen.this.minecraft.font, (FormattedCharSequence)this.label.get(0), $$2, $$1, -1);
            $$0.drawString(EditGameRulesScreen.this.minecraft.font, (FormattedCharSequence)this.label.get(1), $$2, $$1 + 10, -1);
         }
      }
   }

   public class IntegerRuleEntry extends EditGameRulesScreen.GameRuleEntry {
      private final EditBox input;

      public IntegerRuleEntry(final Component param2, final List<FormattedCharSequence> param3, final String param4, final GameRules.IntegerValue param5) {
         super($$2, $$1);
         this.input = new EditBox(EditGameRulesScreen.this.minecraft.font, 10, 5, 44, 20, $$1.copy().append("\n").append($$3).append("\n"));
         this.input.setValue(Integer.toString($$4.get()));
         this.input.setResponder($$1x -> {
            if ($$4.tryDeserialize($$1x)) {
               this.input.setTextColor(-2039584);
               EditGameRulesScreen.this.clearInvalid(this);
            } else {
               this.input.setTextColor(-65536);
               EditGameRulesScreen.this.markInvalid(this);
            }
         });
         this.children.add(this.input);
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.renderLabel($$0, this.getContentY(), this.getContentX());
         this.input.setX(this.getContentRight() - 45);
         this.input.setY(this.getContentY());
         this.input.render($$0, $$1, $$2, $$4);
      }
   }

   public abstract static class RuleEntry extends ContainerObjectSelectionList.Entry<EditGameRulesScreen.RuleEntry> {
      @Nullable
      final List<FormattedCharSequence> tooltip;

      public RuleEntry(@Nullable List<FormattedCharSequence> $$0) {
         this.tooltip = $$0;
      }
   }

   public class RuleList extends ContainerObjectSelectionList<EditGameRulesScreen.RuleEntry> {
      private static final int ITEM_HEIGHT = 24;

      public RuleList(final GameRules param2) {
         super(
            Minecraft.getInstance(),
            EditGameRulesScreen.this.width,
            EditGameRulesScreen.this.layout.getContentHeight(),
            EditGameRulesScreen.this.layout.getHeaderHeight(),
            24
         );
         final Map<GameRules.Category, Map<GameRules.Key<?>, EditGameRulesScreen.RuleEntry>> $$2 = Maps.newHashMap();
         $$1.visitGameRuleTypes(
            new GameRules.GameRuleTypeVisitor() {
               @Override
               public void visitBoolean(GameRules.Key<GameRules.BooleanValue> $$0, GameRules.Type<GameRules.BooleanValue> $$1x) {
                  this.addEntry(
                     $$0, ($$0x, $$1xxx, $$2xx, $$3) -> EditGameRulesScreen.this.new BooleanRuleEntry(EditGameRulesScreen.this, $$0x, $$1xxx, $$2xx, $$3)
                  );
               }
   
               @Override
               public void visitInteger(GameRules.Key<GameRules.IntegerValue> $$0, GameRules.Type<GameRules.IntegerValue> $$1x) {
                  this.addEntry($$0, ($$0x, $$1xxx, $$2xx, $$3) -> EditGameRulesScreen.this.new IntegerRuleEntry($$0x, $$1xxx, $$2xx, $$3));
               }
   
               private <T extends GameRules.Value<T>> void addEntry(GameRules.Key<T> $$0, EditGameRulesScreen.EntryFactory<T> $$1x) {
                  Component $$2x = Component.translatable($$0.getDescriptionId());
                  Component $$3 = Component.literal($$0.getId()).withStyle(ChatFormatting.YELLOW);
                  T $$4 = $$1.getRule($$0);
                  String $$5 = $$4.serialize();
                  Component $$6 = Component.translatable("editGamerule.default", Component.literal($$5)).withStyle(ChatFormatting.GRAY);
                  String $$7 = $$0.getDescriptionId() + ".description";
                  List<FormattedCharSequence> $$10;
                  String $$11;
                  if (I18n.exists($$7)) {
                     Builder<FormattedCharSequence> $$8 = ImmutableList.<FormattedCharSequence>builder().add($$3.getVisualOrderText());
                     Component $$9 = Component.translatable($$7);
                     EditGameRulesScreen.this.font.split($$9, 150).forEach($$8::add);
                     $$10 = $$8.add($$6.getVisualOrderText()).build();
                     $$11 = $$9.getString() + "\n" + $$6.getString();
                  } else {
                     $$10 = ImmutableList.of($$3.getVisualOrderText(), $$6.getVisualOrderText());
                     $$11 = $$6.getString();
                  }
   
                  ((Map)$$2.computeIfAbsent($$0.getCategory(), $$0x -> Maps.newHashMap())).put($$0, $$1.create($$2x, $$10, $$11, $$4));
               }
            }
         );
         $$2.entrySet()
            .stream()
            .sorted(java.util.Map.Entry.comparingByKey())
            .forEach(
               $$0x -> {
                  this.addEntry(
                     EditGameRulesScreen.this.new CategoryRuleEntry(
                        Component.translatable(((GameRules.Category)$$0x.getKey()).getDescriptionId()).withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW)
                     )
                  );
                  ((Map)$$0x.getValue())
                     .entrySet()
                     .stream()
                     .sorted(java.util.Map.Entry.comparingByKey(Comparator.comparing(GameRules.Key::getId)))
                     .forEach($$0xx -> this.addEntry((EditGameRulesScreen.RuleEntry)$$0xx.getValue()));
               }
            );
      }

      @Override
      public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
         super.renderWidget($$0, $$1, $$2, $$3);
         EditGameRulesScreen.RuleEntry $$4 = this.getHovered();
         if ($$4 != null && $$4.tooltip != null) {
            $$0.setTooltipForNextFrame($$4.tooltip, $$1, $$2);
         }
      }
   }
}
