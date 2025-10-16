package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.DecoratedPotRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class DecoratedPotRenderer implements BlockEntityRenderer<DecoratedPotBlockEntity, DecoratedPotRenderState> {
   private final MaterialSet materials;
   private static final String NECK = "neck";
   private static final String FRONT = "front";
   private static final String BACK = "back";
   private static final String LEFT = "left";
   private static final String RIGHT = "right";
   private static final String TOP = "top";
   private static final String BOTTOM = "bottom";
   private final ModelPart neck;
   private final ModelPart frontSide;
   private final ModelPart backSide;
   private final ModelPart leftSide;
   private final ModelPart rightSide;
   private final ModelPart top;
   private final ModelPart bottom;
   private static final float WOBBLE_AMPLITUDE = 0.125F;

   public DecoratedPotRenderer(BlockEntityRendererProvider.Context $$0) {
      this($$0.entityModelSet(), $$0.materials());
   }

   public DecoratedPotRenderer(SpecialModelRenderer.BakingContext $$0) {
      this($$0.entityModelSet(), $$0.materials());
   }

   public DecoratedPotRenderer(EntityModelSet $$0, MaterialSet $$1) {
      this.materials = $$1;
      ModelPart $$2 = $$0.bakeLayer(ModelLayers.DECORATED_POT_BASE);
      this.neck = $$2.getChild("neck");
      this.top = $$2.getChild("top");
      this.bottom = $$2.getChild("bottom");
      ModelPart $$3 = $$0.bakeLayer(ModelLayers.DECORATED_POT_SIDES);
      this.frontSide = $$3.getChild("front");
      this.backSide = $$3.getChild("back");
      this.leftSide = $$3.getChild("left");
      this.rightSide = $$3.getChild("right");
   }

   public static LayerDefinition createBaseLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      CubeDeformation $$2 = new CubeDeformation(0.2F);
      CubeDeformation $$3 = new CubeDeformation(-0.1F);
      $$1.addOrReplaceChild(
         "neck",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(4.0F, 17.0F, 4.0F, 8.0F, 3.0F, 8.0F, $$3)
            .texOffs(0, 5)
            .addBox(5.0F, 20.0F, 5.0F, 6.0F, 1.0F, 6.0F, $$2),
         PartPose.offsetAndRotation(0.0F, 37.0F, 16.0F, (float) Math.PI, 0.0F, 0.0F)
      );
      CubeListBuilder $$4 = CubeListBuilder.create().texOffs(-14, 13).addBox(0.0F, 0.0F, 0.0F, 14.0F, 0.0F, 14.0F);
      $$1.addOrReplaceChild("top", $$4, PartPose.offsetAndRotation(1.0F, 16.0F, 1.0F, 0.0F, 0.0F, 0.0F));
      $$1.addOrReplaceChild("bottom", $$4, PartPose.offsetAndRotation(1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create($$0, 32, 32);
   }

   public static LayerDefinition createSidesLayer() {
      MeshDefinition $$0 = new MeshDefinition();
      PartDefinition $$1 = $$0.getRoot();
      CubeListBuilder $$2 = CubeListBuilder.create().texOffs(1, 0).addBox(0.0F, 0.0F, 0.0F, 14.0F, 16.0F, 0.0F, EnumSet.of(Direction.NORTH));
      $$1.addOrReplaceChild("back", $$2, PartPose.offsetAndRotation(15.0F, 16.0F, 1.0F, 0.0F, 0.0F, (float) Math.PI));
      $$1.addOrReplaceChild("left", $$2, PartPose.offsetAndRotation(1.0F, 16.0F, 1.0F, 0.0F, (float) (-Math.PI / 2), (float) Math.PI));
      $$1.addOrReplaceChild("right", $$2, PartPose.offsetAndRotation(15.0F, 16.0F, 15.0F, 0.0F, (float) (Math.PI / 2), (float) Math.PI));
      $$1.addOrReplaceChild("front", $$2, PartPose.offsetAndRotation(1.0F, 16.0F, 15.0F, (float) Math.PI, 0.0F, 0.0F));
      return LayerDefinition.create($$0, 16, 16);
   }

   private static Material getSideMaterial(Optional<Item> $$0) {
      if ($$0.isPresent()) {
         Material $$1 = Sheets.getDecoratedPotMaterial(DecoratedPotPatterns.getPatternFromItem((Item)$$0.get()));
         if ($$1 != null) {
            return $$1;
         }
      }

      return Sheets.DECORATED_POT_SIDE;
   }

   public DecoratedPotRenderState createRenderState() {
      return new DecoratedPotRenderState();
   }

   public void extractRenderState(
      DecoratedPotBlockEntity $$0, DecoratedPotRenderState $$1, float $$2, Vec3 $$3, @Nullable ModelFeatureRenderer.CrumblingOverlay $$4
   ) {
      BlockEntityRenderer.super.extractRenderState($$0, $$1, $$2, $$3, $$4);
      $$1.decorations = $$0.getDecorations();
      $$1.direction = $$0.getDirection();
      DecoratedPotBlockEntity.WobbleStyle $$5 = $$0.lastWobbleStyle;
      if ($$5 != null && $$0.getLevel() != null) {
         $$1.wobbleProgress = ((float)($$0.getLevel().getGameTime() - $$0.wobbleStartedAtTick) + $$2) / (float)$$5.duration;
      } else {
         $$1.wobbleProgress = 0.0F;
      }
   }

   public void submit(DecoratedPotRenderState $$0, PoseStack $$1, SubmitNodeCollector $$2, CameraRenderState $$3) {
      $$1.pushPose();
      Direction $$4 = $$0.direction;
      $$1.translate(0.5, 0.0, 0.5);
      $$1.mulPose(Axis.YP.rotationDegrees(180.0F - $$4.toYRot()));
      $$1.translate(-0.5, 0.0, -0.5);
      if ($$0.wobbleProgress >= 0.0F && $$0.wobbleProgress <= 1.0F) {
         if ($$0.wobbleStyle == DecoratedPotBlockEntity.WobbleStyle.POSITIVE) {
            float $$5 = 0.015625F;
            float $$6 = $$0.wobbleProgress * (float) (Math.PI * 2);
            float $$7 = -1.5F * (Mth.cos($$6) + 0.5F) * Mth.sin($$6 / 2.0F);
            $$1.rotateAround(Axis.XP.rotation($$7 * 0.015625F), 0.5F, 0.0F, 0.5F);
            float $$8 = Mth.sin($$6);
            $$1.rotateAround(Axis.ZP.rotation($$8 * 0.015625F), 0.5F, 0.0F, 0.5F);
         } else {
            float $$9 = Mth.sin(-$$0.wobbleProgress * 3.0F * (float) Math.PI) * 0.125F;
            float $$10 = 1.0F - $$0.wobbleProgress;
            $$1.rotateAround(Axis.YP.rotation($$9 * $$10), 0.5F, 0.0F, 0.5F);
         }
      }

      this.submit($$1, $$2, $$0.lightCoords, OverlayTexture.NO_OVERLAY, $$0.decorations, 0);
      $$1.popPose();
   }

   public void submit(PoseStack $$0, SubmitNodeCollector $$1, int $$2, int $$3, PotDecorations $$4, int $$5) {
      RenderType $$6 = Sheets.DECORATED_POT_BASE.renderType(RenderType::entitySolid);
      TextureAtlasSprite $$7 = this.materials.get(Sheets.DECORATED_POT_BASE);
      $$1.submitModelPart(this.neck, $$0, $$6, $$2, $$3, $$7, false, false, -1, null, $$5);
      $$1.submitModelPart(this.top, $$0, $$6, $$2, $$3, $$7, false, false, -1, null, $$5);
      $$1.submitModelPart(this.bottom, $$0, $$6, $$2, $$3, $$7, false, false, -1, null, $$5);
      Material $$8 = getSideMaterial($$4.front());
      $$1.submitModelPart(this.frontSide, $$0, $$8.renderType(RenderType::entitySolid), $$2, $$3, this.materials.get($$8), false, false, -1, null, $$5);
      Material $$9 = getSideMaterial($$4.back());
      $$1.submitModelPart(this.backSide, $$0, $$9.renderType(RenderType::entitySolid), $$2, $$3, this.materials.get($$9), false, false, -1, null, $$5);
      Material $$10 = getSideMaterial($$4.left());
      $$1.submitModelPart(this.leftSide, $$0, $$10.renderType(RenderType::entitySolid), $$2, $$3, this.materials.get($$10), false, false, -1, null, $$5);
      Material $$11 = getSideMaterial($$4.right());
      $$1.submitModelPart(this.rightSide, $$0, $$11.renderType(RenderType::entitySolid), $$2, $$3, this.materials.get($$11), false, false, -1, null, $$5);
   }

   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      this.neck.getExtentsForGui($$1, $$0);
      this.top.getExtentsForGui($$1, $$0);
      this.bottom.getExtentsForGui($$1, $$0);
   }
}
