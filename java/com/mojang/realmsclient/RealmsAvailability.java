package com.mojang.realmsclient;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsClientOutdatedScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsParentalConsentScreen;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

public class RealmsAvailability {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private static CompletableFuture<RealmsAvailability.Result> future;

   public static CompletableFuture<RealmsAvailability.Result> get() {
      if (future == null || shouldRefresh(future)) {
         future = check();
      }

      return future;
   }

   private static boolean shouldRefresh(CompletableFuture<RealmsAvailability.Result> $$0) {
      RealmsAvailability.Result $$1 = (RealmsAvailability.Result)$$0.getNow(null);
      return $$1 != null && $$1.exception() != null;
   }

   private static CompletableFuture<RealmsAvailability.Result> check() {
      if (Minecraft.getInstance().isOfflineDeveloperMode()) {
         return CompletableFuture.completedFuture(new RealmsAvailability.Result(RealmsAvailability.Type.AUTHENTICATION_ERROR));
      } else {
         return SharedConstants.DEBUG_BYPASS_REALMS_VERSION_CHECK
            ? CompletableFuture.completedFuture(new RealmsAvailability.Result(RealmsAvailability.Type.SUCCESS))
            : CompletableFuture.supplyAsync(
               () -> {
                  RealmsClient $$0 = RealmsClient.getOrCreate();
      
                  try {
                     if ($$0.clientCompatible() != RealmsClient.CompatibleVersionResponse.COMPATIBLE) {
                        return new RealmsAvailability.Result(RealmsAvailability.Type.INCOMPATIBLE_CLIENT);
                     } else {
                        return !$$0.hasParentalConsent()
                           ? new RealmsAvailability.Result(RealmsAvailability.Type.NEEDS_PARENTAL_CONSENT)
                           : new RealmsAvailability.Result(RealmsAvailability.Type.SUCCESS);
                     }
                  } catch (RealmsServiceException var2) {
                     LOGGER.error("Couldn't connect to realms", var2);
                     return var2.realmsError.errorCode() == 401
                        ? new RealmsAvailability.Result(RealmsAvailability.Type.AUTHENTICATION_ERROR)
                        : new RealmsAvailability.Result(var2);
                  }
               },
               Util.ioPool()
            );
      }
   }

   public static record Result(RealmsAvailability.Type type, @Nullable RealmsServiceException exception) {
      public Result(RealmsAvailability.Type $$0) {
         this($$0, null);
      }

      public Result(RealmsServiceException $$0) {
         this(RealmsAvailability.Type.UNEXPECTED_ERROR, $$0);
      }

      @Nullable
      public Screen createErrorScreen(Screen $$0) {
         return (Screen)(switch(this.type.ordinal()) {
            case 0 -> null;
            case 1 -> new RealmsClientOutdatedScreen($$0);
            case 2 -> new RealmsParentalConsentScreen($$0);
            case 3 -> new RealmsGenericErrorScreen(
            Component.translatable("mco.error.invalid.session.title"), Component.translatable("mco.error.invalid.session.message"), $$0
         );
            case 4 -> new RealmsGenericErrorScreen((RealmsServiceException)Objects.requireNonNull(this.exception), $$0);
            default -> throw new MatchException(null, null);
         });
      }
   }

   public static enum Type {
      SUCCESS,
      INCOMPATIBLE_CLIENT,
      NEEDS_PARENTAL_CONSENT,
      AUTHENTICATION_ERROR,
      UNEXPECTED_ERROR;
   }
}
