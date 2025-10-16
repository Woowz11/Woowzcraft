package net.minecraft.client.gui.screens.inventory;

import java.lang.runtime.SwitchBootstraps;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;

public class BookViewScreen extends Screen {
   public static final int PAGE_INDICATOR_TEXT_Y_OFFSET = 16;
   public static final int PAGE_TEXT_X_OFFSET = 36;
   public static final int PAGE_TEXT_Y_OFFSET = 30;
   private static final int BACKGROUND_TEXTURE_WIDTH = 256;
   private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   private static final Component TITLE = Component.translatable("book.view.title");
   public static final BookViewScreen.BookAccess EMPTY_ACCESS = new BookViewScreen.BookAccess(List.of());
   public static final ResourceLocation BOOK_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/book.png");
   protected static final int TEXT_WIDTH = 114;
   protected static final int TEXT_HEIGHT = 128;
   protected static final int IMAGE_WIDTH = 192;
   protected static final int IMAGE_HEIGHT = 192;
   private BookViewScreen.BookAccess bookAccess;
   private int currentPage;
   private List<FormattedCharSequence> cachedPageComponents = Collections.emptyList();
   private int cachedPage = -1;
   private Component pageMsg = CommonComponents.EMPTY;
   private PageButton forwardButton;
   private PageButton backButton;
   private final boolean playTurnSound;

   public BookViewScreen(BookViewScreen.BookAccess $$0) {
      this($$0, true);
   }

   public BookViewScreen() {
      this(EMPTY_ACCESS, false);
   }

   private BookViewScreen(BookViewScreen.BookAccess $$0, boolean $$1) {
      super(TITLE);
      this.bookAccess = $$0;
      this.playTurnSound = $$1;
   }

   public void setBookAccess(BookViewScreen.BookAccess $$0) {
      this.bookAccess = $$0;
      this.currentPage = Mth.clamp(this.currentPage, 0, $$0.getPageCount());
      this.updateButtonVisibility();
      this.cachedPage = -1;
   }

   public boolean setPage(int $$0) {
      int $$1 = Mth.clamp($$0, 0, this.bookAccess.getPageCount() - 1);
      if ($$1 != this.currentPage) {
         this.currentPage = $$1;
         this.updateButtonVisibility();
         this.cachedPage = -1;
         return true;
      } else {
         return false;
      }
   }

   protected boolean forcePage(int $$0) {
      return this.setPage($$0);
   }

   @Override
   protected void init() {
      this.createMenuControls();
      this.createPageControlButtons();
   }

   @Override
   public Component getNarrationMessage() {
      return CommonComponents.joinLines(super.getNarrationMessage(), this.getPageNumberMessage(), this.bookAccess.getPage(this.currentPage));
   }

   private Component getPageNumberMessage() {
      return Component.translatable("book.pageIndicator", this.currentPage + 1, Math.max(this.getNumPages(), 1));
   }

