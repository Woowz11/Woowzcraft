package net.minecraft.client.gui.screens.packs;

import com.google.common.collect.Maps;
import com.google.common.hash.Hashing;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackDetector;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;

public class PackSelectionScreen extends Screen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component AVAILABLE_TITLE = Component.translatable("pack.available.title");
   private static final Component SELECTED_TITLE = Component.translatable("pack.selected.title");
   private static final Component OPEN_PACK_FOLDER_TITLE = Component.translatable("pack.openFolder");
   private static final Component SEARCH = Component.translatable("gui.packSelection.search").withStyle(EditBox.SEARCH_HINT_STYLE);
   private static final int LIST_WIDTH = 200;
   private static final int HEADER_ELEMENT_SPACING = 4;
   private static final int SEARCH_BOX_HEIGHT = 15;
   private static final Component DRAG_AND_DROP = Component.translatable("pack.dropInfo").withStyle(ChatFormatting.GRAY);
   private static final Component DIRECTORY_BUTTON_TOOLTIP = Component.translatable("pack.folderInfo");
   private static final int RELOAD_COOLDOWN = 20;
   private static final ResourceLocation DEFAULT_ICON = ResourceLocation.withDefaultNamespace("textures/misc/unknown_pack.png");
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final PackSelectionModel model;
   @Nullable
   private PackSelectionScreen.Watcher watcher;
   private long ticksToReload;
   @Nullable
   private TransferableSelectionList availablePackList;
   @Nullable
   private TransferableSelectionList selectedPackList;
   @Nullable
   private EditBox search;
   private final Path packDir;
   @Nullable
   private Button doneButton;
   private final Map<String, ResourceLocation> packIcons = Maps.newHashMap();

   public PackSelectionScreen(PackRepository $$0, Consumer<PackRepository> $$1, Path $$2, Component $$3) {
      super($$3);
      this.model = new PackSelectionModel(this::populateLists, this::getPackIcon, $$0, $$1);
      this.packDir = $$2;
      this.watcher = PackSelectionScreen.Watcher.create($$2);
   }

   @Override
   public void onClose() {
      this.model.commit();
      this.closeWatcher();
   }

   private void closeWatcher() {
      if (this.watcher != null) {
         try {
            this.watcher.close();
            this.watcher = null;
         } catch (Exception var2) {
         }
      }
   }

   @Override
   protected void init() {
      this.layout.setHeaderHeight(4 + 9 + 4 + 9 + 4 + 15 + 4);
      LinearLayout $$0 = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
      $$0.defaultCellSetting().alignHorizontallyCenter();
      $$0.addChild(new StringWidget(this.getTitle(), this.font));
      $$0.addChild(new StringWidget(DRAG_AND_DROP, this.font));
      this.search = $$0.addChild(new EditBox(this.font, 0, 0, 200, 15, Component.empty()));
      this.search.setHint(SEARCH);
      this.search.setResponder(this::updateFilteredEntries);
      this.availablePackList = this.addRenderableWidget(new TransferableSelectionList(this.minecraft, this, 200, this.height - 66, AVAILABLE_TITLE));
      this.selectedPackList = this.addRenderableWidget(new TransferableSelectionList(this.minecraft, this, 200, this.height - 66, SELECTED_TITLE));
      LinearLayout $$1 = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      $$1.addChild(
         Button.builder(OPEN_PACK_FOLDER_TITLE, $$0x -> Util.getPlatform().openPath(this.packDir)).tooltip(Tooltip.create(DIRECTORY_BUTTON_TOOLTIP)).build()
      );
      this.doneButton = $$1.addChild(Button.builder(CommonComponents.GUI_DONE, $$0x -> this.onClose()).build());
      this.layout.visitWidgets($$1x -> {
      });
      this.repositionElements();
      this.setInitialFocus(this.search);
      this.reload();
   }

   private void updateFilteredEntries(String $$0) {
      this.filterEntries($$0, this.model.getSelected(), this.selectedPackList);
      this.filterEntries($$0, this.model.getUnselected(), this.availablePackList);
   }

   private void filterEntries(String $$0, Stream<PackSelectionModel.Entry> $$1, @Nullable TransferableSelectionList $$2) {
      if ($$2 != null) {
         String $$3 = $$0.toLowerCase(Locale.ROOT);
         Stream<PackSelectionModel.Entry> $$4 = $$1.filter(
            $$2x -> $$0.isBlank()
                  || $$2x.getId().toLowerCase(Locale.ROOT).contains($$3)
                  || $$2x.getTitle().getString().toLowerCase(Locale.ROOT).contains($$3)
                  || $$2x.getDescription().getString().toLowerCase(Locale.ROOT).contains($$3)
         );
         $$2.updateList($$4, null);
      }
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.availablePackList != null) {
         this.availablePackList.updateSizeAndPosition(200, this.layout.getContentHeight(), this.width / 2 - 15 - 200, this.layout.getHeaderHeight());
      }

      if (this.selectedPackList != null) {
         this.selectedPackList.updateSizeAndPosition(200, this.layout.getContentHeight(), this.width / 2 + 15, this.layout.getHeaderHeight());
      }
   }

   @Override
   public void tick() {
      if (this.watcher != null) {
         try {
            if (this.watcher.pollForChanges()) {
               this.ticksToReload = 20L;
            }
         } catch (IOException var2) {
            LOGGER.warn("Failed to poll for directory {} changes, stopping", this.packDir);
            this.closeWatcher();
         }
      }

      if (this.ticksToReload > 0L && --this.ticksToReload == 0L) {
         this.reload();
      }
   }

   private void populateLists(@Nullable PackSelectionModel.EntryBase $$0) {
      if (this.selectedPackList != null) {
         this.selectedPackList.updateList(this.model.getSelected(), $$0);
      }

      if (this.availablePackList != null) {
         this.availablePackList.updateList(this.model.getUnselected(), $$0);
      }

      if (this.search != null) {
         this.updateFilteredEntries(this.search.getValue());
      }

      if (this.doneButton != null) {
         this.doneButton.active = !this.selectedPackList.children().isEmpty();
      }
   }

   public void clearSelected() {
      if (this.selectedPackList != null) {
         this.selectedPackList.setSelected(null);
      }

      if (this.availablePackList != null) {
         this.availablePackList.setSelected(null);
      }
   }

   private void reload() {
      this.model.findNewPacks();
      this.populateLists(null);
      this.ticksToReload = 0L;
      this.packIcons.clear();
   }

   protected static void copyPacks(Minecraft $$0, List<Path> $$1, Path $$2) {
      MutableBoolean $$3 = new MutableBoolean();
      $$1.forEach($$2x -> {
         try {
            Stream<Path> $$3xx = Files.walk($$2x);

            try {
               $$3xx.forEach($$3xx -> {
                  try {
                     Util.copyBetweenDirs($$2x.getParent(), $$2, $$3xx);
                  } catch (IOException var5) {
                     LOGGER.warn("Failed to copy datapack file  from {} to {}", $$3xx, $$2, var5);
                     $$3.setTrue();
                  }
               });
            } catch (Throwable var7) {
               if ($$3xx != null) {
                  try {
                     $$3xx.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if ($$3xx != null) {
               $$3xx.close();
            }
         } catch (IOException var8) {
            LOGGER.warn("Failed to copy datapack file from {} to {}", $$2x, $$2);
            $$3.setTrue();
         }
      });
      if ($$3.isTrue()) {
         SystemToast.onPackCopyFailure($$0, $$2.toString());
      }
   }

   @Override
   public void onFilesDrop(List<Path> $$0) {
      String $$1 = (String)extractPackNames($$0).collect(Collectors.joining(", "));
      this.minecraft
         .setScreen(
            new ConfirmScreen(
               $$1x -> {
                  if ($$1x) {
                     List<Path> $$2 = new ArrayList($$0.size());
                     Set<Path> $$3 = new HashSet($$0);
                     PackDetector<Path> $$4 = new PackDetector<Path>(this, this.minecraft.directoryValidator()) {
                        protected Path createZipPack(Path $$0) {
                           return $$0;
                        }
         
                        protected Path createDirectoryPack(Path $$0) {
                           return $$0;
                        }
                     };
                     List<ForbiddenSymlinkInfo> $$5 = new ArrayList();
         
                     for(Path $$6 : $$0) {
                        try {
                           Path $$7 = (Path)$$4.detectPackResources($$6, $$5);
                           if ($$7 == null) {
                              LOGGER.warn("Path {} does not seem like pack", $$6);
                           } else {
                              $$2.add($$7);
                              $$3.remove($$7);
                           }
                        } catch (IOException var10) {
                           LOGGER.warn("Failed to check {} for packs", $$6, var10);
                        }
                     }
         
                     if (!$$5.isEmpty()) {
                        this.minecraft.setScreen(NoticeWithLinkScreen.createPackSymlinkWarningScreen(() -> this.minecraft.setScreen(this)));
                        return;
                     }
         
                     if (!$$2.isEmpty()) {
                        copyPacks(this.minecraft, $$2, this.packDir);
                        this.reload();
                     }
         
                     if (!$$3.isEmpty()) {
                        String $$9 = (String)extractPackNames($$3).collect(Collectors.joining(", "));
                        this.minecraft
                           .setScreen(
                              new AlertScreen(
                                 () -> this.minecraft.setScreen(this),
                                 Component.translatable("pack.dropRejected.title"),
                                 Component.translatable("pack.dropRejected.message", $$9)
                              )
                           );
                        return;
                     }
                  }
         
                  this.minecraft.setScreen(this);
               },
               Component.translatable("pack.dropConfirm"),
               Component.literal($$1)
            )
         );
   }

   private static Stream<String> extractPackNames(Collection<Path> $$0) {
      return $$0.stream().map(Path::getFileName).map(Path::toString);
   }

   private ResourceLocation loadPackIcon(TextureManager $$0, Pack $$1) {
      try {
         ResourceLocation var9;
         try (PackResources $$2 = $$1.open()) {
            IoSupplier<InputStream> $$3 = $$2.getRootResource("pack.png");
            if ($$3 == null) {
               return DEFAULT_ICON;
            }

            String $$4 = $$1.getId();
            ResourceLocation $$5 = ResourceLocation.withDefaultNamespace(
               "pack/" + Util.sanitizeName($$4, ResourceLocation::validPathChar) + "/" + Hashing.sha1().hashUnencodedChars($$4) + "/icon"
            );
            InputStream $$6 = (InputStream)$$3.get();

            try {
               NativeImage $$7 = NativeImage.read($$6);
               $$0.register($$5, new DynamicTexture($$5::toString, $$7));
               var9 = $$5;
            } catch (Throwable var12) {
               if ($$6 != null) {
                  try {
                     $$6.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if ($$6 != null) {
               $$6.close();
            }
         }

         return var9;
      } catch (Exception var14) {
         LOGGER.warn("Failed to load icon from pack {}", $$1.getId(), var14);
         return DEFAULT_ICON;
      }
   }

   private ResourceLocation getPackIcon(Pack $$0) {
      return (ResourceLocation)this.packIcons.computeIfAbsent($$0.getId(), $$1 -> this.loadPackIcon(this.minecraft.getTextureManager(), $$0));
   }

   static class Watcher implements AutoCloseable {
      private final WatchService watcher;
      private final Path packPath;

      public Watcher(Path $$0) throws IOException {
         this.packPath = $$0;
         this.watcher = $$0.getFileSystem().newWatchService();

         try {
            this.watchDir($$0);
            DirectoryStream<Path> $$1 = Files.newDirectoryStream($$0);

            try {
               for(Path $$2 : $$1) {
                  if (Files.isDirectory($$2, new LinkOption[]{LinkOption.NOFOLLOW_LINKS})) {
                     this.watchDir($$2);
                  }
               }
            } catch (Throwable var6) {
               if ($$1 != null) {
                  try {
                     $$1.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }
               }

               throw var6;
            }

            if ($$1 != null) {
               $$1.close();
            }
         } catch (Exception var7) {
            this.watcher.close();
            throw var7;
         }
      }

      @Nullable
      public static PackSelectionScreen.Watcher create(Path $$0) {
         try {
            return new PackSelectionScreen.Watcher($$0);
         } catch (IOException var2) {
            PackSelectionScreen.LOGGER.warn("Failed to initialize pack directory {} monitoring", $$0, var2);
            return null;
         }
      }

      private void watchDir(Path $$0) throws IOException {
         $$0.register(this.watcher, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
      }

      public boolean pollForChanges() throws IOException {
         boolean $$0 = false;

         WatchKey $$1;
         while(($$1 = this.watcher.poll()) != null) {
            for(WatchEvent<?> $$3 : $$1.pollEvents()) {
               $$0 = true;
               if ($$1.watchable() == this.packPath && $$3.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                  Path $$4 = this.packPath.resolve((Path)$$3.context());
                  if (Files.isDirectory($$4, new LinkOption[]{LinkOption.NOFOLLOW_LINKS})) {
                     this.watchDir($$4);
                  }
               }
            }

            $$1.reset();
         }

         return $$0;
      }

      public void close() throws IOException {
         this.watcher.close();
      }
   }
}
