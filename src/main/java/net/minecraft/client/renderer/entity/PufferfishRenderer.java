package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PufferfishBigModel;
import net.minecraft.client.model.PufferfishMidModel;
import net.minecraft.client.model.PufferfishSmallModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.PufferfishRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Pufferfish;

public class PufferfishRenderer extends MobRenderer<Pufferfish, PufferfishRenderState, EntityModel<EntityRenderState>> {
   private static final ResourceLocation PUFFER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/fish/pufferfish.png");
   private final EntityModel<EntityRenderState> small;
   private final EntityModel<EntityRenderState> mid;
   private final EntityModel<EntityRenderState> big = this.getModel();

   public PufferfishRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new PufferfishBigModel($$0.bakeLayer(ModelLayers.PUFFERFISH_BIG)), 0.2F);
      this.mid = new PufferfishMidModel($$0.bakeLayer(ModelLayers.PUFFERFISH_MEDIUM));
      this.small = new PufferfishSmallModel($$0.bakeLayer(ModelLayers.PUFFERFISH_SMALL));
   }

   public ResourceLocation getTextureLocation(PufferfishRenderState $$0) {
      return PUFFER_LOCATION;
   }

   public PufferfishRenderState createRenderState() {
      return new PufferfishRenderState();
   }

   protected float getShadowRadius(PufferfishRenderState $$0) {
      return 0.1F + 0.1F * (float)$$0.puffState;
   }

   public void submit(PufferfishRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      this.model = switch($$0.puffState) {
         case 0 -> this.small;
         case 1 -> this.mid;
         default -> this.big;
      };
      super.submit($$0, $$1, $$2, $$3);
   }

   public void extractRenderState(Pufferfish $$0, PufferfishRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.puffState = $$0.getPuffState();
   }

   protected void setupRotations(PufferfishRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      $$1.translate(0.0F, Mth.cos($$0.ageInTicks * 0.05F) * 0.08F, 0.0F);
      super.setupRotations($$0, $$1, $$2, $$3);
   }
}
