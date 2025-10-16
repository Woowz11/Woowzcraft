package net.minecraft.client.multiplayer.resolver;

import com.mojang.logging.LogUtils;
import java.util.Hashtable;
import java.util.Optional;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import org.slf4j.Logger;

@FunctionalInterface
public interface ServerRedirectHandler {
   Logger LOGGER = LogUtils.getLogger();
   ServerRedirectHandler EMPTY = $$0 -> Optional.empty();

   Optional<ServerAddress> lookupRedirect(ServerAddress var1);

   static ServerRedirectHandler createDnsSrvRedirectHandler() {
      DirContext $$2;
      try {
         String $$0 = "com.sun.jndi.dns.DnsContextFactory";
         Class.forName("com.sun.jndi.dns.DnsContextFactory");
         Hashtable<String, String> $$1 = new Hashtable();
         $$1.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
         $$1.put("java.naming.provider.url", "dns:");
         $$1.put("com.sun.jndi.dns.timeout.retries", "1");
         $$2 = new InitialDirContext($$1);
      } catch (Throwable var3) {
         LOGGER.error("Failed to initialize SRV redirect resolved, some servers might not work", var3);
         return EMPTY;
      }

      return $$1x -> {
         if ($$1x.getPort() == 25565) {
            try {
               Attributes $$2 = $$2.getAttributes("_minecraft._tcp." + $$1x.getHost(), new String[]{"SRV"});
               Attribute $$3xx = $$2.get("srv");
               if ($$3xx != null) {
                  String[] $$4xx = $$3xx.get().toString().split(" ", 4);
                  return Optional.of(new ServerAddress($$4xx[3], ServerAddress.parsePort($$4xx[2])));
               }
            } catch (Throwable var5) {
            }
         }

         return Optional.empty();
      };
   }
}
