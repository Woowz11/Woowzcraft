package net.minecraft.client.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

public class StringWidget extends AbstractStringWidget {
   private int maxWidth = 0;
   private int cachedWidth = 0;
   private boolean cachedWidthDirty = true;
   private StringWidget.TextOverflow textOverflow = StringWidget.TextOverflow.CLAMPED;

   public StringWidget(Component $$0, Font $$1) {
      this(0, 0, $$1.width($$0.getVisualOrderText()), 9, $$0, $$1);
   }

   public StringWidget(int $$0, int $$1, Component $$2, Font $$3) {
      this(0, 0, $$0, $$1, $$2, $$3);
   }

   public StringWidget(int $$0, int $$1, int $$2, int $$3, Component $$4, Font $$5) {
      super($$0, $$1, $$2, $$3, $$4, $$5);
      this.active = false;
   }

   public StringWidget setColor(int $$0) {
      super.setColor($$0);
      return this;
   }

   @Override
   public void setMessage(Component $$0) {
      super.setMessage($$0);
      this.cachedWidthDirty = true;
   }

   public StringWidget setMaxWidth(int $$0) {
      return this.setMaxWidth($$0, StringWidget.TextOverflow.CLAMPED);
   }

   public StringWidget setMaxWidth(int $$0, StringWidget.TextOverflow $$1) {
      this.maxWidth = $$0;
      this.textOverflow = $$1;
      return this;
   }

   @Override
   public int getWidth() {
      if (this.maxWidth > 0) {
         if (this.cachedWidthDirty) {
            this.cachedWidth = Math.min(this.maxWidth, this.getFont().width(this.getMessage().getVisualOrderText()));
            this.cachedWidthDirty = false;
         }

         return this.cachedWidth;
      } else {
         return super.getWidth();
      }
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      Component $$4 = this.getMessage();
      Font $$5 = this.getFont();
      int $$6 = this.maxWidth > 0 ? this.maxWidth : this.getWidth();
      int $$7 = $$5.width($$4);
      int $$8 = this.getX();
      int $$9 = this.getY() + (this.getHeight() - 9) / 2;
      boolean $$10 = $$7 > $$6;
      if ($$10) {
         switch(this.textOverflow.ordinal()) {
            case 0:
               $$0.drawString($$5, this.clipText($$4, $$6), $$8, $$9, this.getColor());
               break;
            case 1:
               this.renderScrollingString($$0, $$5, 2, this.getColor());
         }
      } else {
         $$0.drawString($$5, $$4.getVisualOrderText(), $$8, $$9, this.getColor());
      }
   }

   private FormattedCharSequence clipText(Component $$0, int $$1) {
      Font $$2 = this.getFont();
      FormattedText $$3 = $$2.substrByWidth($$0, $$1 - $$2.width(CommonComponents.ELLIPSIS));
      return Language.getInstance().getVisualOrder(FormattedText.composite($$3, CommonComponents.ELLIPSIS));
   }

   public static enum TextOverflow {
      CLAMPED,
      SCROLLING;
   }
}
