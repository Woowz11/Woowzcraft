package net.minecraft.client.searchtree;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

public interface ResourceLocationSearchTree<T> {
   static <T> ResourceLocationSearchTree<T> empty() {
      return new ResourceLocationSearchTree<T>() {
         @Override
         public List<T> searchNamespace(String $$0) {
            return List.of();
         }

         @Override
         public List<T> searchPath(String $$0) {
            return List.of();
         }
      };
   }

   static <T> ResourceLocationSearchTree<T> create(List<T> $$0, Function<T, Stream<ResourceLocation>> $$1) {
      if ($$0.isEmpty()) {
         return empty();
      } else {
         final SuffixArray<T> $$2 = new SuffixArray<>();
         final SuffixArray<T> $$3 = new SuffixArray<>();

         for(T $$4 : $$0) {
            ((Stream)$$1.apply($$4)).forEach($$3x -> {
               $$2.add($$4, $$3x.getNamespace().toLowerCase(Locale.ROOT));
               $$3.add($$4, $$3x.getPath().toLowerCase(Locale.ROOT));
            });
         }

         $$2.generate();
         $$3.generate();
         return new ResourceLocationSearchTree<T>() {
            @Override
            public List<T> searchNamespace(String $$0) {
               return $$2.search($$0);
            }

            @Override
            public List<T> searchPath(String $$0) {
               return $$3.search($$0);
            }
         };
      }
   }

   List<T> searchNamespace(String var1);

   List<T> searchPath(String var1);
}
