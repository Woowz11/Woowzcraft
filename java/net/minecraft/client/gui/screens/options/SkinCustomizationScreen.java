package net.minecraft.client.gui.screens.options;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerModelPart;

public class SkinCustomizationScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.skinCustomisation.title");

   public SkinCustomizationScreen(Screen $$0, Options $$1) {
      super($$0, $$1, TITLE);
   }

   @Override
   protected void addOptions() {
      List<AbstractWidget> $$0 = new ArrayList();

      for(PlayerModelPart $$1 : PlayerModelPart.values()) {
         $$0.add(CycleButton.onOffBuilder(this.options.isModelPartEnabled($$1)).create($$1.getName(), ($$1x, $$2) -> this.options.setModelPart($$1, $$2)));
      }

      $$0.add(this.options.mainHand().createButton(this.options));
      this.list.addSmall($$0);
   }
}
