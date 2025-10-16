package net.minecraft.client.gui.screens.dialog;

import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.server.ServerLinks;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.CommonButtonData;
import net.minecraft.server.dialog.ServerLinksDialog;
import net.minecraft.server.dialog.action.StaticAction;

public class ServerLinksDialogScreen extends ButtonListDialogScreen<ServerLinksDialog> {
   public ServerLinksDialogScreen(@Nullable Screen $$0, ServerLinksDialog $$1, DialogConnectionAccess $$2) {
      super($$0, $$1, $$2);
   }

   protected Stream<ActionButton> createListActions(ServerLinksDialog $$0, DialogConnectionAccess $$1) {
      return $$1.serverLinks().entries().stream().map($$1x -> createDialogClickAction($$0, $$1x));
   }

   private static ActionButton createDialogClickAction(ServerLinksDialog $$0, ServerLinks.Entry $$1) {
      return new ActionButton(new CommonButtonData($$1.displayName(), $$0.buttonWidth()), Optional.of(new StaticAction(new ClickEvent.OpenUrl($$1.link()))));
   }
}
