package com.mojang.blaze3d.resource;

public interface ResourceDescriptor<T> {
   T allocate();

   default void prepare(T $$0) {
   }

   void free(T var1);

   default boolean canUsePhysicalResource(ResourceDescriptor<?> $$0) {
      return this.equals($$0);
   }
}
