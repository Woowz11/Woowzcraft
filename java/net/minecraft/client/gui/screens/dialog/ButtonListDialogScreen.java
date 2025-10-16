package net.minecraft.client.gui.screens.dialog;

import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.ButtonListDialog;

public abstract class ButtonListDialogScreen<T extends ButtonListDialog> extends DialogScreen<T> {
   public static final int FOOTER_MARGIN = 5;

   public ButtonListDialogScreen(@Nullable Screen $$0, T $$1, DialogConnectionAccess $$2) {
      super($$0, $$1, $$2);
   }

   protected void populateBodyElements(LinearLayout $$0, DialogControlSet $$1, T $$2, DialogConnectionAccess $$3) {
      super.populateBodyElements($$0, $$1, $$2, $$3);
      List<Button> $$4 = this.createListActions($$2, $$3).map($$1x -> $$1.createActionButton($$1x).build()).toList();
      $$0.addChild(packControlsIntoColumns($$4, $$2.columns()));
   }

   protected abstract Stream<ActionButton> createListActions(T var1, DialogConnectionAccess var2);

   protected void updateHeaderAndFooter(HeaderAndFooterLayout $$0, DialogControlSet $$1, T $$2, DialogConnectionAccess $$3) {
      super.updateHeaderAndFooter($$0, $$1, $$2, $$3);
      $$2.exitAction().ifPresentOrElse($$2x -> $$0.addToFooter($$1.createActionButton($$2x).build()), () -> $$0.setFooterHeight(5));
   }
}
