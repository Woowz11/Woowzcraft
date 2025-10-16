package net.minecraft.client.gui.components;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;

public class MultilineTextField {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int NO_LIMIT = Integer.MAX_VALUE;
   private static final int LINE_SEEK_PIXEL_BIAS = 2;
   private final Font font;
   private final List<MultilineTextField.StringView> displayLines = Lists.newArrayList();
   private String value;
   private int cursor;
   private int selectCursor;
   private boolean selecting;
   private int characterLimit = Integer.MAX_VALUE;
   private int lineLimit = Integer.MAX_VALUE;
   private final int width;
   private Consumer<String> valueListener = $$0x -> {
   };
   private Runnable cursorListener = () -> {
   };

   public MultilineTextField(Font $$0, int $$1) {
      this.font = $$0;
      this.width = $$1;
      this.setValue("");
   }

   public int characterLimit() {
      return this.characterLimit;
   }

   public void setCharacterLimit(int $$0) {
      if ($$0 < 0) {
         throw new IllegalArgumentException("Character limit cannot be negative");
      } else {
         this.characterLimit = $$0;
      }
   }

   public void setLineLimit(int $$0) {
      if ($$0 < 0) {
         throw new IllegalArgumentException("Character limit cannot be negative");
      } else {
         this.lineLimit = $$0;
      }
   }

   public boolean hasCharacterLimit() {
      return this.characterLimit != Integer.MAX_VALUE;
   }

   public boolean hasLineLimit() {
      return this.lineLimit != Integer.MAX_VALUE;
   }

   public void setValueListener(Consumer<String> $$0) {
      this.valueListener = $$0;
   }

   public void setCursorListener(Runnable $$0) {
      this.cursorListener = $$0;
   }

   public void setValue(String $$0) {
      this.setValue($$0, false);
   }

   public void setValue(String $$0, boolean $$1) {
      String $$2 = this.truncateFullText($$0);
      if ($$1 || !this.overflowsLineLimit($$2)) {
         this.value = $$2;
         this.cursor = this.value.length();
         this.selectCursor = this.cursor;
         this.onValueChange();
      }
   }

   public String value() {
      return this.value;
   }

   public void insertText(String $$0) {
      if (!$$0.isEmpty() || this.hasSelection()) {
         String $$1 = this.truncateInsertionText(StringUtil.filterText($$0, true));
         MultilineTextField.StringView $$2 = this.getSelected();
         String $$3 = new StringBuilder(this.value).replace($$2.beginIndex, $$2.endIndex, $$1).toString();
         if (!this.overflowsLineLimit($$3)) {
            this.value = $$3;
            this.cursor = $$2.beginIndex + $$1.length();
            this.selectCursor = this.cursor;
            this.onValueChange();
         }
      }
   }

   public void deleteText(int $$0) {
      if (!this.hasSelection()) {
         this.selectCursor = Mth.clamp(this.cursor + $$0, 0, this.value.length());
      }

      this.insertText("");
   }

   public int cursor() {
      return this.cursor;
   }

   public void setSelecting(boolean $$0) {
      this.selecting = $$0;
   }

   public MultilineTextField.StringView getSelected() {
      return new MultilineTextField.StringView(Math.min(this.selectCursor, this.cursor), Math.max(this.selectCursor, this.cursor));
   }

   public int getLineCount() {
      return this.displayLines.size();
   }

   public int getLineAtCursor() {
      for(int $$0 = 0; $$0 < this.displayLines.size(); ++$$0) {
         MultilineTextField.StringView $$1 = (MultilineTextField.StringView)this.displayLines.get($$0);
         if (this.cursor >= $$1.beginIndex && this.cursor <= $$1.endIndex) {
            return $$0;
         }
      }

      return -1;
   }

   public MultilineTextField.StringView getLineView(int $$0) {
      return (MultilineTextField.StringView)this.displayLines.get(Mth.clamp($$0, 0, this.displayLines.size() - 1));
   }

   public void seekCursor(Whence $$0, int $$1) {
      switch($$0) {
         case ABSOLUTE:
            this.cursor = $$1;
            break;
         case RELATIVE:
            this.cursor += $$1;
            break;
         case END:
            this.cursor = this.value.length() + $$1;
      }

      this.cursor = Mth.clamp(this.cursor, 0, this.value.length());
      this.cursorListener.run();
      if (!this.selecting) {
         this.selectCursor = this.cursor;
      }
   }

