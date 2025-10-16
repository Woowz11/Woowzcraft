package net.minecraft.client.renderer.item;

import java.util.ArrayList;
import java.util.List;

public class TrackingItemStackRenderState extends ItemStackRenderState {
   private final List<Object> modelIdentityElements = new ArrayList();

   @Override
   public void appendModelIdentityElement(Object $$0) {
      this.modelIdentityElements.add($$0);
   }

   public Object getModelIdentity() {
      return this.modelIdentityElements;
   }
}
