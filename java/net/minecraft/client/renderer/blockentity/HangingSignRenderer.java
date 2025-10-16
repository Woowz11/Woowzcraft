package net.minecraft.client.renderer.blockentity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;

public class HangingSignRenderer extends AbstractSignRenderer {
   private static final String PLANK = "plank";
   private static final String V_CHAINS = "vChains";
   private static final String NORMAL_CHAINS = "normalChains";
   private static final String CHAIN_L_1 = "chainL1";
   private static final String CHAIN_L_2 = "chainL2";
   private static final String CHAIN_R_1 = "chainR1";
   private static final String CHAIN_R_2 = "chainR2";
   private static final String BOARD = "board";
   public static final float MODEL_RENDER_SCALE = 1.0F;
   private static final float TEXT_RENDER_SCALE = 0.9F;
   private static final Vec3 TEXT_OFFSET = new Vec3(0.0, -0.32F, 0.073F);
   private final Map<HangingSignRenderer.ModelKey, Model.Simple> hangingSignModels;

   public HangingSignRenderer(BlockEntityRendererProvider.Context $$0) {
      super($$0);
      Stream<HangingSignRenderer.ModelKey> $$1 = WoodType.values()
         .flatMap($$0x -> Arrays.stream(HangingSignRenderer.AttachmentType.values()).map($$1x -> new HangingSignRenderer.ModelKey($$0x, $$1x)));
      this.hangingSignModels = (Map)$$1.collect(
         ImmutableMap.toImmutableMap($$0x -> $$0x, $$1x -> createSignModel($$0.entityModelSet(), $$1x.woodType, $$1x.attachmentType))
      );
   }

   public static Model.Simple createSignModel(EntityModelSet $$0, WoodType $$1, HangingSignRenderer.AttachmentType $$2) {
      return new Model.Simple($$0.bakeLayer(ModelLayers.createHangingSignModelName($$1, $$2)), RenderType::entityCutoutNoCull);
   }

   @Override
   protected float getSignModelRenderScale() {
      return 1.0F;
   }

   @Override
   protected float getSignTextRenderScale() {
      return 0.9F;
   }

   public static void translateBase(PoseStack $$0, float $$1) {
      $$0.translate(0.5, 0.9375, 0.5);
      $$0.mulPose(Axis.YP.rotationDegrees($$1));
      $$0.translate(0.0F, -0.3125F, 0.0F);
   }

   @Override
   protected void translateSign(PoseStack $$0, float $$1, BlockState $$2) {
      translateBase($$0, $$1);
   }

   @Override
   protected Model.Simple getSignModel(BlockState $$0, WoodType $$1) {
      HangingSignRenderer.AttachmentType $$2 = HangingSignRenderer.AttachmentType.byBlockState($$0);
      return (Model.Simple)this.hangingSignModels.get(new HangingSignRenderer.ModelKey($$1, $$2));
   }

   @Override
   protected Material getSignMaterial(WoodType $$0) {
      return Sheets.getHangingSignMaterial($$0);
   }

   @Override
   protected Vec3 getTextOffset() {
      return TEXT_OFFSET;
   }

   public static void submitSpecial(MaterialSet $$0, PoseStack $$1, SubmitNodeCollector $$2, int $$3, int $$4, Model.Simple $$5, Material $$6) {
      $$1.pushPose();
      translateBase($$1, 0.0F);
      $$1.scale(1.0F, -1.0F, -1.0F);
      $$2.submitModel($$5, Unit.INSTANCE, $$1, $$6.renderType($$5::renderType), $$3, $$4, -1, $$0.get($$6), OverlayTexture.NO_OVERLAY, null);
      $$1.popPose();
   }

   public static LayerDefinition createHangingSignLayer(HangingSignRenderer.AttachmentType $$0) {
      MeshDefinition $$1 = new MeshDefinition();
      PartDefinition $$2 = $$1.getRoot();
      $$2.addOrReplaceChild("board", CubeListBuilder.create().texOffs(0, 12).addBox(-7.0F, 0.0F, -1.0F, 14.0F, 10.0F, 2.0F), PartPose.ZERO);
      if ($$0 == HangingSignRenderer.AttachmentType.WALL) {
         $$2.addOrReplaceChild("plank", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -6.0F, -2.0F, 16.0F, 2.0F, 4.0F), PartPose.ZERO);
      }

      if ($$0 == HangingSignRenderer.AttachmentType.WALL || $$0 == HangingSignRenderer.AttachmentType.CEILING) {
         PartDefinition $$3 = $$2.addOrReplaceChild("normalChains", CubeListBuilder.create(), PartPose.ZERO);
         $$3.addOrReplaceChild(
            "chainL1",
            CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
         );
         $$3.addOrReplaceChild(
            "chainL2",
            CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
         );
         $$3.addOrReplaceChild(
            "chainR1",
            CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
         );
         $$3.addOrReplaceChild(
            "chainR2",
            CubeListBuilder.create().texOffs(6, 6).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F),
            PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
         );
      }

      if ($$0 == HangingSignRenderer.AttachmentType.CEILING_MIDDLE) {
         $$2.addOrReplaceChild("vChains", CubeListBuilder.create().texOffs(14, 6).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 0.0F), PartPose.ZERO);
      }

      return LayerDefinition.create($$1, 64, 32);
   }

   public static enum AttachmentType implements StringRepresentable {
      WALL("wall"),
      CEILING("ceiling"),
      CEILING_MIDDLE("ceiling_middle");

      private final String name;

      private AttachmentType(final String param3) {
         this.name = $$0;
      }

      public static HangingSignRenderer.AttachmentType byBlockState(BlockState $$0) {
         if ($$0.getBlock() instanceof CeilingHangingSignBlock) {
            return $$0.getValue(BlockStateProperties.ATTACHED) ? CEILING_MIDDLE : CEILING;
         } else {
            return WALL;
         }
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }
   }

   public static record ModelKey(WoodType woodType, HangingSignRenderer.AttachmentType attachmentType) {
      final WoodType woodType;
      final HangingSignRenderer.AttachmentType attachmentType;
   }
}
