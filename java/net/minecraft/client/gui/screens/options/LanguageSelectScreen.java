package net.minecraft.client.gui.screens.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class LanguageSelectScreen extends OptionsSubScreen {
   private static final Component WARNING_LABEL = Component.translatable("options.languageAccuracyWarning").withColor(-4539718);
   private static final int FOOTER_HEIGHT = 53;
   private LanguageSelectScreen.LanguageSelectionList languageSelectionList;
   final LanguageManager languageManager;

   public LanguageSelectScreen(Screen $$0, Options $$1, LanguageManager $$2) {
      super($$0, $$1, Component.translatable("options.language.title"));
      this.languageManager = $$2;
      this.layout.setFooterHeight(53);
   }

   @Override
   protected void addContents() {
      this.languageSelectionList = this.layout.addToContents(new LanguageSelectScreen.LanguageSelectionList(this.minecraft));
   }

   @Override
   protected void addOptions() {
   }

   @Override
   protected void addFooter() {
      LinearLayout $$0 = this.layout.addToFooter(LinearLayout.vertical()).spacing(8);
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(WARNING_LABEL, this.font));
      LinearLayout $$1 = $$0.addChild(LinearLayout.horizontal().spacing(8));
      $$1.addChild(Button.builder(Component.translatable("options.font"), $$0x -> this.minecraft.setScreen(new FontOptionsScreen(this, this.options))).build());
      $$1.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.onDone()).build());
   }

   @Override
   protected void repositionElements() {
      super.repositionElements();
      this.languageSelectionList.updateSize(this.width, this.layout);
   }

   void onDone() {
      LanguageSelectScreen.LanguageSelectionList.Entry $$0 = this.languageSelectionList.getSelected();
      if ($$0 != null && !$$0.code.equals(this.languageManager.getSelected())) {
         this.languageManager.setSelected($$0.code);
         this.options.languageCode = $$0.code;
         this.minecraft.reloadResourcePacks();
      }

      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   protected boolean panoramaShouldSpin() {
      return !(this.lastScreen instanceof AccessibilityOnboardingScreen);
   }

   class LanguageSelectionList extends ObjectSelectionList<LanguageSelectScreen.LanguageSelectionList.Entry> {
      public LanguageSelectionList(final Minecraft param2) {
         super($$0, LanguageSelectScreen.this.width, LanguageSelectScreen.this.height - 33 - 53, 33, 18);
         String $$1 = LanguageSelectScreen.this.languageManager.getSelected();
         LanguageSelectScreen.this.languageManager.getLanguages().forEach(($$1x, $$2) -> {
            LanguageSelectScreen.LanguageSelectionList.Entry $$3 = new LanguageSelectScreen.LanguageSelectionList.Entry($$1x, $$2);
            this.addEntry($$3);
            if ($$1.equals($$1x)) {
               this.setSelected($$3);
            }
         });
         if (this.getSelected() != null) {
            this.centerScrollOn(this.getSelected());
         }
      }

      @Override
      public int getRowWidth() {
         return super.getRowWidth() + 50;
      }

      public class Entry extends ObjectSelectionList.Entry<LanguageSelectScreen.LanguageSelectionList.Entry> {
         final String code;
         private final Component language;

         public Entry(final String param2, final LanguageInfo param3) {
            this.code = $$1;
            this.language = $$2.toComponent();
         }

         @Override
         public void renderContent(GuiGraphics $$0, int $$1, int $$2, boolean $$3, float $$4) {
            $$0.drawCenteredString(LanguageSelectScreen.this.font, this.language, LanguageSelectionList.this.width / 2, this.getContentYMiddle() - 9 / 2, -1);
         }

         @Override
         public boolean keyPressed(KeyEvent $$0) {
            if ($$0.isSelection()) {
               this.select();
               LanguageSelectScreen.this.onDone();
               return true;
            } else {
               return super.keyPressed($$0);
            }
         }

         @Override
         public boolean mouseClicked(MouseButtonEvent $$0, boolean $$1) {
            this.select();
            if ($$1) {
               LanguageSelectScreen.this.onDone();
            }

            return super.mouseClicked($$0, $$1);
         }

         private void select() {
            LanguageSelectionList.this.setSelected(this);
         }

         @Override
         public Component getNarration() {
            return Component.translatable("narrator.select", this.language);
         }
      }
   }
}