   protected void createMenuControls() {
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, $$0 -> this.onClose()).bounds(this.width / 2 - 100, 196, 200, 20).build());
   }

   protected void createPageControlButtons() {
      int $$0 = (this.width - 192) / 2;
      int $$1 = 2;
      this.forwardButton = this.addRenderableWidget(new PageButton($$0 + 116, 159, true, $$0x -> this.pageForward(), this.playTurnSound));
      this.backButton = this.addRenderableWidget(new PageButton($$0 + 43, 159, false, $$0x -> this.pageBack(), this.playTurnSound));
      this.updateButtonVisibility();
   }

   private int getNumPages() {
      return this.bookAccess.getPageCount();
   }

   protected void pageBack() {
      if (this.currentPage > 0) {
         --this.currentPage;
      }

      this.updateButtonVisibility();
   }

   protected void pageForward() {
      if (this.currentPage < this.getNumPages() - 1) {
         ++this.currentPage;
      }

      this.updateButtonVisibility();
   }

   private void updateButtonVisibility() {
      this.forwardButton.visible = this.currentPage < this.getNumPages() - 1;
      this.backButton.visible = this.currentPage > 0;
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if (super.keyPressed($$0)) {
         return true;
      } else {
         switch($$0.key()) {
            case 266:
               this.backButton.onPress($$0);
               return true;
            case 267:
               this.forwardButton.onPress($$0);
               return true;
            default:
               return false;
         }
      }
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      int $$4 = (this.width - 192) / 2;
      int $$5 = 2;
      if (this.cachedPage != this.currentPage) {
         FormattedText $$6 = this.bookAccess.getPage(this.currentPage);
         this.cachedPageComponents = this.font.split($$6, 114);
         this.pageMsg = this.getPageNumberMessage();
      }

      this.cachedPage = this.currentPage;
      int $$7 = this.font.width(this.pageMsg);
      $$0.drawString(this.font, this.pageMsg, $$4 - $$7 + 192 - 44, 18, -16777216, false);
      int $$8 = Math.min(128 / 9, this.cachedPageComponents.size());

      for(int $$9 = 0; $$9 < $$8; ++$$9) {
         FormattedCharSequence $$10 = (FormattedCharSequence)this.cachedPageComponents.get($$9);
         $$0.drawString(this.font, $$10, $$4 + 36, 32 + $$9 * 9, -16777216, false);
      }

      Style $$11 = this.getClickedComponentStyleAt((double)$$1, (double)$$2);
      if ($$11 != null) {
         $$0.renderComponentHoverEffect(this.font, $$11, $$1, $$2);
      }
   }

   @Override
   public void renderBackground(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.renderBackground($$0, $$1, $$2, $$3);
      $$0.blit(RenderPipelines.GUI_TEXTURED, BOOK_LOCATION, (this.width - 192) / 2, 2, 0.0F, 0.0F, 192, 192, 256, 256);
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
      if ($$0.button() == 0) {
         Style $$2 = this.getClickedComponentStyleAt($$0.x(), $$0.y());
         if ($$2 != null && this.handleComponentClicked($$2)) {
            return true;
         }
      }

      return super.mouseClicked($$0, $$1);
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   @Override
   protected void handleClickEvent(Minecraft $$0, ClickEvent $$1) {
      LocalPlayer $$2 = (LocalPlayer)Objects.requireNonNull($$0.player, "Player not available");
      Objects.requireNonNull($$1);
      byte var5 = 0;
      Throwable var14;
      switch(SwitchBootstraps.typeSwitch<"typeSwitch",ClickEvent.ChangePage,ClickEvent.RunCommand>($$1, var5)) {
         case 0:
            ClickEvent.ChangePage var6 = (ClickEvent.ChangePage)$$1;
            ClickEvent.ChangePage var16 = var6;

            try {
               var17 = var16.page();
            } catch (Throwable var12) {
               var14 = var12;
               boolean var18 = false;
               break;
            }

            int var13 = var17;
            this.forcePage(var13 - 1);
            return;
         case 1:
            ClickEvent.RunCommand var8 = (ClickEvent.RunCommand)$$1;
            ClickEvent.RunCommand var10000 = var8;

            try {
               var15 = var10000.command();
            } catch (Throwable var11) {
               var14 = var11;
               boolean var10001 = false;
               break;
            }

            String var10 = var15;
            this.closeContainerOnServer();
            clickCommandAction($$2, var10, null);
            return;
         default:
            defaultHandleGameClickEvent($$1, $$0, this);
            return;
      }

      Throwable var4 = var14;
      throw new MatchException(var4.toString(), var4);
   }

   protected void closeContainerOnServer() {
   }

   @Override
   public boolean isInGameUi() {
      return true;
   }

   @Nullable
   public Style getClickedComponentStyleAt(double $$0, double $$1) {
      if (this.cachedPageComponents.isEmpty()) {
         return null;
      } else {
         int $$2 = Mth.floor($$0 - (double)((this.width - 192) / 2) - 36.0);
         int $$3 = Mth.floor($$1 - 2.0 - 30.0);
         if ($$2 >= 0 && $$3 >= 0) {
            int $$4 = Math.min(128 / 9, this.cachedPageComponents.size());
            if ($$2 <= 114 && $$3 < 9 * $$4 + $$4) {
               int $$5 = $$3 / 9;
               if ($$5 >= 0 && $$5 < this.cachedPageComponents.size()) {
                  FormattedCharSequence $$6 = (FormattedCharSequence)this.cachedPageComponents.get($$5);
                  return this.minecraft.font.getSplitter().componentStyleAtWidth($$6, $$2);
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public static record BookAccess(List<Component> pages) {
      public int getPageCount() {
         return this.pages.size();
      }

      public Component getPage(int $$0) {
         return $$0 >= 0 && $$0 < this.getPageCount() ? (Component)this.pages.get($$0) : CommonComponents.EMPTY;
      }

      @Nullable
      public static BookViewScreen.BookAccess fromItem(ItemStack $$0) {
         boolean $$1 = Minecraft.getInstance().isTextFilteringEnabled();
         WrittenBookContent $$2 = $$0.get(DataComponents.WRITTEN_BOOK_CONTENT);
         if ($$2 != null) {
            return new BookViewScreen.BookAccess($$2.getPages($$1));
         } else {
            WritableBookContent $$3 = $$0.get(DataComponents.WRITABLE_BOOK_CONTENT);
            return $$3 != null ? new BookViewScreen.BookAccess($$3.getPages($$1).map(Component::literal).toList()) : null;
         }
      }
   }
}
