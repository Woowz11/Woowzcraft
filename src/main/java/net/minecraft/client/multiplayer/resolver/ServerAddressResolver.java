package net.minecraft.client.multiplayer.resolver;

import com.mojang.logging.LogUtils;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.util.Optional;
import org.slf4j.Logger;

@FunctionalInterface
public interface ServerAddressResolver {
   Logger LOGGER = LogUtils.getLogger();
   ServerAddressResolver SYSTEM = $$0 -> {
      try {
         InetAddress $$1 = InetAddress.getByName($$0.getHost());
         return Optional.of(ResolvedServerAddress.from(new InetSocketAddress($$1, $$0.getPort())));
      } catch (UnknownHostException var2) {
         LOGGER.debug("Couldn't resolve server {} address", $$0.getHost(), var2);
         return Optional.empty();
      }
   };

   Optional<ResolvedServerAddress> resolve(ServerAddress var1);
}
