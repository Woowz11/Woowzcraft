package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.WitherSkullRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.WitherSkull;

public class WitherSkullRenderer extends EntityRenderer<WitherSkull, WitherSkullRenderState> {
   private static final ResourceLocation WITHER_INVULNERABLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
   private static final ResourceLocation WITHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/wither/wither.png");
   private final SkullModel model;

   public WitherSkullRenderer(EntityRendererProvider.Context $$0) {
      super($$0);
      this.model = new SkullModel($$0.bakeLayer(ModelLayers.WITHER_SKULL));
   }

   public static LayerDefinition createSkullLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 35).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      return LayerDefinition.create($$0, 64, 64);
   }

   protected int getBlockLightLevel(WitherSkull $$0, BlockPos $$1) {
      return 15;
   }

   public void submit(WitherSkullRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      $$1.scale(-1.0F, -1.0F, 1.0F);
      $$2.submitModel(
         this.model,
         $$0.modelState,
         $$1,
         this.model.renderType(this.getTextureLocation($$0)),
         $$0.lightCoords,
         OverlayTexture.NO_OVERLAY,
         $$0.outlineColor,
         null
      );
      $$1.popPose();
      super.submit($$0, $$1, $$2, $$3);
   }

   private ResourceLocation getTextureLocation(WitherSkullRenderState $$0) {
      return $$0.isDangerous ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
   }

   public WitherSkullRenderState createRenderState() {
      return new WitherSkullRenderState();
   }

   public void extractRenderState(WitherSkull $$0, WitherSkullRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.isDangerous = $$0.isDangerous();
      $$1.modelState.animationPos = 0.0F;
      $$1.modelState.yRot = $$0.getYRot($$2);
      $$1.modelState.xRot = $$0.getXRot($$2);
   }
}
