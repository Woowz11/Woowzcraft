package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

public class ScreenEffectRenderer {
   private static final ResourceLocation UNDERWATER_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/underwater.png");
   private final Minecraft minecraft;
   private final MaterialSet materials;
   private final MultiBufferSource bufferSource;
   public static final int ITEM_ACTIVATION_ANIMATION_LENGTH = 40;
   @Nullable
   private ItemStack itemActivationItem;
   private int itemActivationTicks;
   private float itemActivationOffX;
   private float itemActivationOffY;

   public ScreenEffectRenderer(Minecraft $$0, MaterialSet $$1, MultiBufferSource $$2) {
      this.minecraft = $$0;
      this.materials = $$1;
      this.bufferSource = $$2;
   }

   public void tick() {
      if (this.itemActivationTicks > 0) {
         --this.itemActivationTicks;
         if (this.itemActivationTicks == 0) {
            this.itemActivationItem = null;
         }
      }
   }

   public void renderScreenEffect(boolean $$0, float $$1, SubmitNodeCollector $$2) {
      PoseStack $$3 = new PoseStack();
      Player $$4 = this.minecraft.player;
      if (this.minecraft.options.getCameraType().isFirstPerson() && !$$0) {
         if (!$$4.noPhysics) {
            BlockState $$5 = getViewBlockingState($$4);
            if ($$5 != null) {
               renderTex(this.minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon($$5), $$3, this.bufferSource);
            }
         }

         if (!this.minecraft.player.isSpectator()) {
            if (this.minecraft.player.isEyeInFluid(FluidTags.WATER)) {
               renderWater(this.minecraft, $$3, this.bufferSource);
            }

            if (this.minecraft.player.isOnFire()) {
               TextureAtlasSprite $$6 = this.materials.get(ModelBakery.FIRE_1);
               renderFire($$3, this.bufferSource, $$6);
            }
         }
      }

      if (!this.minecraft.options.hideGui) {
         this.renderItemActivationAnimation($$3, $$1, $$2);
      }
   }

   private void renderItemActivationAnimation(PoseStack $$0, float $$1, SubmitNodeCollector $$2) {
      if (this.itemActivationItem != null && this.itemActivationTicks > 0) {
         int $$3 = 40 - this.itemActivationTicks;
         float $$4 = ((float)$$3 + $$1) / 40.0F;
         float $$5 = $$4 * $$4;
         float $$6 = $$4 * $$5;
         float $$7 = 10.25F * $$6 * $$5 - 24.95F * $$5 * $$5 + 25.5F * $$6 - 13.8F * $$5 + 4.0F * $$4;
         float $$8 = $$7 * (float) Math.PI;
         float $$9 = (float)this.minecraft.getWindow().getWidth() / (float)this.minecraft.getWindow().getHeight();
         float $$10 = this.itemActivationOffX * 0.3F * $$9;
         float $$11 = this.itemActivationOffY * 0.3F;
         $$0.pushPose();
         $$0.translate($$10 * Mth.abs(Mth.sin($$8 * 2.0F)), $$11 * Mth.abs(Mth.sin($$8 * 2.0F)), -10.0F + 9.0F * Mth.sin($$8));
         float $$12 = 0.8F;
         $$0.scale(0.8F, 0.8F, 0.8F);
         $$0.mulPose(Axis.YP.rotationDegrees(900.0F * Mth.abs(Mth.sin($$8))));
         $$0.mulPose(Axis.XP.rotationDegrees(6.0F * Mth.cos($$4 * 8.0F)));
         $$0.mulPose(Axis.ZP.rotationDegrees(6.0F * Mth.cos($$4 * 8.0F)));
         this.minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
         ItemStackRenderState $$13 = new ItemStackRenderState();
         this.minecraft.getItemModelResolver().updateForTopItem($$13, this.itemActivationItem, ItemDisplayContext.FIXED, this.minecraft.level, null, 0);
         $$13.submit($$0, $$2, 15728880, OverlayTexture.NO_OVERLAY, 0);
         $$0.popPose();
      }
   }

   public void resetItemActivation() {
      this.itemActivationItem = null;
   }

   public void displayItemActivation(ItemStack $$0, RandomSource $$1) {
      this.itemActivationItem = $$0;
      this.itemActivationTicks = 40;
      this.itemActivationOffX = $$1.nextFloat() * 2.0F - 1.0F;
      this.itemActivationOffY = $$1.nextFloat() * 2.0F - 1.0F;
   }

   @Nullable
   private static BlockState getViewBlockingState(Player $$0) {
      BlockPos.MutableBlockPos $$1 = new BlockPos.MutableBlockPos();

      for(int $$2 = 0; $$2 < 8; ++$$2) {
         double $$3 = $$0.getX() + (double)(((float)(($$2 >> 0) % 2) - 0.5F) * $$0.getBbWidth() * 0.8F);
         double $$4 = $$0.getEyeY() + (double)(((float)(($$2 >> 1) % 2) - 0.5F) * 0.1F * $$0.getScale());
         double $$5 = $$0.getZ() + (double)(((float)(($$2 >> 2) % 2) - 0.5F) * $$0.getBbWidth() * 0.8F);
         $$1.set($$3, $$4, $$5);
         BlockState $$6 = $$0.level().getBlockState($$1);
         if ($$6.getRenderShape() != RenderShape.INVISIBLE && $$6.isViewBlocking($$0.level(), $$1)) {
            return $$6;
         }
      }

      return null;
   }

