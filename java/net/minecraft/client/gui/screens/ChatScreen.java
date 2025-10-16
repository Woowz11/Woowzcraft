package net.minecraft.client.gui.screens;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import org.apache.commons.lang3.StringUtils;

public class ChatScreen extends Screen {
   public static final double MOUSE_SCROLL_SPEED = 7.0;
   private static final Component USAGE_TEXT = Component.translatable("chat_screen.usage");
   private static final int TOOLTIP_MAX_WIDTH = 210;
   private String historyBuffer = "";
   private int historyPos = -1;
   protected EditBox input;
   protected String initial;
   protected boolean isDraft;
   protected ChatScreen.ExitReason exitReason = ChatScreen.ExitReason.INTERRUPTED;
   CommandSuggestions commandSuggestions;

   public ChatScreen(String $$0, boolean $$1) {
      super(Component.translatable("chat_screen.title"));
      this.initial = $$0;
      this.isDraft = $$1;
   }

   @Override
   protected void init() {
      this.historyPos = this.minecraft.gui.getChat().getRecentChat().size();
      this.input = new EditBox(this.minecraft.fontFilterFishy, 4, this.height - 12, this.width - 4, 12, Component.translatable("chat.editBox")) {
         @Override
         protected MutableComponent createNarrationMessage() {
            return super.createNarrationMessage().append(ChatScreen.this.commandSuggestions.getNarrationMessage());
         }
      };
      this.input.setMaxLength(256);
      this.input.setBordered(false);
      this.input.setValue(this.initial);
      this.input.setResponder(this::onEdited);
      this.input.addFormatter(this::formatChat);
      this.input.setCanLoseFocus(false);
      this.addRenderableWidget(this.input);
      this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.input, this.font, false, false, 1, 10, true, -805306368);
      this.commandSuggestions.setAllowHiding(false);
      this.commandSuggestions.setAllowSuggestions(false);
      this.commandSuggestions.updateCommandInfo();
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.input);
   }

   @Override
   public void resize(Minecraft $$0, int $$1, int $$2) {
      this.initial = this.input.getValue();
      this.init($$0, $$1, $$2);
   }

   @Override
   public void onClose() {
      this.exitReason = ChatScreen.ExitReason.INTENTIONAL;
      super.onClose();
   }

   @Override
   public void removed() {
      this.minecraft.gui.getChat().resetChatScroll();
      this.initial = this.input.getValue();
      if (this.shouldDiscardDraft() || StringUtils.isBlank(this.initial)) {
         this.minecraft.gui.getChat().discardDraft();
      } else if (!this.isDraft) {
         this.minecraft.gui.getChat().saveAsDraft(this.initial);
      }
   }

   protected boolean shouldDiscardDraft() {
      return this.exitReason != ChatScreen.ExitReason.INTERRUPTED
         && (this.exitReason != ChatScreen.ExitReason.INTENTIONAL || !this.minecraft.options.saveChatDrafts().get());
   }

   private void onEdited(String $$0) {
      this.commandSuggestions.setAllowSuggestions(true);
      this.commandSuggestions.updateCommandInfo();
      this.isDraft = false;
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if (this.commandSuggestions.keyPressed($$0)) {
         return true;
      } else if (this.isDraft && $$0.key() == 259) {
         this.input.setValue("");
         this.isDraft = false;
         return true;
      } else if (super.keyPressed($$0)) {
         return true;
      } else if ($$0.isConfirmation()) {
         this.handleChatInput(this.input.getValue(), true);
         this.exitReason = ChatScreen.ExitReason.DONE;
         this.minecraft.setScreen(null);
         return true;
      } else {
         switch($$0.key()) {
            case 264:
               this.moveInHistory(1);
               break;
            case 265:
               this.moveInHistory(-1);
               break;
            case 266:
               this.minecraft.gui.getChat().scrollChat(this.minecraft.gui.getChat().getLinesPerPage() - 1);
               break;
            case 267:
               this.minecraft.gui.getChat().scrollChat(-this.minecraft.gui.getChat().getLinesPerPage() + 1);
               break;
            default:
               return false;
         }

         return true;
      }
   }

   @Override
   public boolean mouseScrolled(double $$0, double $$1, double $$2, double $$3) {
      $$3 = Mth.clamp($$3, -1.0, 1.0);
      if (this.commandSuggestions.mouseScrolled($$3)) {
         return true;
      } else {
         if (!this.minecraft.hasShiftDown()) {
            $$3 *= 7.0;
         }

         this.minecraft.gui.getChat().scrollChat((int)$$3);
         return true;
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      if (this.commandSuggestions.mouseClicked($$0)) {
         return true;
      } else {
         if ($$0.button() == 0) {
            ChatComponent $$2 = this.minecraft.gui.getChat();
            if ($$2.handleChatQueueClicked($$0.x(), $$0.y())) {
               return true;
            }

            Style $$3 = this.getComponentStyleAt($$0.x(), $$0.y());
            if ($$3 != null && this.handleComponentClicked($$3)) {
               this.initial = this.input.getValue();
               return true;
            }
         }

         return super.mouseClicked($$0, $$1);
      }
   }

   @Override
   public void insertText(String $$0, boolean $$1) {
      if ($$1) {
         this.input.setValue($$0);
      } else {
         this.input.insertText($$0);
      }
   }

   public void moveInHistory(int $$0) {
      int $$1 = this.historyPos + $$0;
      int $$2 = this.minecraft.gui.getChat().getRecentChat().size();
      $$1 = Mth.clamp($$1, 0, $$2);
      if ($$1 != this.historyPos) {
         if ($$1 == $$2) {
            this.historyPos = $$2;
            this.input.setValue(this.historyBuffer);
         } else {
            if (this.historyPos == $$2) {
               this.historyBuffer = this.input.getValue();
            }

            this.input.setValue((String)this.minecraft.gui.getChat().getRecentChat().get($$1));
            this.commandSuggestions.setAllowSuggestions(false);
            this.historyPos = $$1;
         }
      }
   }

   @Nullable
   private FormattedCharSequence formatChat(String $$0, int $$1) {
      return this.isDraft ? FormattedCharSequence.forward($$0, Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true)) : null;
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      $$0.fill(2, this.height - 14, this.width - 2, this.height - 2, this.minecraft.options.getBackgroundColor(Integer.MIN_VALUE));
      this.minecraft.gui.getChat().render($$0, this.minecraft.gui.getGuiTicks(), $$1, $$2, true);
      super.render($$0, $$1, $$2, $$3);
      this.commandSuggestions.render($$0, $$1, $$2);
      GuiMessageTag $$4 = this.minecraft.gui.getChat().getMessageTagAt((double)$$1, (double)$$2);
      if ($$4 != null && $$4.text() != null) {
         $$0.setTooltipForNextFrame(this.font, this.font.split($$4.text(), 210), $$1, $$2);
      } else {
         Style $$5 = this.getComponentStyleAt((double)$$1, (double)$$2);
         $$0.renderComponentHoverEffect(this.font, $$5, $$1, $$2);
      }
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean isAllowedInPortal() {
      return true;
   }

   @Override
   protected void updateNarrationState(NarrationElementOutput $$0) {
      $$0.add(NarratedElementType.TITLE, this.getTitle());
      $$0.add(NarratedElementType.USAGE, USAGE_TEXT);
      String $$1 = this.input.getValue();
      if (!$$1.isEmpty()) {
         $$0.nest().add(NarratedElementType.TITLE, Component.translatable("chat_screen.message", $$1));
      }
   }

   @Nullable
   private Style getComponentStyleAt(double $$0, double $$1) {
      return this.minecraft.gui.getChat().getClickedComponentStyleAt($$0, $$1);
   }

   public void handleChatInput(String $$0, boolean $$1) {
      $$0 = this.normalizeChatMessage($$0);
      if (!$$0.isEmpty()) {
         if ($$1) {
            this.minecraft.gui.getChat().addRecentChat($$0);
         }

         if ($$0.startsWith("/")) {
            this.minecraft.player.connection.sendCommand($$0.substring(1));
         } else {
            this.minecraft.player.connection.sendChat($$0);
         }
      }
   }

   public String normalizeChatMessage(String $$0) {
      return StringUtil.trimChatMessage(StringUtils.normalizeSpace($$0.trim()));
   }

   @FunctionalInterface
   public interface ChatConstructor<T extends ChatScreen> {
      T create(String var1, boolean var2);
   }

   protected static enum ExitReason {
      INTENTIONAL,
      INTERRUPTED,
      DONE;
   }
}
