package com.mojang.realmsclient.util;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ResolvableProfile;
import org.slf4j.Logger;

public class RealmsUtil {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component RIGHT_NOW = Component.translatable("mco.util.time.now");
   private static final int MINUTES = 60;
   private static final int HOURS = 3600;
   private static final int DAYS = 86400;

   public static Component convertToAgePresentation(long $$0) {
      if ($$0 < 0L) {
         return RIGHT_NOW;
      } else {
         long $$1 = $$0 / 1000L;
         if ($$1 < 60L) {
            return Component.translatable("mco.time.secondsAgo", $$1);
         } else if ($$1 < 3600L) {
            long $$2 = $$1 / 60L;
            return Component.translatable("mco.time.minutesAgo", $$2);
         } else if ($$1 < 86400L) {
            long $$3 = $$1 / 3600L;
            return Component.translatable("mco.time.hoursAgo", $$3);
         } else {
            long $$4 = $$1 / 86400L;
            return Component.translatable("mco.time.daysAgo", $$4);
         }
      }
   }

   public static Component convertToAgePresentationFromInstant(Date $$0) {
      return convertToAgePresentation(System.currentTimeMillis() - $$0.getTime());
   }

   public static void renderPlayerFace(GuiGraphics $$0, int $$1, int $$2, int $$3, UUID $$4) {
      PlayerSkinRenderCache.RenderInfo $$5 = Minecraft.getInstance().playerSkinRenderCache().getOrDefault(ResolvableProfile.createUnresolved($$4));
      PlayerFaceRenderer.draw($$0, $$5.playerSkin(), $$1, $$2, $$3);
   }

   public static <T> CompletableFuture<T> supplyAsync(RealmsUtil.RealmsIoFunction<T> $$0, @Nullable Consumer<RealmsServiceException> $$1) {
      return CompletableFuture.supplyAsync(() -> {
         RealmsClient $$2 = RealmsClient.getOrCreate();

         try {
            return $$0.apply($$2);
         } catch (Throwable var5) {
            if (var5 instanceof RealmsServiceException $$4) {
               if ($$1 != null) {
                  $$1.accept($$4);
               }
            } else {
               LOGGER.error("Unhandled exception", var5);
            }

            throw new RuntimeException(var5);
         }
      }, Util.nonCriticalIoPool());
   }

   public static CompletableFuture<Void> runAsync(RealmsUtil.RealmsIoConsumer $$0, @Nullable Consumer<RealmsServiceException> $$1) {
      return supplyAsync($$0, $$1);
   }

   public static Consumer<RealmsServiceException> openScreenOnFailure(Function<RealmsServiceException, Screen> $$0) {
      Minecraft $$1 = Minecraft.getInstance();
      return $$2 -> $$1.execute(() -> $$1.setScreen((Screen)$$0.apply($$2)));
   }

   public static Consumer<RealmsServiceException> openScreenAndLogOnFailure(Function<RealmsServiceException, Screen> $$0, String $$1) {
      return openScreenOnFailure($$0).andThen($$1x -> LOGGER.error($$1, $$1x));
   }

   @FunctionalInterface
   public interface RealmsIoConsumer extends RealmsUtil.RealmsIoFunction<Void> {
      void accept(RealmsClient var1) throws RealmsServiceException;

      default Void apply(RealmsClient $$0) throws RealmsServiceException {
         this.accept($$0);
         return null;
      }
   }

   @FunctionalInterface
   public interface RealmsIoFunction<T> {
      T apply(RealmsClient var1) throws RealmsServiceException;
   }
}
