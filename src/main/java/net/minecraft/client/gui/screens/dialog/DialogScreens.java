package net.minecraft.client.gui.screens.dialog;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.dialog.ConfirmationDialog;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.DialogListDialog;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.NoticeDialog;
import net.minecraft.server.dialog.ServerLinksDialog;

public class DialogScreens {
   private static final Map<MapCodec<? extends Dialog>, DialogScreens.Factory<?>> FACTORIES = new HashMap();

   private static <T extends Dialog> void register(MapCodec<T> $$0, DialogScreens.Factory<? super T> $$1) {
      FACTORIES.put($$0, $$1);
   }

   @Nullable
   public static <T extends Dialog> DialogScreen<T> createFromData(T $$0, @Nullable Screen $$1, DialogConnectionAccess $$2) {
      DialogScreens.Factory<T> $$3 = (DialogScreens.Factory)FACTORIES.get($$0.codec());
      return $$3 != null ? $$3.create($$1, $$0, $$2) : null;
   }

   public static void bootstrap() {
      register(ConfirmationDialog.MAP_CODEC, SimpleDialogScreen::new);
      register(NoticeDialog.MAP_CODEC, SimpleDialogScreen::new);
      register(DialogListDialog.MAP_CODEC, DialogListDialogScreen::new);
      register(MultiActionDialog.MAP_CODEC, MultiButtonDialogScreen::new);
      register(ServerLinksDialog.MAP_CODEC, ServerLinksDialogScreen::new);
   }

   @FunctionalInterface
   public interface Factory<T extends Dialog> {
      DialogScreen<T> create(@Nullable Screen var1, T var2, DialogConnectionAccess var3);
   }
}
