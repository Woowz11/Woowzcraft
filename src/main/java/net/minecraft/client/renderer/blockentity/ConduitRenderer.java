package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MaterialMapper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.CondiutRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ConduitRenderer implements BlockEntityRenderer<ConduitBlockEntity, CondiutRenderState> {
   public static final MaterialMapper MAPPER = new MaterialMapper(TextureAtlas.LOCATION_BLOCKS, "entity/conduit");
   public static final Material SHELL_TEXTURE = MAPPER.defaultNamespaceApply("base");
   public static final Material ACTIVE_SHELL_TEXTURE = MAPPER.defaultNamespaceApply("cage");
   public static final Material WIND_TEXTURE = MAPPER.defaultNamespaceApply("wind");
   public static final Material VERTICAL_WIND_TEXTURE = MAPPER.defaultNamespaceApply("wind_vertical");
   public static final Material OPEN_EYE_TEXTURE = MAPPER.defaultNamespaceApply("open_eye");
   public static final Material CLOSED_EYE_TEXTURE = MAPPER.defaultNamespaceApply("closed_eye");
   private final MaterialSet materials;
   private final ModelPart eye;
   private final ModelPart wind;
   private final ModelPart shell;
   private final ModelPart cage;

   public ConduitRenderer(BlockEntityRendererProvider.Context $$0) {
      this.materials = $$0.materials();
      this.eye = $$0.bakeLayer(ModelLayers.CONDUIT_EYE);
      this.wind = $$0.bakeLayer(ModelLayers.CONDUIT_WIND);
      this.shell = $$0.bakeLayer(ModelLayers.CONDUIT_SHELL);
      this.cage = $$0.bakeLayer(ModelLayers.CONDUIT_CAGE);
   }

   public static LayerDefinition createEyeLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild(
         "eye", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.ZERO
      );
      return LayerDefinition.create($$0, 16, 16);
   }

   public static LayerDefinition createWindLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("wind", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.ZERO);
      return LayerDefinition.create($$0, 64, 32);
   }

   public static LayerDefinition createShellLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
      return LayerDefinition.create($$0, 32, 16);
   }

   public static LayerDefinition createCageLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      $$1.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      return LayerDefinition.create($$0, 32, 16);
   }

   public CondiutRenderState createRenderState() {
      return new CondiutRenderState();
   }

   public void extractRenderState(ConduitBlockEntity $$0, CondiutRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.isActive = $$0.isActive();
      $$1.activeRotation = $$0.getActiveRotation($$0.isActive() ? $$2 : 0.0F);
      $$1.animTime = (float)$$0.tickCount + $$2;
      $$1.animationPhase = $$0.tickCount / 66 % 3;
      $$1.isHunting = $$0.isHunting();
   }

   public void submit(CondiutRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      if (!$$0.isActive) {
         $$1.pushPose();
         $$1.translate(0.5F, 0.5F, 0.5F);
         $$1.mulPose(new Quaternionf().rotationY($$0.activeRotation * (float) (Math.PI / 180.0)));
         $$2.submitModelPart(
            this.shell,
            $$1,
            SHELL_TEXTURE.renderType(RenderType::entitySolid),
            $$0.lightCoords,
            OverlayTexture.NO_OVERLAY,
            this.materials.get(SHELL_TEXTURE),
            -1,
            $$0.breakProgress
         );
         $$1.popPose();
      } else {
         float $$4 = $$0.activeRotation * (180.0F / (float)Math.PI);
         float $$5 = Mth.sin($$0.animTime * 0.1F) / 2.0F + 0.5F;
         $$5 = $$5 * $$5 + $$5;
         $$1.pushPose();
         $$1.translate(0.5F, 0.3F + $$5 * 0.2F, 0.5F);
         Vector3f $$6 = new Vector3f(0.5F, 1.0F, 0.5F).normalize();
         $$1.mulPose(new Quaternionf().rotationAxis($$4 * (float) (Math.PI / 180.0), $$6));
         $$2.submitModelPart(
            this.cage,
            $$1,
            ACTIVE_SHELL_TEXTURE.renderType(RenderType::entityCutoutNoCull),
            $$0.lightCoords,
            OverlayTexture.NO_OVERLAY,
            this.materials.get(ACTIVE_SHELL_TEXTURE),
            -1,
            $$0.breakProgress
         );
         $$1.popPose();
         $$1.pushPose();
         $$1.translate(0.5F, 0.5F, 0.5F);
         if ($$0.animationPhase == 1) {
            $$1.mulPose(new Quaternionf().rotationX((float) (Math.PI / 2)));
         } else if ($$0.animationPhase == 2) {
            $$1.mulPose(new Quaternionf().rotationZ((float) (Math.PI / 2)));
         }

         Material $$7 = $$0.animationPhase == 1 ? VERTICAL_WIND_TEXTURE : WIND_TEXTURE;
         RenderType $$8 = $$7.renderType(RenderType::entityCutoutNoCull);
         TextureAtlasSprite $$9 = this.materials.get($$7);
         $$2.submitModelPart(this.wind, $$1, $$8, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$9);
         $$1.popPose();
         $$1.pushPose();
         $$1.translate(0.5F, 0.5F, 0.5F);
         $$1.scale(0.875F, 0.875F, 0.875F);
         $$1.mulPose(new Quaternionf().rotationXYZ((float) Math.PI, 0.0F, (float) Math.PI));
         $$2.submitModelPart(this.wind, $$1, $$8, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$9);
         $$1.popPose();
         $$1.pushPose();
         $$1.translate(0.5F, 0.3F + $$5 * 0.2F, 0.5F);
         $$1.scale(0.5F, 0.5F, 0.5F);
         $$1.mulPose($$3.orientation);
         $$1.mulPose(new Quaternionf().rotationZ((float) Math.PI).rotateY((float) Math.PI));
         float $$10 = 1.3333334F;
         $$1.scale(1.3333334F, 1.3333334F, 1.3333334F);
         Material $$11 = $$0.isHunting ? OPEN_EYE_TEXTURE : CLOSED_EYE_TEXTURE;
         $$2.submitModelPart(
            this.eye, $$1, $$11.renderType(RenderType::entityCutoutNoCull), $$0.lightCoords, OverlayTexture.NO_OVERLAY, this.materials.get($$11)
         );
         $$1.popPose();
      }
   }
}
