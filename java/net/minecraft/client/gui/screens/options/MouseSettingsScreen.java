package net.minecraft.client.gui.screens.options;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.stream.Stream;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MouseSettingsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.mouse_settings.title");

   private static OptionInstance<?>[] options(Options $$0) {
      return new OptionInstance[]{
         $$0.sensitivity(),
         $$0.touchscreen(),
         $$0.mouseWheelSensitivity(),
         $$0.discreteMouseScroll(),
         $$0.invertMouseX(),
         $$0.invertMouseY(),
         $$0.allowCursorChanges()
      };
   }

   public MouseSettingsScreen(Screen $$0, Options $$1) {
      super($$0, $$1, TITLE);
   }

   @Override
   protected void addOptions() {
      if (InputConstants.isRawMouseInputSupported()) {
         this.list
            .addSmall(
               (OptionInstance<?>[])Stream.concat(Arrays.stream(options(this.options)), Stream.of(this.options.rawMouseInput()))
                  .toArray($$0 -> new OptionInstance[$$0])
            );
      } else {
         this.list.addSmall(options(this.options));
      }
   }
}
