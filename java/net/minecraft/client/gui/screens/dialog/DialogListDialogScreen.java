package net.minecraft.client.gui.screens.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.server.dialog.action.StaticAction;

public class DialogListDialogScreen extends ButtonListDialogScreen<DialogListDialog> {
   public DialogListDialogScreen(@Nullable Screen $$0, DialogListDialog $$1, DialogConnectionAccess $$2) {
      super($$0, $$1, $$2);
   }

   protected Stream<ActionButton> createListActions(DialogListDialog $$0, DialogConnectionAccess $$1) {
      return $$0.dialogs().stream().map($$1x -> createDialogClickAction($$0, $$1x));
   }

   private static ActionButton createDialogClickAction(DialogListDialog $$0, Holder<Dialog> $$1) {
      return new ActionButton(
         new CommonButtonData($$1.value().common().computeExternalTitle(), $$0.buttonWidth()), Optional.of(new StaticAction(new ClickEvent.ShowDialog($$1)))
      );
   }
}
