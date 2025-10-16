package net.minecraft.client.gui.screens.multiplayer;

import javax.annotation.Nullable;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class WarningScreen extends Screen {
   private static final int MESSAGE_PADDING = 100;
   private final Component message;
   @Nullable
   private final Component check;
   private final Component narration;
   @Nullable
   protected Checkbox stopShowing;
   @Nullable
   private FittingMultiLineTextWidget messageWidget;
   private final FrameLayout layout;

   protected WarningScreen(Component $$0, Component $$1, Component $$2) {
      this($$0, $$1, null, $$2);
   }

   protected WarningScreen(Component $$0, Component $$1, @Nullable Component $$2, Component $$3) {
      super($$0);
      this.message = $$1;
      this.check = $$2;
      this.narration = $$3;
      this.layout = new FrameLayout(0, 0, this.width, this.height);
   }

   protected abstract Layout addFooterButtons();

   @Override
   protected void init() {
      LinearLayout $$0 = this.layout.addChild(LinearLayout.vertical().spacing(8));
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.getTitle(), this.font));
      this.messageWidget = $$0.addChild(
         new FittingMultiLineTextWidget(0, 0, this.width - 100, this.height - 100, this.message, this.font), $$0x -> $$0x.padding(12)
      );
      LinearLayout $$1 = $$0.addChild(LinearLayout.vertical().spacing(8));
      $$1.defaultCellSetting().alignHorizontallyCenter();
      if (this.check != null) {
         this.stopShowing = $$1.addChild(Checkbox.builder(this.check, this.font).build());
      }

      $$1.addChild(this.addFooterButtons());
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      if (this.messageWidget != null) {
         this.messageWidget.setWidth(this.width - 100);
         this.messageWidget.setHeight(this.height - 100);
         this.messageWidget.minimizeHeight();
      }

      this.layout.arrangeElements();
      FrameLayout.centerInRectangle(this.layout, this.getRectangle());
   }

   @Override
   public Component getNarrationMessage() {
      return this.narration;
   }
}
