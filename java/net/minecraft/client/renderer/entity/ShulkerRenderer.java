package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.client.model.ShulkerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.ShulkerRenderState;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ShulkerRenderer extends MobRenderer<Shulker, ShulkerRenderState, ShulkerModel> {
   private static final ResourceLocation DEFAULT_TEXTURE_LOCATION = Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION
      .texture()
      .withPath((UnaryOperator<String>)($$0 -> "textures/" + $$0 + ".png"));
   private static final ResourceLocation[] TEXTURE_LOCATION = (ResourceLocation[])Sheets.SHULKER_TEXTURE_LOCATION
      .stream()
      .map($$0 -> $$0.texture().withPath((UnaryOperator<String>)($$0x -> "textures/" + $$0x + ".png")))
      .toArray($$0 -> new ResourceLocation[$$0]);

   public ShulkerRenderer(EntityRendererProvider.Context $$0) {
      super($$0, new ShulkerModel($$0.bakeLayer(ModelLayers.SHULKER)), 0.0F);
   }

   public Vec3 getRenderOffset(ShulkerRenderState $$0) {
      return $$0.renderOffset;
   }

   public boolean shouldRender(Shulker $$0, Frustum $$1, double $$2, double $$3, double $$4) {
      if (super.shouldRender($$0, $$1, $$2, $$3, $$4)) {
         return true;
      } else {
         Vec3 $$5 = $$0.getRenderPosition(0.0F);
         if ($$5 == null) {
            return false;
         } else {
            EntityType<?> $$6 = $$0.getType();
            float $$7 = $$6.getHeight() / 2.0F;
            float $$8 = $$6.getWidth() / 2.0F;
            Vec3 $$9 = Vec3.atBottomCenterOf($$0.blockPosition());
            return $$1.isVisible(new AABB($$5.x, $$5.y + (double)$$7, $$5.z, $$9.x, $$9.y + (double)$$7, $$9.z).inflate((double)$$8, (double)$$7, (double)$$8));
         }
      }
   }

   public ResourceLocation getTextureLocation(ShulkerRenderState $$0) {
      return getTextureLocation($$0.color);
   }

   public ShulkerRenderState createRenderState() {
      return new ShulkerRenderState();
   }

   public void extractRenderState(Shulker $$0, ShulkerRenderState $$1, float $$2) {
      super.extractRenderState($$0, $$1, $$2);
      $$1.renderOffset = (Vec3)Objects.requireNonNullElse($$0.getRenderPosition($$2), Vec3.ZERO);
      $$1.color = $$0.getColor();
      $$1.peekAmount = $$0.getClientPeekAmount($$2);
      $$1.yHeadRot = $$0.yHeadRot;
      $$1.yBodyRot = $$0.yBodyRot;
      $$1.attachFace = $$0.getAttachFace();
   }

   public static ResourceLocation getTextureLocation(@Nullable DyeColor $$0) {
      return $$0 == null ? DEFAULT_TEXTURE_LOCATION : TEXTURE_LOCATION[$$0.getId()];
   }

   protected void setupRotations(ShulkerRenderState $$0, PoseStack $$1, float $$2, float $$3) {
      super.setupRotations($$0, $$1, $$2 + 180.0F, $$3);
      $$1.rotateAround($$0.attachFace.getOpposite().getRotation(), 0.0F, 0.5F, 0.0F);
   }
}
