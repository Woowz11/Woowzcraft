package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.model.ShieldModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Vector3f;

public class ShieldSpecialRenderer implements SpecialModelRenderer<DataComponentMap> {
   private final MaterialSet materials;
   private final ShieldModel model;

   public ShieldSpecialRenderer(MaterialSet $$0, ShieldModel $$1) {
      this.materials = $$0;
      this.model = $$1;
   }

   @Nullable
   public DataComponentMap extractArgument(ItemStack $$0) {
      return $$0.immutableComponents();
   }

   public void submit(@Nullable DataComponentMap $$0, ItemDisplayContext $$1, PoseStack $$2, SubmitNodeCollector $$3, int $$4, int $$5, boolean $$6, int $$7) {
      BannerPatternLayers $$8 = $$0 != null ? $$0.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY) : BannerPatternLayers.EMPTY;
      DyeColor $$9 = $$0 != null ? $$0.get(DataComponents.BASE_COLOR) : null;
      boolean $$10 = !$$8.layers().isEmpty() || $$9 != null;
      $$2.pushPose();
      $$2.scale(1.0F, -1.0F, -1.0F);
      Material $$11 = $$10 ? ModelBakery.SHIELD_BASE : ModelBakery.NO_PATTERN_SHIELD;
      $$3.submitModelPart(
         this.model.handle(), $$2, this.model.renderType($$11.atlasLocation()), $$4, $$5, this.materials.get($$11), false, false, -1, null, $$7
      );
      if ($$10) {
         BannerRenderer.submitPatterns(
            this.materials,
            $$2,
            $$3,
            $$4,
            $$5,
            this.model,
            Unit.INSTANCE,
            $$11,
            false,
            (DyeColor)Objects.requireNonNullElse($$9, DyeColor.WHITE),
            $$8,
            $$6,
            null,
            $$7
         );
      } else {
         $$3.submitModelPart(
            this.model.plate(), $$2, this.model.renderType($$11.atlasLocation()), $$4, $$5, this.materials.get($$11), false, $$6, -1, null, $$7
         );
      }

      $$2.popPose();
   }

   @Override
   public void getExtents(Set<Vector3f> $$0) {
      PoseStack $$1 = new PoseStack();
      $$1.scale(1.0F, -1.0F, -1.0F);
      this.model.root().getExtentsForGui($$1, $$0);
   }

   public static record Unbaked() implements SpecialModelRenderer.Unbaked {
      public static final ShieldSpecialRenderer.Unbaked INSTANCE = new ShieldSpecialRenderer.Unbaked();
      public static final MapCodec<ShieldSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

      @Override
      public MapCodec<ShieldSpecialRenderer.Unbaked> type() {
         return MAP_CODEC;
      }

      @Override
      public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext $$0) {
         return new ShieldSpecialRenderer($$0.materials(), new ShieldModel($$0.entityModelSet().bakeLayer(ModelLayers.SHIELD)));
      }
   }
}
