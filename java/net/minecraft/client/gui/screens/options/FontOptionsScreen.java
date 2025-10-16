package net.minecraft.client.gui.screens.options;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FontOptionsScreen extends OptionsSubScreen {
   private static OptionInstance<?>[] options(Options $$0) {
      return new OptionInstance[]{$$0.forceUnicodeFont(), $$0.japaneseGlyphVariants()};
   }

   public FontOptionsScreen(Screen $$0, Options $$1) {
      super($$0, $$1, Component.translatable("options.font.title"));
   }

   @Override
   protected void addOptions() {
      this.list.addSmall(options(this.options));
   }
}
