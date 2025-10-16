package net.minecraft.client.multiplayer.chat.report;

import com.mojang.authlib.yggdrasil.request.AbuseReportRequest.ClientInfo;
import com.mojang.authlib.yggdrasil.request.AbuseReportRequest.RealmInfo;
import com.mojang.authlib.yggdrasil.request.AbuseReportRequest.ThirdPartyServerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;

public record ReportEnvironment(String clientVersion, @Nullable ReportEnvironment.Server server) {
   public static ReportEnvironment local() {
      return create(null);
   }

   public static ReportEnvironment thirdParty(String $$0) {
      return create(new ReportEnvironment.Server.ThirdParty($$0));
   }

   public static ReportEnvironment realm(RealmsServer $$0) {
      return create(new ReportEnvironment.Server.Realm($$0));
   }

   public static ReportEnvironment create(@Nullable ReportEnvironment.Server $$0) {
      return new ReportEnvironment(getClientVersion(), $$0);
   }

   public ClientInfo clientInfo() {
      return new ClientInfo(this.clientVersion, Locale.getDefault().toLanguageTag());
   }

   @Nullable
   public ThirdPartyServerInfo thirdPartyServerInfo() {
      ReportEnvironment.Server var2 = this.server;
      return var2 instanceof ReportEnvironment.Server.ThirdParty $$0 ? new ThirdPartyServerInfo($$0.ip) : null;
   }

   @Nullable
   public RealmInfo realmInfo() {
      ReportEnvironment.Server var2 = this.server;
      return var2 instanceof ReportEnvironment.Server.Realm $$0 ? new RealmInfo(String.valueOf($$0.realmId()), $$0.slotId()) : null;
   }

   private static String getClientVersion() {
      StringBuilder $$0 = new StringBuilder();
      $$0.append(SharedConstants.getCurrentVersion().id());
      if (Minecraft.checkModStatus().shouldReportAsModified()) {
         $$0.append(" (modded)");
      }

      return $$0.toString();
   }

   public interface Server {
      public static record Realm(long realmId, int slotId) implements ReportEnvironment.Server {
         public Realm(RealmsServer $$0) {
            this($$0.id, $$0.activeSlot);
         }
      }

      public static record ThirdParty(String ip) implements ReportEnvironment.Server {
         final String ip;
      }
   }
}
