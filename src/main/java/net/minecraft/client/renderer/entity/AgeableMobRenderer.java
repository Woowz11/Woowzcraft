package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.Mob;

@Deprecated
public abstract class AgeableMobRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends MobRenderer<T, S, M> {
   private final M adultModel;
   private final M babyModel;

   public AgeableMobRenderer(EntityRendererProvider.Context $$0, M $$1, M $$2, float $$3) {
      super($$0, $$1, $$3);
      this.adultModel = $$1;
      this.babyModel = $$2;
   }

   @Override
   public void submit(S $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      this.model = $$0.isBaby ? this.babyModel : this.adultModel;
      super.submit($$0, $$1, $$2, $$3);
   }
}
