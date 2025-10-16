package com.mojang.realmsclient.client.worldupload;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsSetting;
import com.mojang.realmsclient.dto.RealmsSlot;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.configuration.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletionException;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.RegistryLayer;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.slf4j.Logger;

public class RealmsCreateWorldFlow {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static void createWorld(Minecraft $$0, Screen $$1, Screen $$2, int $$3, RealmsServer $$4, @Nullable RealmCreationTask $$5) {
      CreateWorldScreen.openFresh(
         $$0,
         () -> $$0.setScreen($$1),
         ($$6, $$7, $$8, $$9) -> {
            Path $$10;
            try {
               $$10 = createTemporaryWorldFolder($$7, $$8, $$9);
            } catch (IOException var14) {
               LOGGER.warn("Failed to create temporary world folder.");
               $$0.setScreen(new RealmsGenericErrorScreen(Component.translatable("mco.create.world.failed"), $$2));
               return true;
            }
   
            RealmsWorldOptions $$13 = RealmsWorldOptions.createFromSettings($$8.getLevelSettings(), SharedConstants.getCurrentVersion().name());
            RealmsSlot $$14 = new RealmsSlot($$3, $$13, List.of(RealmsSetting.hardcoreSetting($$8.getLevelSettings().hardcore())));
            RealmsWorldUpload $$15 = new RealmsWorldUpload($$10, $$14, $$0.getUser(), $$4.id, RealmsWorldUploadStatusTracker.noOp());
            $$0.setScreenAndShow(
               new AlertScreen($$15::cancel, Component.translatable("mco.create.world.reset.title"), Component.empty(), CommonComponents.GUI_CANCEL, false)
            );
            if ($$5 != null) {
               $$5.run();
            }
   
            $$15.packAndUpload().handleAsync(($$5xx, $$6x) -> {
               if ($$6x != null) {
                  if ($$6x instanceof CompletionException $$7xx) {
                     $$6x = $$7xx.getCause();
                  }
   
                  if ($$6x instanceof RealmsUploadCanceledException) {
                     $$0.setScreenAndShow($$2);
                  } else {
                     if ($$6x instanceof RealmsUploadFailedException $$8xx) {
                        LOGGER.warn("Failed to create realms world {}", $$8xx.getStatusMessage());
                     } else {
                        LOGGER.warn("Failed to create realms world {}", $$6x.getMessage());
                     }
   
                     $$0.setScreenAndShow(new RealmsGenericErrorScreen(Component.translatable("mco.create.world.failed"), $$2));
                  }
               } else {
                  if ($$1 instanceof RealmsConfigureWorldScreen $$9xx) {
                     $$9xx.fetchServerData($$4.id);
                  }
   
                  if ($$5 != null) {
                     RealmsMainScreen.play($$4, $$1, true);
                  } else {
                     $$0.setScreenAndShow($$1);
                  }
   
                  RealmsMainScreen.refreshServerList();
               }
   
               return null;
            }, $$0);
            return true;
         }
      );
   }

   private static Path createTemporaryWorldFolder(LayeredRegistryAccess<RegistryLayer> $$0, PrimaryLevelData $$1, @Nullable Path $$2) throws IOException {
      Path $$3 = Files.createTempDirectory("minecraft_realms_world_upload");
      if ($$2 != null) {
         Files.move($$2, $$3.resolve("datapacks"));
      }

      CompoundTag $$4 = $$1.createTag($$0.compositeAccess(), null);
      CompoundTag $$5 = new CompoundTag();
      $$5.put("Data", $$4);
      Path $$6 = Files.createFile($$3.resolve("level.dat"));
      NbtIo.writeCompressed($$5, $$6);
      return $$3;
   }
}
