package net.minecraft.client.gui.components;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

public interface MultiLineLabel {
   MultiLineLabel EMPTY = new MultiLineLabel() {
      @Override
      public int render(GuiGraphics $$0, MultiLineLabel.Align $$1, int $$2, int $$3, int $$4, boolean $$5, int $$6) {
         return $$3;
      }

      @Override
      public Style getStyle(MultiLineLabel.Align $$0, int $$1, int $$2, int $$3, double $$4, double $$5) {
         return null;
      }

      @Override
      public int getLineCount() {
         return 0;
      }

      @Override
      public int getWidth() {
         return 0;
      }
   };

   static MultiLineLabel create(Font $$0, Component... $$1) {
      return create($$0, Integer.MAX_VALUE, Integer.MAX_VALUE, $$1);
   }

   static MultiLineLabel create(Font $$0, int $$1, Component... $$2) {
      return create($$0, $$1, Integer.MAX_VALUE, $$2);
   }

   static MultiLineLabel create(Font $$0, Component $$1, int $$2) {
      return create($$0, $$2, Integer.MAX_VALUE, $$1);
   }

   static MultiLineLabel create(final Font $$0, final int $$1, final int $$2, final Component... $$3) {
      return $$3.length == 0 ? EMPTY : new MultiLineLabel() {
         @Nullable
         private List<MultiLineLabel.TextAndWidth> cachedTextAndWidth;
         @Nullable
         private Language splitWithLanguage;

         @Override
         public int render(GuiGraphics $$0x, MultiLineLabel.Align $$1x, int $$2x, int $$3x, int $$4, boolean $$5, int $$6) {
            int $$7 = $$3;

            for(MultiLineLabel.TextAndWidth $$8 : this.getSplitMessage()) {
               int $$9 = $$1.calculateLeft($$2, $$8.width);
               $$0.drawString($$0, $$8.text, $$9, $$7, $$6);
               $$7 += $$4;
            }

            return $$7;
         }

         @Nullable
         @Override
         public Style getStyle(MultiLineLabel.Align $$0x, int $$1x, int $$2x, int $$3x, double $$4, double $$5) {
            List<MultiLineLabel.TextAndWidth> $$6 = this.getSplitMessage();
            int $$7 = Mth.floor(($$5 - (double)$$2) / (double)$$3);
            if ($$7 >= 0 && $$7 < $$6.size()) {
               MultiLineLabel.TextAndWidth $$8 = (MultiLineLabel.TextAndWidth)$$6.get($$7);
               int $$9 = $$0.calculateLeft($$1, $$8.width);
               if ($$4 < (double)$$9) {
                  return null;
               } else {
                  int $$10 = Mth.floor($$4 - (double)$$9);
                  return $$0.getSplitter().componentStyleAtWidth($$8.text, $$10);
               }
            } else {
               return null;
            }
         }

         private List<MultiLineLabel.TextAndWidth> getSplitMessage() {
            Language $$0x = Language.getInstance();
            if (this.cachedTextAndWidth != null && $$0x == this.splitWithLanguage) {
               return this.cachedTextAndWidth;
            } else {
               this.splitWithLanguage = $$0x;
               List<FormattedText> $$1x = new ArrayList();

               for(Component $$2x : $$3) {
                  $$1x.addAll($$0.splitIgnoringLanguage($$2x, $$1));
               }

               this.cachedTextAndWidth = new ArrayList();
               int $$3x = Math.min($$1x.size(), $$2);
               List<FormattedText> $$4 = $$1x.subList(0, $$3x);

               for(int $$5 = 0; $$5 < $$4.size(); ++$$5) {
                  FormattedText $$6 = (FormattedText)$$4.get($$5);
                  FormattedCharSequence $$7 = Language.getInstance().getVisualOrder($$6);
                  if ($$5 == $$4.size() - 1 && $$3x == $$2 && $$3x != $$1x.size()) {
                     FormattedText $$8 = $$0.substrByWidth($$6, $$0.width($$6) - $$0.width(CommonComponents.ELLIPSIS));
                     FormattedText $$9 = FormattedText.composite($$8, CommonComponents.ELLIPSIS);
                     this.cachedTextAndWidth.add(new MultiLineLabel.TextAndWidth(Language.getInstance().getVisualOrder($$9), $$0.width($$9)));
                  } else {
                     this.cachedTextAndWidth.add(new MultiLineLabel.TextAndWidth($$7, $$0.width($$7)));
                  }
               }

               return this.cachedTextAndWidth;
            }
         }

         @Override
         public int getLineCount() {
            return this.getSplitMessage().size();
         }

         @Override
         public int getWidth() {
            return Math.min($$1, this.getSplitMessage().stream().mapToInt(MultiLineLabel.TextAndWidth::width).max().orElse(0));
         }
      };
   }

   int render(GuiGraphics var1, MultiLineLabel.Align var2, int var3, int var4, int var5, boolean var6, int var7);

   @Nullable
   Style getStyle(MultiLineLabel.Align var1, int var2, int var3, int var4, double var5, double var7);

   int getLineCount();

   int getWidth();

   public static enum Align {
      LEFT {
         @Override
         int calculateLeft(int $$0, int $$1) {
            return $$0;
         }
      },
      CENTER {
         @Override
         int calculateLeft(int $$0, int $$1) {
            return $$0 - $$1 / 2;
         }
      },
      RIGHT {
         @Override
         int calculateLeft(int $$0, int $$1) {
            return $$0 - $$1;
         }
      };

      abstract int calculateLeft(int var1, int var2);
   }

   public static record TextAndWidth(FormattedCharSequence text, int width) {
      final FormattedCharSequence text;
      final int width;
   }
}
