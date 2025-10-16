package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.report.AbuseReport;
import com.mojang.authlib.minecraft.report.AbuseReportLimits;
import com.mojang.authlib.yggdrasil.request.AbuseReportRequest;
import com.mojang.datafixers.util.Unit;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ThrowingComponent;

public interface AbuseReportSender {
   static AbuseReportSender create(ReportEnvironment $$0, UserApiService $$1) {
      return new AbuseReportSender.Services($$0, $$1);
   }

   CompletableFuture<Unit> send(UUID var1, ReportType var2, AbuseReport var3);

   boolean isEnabled();

   default AbuseReportLimits reportLimits() {
      return AbuseReportLimits.DEFAULTS;
   }

   public static class SendException extends ThrowingComponent {
      public SendException(Component $$0, Throwable $$1) {
         super($$0, $$1);
      }
   }

   public static record Services(ReportEnvironment environment, UserApiService userApiService) implements AbuseReportSender {
      private static final Component SERVICE_UNAVAILABLE_TEXT = Component.translatable("gui.abuseReport.send.service_unavailable");
      private static final Component HTTP_ERROR_TEXT = Component.translatable("gui.abuseReport.send.http_error");
      private static final Component JSON_ERROR_TEXT = Component.translatable("gui.abuseReport.send.json_error");

      @Override
      public CompletableFuture<Unit> send(UUID $$0, ReportType $$1, AbuseReport $$2) {
         return CompletableFuture.supplyAsync(
            () -> {
               AbuseReportRequest $$3 = new AbuseReportRequest(
                  1, $$0, $$2, this.environment.clientInfo(), this.environment.thirdPartyServerInfo(), this.environment.realmInfo(), $$1.backendName()
               );
   
               try {
                  this.userApiService.reportAbuse($$3);
                  return Unit.INSTANCE;
               } catch (MinecraftClientHttpException var7) {
                  Component $$5 = this.getHttpErrorDescription(var7);
                  throw new CompletionException(new AbuseReportSender.SendException($$5, var7));
               } catch (MinecraftClientException var8) {
                  Component $$7 = this.getErrorDescription(var8);
                  throw new CompletionException(new AbuseReportSender.SendException($$7, var8));
               }
            },
            Util.ioPool()
         );
      }

      @Override
      public boolean isEnabled() {
         return this.userApiService.canSendReports();
      }

      private Component getHttpErrorDescription(MinecraftClientHttpException $$0) {
         return Component.translatable("gui.abuseReport.send.error_message", $$0.getMessage());
      }

      private Component getErrorDescription(MinecraftClientException $$0) {
         return switch($$0.getType()) {
            case SERVICE_UNAVAILABLE -> SERVICE_UNAVAILABLE_TEXT;
            case HTTP_ERROR -> HTTP_ERROR_TEXT;
            case JSON_ERROR -> JSON_ERROR_TEXT;
            default -> throw new MatchException(null, null);
         };
      }

      @Override
      public AbuseReportLimits reportLimits() {
         return this.userApiService.getAbuseReportLimits();
      }
   }
}
