package net.minecraft.client.gui.screens.options;

import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;

public class OnlineOptionsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.online.title");
   @Nullable
   private OptionInstance<Unit> difficultyDisplay;

   public OnlineOptionsScreen(Screen $$0, Options $$1) {
      super($$0, $$1, TITLE);
   }

   @Override
   protected void init() {
      super.init();
      if (this.difficultyDisplay != null) {
         AbstractWidget $$0 = this.list.findOption(this.difficultyDisplay);
         if ($$0 != null) {
            $$0.active = false;
         }
      }
   }

   private OptionInstance<?>[] options(Options $$0, Minecraft $$1) {
      List<OptionInstance<?>> $$2 = new ArrayList();
      $$2.add($$0.realmsNotifications());
      $$2.add($$0.allowServerListing());
      OptionInstance<Unit> $$3 = Optionull.map(
         $$1.level,
         $$0x -> {
            Difficulty $$1xx = $$0x.getDifficulty();
            return new OptionInstance(
               "options.difficulty.online",
               OptionInstance.noTooltip(),
               ($$1xx, $$2x) -> $$1x.getDisplayName(),
               new OptionInstance.Enum(List.of(Unit.INSTANCE), Codec.EMPTY.codec()),
               Unit.INSTANCE,
               $$0xx -> {
               }
            );
         }
      );
      if ($$3 != null) {
         this.difficultyDisplay = $$3;
         $$2.add($$3);
      }

      return (OptionInstance<?>[])$$2.toArray(new OptionInstance[0]);
   }

   @Override
   protected void addOptions() {
      this.list.addSmall(this.options(this.options, this.minecraft));
   }
}
