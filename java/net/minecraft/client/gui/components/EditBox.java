package net.minecraft.client.gui.components;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;

public class EditBox extends AbstractWidget {
   private static final WidgetSprites SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/text_field"), ResourceLocation.withDefaultNamespace("widget/text_field_highlighted")
   );
   public static final int BACKWARDS = -1;
   public static final int FORWARDS = 1;
   private static final int CURSOR_INSERT_WIDTH = 1;
   private static final String CURSOR_APPEND_CHARACTER = "_";
   public static final int DEFAULT_TEXT_COLOR = -2039584;
   public static final Style DEFAULT_HINT_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY);
   public static final Style SEARCH_HINT_STYLE = Style.EMPTY.applyFormats(ChatFormatting.GRAY, ChatFormatting.ITALIC);
   private static final int CURSOR_BLINK_INTERVAL_MS = 300;
   private final Font font;
   private String value = "";
   private int maxLength = 32;
   private boolean bordered = true;
   private boolean canLoseFocus = true;
   private boolean isEditable = true;
   private boolean centered = false;
   private boolean textShadow = true;
   private int displayPos;
   private int cursorPos;
   private int highlightPos;
   private int textColor = -2039584;
   private int textColorUneditable = -9408400;
   @Nullable
   private String suggestion;
   @Nullable
   private Consumer<String> responder;
   private Predicate<String> filter = Objects::nonNull;
   private final List<EditBox.TextFormatter> formatters = new ArrayList();
   @Nullable
   private Component hint;
   private long focusedTime = Util.getMillis();
   private int textX;
   private int textY;

   public EditBox(Font $$0, int $$1, int $$2, Component $$3) {
      this($$0, 0, 0, $$1, $$2, $$3);
   }

   public EditBox(Font $$0, int $$1, int $$2, int $$3, int $$4, Component $$5) {
      this($$0, $$1, $$2, $$3, $$4, null, $$5);
   }

   public EditBox(Font $$0, int $$1, int $$2, int $$3, int $$4, @Nullable EditBox $$5, Component $$6) {
      super($$1, $$2, $$3, $$4, $$6);
      this.font = $$0;
      if ($$5 != null) {
         this.setValue($$5.getValue());
      }

      this.updateTextPosition();
   }

   public void setResponder(Consumer<String> $$0) {
      this.responder = $$0;
   }

   public void addFormatter(EditBox.TextFormatter $$0) {
      this.formatters.add($$0);
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      Component $$0 = this.getMessage();
      return Component.translatable("gui.narrate.editBox", $$0, this.value);
   }

   public void setValue(String $$0) {
      if (this.filter.test($$0)) {
         if ($$0.length() > this.maxLength) {
            this.value = $$0.substring(0, this.maxLength);
         } else {
            this.value = $$0;
         }

         this.moveCursorToEnd(false);
         this.setHighlightPos(this.cursorPos);
         this.onValueChange($$0);
      }
   }

   public String getValue() {
      return this.value;
   }

   public String getHighlighted() {
      int $$0 = Math.min(this.cursorPos, this.highlightPos);
      int $$1 = Math.max(this.cursorPos, this.highlightPos);
      return this.value.substring($$0, $$1);
   }

   @Override
   public void setX(int $$0) {
      super.setX($$0);
      this.updateTextPosition();
   }

   @Override
   public void setY(int $$0) {
      super.setY($$0);
      this.updateTextPosition();
   }

   public void setFilter(Predicate<String> $$0) {
      this.filter = $$0;
   }

   public void insertText(String $$0) {
      int $$1 = Math.min(this.cursorPos, this.highlightPos);
      int $$2 = Math.max(this.cursorPos, this.highlightPos);
      int $$3 = this.maxLength - this.value.length() - ($$1 - $$2);
      if ($$3 > 0) {
         String $$4 = StringUtil.filterText($$0);
         int $$5 = $$4.length();
         if ($$3 < $$5) {
            if (Character.isHighSurrogate($$4.charAt($$3 - 1))) {
               --$$3;
            }

            $$4 = $$4.substring(0, $$3);
            $$5 = $$3;
         }

         String $$6 = new StringBuilder(this.value).replace($$1, $$2, $$4).toString();
         if (this.filter.test($$6)) {
            this.value = $$6;
            this.setCursorPosition($$1 + $$5);
            this.setHighlightPos(this.cursorPos);
            this.onValueChange(this.value);
         }
      }
   }

   private void onValueChange(String $$0) {
      if (this.responder != null) {
         this.responder.accept($$0);
      }

      this.updateTextPosition();
   }

   private void deleteText(int $$0, boolean $$1) {
      if ($$1) {
         this.deleteWords($$0);
      } else {
         this.deleteChars($$0);
      }
   }

   public void deleteWords(int $$0) {
      if (!this.value.isEmpty()) {
         if (this.highlightPos != this.cursorPos) {
            this.insertText("");
         } else {
            this.deleteCharsToPos(this.getWordPosition($$0));
         }
      }
   }

   public void deleteChars(int $$0) {
      this.deleteCharsToPos(this.getCursorPos($$0));
   }

   public void deleteCharsToPos(int $$0) {
      if (!this.value.isEmpty()) {
         if (this.highlightPos != this.cursorPos) {
            this.insertText("");
         } else {
            int $$1 = Math.min($$0, this.cursorPos);
            int $$2 = Math.max($$0, this.cursorPos);
            if ($$1 != $$2) {
               String $$3 = new StringBuilder(this.value).delete($$1, $$2).toString();
               if (this.filter.test($$3)) {
                  this.value = $$3;
                  this.moveCursorTo($$1, false);
               }
            }
         }
      }
   }

   public int getWordPosition(int $$0) {
      return this.getWordPosition($$0, this.getCursorPosition());
   }

   private int getWordPosition(int $$0, int $$1) {
      return this.getWordPosition($$0, $$1, true);
   }

   private int getWordPosition(int $$0, int $$1, boolean $$2) {
      int $$3 = $$1;
      boolean $$4 = $$0 < 0;
      int $$5 = Math.abs($$0);

      for(int $$6 = 0; $$6 < $$5; ++$$6) {
         if (!$$4) {
            int $$7 = this.value.length();
            $$3 = this.value.indexOf(32, $$3);
            if ($$3 == -1) {
               $$3 = $$7;
            } else {
               while($$2 && $$3 < $$7 && this.value.charAt($$3) == ' ') {
                  ++$$3;
               }
            }
         } else {
            while($$2 && $$3 > 0 && this.value.charAt($$3 - 1) == ' ') {
               --$$3;
            }

            while($$3 > 0 && this.value.charAt($$3 - 1) != ' ') {
               --$$3;
            }
         }
      }

      return $$3;
   }

   public void moveCursor(int $$0, boolean $$1) {
      this.moveCursorTo(this.getCursorPos($$0), $$1);
   }

   private int getCursorPos(int $$0) {
      return Util.offsetByCodepoints(this.value, this.cursorPos, $$0);
   }

   public void moveCursorTo(int $$0, boolean $$1) {
      this.setCursorPosition($$0);
      if (!$$1) {
         this.setHighlightPos(this.cursorPos);
      }

      this.onValueChange(this.value);
   }

   public void setCursorPosition(int $$0) {
      this.cursorPos = Mth.clamp($$0, 0, this.value.length());
      this.scrollTo(this.cursorPos);
   }

   public void moveCursorToStart(boolean $$0) {
      this.moveCursorTo(0, $$0);
   }

   public void moveCursorToEnd(boolean $$0) {
      this.moveCursorTo(this.value.length(), $$0);
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if (this.isActive() && this.isFocused()) {
         switch($$0.key()) {
            case 259:
               if (this.isEditable) {
                  this.deleteText(-1, $$0.hasControlDown());
               }

               return true;
            case 260:
            case 264:
            case 265:
            case 266:
            case 267:
            default:
               if ($$0.isSelectAll()) {
                  this.moveCursorToEnd(false);
                  this.setHighlightPos(0);
                  return true;
               } else if ($$0.isCopy()) {
                  Minecraft.getInstance().keyboardHandler.setClipboard(this.getHighlighted());
                  return true;
               } else if ($$0.isPaste()) {
                  if (this.isEditable()) {
                     this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
                  }

                  return true;
               } else {
                  if ($$0.isCut()) {
                     Minecraft.getInstance().keyboardHandler.setClipboard(this.getHighlighted());
                     if (this.isEditable()) {
                        this.insertText("");
                     }

                     return true;
                  }

                  return false;
               }
            case 261:
               if (this.isEditable) {
                  this.deleteText(1, $$0.hasControlDown());
               }

               return true;
            case 262:
               if ($$0.hasControlDown()) {
                  this.moveCursorTo(this.getWordPosition(1), $$0.hasShiftDown());
               } else {
                  this.moveCursor(1, $$0.hasShiftDown());
               }

               return true;
            case 263:
               if ($$0.hasControlDown()) {
                  this.moveCursorTo(this.getWordPosition(-1), $$0.hasShiftDown());
               } else {
                  this.moveCursor(-1, $$0.hasShiftDown());
               }

               return true;
            case 268:
               this.moveCursorToStart($$0.hasShiftDown());
               return true;
            case 269:
               this.moveCursorToEnd($$0.hasShiftDown());
               return true;
         }
      } else {
         return false;
      }
   }

   public boolean canConsumeInput() {
      return this.isActive() && this.isFocused() && this.isEditable();
   }

   @Override
   public boolean charTyped(CharacterEvent $$0) {
      if (!this.canConsumeInput()) {
         return false;
      } else if ($$0.isAllowedChatCharacter()) {
         if (this.isEditable) {
            this.insertText($$0.codepointAsString());
         }

         return true;
      } else {
         return false;
      }
   }

   private int findClickedPositionInText(MouseButtonEvent $$0) {
      int $$1 = Math.min(Mth.floor($$0.x()) - this.textX, this.getInnerWidth());
      String $$2 = this.value.substring(this.displayPos);
      return this.displayPos + this.font.plainSubstrByWidth($$2, $$1).length();
   }

   private void selectWord(MouseButtonEvent $$0) {
      int $$1 = this.findClickedPositionInText($$0);
      int $$2 = this.getWordPosition(-1, $$1);
      int $$3 = this.getWordPosition(1, $$1);
      this.moveCursorTo($$2, false);
      this.moveCursorTo($$3, true);
   }

   @Override
   public void onClick(MouseButtonEvent $$0, boolean $$1) {
      if ($$1) {
         this.selectWord($$0);
      } else {
         this.moveCursorTo(this.findClickedPositionInText($$0), $$0.hasShiftDown());
      }
   }

   @Override
   protected void onDrag(MouseButtonEvent $$0, double $$1, double $$2) {
      this.moveCursorTo(this.findClickedPositionInText($$0), true);
   }

   @Override
   public void playDownSound(SoundManager $$0) {
   }

   @Override
   public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      if (this.isVisible()) {
         if (this.isBordered()) {
            ResourceLocation $$4 = SPRITES.get(this.isActive(), this.isFocused());
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, $$4, this.getX(), this.getY(), this.getWidth(), this.getHeight());
         }

         int $$5 = this.isEditable ? this.textColor : this.textColorUneditable;
         int $$6 = this.cursorPos - this.displayPos;
         String $$7 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
         boolean $$8 = $$6 >= 0 && $$6 <= $$7.length();
         boolean $$9 = this.isFocused() && (Util.getMillis() - this.focusedTime) / 300L % 2L == 0L && $$8;
         int $$10 = this.textX;
         int $$11 = Mth.clamp(this.highlightPos - this.displayPos, 0, $$7.length());
         if (!$$7.isEmpty()) {
            String $$12 = $$8 ? $$7.substring(0, $$6) : $$7;
            FormattedCharSequence $$13 = this.applyFormat($$12, this.displayPos);
            $$0.drawString(this.font, $$13, $$10, this.textY, $$5, this.textShadow);
            $$10 += this.font.width($$13) + 1;
         }

         boolean $$14 = this.cursorPos < this.value.length() || this.value.length() >= this.getMaxLength();
         int $$15 = $$10;
         if (!$$8) {
            $$15 = $$6 > 0 ? this.textX + this.width : this.textX;
         } else if ($$14) {
            $$15 = $$10 - 1;
            --$$10;
         }

         if (!$$7.isEmpty() && $$8 && $$6 < $$7.length()) {
            $$0.drawString(this.font, this.applyFormat($$7.substring($$6), this.cursorPos), $$10, this.textY, $$5, this.textShadow);
         }

         if (this.hint != null && $$7.isEmpty() && !this.isFocused()) {
            $$0.drawString(this.font, this.hint, $$10, this.textY, $$5);
         }

         if (!$$14 && this.suggestion != null) {
            $$0.drawString(this.font, this.suggestion, $$15 - 1, this.textY, -8355712, this.textShadow);
         }

         if ($$11 != $$6) {
            int $$16 = this.textX + this.font.width($$7.substring(0, $$11));
            $$0.textHighlight(Math.min($$15, this.getX() + this.width), this.textY - 1, Math.min($$16 - 1, this.getX() + this.width), this.textY + 1 + 9);
         }

         if ($$9) {
            if ($$14) {
               $$0.fill($$15, this.textY - 1, $$15 + 1, this.textY + 1 + 9, $$5);
            } else {
               $$0.drawString(this.font, "_", $$15, this.textY, $$5, this.textShadow);
            }
         }

         if (this.isHovered()) {
            $$0.requestCursor(this.isEditable() ? CursorTypes.IBEAM : CursorTypes.NOT_ALLOWED);
         }
      }
   }

   private FormattedCharSequence applyFormat(String $$0, int $$1) {
      for(EditBox.TextFormatter $$2 : this.formatters) {
         FormattedCharSequence $$3 = $$2.format($$0, $$1);
         if ($$3 != null) {
            return $$3;
         }
      }

      return FormattedCharSequence.forward($$0, Style.EMPTY);
   }

   private void updateTextPosition() {
      if (this.font != null) {
         String $$0 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
         this.textX = this.getX() + (this.isCentered() ? (this.getWidth() - this.font.width($$0)) / 2 : (this.bordered ? 4 : 0));
         this.textY = this.bordered ? this.getY() + (this.height - 8) / 2 : this.getY();
      }
   }

   public void setMaxLength(int $$0) {
      this.maxLength = $$0;
      if (this.value.length() > $$0) {
         this.value = this.value.substring(0, $$0);
         this.onValueChange(this.value);
      }
   }

   private int getMaxLength() {
      return this.maxLength;
   }

   public int getCursorPosition() {
      return this.cursorPos;
   }

   public boolean isBordered() {
      return this.bordered;
   }

   public void setBordered(boolean $$0) {
      this.bordered = $$0;
      this.updateTextPosition();
   }

   public void setTextColor(int $$0) {
      this.textColor = $$0;
   }

   public void setTextColorUneditable(int $$0) {
      this.textColorUneditable = $$0;
   }

   @Override
   public void setFocused(boolean $$0) {
      if (this.canLoseFocus || $$0) {
         super.setFocused($$0);
         if ($$0) {
            this.focusedTime = Util.getMillis();
         }
      }
   }

   private boolean isEditable() {
      return this.isEditable;
   }

   public void setEditable(boolean $$0) {
      this.isEditable = $$0;
   }

   private boolean isCentered() {
      return this.centered;
   }

   public void setCentered(boolean $$0) {
      this.centered = $$0;
      this.updateTextPosition();
   }

   public void setTextShadow(boolean $$0) {
      this.textShadow = $$0;
   }

   public int getInnerWidth() {
      return this.isBordered() ? this.width - 8 : this.width;
   }

   public void setHighlightPos(int $$0) {
      this.highlightPos = Mth.clamp($$0, 0, this.value.length());
      this.scrollTo(this.highlightPos);
   }

   private void scrollTo(int $$0) {
      if (this.font != null) {
         this.displayPos = Math.min(this.displayPos, this.value.length());
         int $$1 = this.getInnerWidth();
         String $$2 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), $$1);
         int $$3 = $$2.length() + this.displayPos;
         if ($$0 == this.displayPos) {
            this.displayPos -= this.font.plainSubstrByWidth(this.value, $$1, true).length();
         }

         if ($$0 > $$3) {
            this.displayPos += $$0 - $$3;
         } else if ($$0 <= this.displayPos) {
            this.displayPos -= this.displayPos - $$0;
         }

         this.displayPos = Mth.clamp(this.displayPos, 0, this.value.length());
      }
   }

   public void setCanLoseFocus(boolean $$0) {
      this.canLoseFocus = $$0;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean $$0) {
      this.visible = $$0;
   }

   public void setSuggestion(@Nullable String $$0) {
      this.suggestion = $$0;
   }

   public int getScreenX(int $$0) {
      return $$0 > this.value.length() ? this.getX() : this.getX() + this.font.width(this.value.substring(0, $$0));
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput $$0) {
      $$0.add(NarratedElementType.TITLE, this.createNarrationMessage());
   }

   public void setHint(Component $$0) {
      boolean $$1 = $$0.getStyle().equals(Style.EMPTY);
      this.hint = (Component)($$1 ? $$0.copy().withStyle(DEFAULT_HINT_STYLE) : $$0);
   }

   @FunctionalInterface
   public interface TextFormatter {
      @Nullable
      FormattedCharSequence format(String var1, int var2);
   }
}
