package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.RabbitModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Rabbit;

public class RabbitRenderer extends AgeableMobRenderer<Rabbit, RabbitRenderState, RabbitModel> {
   private static final ResourceLocation RABBIT_BROWN_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/brown.png");
   private static final ResourceLocation RABBIT_WHITE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/white.png");
   private static final ResourceLocation RABBIT_BLACK_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/black.png");
   private static final ResourceLocation RABBIT_GOLD_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/gold.png");
   private static final ResourceLocation RABBIT_SALT_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/salt.png");
   private static final ResourceLocation RABBIT_WHITE_SPLOTCHED_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/white_splotched.png");
   private static final ResourceLocation RABBIT_TOAST_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/toast.png");
   private static final ResourceLocation RABBIT_EVIL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/rabbit/caerbannog.png");

   public RabbitRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new RabbitModel($$0.bakeLayer(ModelLayers.RABBIT)), new RabbitModel($$0.bakeLayer(ModelLayers.RABBIT_BABY)), 0.3F);
   }

   public ResourceLocation getTextureLocation(RabbitRenderState $$0) {
      if ($$0.isToast) {
         return RABBIT_TOAST_LOCATION;
      } else {
         return switch($$0.variant) {
            case BROWN -> RABBIT_BROWN_LOCATION;
            case WHITE -> RABBIT_WHITE_LOCATION;
            case BLACK -> RABBIT_BLACK_LOCATION;
            case GOLD -> RABBIT_GOLD_LOCATION;
            case SALT -> RABBIT_SALT_LOCATION;
            case WHITE_SPLOTCHED -> RABBIT_WHITE_SPLOTCHED_LOCATION;
            case EVIL -> RABBIT_EVIL_LOCATION;
            default -> throw new MatchException(null, null);
         };
      }
   }

   public RabbitRenderState createRenderState() {
      return new RabbitRenderState();
   }

   public void extractRenderState(Rabbit $$0, RabbitRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.jumpCompletion = $$0.getJumpCompletion($$2);
      $$1.isToast = checkMagicName($$0, "Toast");
      $$1.variant = $$0.getVariant();
   }
}
