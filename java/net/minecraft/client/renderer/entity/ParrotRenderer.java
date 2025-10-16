package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ParrotModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.ParrotRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Parrot;

public class ParrotRenderer extends MobRenderer<Parrot, ParrotRenderState, ParrotModel> {
   private static final ResourceLocation RED_BLUE = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_red_blue.png");
   private static final ResourceLocation BLUE = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_blue.png");
   private static final ResourceLocation GREEN = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_green.png");
   private static final ResourceLocation YELLOW_BLUE = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_yellow_blue.png");
   private static final ResourceLocation GREY = ResourceLocation.withDefaultNamespace("textures/entity/parrot/parrot_grey.png");

   public ParrotRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new ParrotModel($$0.bakeLayer(ModelLayers.PARROT)), 0.3F);
   }

   public ResourceLocation getTextureLocation(ParrotRenderState $$0) {
      return getVariantTexture($$0.variant);
   }

   public ParrotRenderState createRenderState() {
      return new ParrotRenderState();
   }

   public void extractRenderState(Parrot $$0, ParrotRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.variant = $$0.getVariant();
      float $$3 = Mth.lerp($$2, $$0.oFlap, $$0.flap);
      float $$4 = Mth.lerp($$2, $$0.oFlapSpeed, $$0.flapSpeed);
      $$1.flapAngle = (Mth.sin($$3) + 1.0F) * $$4;
      $$1.pose = ParrotModel.getPose($$0);
   }

   public static ResourceLocation getVariantTexture(Parrot.Variant $$0) {
      return switch($$0) {
         case RED_BLUE -> RED_BLUE;
         case BLUE -> BLUE;
         case GREEN -> GREEN;
         case YELLOW_BLUE -> YELLOW_BLUE;
         case GRAY -> GREY;
         default -> throw new MatchException(null, null);
      };
   }
}
