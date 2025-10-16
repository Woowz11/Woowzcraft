package net.minecraft.client.gui.screens.dialog.body;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Style;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.ItemBody;
import net.minecraft.server.dialog.body.PlainMessage;
import org.slf4j.Logger;

public class DialogBodyHandlers {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<MapCodec<? extends DialogBody>, DialogBodyHandler<?>> HANDLERS = new HashMap();

   private static <B extends DialogBody> void register(MapCodec<B> $$0, DialogBodyHandler<? super B> $$1) {
      HANDLERS.put($$0, $$1);
   }

   @Nullable
   private static <B extends DialogBody> DialogBodyHandler<B> getHandler(B $$0) {
      return (DialogBodyHandler<B>)HANDLERS.get($$0.mapCodec());
   }

   @Nullable
   public static <B extends DialogBody> LayoutElement createBodyElement(DialogScreen<?> $$0, B $$1) {
      DialogBodyHandler<B> $$2 = getHandler($$1);
      if ($$2 == null) {
         LOGGER.warn("Unrecognized dialog body {}", $$1);
         return null;
      } else {
         return $$2.createControls($$0, $$1);
      }
   }

   public static void bootstrap() {
      register(PlainMessage.MAP_CODEC, new DialogBodyHandlers.PlainMessageHandler());
      register(ItemBody.MAP_CODEC, new DialogBodyHandlers.ItemHandler());
   }

   static void runActionOnParent(DialogScreen<?> $$0, @Nullable Style $$1) {
      if ($$1 != null) {
         ClickEvent $$2 = $$1.getClickEvent();
         if ($$2 != null) {
            $$0.runAction(Optional.of($$2));
         }
      }
   }

   static class ItemHandler implements DialogBodyHandler<ItemBody> {
      public LayoutElement createControls(DialogScreen<?> $$0, ItemBody $$1) {
         if ($$1.description().isPresent()) {
            PlainMessage $$2 = (PlainMessage)$$1.description().get();
            LinearLayout $$3 = LinearLayout.horizontal().spacing(2);
            $$3.defaultCellSetting().alignVerticallyMiddle();
            ItemDisplayWidget $$4 = new ItemDisplayWidget(
               Minecraft.getInstance(), 0, 0, $$1.width(), $$1.height(), CommonComponents.EMPTY, $$1.item(), $$1.showDecorations(), $$1.showTooltip()
            );
            $$3.addChild($$4);
            $$3.addChild(
               new FocusableTextWidget($$2.width(), $$2.contents(), $$0.getFont(), false, FocusableTextWidget.BackgroundFill.NEVER, 4)
                  .configureStyleHandling(true, $$1x -> DialogBodyHandlers.runActionOnParent($$0, $$1x))
            );
            return $$3;
         } else {
            return new ItemDisplayWidget(
               Minecraft.getInstance(), 0, 0, $$1.width(), $$1.height(), $$1.item().getHoverName(), $$1.item(), $$1.showDecorations(), $$1.showTooltip()
            );
         }
      }
   }

   static class PlainMessageHandler implements DialogBodyHandler<PlainMessage> {
      public LayoutElement createControls(DialogScreen<?> $$0, PlainMessage $$1) {
         return new FocusableTextWidget($$1.width(), $$1.contents(), $$0.getFont(), false, FocusableTextWidget.BackgroundFill.NEVER, 4)
            .configureStyleHandling(true, $$1x -> DialogBodyHandlers.runActionOnParent($$0, $$1x))
            .setCentered(true);
      }
   }
}