   public void seekCursorLine(int $$0) {
      if ($$0 != 0) {
         int $$1 = this.font.width(this.value.substring(this.getCursorLineView().beginIndex, this.cursor)) + 2;
         MultilineTextField.StringView $$2 = this.getCursorLineView($$0);
         int $$3 = this.font.plainSubstrByWidth(this.value.substring($$2.beginIndex, $$2.endIndex), $$1).length();
         this.seekCursor(Whence.ABSOLUTE, $$2.beginIndex + $$3);
      }
   }

   public void seekCursorToPoint(double $$0, double $$1) {
      int $$2 = Mth.floor($$0);
      int $$3 = Mth.floor($$1 / 9.0);
      MultilineTextField.StringView $$4 = (MultilineTextField.StringView)this.displayLines.get(Mth.clamp($$3, 0, this.displayLines.size() - 1));
      int $$5 = this.font.plainSubstrByWidth(this.value.substring($$4.beginIndex, $$4.endIndex), $$2).length();
      this.seekCursor(Whence.ABSOLUTE, $$4.beginIndex + $$5);
   }

   public void selectWordAtCursor() {
      MultilineTextField.StringView $$0 = this.getPreviousWord();
      this.seekCursor(Whence.ABSOLUTE, $$0.beginIndex);
      this.setSelecting(true);
      this.seekCursor(Whence.ABSOLUTE, $$0.endIndex);
   }

   public boolean keyPressed(KeyEvent $$0) {
      this.selecting = $$0.hasShiftDown();
      if ($$0.isSelectAll()) {
         this.cursor = this.value.length();
         this.selectCursor = 0;
         return true;
      } else if ($$0.isCopy()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         return true;
      } else if ($$0.isPaste()) {
         this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
         return true;
      } else if ($$0.isCut()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         this.insertText("");
         return true;
      } else {
         switch($$0.key()) {
            case 257:
            case 335:
               this.insertText("\n");
               return true;
            case 259:
               if ($$0.hasControlDown()) {
                  MultilineTextField.StringView $$3 = this.getPreviousWord();
                  this.deleteText($$3.beginIndex - this.cursor);
               } else {
                  this.deleteText(-1);
               }

               return true;
            case 261:
               if ($$0.hasControlDown()) {
                  MultilineTextField.StringView $$4 = this.getNextWord();
                  this.deleteText($$4.beginIndex - this.cursor);
               } else {
                  this.deleteText(1);
               }

               return true;
            case 262:
               if ($$0.hasControlDown()) {
                  MultilineTextField.StringView $$2 = this.getNextWord();
                  this.seekCursor(Whence.ABSOLUTE, $$2.beginIndex);
               } else {
                  this.seekCursor(Whence.RELATIVE, 1);
               }

               return true;
            case 263:
               if ($$0.hasControlDown()) {
                  MultilineTextField.StringView $$1 = this.getPreviousWord();
                  this.seekCursor(Whence.ABSOLUTE, $$1.beginIndex);
               } else {
                  this.seekCursor(Whence.RELATIVE, -1);
               }

               return true;
            case 264:
               if (!$$0.hasControlDown()) {
                  this.seekCursorLine(1);
               }

               return true;
            case 265:
               if (!$$0.hasControlDown()) {
                  this.seekCursorLine(-1);
               }

               return true;
            case 266:
               this.seekCursor(Whence.ABSOLUTE, 0);
               return true;
            case 267:
               this.seekCursor(Whence.END, 0);
               return true;
            case 268:
               if ($$0.hasControlDown()) {
                  this.seekCursor(Whence.ABSOLUTE, 0);
               } else {
                  this.seekCursor(Whence.ABSOLUTE, this.getCursorLineView().beginIndex);
               }

               return true;
            case 269:
               if ($$0.hasControlDown()) {
                  this.seekCursor(Whence.END, 0);
               } else {
                  this.seekCursor(Whence.ABSOLUTE, this.getCursorLineView().endIndex);
               }

               return true;
            default:
               return false;
         }
      }
   }

