package net.minecraft.client.gui.screens.reporting;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.chat.ChatTrustLevel;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraft.client.multiplayer.chat.report.ChatReport;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerSkin;

public class ChatSelectionScreen extends Screen {
   static final ResourceLocation CHECKMARK_SPRITE = ResourceLocation.withDefaultNamespace("icon/checkmark");
   private static final Component TITLE = Component.translatable("gui.chatSelection.title");
   private static final Component CONTEXT_INFO = Component.translatable("gui.chatSelection.context");
   @Nullable
   private final Screen lastScreen;
   private final ReportingContext reportingContext;
   private Button confirmSelectedButton;
   private MultiLineLabel contextInfoLabel;
   @Nullable
   private ChatSelectionScreen.ChatSelectionList chatSelectionList;
   final ChatReport.Builder report;
   private final Consumer<ChatReport.Builder> onSelected;
   private ChatSelectionLogFiller chatLogFiller;

   public ChatSelectionScreen(@Nullable Screen $$0, ReportingContext $$1, ChatReport.Builder $$2, Consumer<ChatReport.Builder> $$3) {
      super(TITLE);
      this.lastScreen = $$0;
      this.reportingContext = $$1;
      this.report = $$2.copy();
      this.onSelected = $$3;
   }

   @Override
   protected void init() {
      this.chatLogFiller = new ChatSelectionLogFiller(this.reportingContext, this::canReport);
      this.contextInfoLabel = MultiLineLabel.create(this.font, CONTEXT_INFO, this.width - 16);
      this.chatSelectionList = this.addRenderableWidget(
         new ChatSelectionScreen.ChatSelectionList(this.minecraft, (this.contextInfoLabel.getLineCount() + 1) * 9)
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, $$0 -> this.onClose()).bounds(this.width / 2 - 155, this.height - 32, 150, 20).build()
      );
      this.confirmSelectedButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, $$0 -> {
         this.onSelected.accept(this.report);
         this.onClose();
      }).bounds(this.width / 2 - 155 + 160, this.height - 32, 150, 20).build());
      this.updateConfirmSelectedButton();
      this.extendLog();
      this.chatSelectionList.setScrollAmount((double)this.chatSelectionList.maxScrollAmount());
   }

   private boolean canReport(LoggedChatMessage $$0) {
      return $$0.canReport(this.report.reportedProfileId());
   }

   private void extendLog() {
      int $$0 = this.chatSelectionList.getMaxVisibleEntries();
      this.chatLogFiller.fillNextPage($$0, this.chatSelectionList);
   }

   void onReachedScrollTop() {
      this.extendLog();
   }

   void updateConfirmSelectedButton() {
      this.confirmSelectedButton.active = !this.report.reportedMessages().isEmpty();
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.title, this.width / 2, 10, -1);
      AbuseReportLimits $$4 = this.reportingContext.sender().reportLimits();
      int $$5 = this.report.reportedMessages().size();
      int $$6 = $$4.maxReportedMessageCount();
      Component $$7 = Component.translatable("gui.chatSelection.selected", $$5, $$6);
      $$0.drawCenteredString(this.font, $$7, this.width / 2, 26, -1);
      int $$8 = this.chatSelectionList.getFooterTop();
      this.contextInfoLabel.render($$0, MultiLineLabel.Align.CENTER, this.width / 2, $$8, 9, true, -1);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinForNarration(super.getNarrationMessage(), CONTEXT_INFO);
   }

   public class ChatSelectionList extends ObjectSelectionList<ChatSelectionScreen.ChatSelectionList.Entry> implements ChatSelectionLogFiller.Output {
      public static final int ITEM_HEIGHT = 16;
      @Nullable
      private ChatSelectionScreen.ChatSelectionList.Heading previousHeading;

      public ChatSelectionList(final Minecraft param2, final int param3) {
         super($$1, ChatSelectionScreen.this.width, ChatSelectionScreen.this.height - $$2 - 80, 40, 16);
      }

      @Override
      public void setScrollAmount(double $$0) {
         double $$1 = this.scrollAmount();
         super.setScrollAmount($$0);
         if ((float)this.maxScrollAmount() > 1.0E-5F && $$0 <= 1.0E-5F && !Mth.equal($$0, $$1)) {
            ChatSelectionScreen.this.onReachedScrollTop();
         }
      }

      @Override
      public void acceptMessage(int $$0, LoggedChatMessage.Player $$1) {
         boolean $$2 = $$1.canReport(ChatSelectionScreen.this.report.reportedProfileId());
         ChatTrustLevel $$3 = $$1.trustLevel();
         GuiMessageTag $$4 = $$3.createTag($$1.message());
         ChatSelectionScreen.ChatSelectionList.Entry $$5 = new ChatSelectionScreen.ChatSelectionList.MessageEntry(
            $$0, $$1.toContentComponent(), $$1.toNarrationComponent(), $$4, $$2, true
         );
         this.addEntryToTop($$5);
         this.updateHeading($$1, $$2);
      }

      private void updateHeading(LoggedChatMessage.Player $$0, boolean $$1) {
         ChatSelectionScreen.ChatSelectionList.Entry $$2 = new ChatSelectionScreen.ChatSelectionList.MessageHeadingEntry(
            $$0.profile(), $$0.toHeadingComponent(), $$1
         );
         this.addEntryToTop($$2);
         ChatSelectionScreen.ChatSelectionList.Heading $$3 = new ChatSelectionScreen.ChatSelectionList.Heading($$0.profileId(), $$2);
         if (this.previousHeading != null && this.previousHeading.canCombine($$3)) {
            this.removeEntryFromTop(this.previousHeading.entry());
         }

         this.previousHeading = $$3;
      }

      @Override
      public void acceptDivider(Component $$0) {
         this.addEntryToTop(new ChatSelectionScreen.ChatSelectionList.PaddingEntry());
         this.addEntryToTop(new ChatSelectionScreen.ChatSelectionList.DividerEntry($$0));
         this.addEntryToTop(new ChatSelectionScreen.ChatSelectionList.PaddingEntry());
         this.previousHeading = null;
      }

      @Override
      public int getRowWidth() {
         return Math.min(350, this.width - 50);
      }

      public int getMaxVisibleEntries() {
         return Mth.positiveCeilDiv(this.height, 16);
      }

      protected void renderItem(GuiGraphics $$0, int $$1, int $$2, float $$3, ChatSelectionScreen.ChatSelectionList.Entry $$4) {
         if (this.shouldHighlightEntry($$4)) {
            boolean $$5 = this.getSelected() == $$4;
            int $$6 = this.isFocused() && $$5 ? -1 : -8355712;
            this.renderSelection($$0, $$4, $$6);
         }

         $$4.renderContent($$0, $$1, $$2, this.getHovered() == $$4, $$3);
      }

      private boolean shouldHighlightEntry(ChatSelectionScreen.ChatSelectionList.Entry $$0) {
         if ($$0.canSelect()) {
            boolean $$1 = this.getSelected() == $$0;
            boolean $$2 = this.getSelected() == null;
            boolean $$3 = this.getHovered() == $$0;
            return $$1 || $$2 && $$3 && $$0.canReport();
         } else {
            return false;
         }
      }

      @Nullable
      protected ChatSelectionScreen.ChatSelectionList.Entry nextEntry(ScreenDirection $$0) {
         return this.nextEntry($$0, ChatSelectionScreen.ChatSelectionList.Entry::canSelect);
      }

      public void setSelected(@Nullable ChatSelectionScreen.ChatSelectionList.Entry $$0) {
         super.setSelected($$0);
         ChatSelectionScreen.ChatSelectionList.Entry $$1 = this.nextEntry(ScreenDirection.UP);
         if ($$1 == null) {
            ChatSelectionScreen.this.onReachedScrollTop();
         }
      }

      @Override
      public boolean keyPressed(KeyEvent $$0) {
         ChatSelectionScreen.ChatSelectionList.Entry $$1 = this.getSelected();
         return $$1 != null && $$1.keyPressed($$0) ? true : super.keyPressed($$0);
      }

      public int getFooterTop() {
         return this.getBottom() + 9;
      }

      public class DividerEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         private final Component text;

         public DividerEntry(final Component param2) {
            this.text = $$1;
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            int $$5 = this.getContentYMiddle();
            int $$6 = this.getContentRight() - 8;
            int $$7 = ChatSelectionScreen.this.font.width(this.text);
            int $$8 = (this.getContentX() + $$6 - $$7) / 2;
            int $$9 = $$5 - 9 / 2;
            $$0.drawString(ChatSelectionScreen.this.font, this.text, $$8, $$9, -6250336);
         }

         @Override
         public Component getNarration() {
            return this.text;
         }
      }

      public abstract static class Entry extends ObjectSelectionList.Entry<ChatSelectionScreen.ChatSelectionList.Entry> {
         @Override
         public Component getNarration() {
            return CommonComponents.EMPTY;
         }

         public boolean isSelected() {
            return false;
         }

         public boolean canSelect() {
            return false;
         }

         public boolean canReport() {
            return this.canSelect();
         }

         @Override
         public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
            return this.canSelect();
         }
      }

      static record Heading(UUID sender, ChatSelectionScreen.ChatSelectionList.Entry entry) {
         public boolean canCombine(ChatSelectionScreen.ChatSelectionList.Heading $$0) {
            return $$0.sender.equals(this.sender);
         }
      }

      public class MessageEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         private static final int CHECKMARK_WIDTH = 9;
         private static final int CHECKMARK_HEIGHT = 8;
         private static final int INDENT_AMOUNT = 11;
         private static final int TAG_MARGIN_LEFT = 4;
         private final int chatId;
         private final FormattedText text;
         private final Component narration;
         @Nullable
         private final List<FormattedCharSequence> hoverText;
         @Nullable
         private final GuiMessageTag.Icon tagIcon;
         @Nullable
         private final List<FormattedCharSequence> tagHoverText;
         private final boolean canReport;
         private final boolean playerMessage;

         public MessageEntry(
            final int param2, final Component param3, final Component param4, @Nullable final GuiMessageTag param5, final boolean param6, final boolean param7
         ) {
            this.chatId = $$1;
            this.tagIcon = Optionull.map($$4, GuiMessageTag::icon);
            this.tagHoverText = $$4 != null && $$4.text() != null
               ? ChatSelectionScreen.this.font.split($$4.text(), ChatSelectionList.this.getRowWidth())
               : null;
            this.canReport = $$5;
            this.playerMessage = $$6;
            FormattedText $$7 = ChatSelectionScreen.this.font
               .substrByWidth($$2, this.getMaximumTextWidth() - ChatSelectionScreen.this.font.width(CommonComponents.ELLIPSIS));
            if ($$2 != $$7) {
               this.text = FormattedText.composite($$7, CommonComponents.ELLIPSIS);
               this.hoverText = ChatSelectionScreen.this.font.split($$2, ChatSelectionList.this.getRowWidth());
            } else {
               this.text = $$2;
               this.hoverText = null;
            }

            this.narration = $$3;
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            if (this.isSelected() && this.canReport) {
               this.renderSelectedCheckmark($$0, this.getContentY(), this.getContentX(), this.getContentHeight());
            }

            int $$5 = this.getContentX() + this.getTextIndent();
            int $$6 = this.getContentY() + 1 + (this.getContentHeight() - 9) / 2;
            $$0.drawString(ChatSelectionScreen.this.font, Language.getInstance().getVisualOrder(this.text), $$5, $$6, this.canReport ? -1 : -1593835521);
            if (this.hoverText != null && $$3) {
               $$0.setTooltipForNextFrame(this.hoverText, $$1, $$2);
            }

            int $$7 = ChatSelectionScreen.this.font.width(this.text);
            this.renderTag($$0, $$5 + $$7 + 4, this.getContentY(), this.getContentHeight(), $$1, $$2);
         }

         private void renderTag(GuiGraphics $$0, int $$1, int $$2, int $$3, int $$4, int $$5) {
            if (this.tagIcon != null) {
               int $$6 = $$2 + ($$3 - this.tagIcon.height) / 2;
               this.tagIcon.draw($$0, $$1, $$6);
               if (this.tagHoverText != null && $$4 >= $$1 && $$4 <= $$1 + this.tagIcon.width && $$5 >= $$6 && $$5 <= $$6 + this.tagIcon.height) {
                  $$0.setTooltipForNextFrame(this.tagHoverText, $$4, $$5);
               }
            }
         }

         private void renderSelectedCheckmark(GuiGraphics $$0, int $$1, int $$2, int $$3) {
            int $$5 = $$1 + ($$3 - 8) / 2;
            $$0.blitSprite(RenderPipelines.GUI_TEXTURED, ChatSelectionScreen.CHECKMARK_SPRITE, $$2, $$5, 9, 8);
         }

         private int getMaximumTextWidth() {
            int $$0 = this.tagIcon != null ? this.tagIcon.width + 4 : 0;
            return ChatSelectionList.this.getRowWidth() - this.getTextIndent() - 4 - $$0;
         }

         private int getTextIndent() {
            return this.playerMessage ? 11 : 0;
         }

         @Override
         public Component getNarration() {
            return (Component)(this.isSelected() ? Component.translatable("narrator.select", this.narration) : this.narration);
         }

         @Override
         public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
            ChatSelectionList.this.setSelected(null);
            return this.toggleReport();
         }

         @Override
         public boolean keyPressed(KeyEvent $$0) {
            return $$0.isSelection() ? this.toggleReport() : false;
         }

         @Override
         public boolean isSelected() {
            return ChatSelectionScreen.this.report.isReported(this.chatId);
         }

         @Override
         public boolean canSelect() {
            return true;
         }

         @Override
         public boolean canReport() {
            return this.canReport;
         }

         private boolean toggleReport() {
            if (this.canReport) {
               ChatSelectionScreen.this.report.toggleReported(this.chatId);
               ChatSelectionScreen.this.updateConfirmSelectedButton();
               return true;
            } else {
               return false;
            }
         }
      }

      public class MessageHeadingEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         private static final int FACE_SIZE = 12;
         private static final int PADDING = 4;
         private final Component heading;
         private final Supplier<PlayerSkin> skin;
         private final boolean canReport;

         public MessageHeadingEntry(final GameProfile param2, final Component param3, final boolean param4) {
            this.heading = $$2;
            this.canReport = $$3;
            this.skin = ChatSelectionList.this.minecraft.getSkinManager().createLookup($$1, true);
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            int $$5 = this.getContentX() - 12 + 4;
            int $$6 = this.getContentY() + (this.getContentHeight() - 12) / 2;
            PlayerFaceRenderer.draw($$0, (PlayerSkin)this.skin.get(), $$5, $$6, 12);
            int $$7 = this.getContentY() + 1 + (this.getContentHeight() - 9) / 2;
            $$0.drawString(ChatSelectionScreen.this.font, this.heading, $$5 + 12 + 4, $$7, this.canReport ? -1 : -1593835521);
         }
      }

      public static class PaddingEntry extends ChatSelectionScreen.ChatSelectionList.Entry {
         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
         }
      }
   }
}
