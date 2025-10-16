package net.minecraft.client.multiplayer.resolver;

import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;

public class ServerNameResolver {
   public static final ServerNameResolver DEFAULT = new ServerNameResolver(
      ServerAddressResolver.SYSTEM, ServerRedirectHandler.createDnsSrvRedirectHandler(), AddressCheck.createFromService()
   );
   private final ServerAddressResolver resolver;
   private final ServerRedirectHandler redirectHandler;
   private final AddressCheck addressCheck;

   @VisibleForTesting
   ServerNameResolver(ServerAddressResolver $$0, ServerRedirectHandler $$1, AddressCheck $$2) {
      this.resolver = $$0;
      this.redirectHandler = $$1;
      this.addressCheck = $$2;
   }

   public Optional<ResolvedServerAddress> resolveAddress(ServerAddress $$0) {
      Optional<ResolvedServerAddress> $$1 = this.resolver.resolve($$0);
      if ((!$$1.isPresent() || this.addressCheck.isAllowed((ResolvedServerAddress)$$1.get())) && this.addressCheck.isAllowed($$0)) {
         Optional<ServerAddress> $$2 = this.redirectHandler.lookupRedirect($$0);
         if ($$2.isPresent()) {
            $$1 = this.resolver.resolve((ServerAddress)$$2.get()).filter(this.addressCheck::isAllowed);
         }

         return $$1;
      } else {
         return Optional.empty();
      }
   }
}
