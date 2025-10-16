package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;

public class SignRenderer extends AbstractSignRenderer {
   public static final float RENDER_SCALE = 0.6666667F;
   private static final Vec3 TEXT_OFFSET = new Vec3(0.0, 0.33333334F, 0.046666667F);
   private final Map<WoodType, SignRenderer.Models> signModels;

   public SignRenderer(BlockEntityRendererProvider.Context $$0) {
      super($$0);
      this.signModels = (Map)WoodType.values()
         .collect(
            ImmutableMap.toImmutableMap(
               $$0x -> $$0x,
               $$1 -> new SignRenderer.Models(createSignModel($$0.entityModelSet(), $$1, true), createSignModel($$0.entityModelSet(), $$1, false))
            )
         );
   }

   @Override
   protected Model.Simple getSignModel(BlockState $$0, WoodType $$1) {
      SignRenderer.Models $$2 = (SignRenderer.Models)this.signModels.get($$1);
      return $$0.getBlock() instanceof StandingSignBlock ? $$2.standing() : $$2.wall();
   }

   @Override
   protected Material getSignMaterial(WoodType $$0) {
      return Sheets.getSignMaterial($$0);
   }

   @Override
   protected float getSignModelRenderScale() {
      return 0.6666667F;
   }

   @Override
   protected float getSignTextRenderScale() {
      return 0.6666667F;
   }

   private static void translateBase(PoseStack $$0, float $$1) {
      $$0.translate(0.5F, 0.5F, 0.5F);
      $$0.mulPose(Axis.YP.rotationDegrees($$1));
   }

   @Override
   protected void translateSign(PoseStack $$0, float $$1, BlockState $$2) {
      translateBase($$0, $$1);
      if (!($$2.getBlock() instanceof StandingSignBlock)) {
         $$0.translate(0.0F, -0.3125F, -0.4375F);
      }
   }

   @Override
   protected Vec3 getTextOffset() {
      return TEXT_OFFSET;
   }

   public static void submitSpecial(MaterialSet $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, Model.Simple $$5, Material $$6) {
      $$1.pushPose();
      applyInHandTransforms($$1);
      $$2.submitModel($$5, Unit.INSTANCE, $$1, $$6.renderType($$5::renderType), $$3, $$4, -1, $$0.get($$6), 0, null);
      $$1.popPose();
   }

   public static void applyInHandTransforms(PoseStack $$0) {
      translateBase($$0, 0.0F);
      $$0.scale(0.6666667F, -0.6666667F, -0.6666667F);
   }

   public static Model.Simple createSignModel(EntityModelSet $$0, WoodType $$1, boolean $$2) {
      ModelLayerLocation $$3 = $$2 ? ModelLayers.createStandingSignModelName($$1) : ModelLayers.createWallSignModelName($$1);
      return new Model.Simple($$0.bakeLayer($$3), RenderType::entityCutoutNoCull);
   }

   public static LayerDefinition createSignLayer(boolean $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild("sign", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F), PartPose.ZERO);
      if ($$0) {
         $$2.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.ZERO);
      }

      return LayerDefinition.create($$1, 64, 32);
   }

   static record Models(Model.Simple standing, Model.Simple wall) {
   }
}
