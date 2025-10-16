package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;

public abstract class SkullModelBase extends Model<SkullModelBase.State> {
   public SkullModelBase(ModelPart $$0) {
      super($$0, RenderType::entityTranslucent);
   }

   public static class State {
      public float animationPos;
      public float yRot;
      public float xRot;
   }
}