   private static void renderTex(TextureAtlasSprite $$0, PoseStack $$1, MultiBufferSource $$2) {
      float $$3 = 0.1F;
      int $$4 = ARGB.colorFromFloat(1.0F, 0.1F, 0.1F, 0.1F);
      float $$5 = -1.0F;
      float $$6 = 1.0F;
      float $$7 = -1.0F;
      float $$8 = 1.0F;
      float $$9 = -0.5F;
      float $$10 = $$0.getU0();
      float $$11 = $$0.getU1();
      float $$12 = $$0.getV0();
      float $$13 = $$0.getV1();
      Matrix4f $$14 = $$1.last().pose();
      VertexConsumer $$15 = $$2.getBuffer(RenderType.blockScreenEffect($$0.atlasLocation()));
      $$15.addVertex($$14, -1.0F, -1.0F, -0.5F).setUv($$11, $$13).setColor($$4);
      $$15.addVertex($$14, 1.0F, -1.0F, -0.5F).setUv($$10, $$13).setColor($$4);
      $$15.addVertex($$14, 1.0F, 1.0F, -0.5F).setUv($$10, $$12).setColor($$4);
      $$15.addVertex($$14, -1.0F, 1.0F, -0.5F).setUv($$11, $$12).setColor($$4);
   }

   private static void renderWater(Minecraft $$0, PoseStack $$1, MultiBufferSource $$2) {
      BlockPos $$3 = BlockPos.containing($$0.player.getX(), $$0.player.getEyeY(), $$0.player.getZ());
      float $$4 = LightTexture.getBrightness($$0.player.level().dimensionType(), $$0.player.level().getMaxLocalRawBrightness($$3));
      int $$5 = ARGB.colorFromFloat(0.1F, $$4, $$4, $$4);
      float $$6 = 4.0F;
      float $$7 = -1.0F;
      float $$8 = 1.0F;
      float $$9 = -1.0F;
      float $$10 = 1.0F;
      float $$11 = -0.5F;
      float $$12 = -$$0.player.getYRot() / 64.0F;
      float $$13 = $$0.player.getXRot() / 64.0F;
      Matrix4f $$14 = $$1.last().pose();
      VertexConsumer $$15 = $$2.getBuffer(RenderType.blockScreenEffect(UNDERWATER_LOCATION));
      $$15.addVertex($$14, -1.0F, -1.0F, -0.5F).setUv(4.0F + $$12, 4.0F + $$13).setColor($$5);
      $$15.addVertex($$14, 1.0F, -1.0F, -0.5F).setUv(0.0F + $$12, 4.0F + $$13).setColor($$5);
      $$15.addVertex($$14, 1.0F, 1.0F, -0.5F).setUv(0.0F + $$12, 0.0F + $$13).setColor($$5);
      $$15.addVertex($$14, -1.0F, 1.0F, -0.5F).setUv(4.0F + $$12, 0.0F + $$13).setColor($$5);
   }

   private static void renderFire(PoseStack $$0, MultiBufferSource $$1, TextureAtlasSprite $$2) {
      VertexConsumer $$3 = $$1.getBuffer(RenderType.fireScreenEffect($$2.atlasLocation()));
      float $$4 = $$2.getU0();
      float $$5 = $$2.getU1();
      float $$6 = ($$4 + $$5) / 2.0F;
      float $$7 = $$2.getV0();
      float $$8 = $$2.getV1();
      float $$9 = ($$7 + $$8) / 2.0F;
      float $$10 = $$2.uvShrinkRatio();
      float $$11 = Mth.lerp($$10, $$4, $$6);
      float $$12 = Mth.lerp($$10, $$5, $$6);
      float $$13 = Mth.lerp($$10, $$7, $$9);
      float $$14 = Mth.lerp($$10, $$8, $$9);
      float $$15 = 1.0F;

      for(int $$16 = 0; $$16 < 2; ++$$16) {
         $$0.pushPose();
         float $$17 = -0.5F;
         float $$18 = 0.5F;
         float $$19 = -0.5F;
         float $$20 = 0.5F;
         float $$21 = -0.5F;
         $$0.translate((float)(-($$16 * 2 - 1)) * 0.24F, -0.3F, 0.0F);
         $$0.mulPose(Axis.YP.rotationDegrees((float)($$16 * 2 - 1) * 10.0F));
         Matrix4f $$22 = $$0.last().pose();
         $$3.addVertex($$22, -0.5F, -0.5F, -0.5F).setUv($$12, $$14).setColor(1.0F, 1.0F, 1.0F, 0.9F);
         $$3.addVertex($$22, 0.5F, -0.5F, -0.5F).setUv($$11, $$14).setColor(1.0F, 1.0F, 1.0F, 0.9F);
         $$3.addVertex($$22, 0.5F, 0.5F, -0.5F).setUv($$11, $$13).setColor(1.0F, 1.0F, 1.0F, 0.9F);
         $$3.addVertex($$22, -0.5F, 0.5F, -0.5F).setUv($$12, $$13).setColor(1.0F, 1.0F, 1.0F, 0.9F);
         $$0.popPose();
      }
   }
}
