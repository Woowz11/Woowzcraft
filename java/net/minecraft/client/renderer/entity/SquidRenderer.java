package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.SquidModel;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Squid;

public class SquidRenderer<T extends Squid> extends AgeableMobRenderer<T, SquidRenderState, SquidModel> {
   private static final ResourceLocation SQUID_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/squid/squid.png");

   public SquidRenderer(EntityRendererProvider.Context $$0, SquidModel $$1, SquidModel $$2) {
      super($$0, $$1, $$2, 0.7F);
   }

   public ResourceLocation getTextureLocation(SquidRenderState $$0) {
      return SQUID_LOCATION;
   }

   public SquidRenderState createRenderState() {
      return new SquidRenderState();
   }

   public void extractRenderState(T $$0, SquidRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.tentacleAngle = Mth.lerp($$2, $$0.oldTentacleAngle, $$0.tentacleAngle);
      $$1.xBodyRot = Mth.lerp($$2, $$0.xBodyRotO, $$0.xBodyRot);
      $$1.zBodyRot = Mth.lerp($$2, $$0.zBodyRotO, $$0.zBodyRot);
   }

   protected void setupRotations(SquidRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      $$1.translate(0.0F, $$0.isBaby ? 0.25F : 0.5F, 0.0F);
      $$1.mulPose(Axis.YP.rotationDegrees(180.0F - $$2));
      $$1.mulPose(Axis.XP.rotationDegrees($$0.xBodyRot));
      $$1.mulPose(Axis.YP.rotationDegrees($$0.zBodyRot));
      $$1.translate(0.0F, $$0.isBaby ? -0.6F : -1.2F, 0.0F);
   }
}
