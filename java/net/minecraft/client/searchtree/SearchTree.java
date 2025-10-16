package net.minecraft.client.searchtree;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;

@FunctionalInterface
public interface SearchTree<T> {
   static <T> SearchTree<T> empty() {
      return $$0 -> List.of();
   }

   static <T> SearchTree<T> plainText(List<T> $$0, Function<T, Stream<String>> $$1) {
      if ($$0.isEmpty()) {
         return empty();
      } else {
         SuffixArray<T> $$2 = new SuffixArray<>();

         for(T $$3 : $$0) {
            ((Stream)$$1.apply($$3)).forEach($$2x -> $$2.add($$3, $$2x.toLowerCase(Locale.ROOT)));
         }

         $$2.generate();
         return $$2::search;
      }
   }

   List<T> search(String var1);
}
