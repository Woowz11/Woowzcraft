package net.minecraft.client.multiplayer.resolver;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;
import com.mojang.blocklist.BlockListSupplier;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.function.Predicate;

public interface AddressCheck {
   boolean isAllowed(ResolvedServerAddress var1);

   boolean isAllowed(ServerAddress var1);

   static AddressCheck createFromService() {
      final ImmutableList<Predicate<String>> $$0 = (ImmutableList)Streams.stream(ServiceLoader.load(BlockListSupplier.class))
         .map(BlockListSupplier::createBlockList)
         .filter(Objects::nonNull)
         .collect(ImmutableList.toImmutableList());
      return new AddressCheck() {
         @Override
         public boolean isAllowed(ResolvedServerAddress $$0x) {
            String $$1 = $$0.getHostName();
            String $$2 = $$0.getHostIp();
            return $$0.stream().noneMatch($$2x -> $$2x.test($$1) || $$2x.test($$2));
         }

         @Override
         public boolean isAllowed(ServerAddress $$0x) {
            String $$1 = $$0.getHost();
            return $$0.stream().noneMatch($$1x -> $$1x.test($$1));
         }
      };
   }
}
