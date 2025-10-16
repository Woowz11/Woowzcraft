package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import org.slf4j.Logger;

public class SkinTextureDownloader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SKIN_WIDTH = 64;
   private static final int SKIN_HEIGHT = 64;
   private static final int LEGACY_SKIN_HEIGHT = 32;
   private final Proxy proxy;
   private final TextureManager textureManager;
   private final Executor mainThreadExecutor;

   public SkinTextureDownloader(Proxy $$0, TextureManager $$1, Executor $$2) {
      this.proxy = $$0;
      this.textureManager = $$1;
      this.mainThreadExecutor = $$2;
   }

   public CompletableFuture<ClientAsset.Texture> downloadAndRegisterSkin(ResourceLocation $$0, Path $$1, String $$2, boolean $$3) {
      ClientAsset.DownloadedTexture $$4 = new ClientAsset.DownloadedTexture($$0, $$2);
      return CompletableFuture.supplyAsync(() -> {
         NativeImage $$3;
         try {
            $$3x = this.downloadSkin($$1, $$4.url());
         } catch (IOException var6) {
            throw new UncheckedIOException(var6);
         }

         return $$3 ? processLegacySkin($$3x, $$4.url()) : $$3x;
      }, Util.nonCriticalIoPool().forName("downloadTexture")).thenCompose($$1x -> this.registerTextureInManager($$4, $$1x));
   }

   private NativeImage downloadSkin(Path $$0, String $$1) throws IOException {
      if (Files.isRegularFile($$0, new LinkOption[0])) {
         LOGGER.debug("Loading HTTP texture from local cache ({})", $$0);
         InputStream $$2 = Files.newInputStream($$0);

         NativeImage var18;
         try {
            var18 = NativeImage.read($$2);
         } catch (Throwable var15) {
            if ($$2 != null) {
               try {
                  $$2.close();
               } catch (Throwable var13) {
                  var15.addSuppressed(var13);
               }
            }

            throw var15;
         }

         if ($$2 != null) {
            $$2.close();
         }

         return var18;
      } else {
         HttpURLConnection $$3 = null;
         LOGGER.debug("Downloading HTTP texture from {} to {}", $$1, $$0);
         URI $$4 = URI.create($$1);

         NativeImage $$7;
         try {
            $$3 = (HttpURLConnection)$$4.toURL().openConnection(this.proxy);
            $$3.setDoInput(true);
            $$3.setDoOutput(false);
            $$3.connect();
            int $$5 = $$3.getResponseCode();
            if ($$5 / 100 != 2) {
               throw new IOException("Failed to open " + $$4 + ", HTTP error code: " + $$5);
            }

            byte[] $$6 = $$3.getInputStream().readAllBytes();

            try {
               FileUtil.createDirectoriesSafe($$0.getParent());
               Files.write($$0, $$6, new OpenOption[0]);
            } catch (IOException var14) {
               LOGGER.warn("Failed to cache texture {} in {}", $$1, $$0);
            }

            $$7 = NativeImage.read($$6);
         } finally {
            if ($$3 != null) {
               $$3.disconnect();
            }
         }

         return $$7;
      }
   }

   private CompletableFuture<ClientAsset.Texture> registerTextureInManager(ClientAsset.Texture $$0, NativeImage $$1) {
      return CompletableFuture.supplyAsync(() -> {
         DynamicTexture $$2 = new DynamicTexture($$0.texturePath()::toString, $$1);
         this.textureManager.register($$0.texturePath(), $$2);
         return $$0;
      }, this.mainThreadExecutor);
   }

   private static NativeImage processLegacySkin(NativeImage $$0, String $$1) {
      int $$2 = $$0.getHeight();
      int $$3 = $$0.getWidth();
      if ($$3 == 64 && ($$2 == 32 || $$2 == 64)) {
         boolean $$4 = $$2 == 32;
         if ($$4) {
            NativeImage $$5 = new NativeImage(64, 64, true);
            $$5.copyFrom($$0);
            $$0.close();
            $$0 = $$5;
            $$5.fillRect(0, 32, 64, 32, 0);
            $$5.copyRect(4, 16, 16, 32, 4, 4, true, false);
            $$5.copyRect(8, 16, 16, 32, 4, 4, true, false);
            $$5.copyRect(0, 20, 24, 32, 4, 12, true, false);
            $$5.copyRect(4, 20, 16, 32, 4, 12, true, false);
            $$5.copyRect(8, 20, 8, 32, 4, 12, true, false);
            $$5.copyRect(12, 20, 16, 32, 4, 12, true, false);
            $$5.copyRect(44, 16, -8, 32, 4, 4, true, false);
            $$5.copyRect(48, 16, -8, 32, 4, 4, true, false);
            $$5.copyRect(40, 20, 0, 32, 4, 12, true, false);
            $$5.copyRect(44, 20, -8, 32, 4, 12, true, false);
            $$5.copyRect(48, 20, -16, 32, 4, 12, true, false);
            $$5.copyRect(52, 20, -8, 32, 4, 12, true, false);
         }

         setNoAlpha($$0, 0, 0, 32, 16);
         if ($$4) {
            doNotchTransparencyHack($$0, 32, 0, 64, 32);
         }

         setNoAlpha($$0, 0, 16, 64, 32);
         setNoAlpha($$0, 16, 48, 48, 64);
         return $$0;
      } else {
         $$0.close();
         throw new IllegalStateException("Discarding incorrectly sized (" + $$3 + "x" + $$2 + ") skin texture from " + $$1);
      }
   }

   private static void doNotchTransparencyHack(NativeImage $$0, int $$1, int $$2, int $$3, int $$4) {
      for(int $$5 = $$1; $$5 < $$3; ++$$5) {
         for(int $$6 = $$2; $$6 < $$4; ++$$6) {
            int $$7 = $$0.getPixel($$5, $$6);
            if (ARGB.alpha($$7) < 128) {
               return;
            }
         }
      }

      for(int $$8 = $$1; $$8 < $$3; ++$$8) {
         for(int $$9 = $$2; $$9 < $$4; ++$$9) {
            $$0.setPixel($$8, $$9, $$0.getPixel($$8, $$9) & 16777215);
         }
      }
   }

   private static void setNoAlpha(NativeImage $$0, int $$1, int $$2, int $$3, int $$4) {
      for(int $$5 = $$1; $$5 < $$3; ++$$5) {
         for(int $$6 = $$2; $$6 < $$4; ++$$6) {
            $$0.setPixel($$5, $$6, ARGB.opaque($$0.getPixel($$5, $$6)));
         }
      }
   }
}