   public Iterable<MultilineTextField.StringView> iterateLines() {
      return this.displayLines;
   }

   public boolean hasSelection() {
      return this.selectCursor != this.cursor;
   }

   @VisibleForTesting
   public String getSelectedText() {
      MultilineTextField.StringView $$0 = this.getSelected();
      return this.value.substring($$0.beginIndex, $$0.endIndex);
   }

   private MultilineTextField.StringView getCursorLineView() {
      return this.getCursorLineView(0);
   }

   private MultilineTextField.StringView getCursorLineView(int $$0) {
      int $$1 = this.getLineAtCursor();
      if ($$1 < 0) {
         LOGGER.error("Cursor is not within text (cursor = {}, length = {})", this.cursor, this.value.length());
         return (MultilineTextField.StringView)this.displayLines.getLast();
      } else {
         return (MultilineTextField.StringView)this.displayLines.get(Mth.clamp($$1 + $$0, 0, this.displayLines.size() - 1));
      }
   }

   @VisibleForTesting
   public MultilineTextField.StringView getPreviousWord() {
      if (this.value.isEmpty()) {
         return MultilineTextField.StringView.EMPTY;
      } else {
         int $$0 = Mth.clamp(this.cursor, 0, this.value.length() - 1);

         while($$0 > 0 && Character.isWhitespace(this.value.charAt($$0 - 1))) {
            --$$0;
         }

         while($$0 > 0 && !Character.isWhitespace(this.value.charAt($$0 - 1))) {
            --$$0;
         }

         return new MultilineTextField.StringView($$0, this.getWordEndPosition($$0));
      }
   }

   @VisibleForTesting
   public MultilineTextField.StringView getNextWord() {
      if (this.value.isEmpty()) {
         return MultilineTextField.StringView.EMPTY;
      } else {
         int $$0 = Mth.clamp(this.cursor, 0, this.value.length() - 1);

         while($$0 < this.value.length() && !Character.isWhitespace(this.value.charAt($$0))) {
            ++$$0;
         }

         while($$0 < this.value.length() && Character.isWhitespace(this.value.charAt($$0))) {
            ++$$0;
         }

         return new MultilineTextField.StringView($$0, this.getWordEndPosition($$0));
      }
   }

   private int getWordEndPosition(int $$0) {
      int $$1 = $$0;

      while($$1 < this.value.length() && !Character.isWhitespace(this.value.charAt($$1))) {
         ++$$1;
      }

      return $$1;
   }

   private void onValueChange() {
      this.reflowDisplayLines();
      this.valueListener.accept(this.value);
      this.cursorListener.run();
   }

   private void reflowDisplayLines() {
      this.displayLines.clear();
      if (this.value.isEmpty()) {
         this.displayLines.add(MultilineTextField.StringView.EMPTY);
      } else {
         this.font
            .getSplitter()
            .splitLines(this.value, this.width, Style.EMPTY, false, ($$0, $$1, $$2) -> this.displayLines.add(new MultilineTextField.StringView($$1, $$2)));
         if (this.value.charAt(this.value.length() - 1) == '\n') {
            this.displayLines.add(new MultilineTextField.StringView(this.value.length(), this.value.length()));
         }
      }
   }

   private String truncateFullText(String $$0) {
      return this.hasCharacterLimit() ? StringUtil.truncateStringIfNecessary($$0, this.characterLimit, false) : $$0;
   }

   private String truncateInsertionText(String $$0) {
      String $$1 = $$0;
      if (this.hasCharacterLimit()) {
         int $$2 = this.characterLimit - this.value.length();
         $$1 = StringUtil.truncateStringIfNecessary($$0, $$2, false);
      }

      return $$1;
   }

   private boolean overflowsLineLimit(String $$0) {
      return this.hasLineLimit()
         && this.font.getSplitter().splitLines($$0, this.width, Style.EMPTY).size() + (StringUtil.endsWithNewLine($$0) ? 1 : 0) > this.lineLimit;
   }

   protected static record StringView(int beginIndex, int endIndex) {
      final int beginIndex;
      final int endIndex;
      static final MultilineTextField.StringView EMPTY = new MultilineTextField.StringView(0, 0);
   }
}
