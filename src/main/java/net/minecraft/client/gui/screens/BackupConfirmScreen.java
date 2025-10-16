package net.minecraft.client.gui.screens;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class BackupConfirmScreen extends Screen {
   private static final Component SKIP_AND_JOIN = Component.translatable("selectWorld.backupJoinSkipButton");
   public static final Component BACKUP_AND_JOIN = Component.translatable("selectWorld.backupJoinConfirmButton");
   private final Runnable onCancel;
   protected final BackupConfirmScreen.Listener onProceed;
   private final Component description;
   private final boolean promptForCacheErase;
   private MultiLineLabel message = MultiLineLabel.EMPTY;
   final Component confirmation;
   protected int id;
   private Checkbox eraseCache;

   public BackupConfirmScreen(Runnable $$0, BackupConfirmScreen.Listener $$1, Component $$2, Component $$3, boolean $$4) {
      this($$0, $$1, $$2, $$3, BACKUP_AND_JOIN, $$4);
   }

   public BackupConfirmScreen(Runnable $$0, BackupConfirmScreen.Listener $$1, Component $$2, Component $$3, Component $$4, boolean $$5) {
      super($$2);
      this.onCancel = $$0;
      this.onProceed = $$1;
      this.description = $$3;
      this.promptForCacheErase = $$5;
      this.confirmation = $$4;
   }

   @Override
   protected void init() {
      super.init();
      this.message = MultiLineLabel.create(this.font, this.description, this.width - 50);
      int $$0 = (this.message.getLineCount() + 1) * 9;
      this.eraseCache = Checkbox.builder(Component.translatable("selectWorld.backupEraseCache"), this.font).pos(this.width / 2 - 155 + 80, 76 + $$0).build();
      if (this.promptForCacheErase) {
         this.addRenderableWidget(this.eraseCache);
      }

      this.addRenderableWidget(
         Button.builder(this.confirmation, $$0x -> this.onProceed.proceed(true, this.eraseCache.selected()))
            .bounds(this.width / 2 - 155, 100 + $$0, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(SKIP_AND_JOIN, $$0x -> this.onProceed.proceed(false, this.eraseCache.selected()))
            .bounds(this.width / 2 - 155 + 160, 100 + $$0, 150, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, $$0x -> this.onCancel.run()).bounds(this.width / 2 - 155 + 80, 124 + $$0, 150, 20).build()
      );
   }

   @Override
   public void render(GuiGraphics $$0, int $$1, int $$2, float $$3) {
      super.render($$0, $$1, $$2, $$3);
      $$0.drawCenteredString(this.font, this.title, this.width / 2, 50, -1);
      this.message.render($$0, MultiLineLabel.Align.CENTER, this.width / 2, 70, 9, true, -1);
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean keyPressed(KeyEvent $$0) {
      if ($$0.key() == 256) {
         this.onCancel.run();
         return true;
      } else {
         return super.keyPressed($$0);
      }
   }

   public interface Listener {
      void proceed(boolean var1, boolean var2);
   }
}
