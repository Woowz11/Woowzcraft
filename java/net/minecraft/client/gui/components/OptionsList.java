package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;

public class OptionsList extends ContainerObjectSelectionList<OptionsList.Entry> {
   private static final int BIG_BUTTON_WIDTH = 310;
   private static final int DEFAULT_ITEM_HEIGHT = 25;
   private final OptionsSubScreen screen;

   public OptionsList(Minecraft $$0, int $$1, OptionsSubScreen $$2) {
      super($$0, $$1, $$2.layout.getContentHeight(), $$2.layout.getHeaderHeight(), 25);
      this.centerListVertically = false;
      this.screen = $$2;
   }

   public void addBig(OptionInstance<?> $$0) {
      this.addEntry(OptionsList.OptionEntry.big(this.minecraft.options, $$0, this.screen));
   }

   public void addSmall(OptionInstance<?>... $$0) {
      for(int $$1 = 0; $$1 < $$0.length; $$1 += 2) {
         OptionInstance<?> $$2 = $$1 < $$0.length - 1 ? $$0[$$1 + 1] : null;
         this.addEntry(OptionsList.OptionEntry.small(this.minecraft.options, $$0[$$1], $$2, this.screen));
      }
   }

   public void addSmall(List<AbstractWidget> $$0) {
      for(int $$1 = 0; $$1 < $$0.size(); $$1 += 2) {
         this.addSmall((AbstractWidget)$$0.get($$1), $$1 < $$0.size() - 1 ? (AbstractWidget)$$0.get($$1 + 1) : null);
      }
   }

   public void addSmall(AbstractWidget $$0, @Nullable AbstractWidget $$1) {
      this.addEntry(OptionsList.Entry.small($$0, $$1, this.screen));
   }

   @Override
   public int getRowWidth() {
      return 310;
   }

   @Nullable
   public AbstractWidget findOption(OptionInstance<?> $$0) {
      for(OptionsList.Entry $$1 : this.children()) {
         if ($$1 instanceof OptionsList.OptionEntry $$2) {
            AbstractWidget $$3 = (AbstractWidget)$$2.options.get($$0);
            if ($$3 != null) {
               return $$3;
            }
         }
      }

      return null;
   }

   public void applyUnsavedChanges() {
      for(OptionsList.Entry $$0 : this.children()) {
         if ($$0 instanceof OptionsList.OptionEntry $$1) {
            for(AbstractWidget $$2 : $$1.options.values()) {
               if ($$2 instanceof OptionInstance.OptionInstanceSliderButton $$3) {
                  $$3.applyUnsavedValue();
               }
            }
         }
      }
   }

   protected static class Entry extends ContainerObjectSelectionList.Entry<OptionsList.Entry> {
      private final List<AbstractWidget> children;
      private final Screen screen;
      private static final int X_OFFSET = 160;

      Entry(List<AbstractWidget> $$0, Screen $$1) {
         this.children = ImmutableList.copyOf($$0);
         this.screen = $$1;
      }

      public static OptionsList.Entry big(List<AbstractWidget> $$0, Screen $$1) {
         return new OptionsList.Entry($$0, $$1);
      }

      public static OptionsList.Entry small(AbstractWidget $$0, @Nullable AbstractWidget $$1, Screen $$2) {
         return $$1 == null ? new OptionsList.Entry(ImmutableList.of($$0), $$2) : new OptionsList.Entry(ImmutableList.of($$0, $$1), $$2);
      }

      @Override
      public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         int $$5 = 0;
         int $$6 = this.screen.width / 2 - 155;

         for(AbstractWidget $$7 : this.children) {
            $$7.setPosition($$6 + $$5, this.getContentY());
            $$7.render($$0, $$1, $$2, $$4);
            $$5 += 160;
         }
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }
   }

   protected static class OptionEntry extends OptionsList.Entry {
      final Map<OptionInstance<?>, AbstractWidget> options;

      private OptionEntry(Map<OptionInstance<?>, AbstractWidget> $$0, OptionsSubScreen $$1) {
         super(ImmutableList.copyOf($$0.values()), $$1);
         this.options = $$0;
      }

      public static OptionsList.OptionEntry big(Options $$0, OptionInstance<?> $$1, OptionsSubScreen $$2) {
         return new OptionsList.OptionEntry(ImmutableMap.of($$1, $$1.createButton($$0, 0, 0, 310)), $$2);
      }

      public static OptionsList.OptionEntry small(Options $$0, OptionInstance<?> $$1, @Nullable OptionInstance<?> $$2, OptionsSubScreen $$3) {
         AbstractWidget $$4 = $$1.createButton($$0);
         return $$2 == null
            ? new OptionsList.OptionEntry(ImmutableMap.of($$1, $$4), $$3)
            : new OptionsList.OptionEntry(ImmutableMap.of($$1, $$4, $$2, $$2.createButton($$0)), $$3);
      }
   }
}
