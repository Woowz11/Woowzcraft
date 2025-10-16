package com.mojang.blaze3d.resource;

public interface GraphicsResourceAllocator {
   GraphicsResourceAllocator UNPOOLED = new GraphicsResourceAllocator() {
      @Override
      public <T> T acquire(ResourceDescriptor<T> $$0) {
         T $$1 = $$0.allocate();
         $$0.prepare($$1);
         return $$1;
      }

      @Override
      public <T> void release(ResourceDescriptor<T> $$0, T $$1) {
         $$0.free($$1);
      }
   };

   <T> T acquire(ResourceDescriptor<T> var1);

   <T> void release(ResourceDescriptor<T> var1, T var2);
}
