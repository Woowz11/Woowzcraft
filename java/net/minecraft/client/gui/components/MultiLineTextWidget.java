package net.minecraft.client.gui.components;

import java.util.OptionalInt;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.SingleKeyCache;

public class MultiLineTextWidget extends AbstractStringWidget {
   private OptionalInt maxWidth = OptionalInt.empty();
   private OptionalInt maxRows = OptionalInt.empty();
   private final SingleKeyCache<MultiLineTextWidget.CacheKey, MultiLineLabel> cache;
   private boolean centered = false;
   private boolean allowHoverComponents = false;
   @Nullable
   private Consumer<Style> componentClickHandler = null;

   public MultiLineTextWidget(Component $$0, Font $$1) {
      this(0, 0, $$0, $$1);
   }

   public MultiLineTextWidget(int $$0, int $$1, Component $$2, Font $$3) {
      super($$0, $$1, 0, 0, $$2, $$3);
      this.cache = Util.singleKeyCache(
         $$1x -> $$1x.maxRows.isPresent()
               ? MultiLineLabel.create($$3, $$1x.maxWidth, $$1x.maxRows.getAsInt(), $$1x.message)
               : MultiLineLabel.create($$3, $$1x.message, $$1x.maxWidth)
      );
      this.active = false;
   }

   public MultiLineTextWidget setColor(int $$0) {
      super.setColor($$0);
      return this;
   }

   public MultiLineTextWidget setMaxWidth(int $$0) {
      this.maxWidth = OptionalInt.of($$0);
      return this;
   }

   public MultiLineTextWidget setMaxRows(int $$0) {
      this.maxRows = OptionalInt.of($$0);
      return this;
   }

   public MultiLineTextWidget setCentered(boolean $$0) {
      this.centered = $$0;
      return this;
   }

   public MultiLineTextWidget configureStyleHandling(boolean $$0, @Nullable Consumer<Style> $$1) {
      this.allowHoverComponents = $$0;
      this.componentClickHandler = $$1;
      return this;
   }

   @Override
   public int getWidth() {
      return this.cache.getValue(this.getFreshCacheKey()).getWidth();
   }

   @Override
   public int getHeight() {
      return this.cache.getValue(this.getFreshCacheKey()).getLineCount() * 9;
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      MultiLineLabel $$4 = this.cache.getValue(this.getFreshCacheKey());
      int $$5 = this.getX();
      int $$6 = this.getY();
      int $$7 = 9;
      int $$8 = this.getColor();
      if (this.centered) {
         int $$9 = $$5 + this.getWidth() / 2;
         $$4.render($$0, MultiLineLabel.Align.CENTER, $$9, $$6, $$7, true, $$8);
      } else {
         $$4.render($$0, MultiLineLabel.Align.LEFT, $$5, $$6, $$7, true, $$8);
      }

      if (this.isHovered() && this.allowHoverComponents) {
         Style $$10 = this.getComponentStyleAt((double)$$1, (double)$$2);
         $$0.renderComponentHoverEffect(this.getFont(), $$10, $$1, $$2);
      }
   }

   @Nullable
   private Style getComponentStyleAt(double $$0, double $$1) {
      MultiLineLabel $$2 = this.cache.getValue(this.getFreshCacheKey());
      int $$3 = this.getX();
      int $$4 = this.getY();
      int $$5 = 9;
      if (this.centered) {
         int $$6 = $$3 + this.getWidth() / 2;
         return $$2.getStyle(MultiLineLabel.Align.CENTER, $$6, $$4, $$5, $$0, $$1);
      } else {
         return $$2.getStyle(MultiLineLabel.Align.LEFT, $$3, $$4, $$5, $$0, $$1);
      }
   }

   @Override
   public void onClick(MouseButtonEvent $$0, boolean $$1) {
      if (this.componentClickHandler != null) {
         Style $$2 = this.getComponentStyleAt($$0.x(), $$0.y());
         if ($$2 != null) {
            this.componentClickHandler.accept($$2);
            return;
         }
      }

      super.onClick($$0, $$1);
   }

   private MultiLineTextWidget.CacheKey getFreshCacheKey() {
      return new MultiLineTextWidget.CacheKey(this.getMessage(), this.maxWidth.orElse(Integer.MAX_VALUE), this.maxRows);
   }

   static record CacheKey(Component message, int maxWidth, OptionalInt maxRows) {
      final Component message;
      final int maxWidth;
      final OptionalInt maxRows;
   }
}
