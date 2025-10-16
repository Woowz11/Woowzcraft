package net.minecraft.client.gui.screens.options;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ChatOptionsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.chat.title");

   private static OptionInstance<?>[] options(Options $$0) {
      return new OptionInstance[]{
         $$0.chatVisibility(),
         $$0.chatColors(),
         $$0.chatLinks(),
         $$0.chatLinksPrompt(),
         $$0.chatOpacity(),
         $$0.textBackgroundOpacity(),
         $$0.chatScale(),
         $$0.chatLineSpacing(),
         $$0.chatDelay(),
         $$0.chatWidth(),
         $$0.chatHeightFocused(),
         $$0.chatHeightUnfocused(),
         $$0.narrator(),
         $$0.autoSuggestions(),
         $$0.hideMatchedNames(),
         $$0.reducedDebugInfo(),
         $$0.onlyShowSecureChat(),
         $$0.saveChatDrafts()
      };
   }

   public ChatOptionsScreen(Screen $$0, Options $$1) {
      super($$0, $$1, TITLE);
   }

   @Override
   protected void addOptions() {
      this.list.addSmall(options(this.options));
   }
}
