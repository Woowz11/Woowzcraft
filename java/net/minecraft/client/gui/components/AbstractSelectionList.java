package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public abstract class AbstractSelectionList<E extends AbstractSelectionList.Entry<E>> extends AbstractContainerWidget {
   private static final ResourceLocation MENU_LIST_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/menu_list_background.png");
   private static final ResourceLocation INWORLD_MENU_LIST_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
   private static final int SEPARATOR_HEIGHT = 2;
   protected final Minecraft minecraft;
   protected final int defaultEntryHeight;
   private final List<E> children = new AbstractSelectionList.TrackedList();
   protected boolean centerListVertically = true;
   @Nullable
   private E selected;
   @Nullable
   private E hovered;

   public AbstractSelectionList(Minecraft $$0, int $$1, int $$2, int $$3, int $$4) {
      super(0, $$3, $$1, $$2, CommonComponents.EMPTY);
      this.minecraft = $$0;
      this.defaultEntryHeight = $$4;
   }

   @Nullable
   public E getSelected() {
      return this.selected;
   }

   public void setSelected(@Nullable E $$0) {
      this.selected = $$0;
      if ($$0 != null) {
         boolean $$1 = $$0.getContentY() < this.getY();
         boolean $$2 = $$0.getContentBottom() > this.getBottom();
         if (this.minecraft.getLastInputType().isKeyboard() || $$1 || $$2) {
            this.scrollToEntry($$0);
         }
      }
   }

   @Nullable
   public E getFocused() {
      return (E)super.getFocused();
   }

   @Override
   public final List<E> children() {
      return Collections.unmodifiableList(this.children);
   }

   protected void sort(Comparator<E> $$0) {
      this.children.sort($$0);
      this.repositionEntries();
   }

   protected void swap(int $$0, int $$1) {
      Collections.swap(this.children, $$0, $$1);
      this.repositionEntries();
      this.scrollToEntry((E)this.children.get($$1));
   }

   protected void clearEntries() {
      this.children.clear();
      this.selected = null;
   }

   protected void clearEntriesExcept(E $$0) {
      this.children.removeIf($$1 -> $$1 != $$0);
      if (this.selected != $$0) {
         this.setSelected((E)null);
      }
   }

   public void replaceEntries(Collection<E> $$0) {
      this.clearEntries();

      for(E $$1 : $$0) {
         this.addEntry($$1);
      }
   }

   private int getFirstEntryY() {
      return this.getY() + 2;
   }

   public int getNextY() {
      int $$0 = this.getFirstEntryY() - (int)this.scrollAmount();

      for(E $$1 : this.children) {
         $$0 += $$1.getHeight();
      }

      return $$0;
   }

   protected int addEntry(E $$0) {
      return this.addEntry($$0, this.defaultEntryHeight);
   }

   protected int addEntry(E $$0, int $$1) {
      $$0.setX(this.getRowLeft());
      $$0.setWidth(this.getRowWidth());
      $$0.setY(this.getNextY());
      $$0.setHeight($$1);
      this.children.add($$0);
      return this.children.size() - 1;
   }

   protected void addEntryToTop(E $$0) {
      this.addEntryToTop($$0, this.defaultEntryHeight);
   }

   protected void addEntryToTop(E $$0, int $$1) {
      double $$2 = (double)this.maxScrollAmount() - this.scrollAmount();
      $$0.setHeight($$1);
      this.children.addFirst($$0);
      this.repositionEntries();
      this.setScrollAmount((double)this.maxScrollAmount() - $$2);
   }

   private void repositionEntries() {
      int $$0 = this.getFirstEntryY() - (int)this.scrollAmount();

      for(E $$1 : this.children) {
         $$1.setY($$0);
         $$0 += $$1.getHeight();
         $$1.setX(this.getRowLeft());
         $$1.setWidth(this.getRowWidth());
      }
   }

   protected void removeEntryFromTop(E $$0) {
      double $$1 = (double)this.maxScrollAmount() - this.scrollAmount();
      this.removeEntry($$0);
      this.setScrollAmount((double)this.maxScrollAmount() - $$1);
   }

   protected int getItemCount() {
      return this.children().size();
   }

   protected boolean entriesCanBeSelected() {
      return true;
   }

   @Nullable
   protected final E getEntryAtPosition(double $$0, double $$1) {
      for(E $$2 : this.children) {
         if ($$2.isMouseOver($$0, $$1)) {
            return $$2;
         }
      }

      return null;
   }

   public void updateSize(int $$0, HeaderAndFooterLayout $$1) {
      this.updateSizeAndPosition($$0, $$1.getContentHeight(), $$1.getHeaderHeight());
   }

   public void updateSizeAndPosition(int $$0, int $$1, int $$2) {
      this.updateSizeAndPosition($$0, $$1, 0, $$2);
   }

   public void updateSizeAndPosition(int $$0, int $$1, int $$2, int $$3) {
      this.setSize($$0, $$1);
      this.setPosition($$2, $$3);
      this.repositionEntries();
      if (this.getSelected() != null) {
         this.scrollToEntry(this.getSelected());
      }

      this.refreshScrollAmount();
   }

   @Override
   protected int contentHeight() {
      int $$0 = 0;

      for(E $$1 : this.children) {
         $$0 += $$1.getHeight();
      }

      return $$0 + 4;
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      this.hovered = this.isMouseOver((double)$$1, (double)$$2) ? this.getEntryAtPosition((double)$$1, (double)$$2) : null;
      this.renderListBackground($$0);
      this.enableScissor($$0);
      this.renderListItems($$0, $$1, $$2, $$3);
      $$0.disableScissor();
      this.renderListSeparators($$0);
      this.renderScrollbar($$0, $$1, $$2);
   }

   protected void renderListSeparators(GuiGraphics $$0) {
      ResourceLocation $$1 = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
      ResourceLocation $$2 = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
      $$0.blit(RenderPipelines.GUI_TEXTURED, $$1, this.getX(), this.getY() - 2, 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
      $$0.blit(RenderPipelines.GUI_TEXTURED, $$2, this.getX(), this.getBottom(), 0.0F, 0.0F, this.getWidth(), 2, 32, 2);
   }

   protected void renderListBackground(GuiGraphics $$0) {
      ResourceLocation $$1 = this.minecraft.level == null ? MENU_LIST_BACKGROUND : INWORLD_MENU_LIST_BACKGROUND;
      $$0.blit(
         RenderPipelines.GUI_TEXTURED,
         $$1,
         this.getX(),
         this.getY(),
         (float)this.getRight(),
         (float)(this.getBottom() + (int)this.scrollAmount()),
         this.getWidth(),
         this.getHeight(),
         32,
         32
      );
   }

   protected void enableScissor(GuiGraphics $$0) {
      $$0.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());
   }

   protected void scrollToEntry(E $$0) {
      int $$1 = $$0.getY() - this.getY() - 2;
      if ($$1 < 0) {
         this.scroll($$1);
      }

      int $$2 = this.getBottom() - $$0.getY() - $$0.getHeight() - 2;
      if ($$2 < 0) {
         this.scroll(-$$2);
      }
   }

   protected void centerScrollOn(E $$0) {
      int $$1 = 0;

      for(E $$2 : this.children) {
         if ($$2 == $$0) {
            $$1 += $$2.getHeight() / 2;
            break;
         }

         $$1 += $$2.getHeight();
      }

      this.setScrollAmount((double)$$1 - (double)this.height / 2.0);
   }

   private void scroll(int $$0) {
      this.setScrollAmount(this.scrollAmount() + (double)$$0);
   }

   @Override
   public void setScrollAmount(double $$0) {
      super.setScrollAmount($$0);
      this.repositionEntries();
   }

   @Override
   protected double scrollRate() {
      return (double)this.defaultEntryHeight / 2.0;
   }

   @Override
   protected int scrollBarX() {
      return this.getRowRight() + 6 + 2;
   }

   @Override
   public Optional<GuiEventListener> getChildAt(double $$0, double $$1) {
      return Optional.ofNullable(this.getEntryAtPosition($$0, $$1));
   }

   @Override
   public void setFocused(boolean $$0) {
      super.setFocused($$0);
      if (!$$0) {
         this.setFocused(null);
      }
   }

   @Override
   public void setFocused(@Nullable GuiEventListener $$0) {
      E $$1 = this.getFocused();
      if ($$1 != $$0 && $$1 instanceof ContainerEventHandler $$2) {
         $$2.setFocused(null);
      }

      super.setFocused($$0);
      int $$3 = this.children.indexOf($$0);
      if ($$3 >= 0) {
         E $$4 = (E)this.children.get($$3);
         this.setSelected($$4);
      }
   }

   @Nullable
   protected E nextEntry(ScreenDirection $$0) {
      return this.nextEntry($$0, $$0x -> true);
   }

   @Nullable
   protected E nextEntry(ScreenDirection $$0, Predicate<E> $$1) {
      return this.nextEntry($$0, $$1, this.getSelected());
   }

   @Nullable
   protected E nextEntry(ScreenDirection $$0, Predicate<E> $$1, @Nullable E $$2) {
      int $$3 = switch($$0) {
         case RIGHT, LEFT -> 0;
         case UP -> -1;
         case DOWN -> 1;
         default -> throw new MatchException(null, null);
      };
      if (!this.children().isEmpty() && $$3 != 0) {
         int $$4;
         if ($$2 == null) {
            $$4 = $$3 > 0 ? 0 : this.children().size() - 1;
         } else {
            $$4 = this.children().indexOf($$2) + $$3;
         }

         for(int $$6 = $$4; $$6 >= 0 && $$6 < this.children.size(); $$6 += $$3) {
            E $$7 = (E)this.children().get($$6);
            if ($$1.test($$7)) {
               return $$7;
            }
         }
      }

      return null;
   }

   protected void renderListItems(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      for(E $$4 : this.children) {
         if ($$4.getY() + $$4.getHeight() >= this.getY() && $$4.getY() <= this.getBottom()) {
            this.renderItem($$0, $$1, $$2, $$3, $$4);
         }
      }
   }

   protected void renderItem(GuiGraphics $$0, int $$1, int $$2, float $$3, E $$4) {
      if (this.entriesCanBeSelected() && this.getSelected() == $$4) {
         int $$5 = this.isFocused() ? -1 : -8355712;
         this.renderSelection($$0, $$4, $$5);
      }

      $$4.renderContent($$0, $$1, $$2, Objects.equals(this.hovered, $$4), $$3);
   }

   protected void renderSelection(GuiGraphics $$0, E $$1, int $$2) {
      int $$3 = $$1.getX();
      int $$4 = $$1.getY();
      int $$5 = $$3 + $$1.getWidth();
      int $$6 = $$4 + $$1.getHeight();
      $$0.fill($$3, $$4, $$5, $$6, $$2);
      $$0.fill($$3 + 1, $$4 + 1, $$5 - 1, $$6 - 1, -16777216);
   }

   public int getRowLeft() {
      return this.getX() + this.width / 2 - this.getRowWidth() / 2;
   }

   public int getRowRight() {
      return this.getRowLeft() + this.getRowWidth();
   }

   public int getRowTop(int $$0) {
      return ((AbstractSelectionList.Entry)this.children.get($$0)).getY();
   }

   public int getRowBottom(int $$0) {
      E $$1 = (E)this.children.get($$0);
      return $$1.getY() + $$1.getHeight();
   }

   public int getRowWidth() {
      return 220;
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      if (this.isFocused()) {
         return NarratableEntry.NarrationPriority.FOCUSED;
      } else {
         return this.hovered != null ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
      }
   }

   protected void removeEntries(List<E> $$0) {
      $$0.forEach(this::removeEntry);
   }

   protected void removeEntry(E $$0) {
      boolean $$1 = this.children.remove($$0);
      if ($$1) {
         this.repositionEntries();
         if ($$0 == this.getSelected()) {
            this.setSelected((E)null);
         }
      }
   }

   @Nullable
   protected E getHovered() {
      return this.hovered;
   }

   void bindEntryToSelf(AbstractSelectionList.Entry<E> $$0) {
      $$0.list = this;
   }

   protected void narrateListElementPosition(NarrationElementOutput $$0, E $$1) {
      List<E> $$2 = this.children();
      if ($$2.size() > 1) {
         int $$3 = $$2.indexOf($$1);
         if ($$3 != -1) {
            $$0.add(NarratedElementType.POSITION, Component.translatable("narrator.position.list", $$3 + 1, $$2.size()));
         }
      }
   }

   protected abstract static class Entry<E extends AbstractSelectionList.Entry<E>> implements GuiEventListener, LayoutElement {
      public static final int CONTENT_PADDING = 2;
      private int x = 0;
      private int y = 0;
      private int width = 0;
      private int height;
      @Deprecated
      AbstractSelectionList<E> list;

      @Override
      public void setFocused(boolean $$0) {
      }

      @Override
      public boolean isFocused() {
         return this.list.getFocused() == this;
      }

      public abstract void renderContent(GuiGraphics var1, int var2, int var3, boolean var4, float var5);

      @Override
      public boolean isMouseOver(double $$0, double $$1) {
         return this.getRectangle().containsPoint((int)$$0, (int)$$1);
      }

      @Override
      public void setX(int $$0) {
         this.x = $$0;
      }

      @Override
      public void setY(int $$0) {
         this.y = $$0;
      }

      public void setWidth(int $$0) {
         this.width = $$0;
      }

      public void setHeight(int $$0) {
         this.height = $$0;
      }

      public int getContentX() {
         return this.getX() + 2;
      }

      public int getContentY() {
         return this.getY() + 2;
      }

      public int getContentHeight() {
         return this.getHeight() - 4;
      }

      public int getContentYMiddle() {
         return this.getContentY() + this.getContentHeight() / 2;
      }

      public int getContentBottom() {
         return this.getContentY() + this.getContentHeight();
      }

      public int getContentWidth() {
         return this.getWidth() - 4;
      }

      public int getContentXMiddle() {
         return this.getContentX() + this.getContentWidth() / 2;
      }

      public int getContentRight() {
         return this.getContentX() + this.getContentWidth();
      }

      @Override
      public int getX() {
         return this.x;
      }

      @Override
      public int getY() {
         return this.y;
      }

      @Override
      public int getWidth() {
         return this.width;
      }

      @Override
      public int getHeight() {
         return this.height;
      }

      @Override
      public void visitWidgets(Consumer<AbstractWidget> $$0) {
      }

      @Override
      public ScreenRectangle getRectangle() {
         return LayoutElement.super.getRectangle();
      }
   }

   class TrackedList extends AbstractList<E> {
      private final List<E> delegate = Lists.<E>newArrayList();

      public E get(int $$0) {
         return (E)this.delegate.get($$0);
      }

      public int size() {
         return this.delegate.size();
      }

      public E set(int $$0, E $$1) {
         E $$2 = (E)this.delegate.set($$0, $$1);
         AbstractSelectionList.this.bindEntryToSelf($$1);
         return $$2;
      }

      public void add(int $$0, E $$1) {
         this.delegate.add($$0, $$1);
         AbstractSelectionList.this.bindEntryToSelf($$1);
      }

      public E remove(int $$0) {
         return (E)this.delegate.remove($$0);
      }
   }
}
