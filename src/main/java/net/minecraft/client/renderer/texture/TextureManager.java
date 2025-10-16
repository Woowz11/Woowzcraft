package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.gui.screens.AddRealmPopupScreen;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

public class TextureManager implements PreparableReloadListener, Tickable, AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final ResourceLocation INTENTIONAL_MISSING_TEXTURE = ResourceLocation.withDefaultNamespace("");
   private final Map<ResourceLocation, AbstractTexture> byPath = new HashMap();
   private final Set<Tickable> tickableTextures = new HashSet();
   private final ResourceManager resourceManager;

   public TextureManager(ResourceManager $$0) {
      this.resourceManager = $$0;
      NativeImage $$1 = MissingTextureAtlasSprite.generateMissingImage();
      this.register(MissingTextureAtlasSprite.getLocation(), new DynamicTexture(() -> "(intentionally-)Missing Texture", $$1));
   }

   public void registerAndLoad(ResourceLocation $$0, ReloadableTexture $$1) {
      try {
         $$1.apply(this.loadContentsSafe($$0, $$1));
      } catch (Throwable var6) {
         CrashReport $$3 = CrashReport.forThrowable(var6, "Uploading texture");
         CrashReportCategory $$4 = $$3.addCategory("Uploaded texture");
         $$4.setDetail("Resource location", $$1.resourceId());
         $$4.setDetail("Texture id", $$0);
         throw new ReportedException($$3);
      }

      this.register($$0, $$1);
   }

   private TextureContents loadContentsSafe(ResourceLocation $$0, ReloadableTexture $$1) {
      try {
         return loadContents(this.resourceManager, $$0, $$1);
      } catch (Exception var4) {
         LOGGER.error("Failed to load texture {} into slot {}", $$1.resourceId(), $$0, var4);
         return TextureContents.createMissing();
      }
   }

   public void registerForNextReload(ResourceLocation $$0) {
      this.register($$0, new SimpleTexture($$0));
   }

   public void register(ResourceLocation $$0, AbstractTexture $$1) {
      AbstractTexture $$2 = (AbstractTexture)this.byPath.put($$0, $$1);
      if ($$2 != $$1) {
         if ($$2 != null) {
            this.safeClose($$0, $$2);
         }

         if ($$1 instanceof Tickable $$3) {
            this.tickableTextures.add($$3);
         }
      }
   }

   private void safeClose(ResourceLocation $$0, AbstractTexture $$1) {
      this.tickableTextures.remove($$1);

      try {
         $$1.close();
      } catch (Exception var4) {
         LOGGER.warn("Failed to close texture {}", $$0, var4);
      }
   }

   public AbstractTexture getTexture(ResourceLocation $$0) {
      AbstractTexture $$1 = (AbstractTexture)this.byPath.get($$0);
      if ($$1 != null) {
         return $$1;
      } else {
         SimpleTexture $$2 = new SimpleTexture($$0);
         this.registerAndLoad($$0, $$2);
         return $$2;
      }
   }

   @Override
   public void tick() {
      for(Tickable $$0 : this.tickableTextures) {
         $$0.tick();
      }
   }

   public void release(ResourceLocation $$0) {
      AbstractTexture $$1 = (AbstractTexture)this.byPath.remove($$0);
      if ($$1 != null) {
         this.safeClose($$0, $$1);
      }
   }

   public void close() {
      this.byPath.forEach(this::safeClose);
      this.byPath.clear();
      this.tickableTextures.clear();
   }

   @Override
   public CompletableFuture<Void> reload(PreparableReloadListener.SharedState $$0, Executor $$1, PreparableReloadListener.PreparationBarrier $$2, Executor $$3) {
      ResourceManager $$4 = $$0.resourceManager();
      List<TextureManager.PendingReload> $$5 = new ArrayList();
      this.byPath.forEach(($$3x, $$4x) -> {
         if ($$4x instanceof ReloadableTexture $$5xx) {
            $$5.add(scheduleLoad($$4, $$3x, $$5xx, $$1));
         }
      });
      return CompletableFuture.allOf(
            (CompletableFuture[])$$5.stream().map(TextureManager.PendingReload::newContents).toArray($$0x -> new CompletableFuture[$$0x])
         )
         .thenCompose($$2::wait)
         .thenAcceptAsync($$1x -> {
            AddRealmPopupScreen.updateCarouselImages(this.resourceManager);
   
            for(TextureManager.PendingReload $$2xx : $$5) {
               $$2xx.texture.apply((TextureContents)$$2xx.newContents.join());
            }
         }, $$3);
   }

   public void dumpAllSheets(Path $$0) {
      try {
         Files.createDirectories($$0);
      } catch (IOException var3) {
         LOGGER.error("Failed to create directory {}", $$0, var3);
         return;
      }

      this.byPath.forEach(($$1, $$2) -> {
         if ($$2 instanceof Dumpable $$3) {
            try {
               $$3.dumpContents($$1, $$0);
            } catch (IOException var5) {
               LOGGER.error("Failed to dump texture {}", $$1, var5);
            }
         }
      });
   }

   private static TextureContents loadContents(ResourceManager $$0, ResourceLocation $$1, ReloadableTexture $$2) throws IOException {
      try {
         return $$2.loadContents($$0);
      } catch (FileNotFoundException var4) {
         if ($$1 != INTENTIONAL_MISSING_TEXTURE) {
            LOGGER.warn("Missing resource {} referenced from {}", $$2.resourceId(), $$1);
         }

         return TextureContents.createMissing();
      }
   }

   private static TextureManager.PendingReload scheduleLoad(ResourceManager $$0, ResourceLocation $$1, ReloadableTexture $$2, Executor $$3) {
      return new TextureManager.PendingReload($$2, CompletableFuture.supplyAsync(() -> {
         try {
            return loadContents($$0, $$1, $$2);
         } catch (IOException var4) {
            throw new UncheckedIOException(var4);
         }
      }, $$3));
   }

   static record PendingReload(ReloadableTexture texture, CompletableFuture<TextureContents> newContents) {
      final ReloadableTexture texture;
      final CompletableFuture<TextureContents> newContents;
   }
}
