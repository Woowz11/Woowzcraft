package net.minecraft.client.gui.screens.options.controls;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.apache.commons.lang3.ArrayUtils;

public class KeyBindsList extends ContainerObjectSelectionList<KeyBindsList.Entry> {
   private static final int ITEM_HEIGHT = 20;
   final KeyBindsScreen keyBindsScreen;
   private int maxNameWidth;

   public KeyBindsList(KeyBindsScreen $$0, Minecraft $$1) {
      super($$1, $$0.width, $$0.layout.getContentHeight(), $$0.layout.getHeaderHeight(), 20);
      this.keyBindsScreen = $$0;
      KeyMapping[] $$2 = ArrayUtils.clone((KeyMapping[])$$1.options.keyMappings);
      Arrays.sort($$2);
      KeyMapping.Category $$3 = null;

      for(KeyMapping $$4 : $$2) {
         KeyMapping.Category $$5 = $$4.getCategory();
         if ($$5 != $$3) {
            $$3 = $$5;
            this.addEntry(new KeyBindsList.CategoryEntry($$5));
         }

         Component $$6 = Component.translatable($$4.getName());
         int $$7 = $$1.font.width($$6);
         if ($$7 > this.maxNameWidth) {
            this.maxNameWidth = $$7;
         }

         this.addEntry(new KeyBindsList.KeyEntry($$4, $$6));
      }
   }

   public void resetMappingAndUpdateButtons() {
      KeyMapping.resetMapping();
      this.refreshEntries();
   }

   public void refreshEntries() {
      this.children().forEach(KeyBindsList.Entry::refreshEntry);
   }

   @Override
   public int getRowWidth() {
      return 340;
   }

   public class CategoryEntry extends KeyBindsList.Entry {
      private final FocusableTextWidget categoryName;

      public CategoryEntry(final KeyMapping.Category param2) {
         this.categoryName = new FocusableTextWidget(
            KeyBindsList.this.getRowWidth(), $$1.label(), KeyBindsList.this.minecraft.font, false, FocusableTextWidget.BackgroundFill.ON_FOCUS, 4
         );
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         this.categoryName.setPosition(KeyBindsList.this.width / 2 - this.categoryName.getWidth() / 2, this.getContentBottom() - 9 - 1);
         this.categoryName.render($$0, $$1, $$2, $$4);
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return List.of(this.categoryName);
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return List.of(this.categoryName);
      }

      @Override
      protected void refreshEntry() {
      }
   }

   public abstract static class Entry extends ContainerObjectSelectionList.Entry<KeyBindsList.Entry> {
      abstract void refreshEntry();
   }

   public class KeyEntry extends KeyBindsList.Entry {
      private static final Component RESET_BUTTON_TITLE = Component.translatable("controls.reset");
      private static final int PADDING = 10;
      private final KeyMapping key;
      private final Component name;
      private final Button changeButton;
      private final Button resetButton;
      private boolean hasCollision = false;

      KeyEntry(final KeyMapping param2, final Component param3) {
         this.key = $$1;
         this.name = $$2;
         this.changeButton = Button.builder($$2, $$1x -> {
               KeyBindsList.this.keyBindsScreen.selectedKey = $$1;
               KeyBindsList.this.resetMappingAndUpdateButtons();
            })
            .bounds(0, 0, 75, 20)
            .createNarration(
               $$2x -> $$1.isUnbound()
                     ? Component.translatable("narrator.controls.unbound", $$2)
                     : Component.translatable("narrator.controls.bound", $$2, $$2x.get())
            )
            .build();
         this.resetButton = Button.builder(RESET_BUTTON_TITLE, $$1x -> {
            $$1.setKey($$1.getDefaultKey());
            KeyBindsList.this.resetMappingAndUpdateButtons();
         }).bounds(0, 0, 50, 20).createNarration($$1x -> Component.translatable("narrator.controls.reset", $$2)).build();
         this.refreshEntry();
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5 = KeyBindsList.this.scrollBarX() - this.resetButton.getWidth() - 10;
         int $$6 = this.getContentY() - 2;
         this.resetButton.setPosition($$5, $$6);
         this.resetButton.render($$0, $$1, $$2, $$4);
         int $$7 = $$5 - 5 - this.changeButton.getWidth();
         this.changeButton.setPosition($$7, $$6);
         this.changeButton.render($$0, $$1, $$2, $$4);
         $$0.drawString(KeyBindsList.this.minecraft.font, this.name, this.getContentX(), this.getContentYMiddle() - 9 / 2, -1);
         if (this.hasCollision) {
            int $$8 = 3;
            int $$9 = this.changeButton.getX() - 6;
            $$0.fill($$9, this.getContentY() - 1, $$9 + 3, this.getContentBottom(), -256);
         }
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return ImmutableList.of(this.changeButton, this.resetButton);
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(this.changeButton, this.resetButton);
      }

      @Override
      protected void refreshEntry() {
         this.changeButton.setMessage(this.key.getTranslatedKeyMessage());
         this.resetButton.active = !this.key.isDefault();
         this.hasCollision = false;
         MutableComponent $$0 = Component.empty();
         if (!this.key.isUnbound()) {
            for(KeyMapping $$1 : KeyBindsList.this.minecraft.options.keyMappings) {
               if ($$1 != this.key && this.key.same($$1) && (!$$1.isDefault() || !this.key.isDefault())) {
                  if (this.hasCollision) {
                     $$0.append(", ");
                  }

                  this.hasCollision = true;
                  $$0.append(Component.translatable($$1.getName()));
               }
            }
         }

         if (this.hasCollision) {
            this.changeButton
               .setMessage(
                  Component.literal("[ ")
                     .append(this.changeButton.getMessage().copy().withStyle(ChatFormatting.WHITE))
                     .append(" ]")
                     .withStyle(ChatFormatting.YELLOW)
               );
            this.changeButton.setTooltip(Tooltip.create(Component.translatable("controls.keybinds.duplicateKeybinds", $$0)));
         } else {
            this.changeButton.setTooltip(null);
         }

         if (KeyBindsList.this.keyBindsScreen.selectedKey == this.key) {
            this.changeButton
               .setMessage(
                  Component.literal("> ")
                     .append(this.changeButton.getMessage().copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                     .append(" <")
                     .withStyle(ChatFormatting.YELLOW)
               );
         }
      }
   }
}
