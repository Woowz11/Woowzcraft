package net.minecraft.client.gui.render.state.pip;

import javax.annotation.Nullable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.model.BannerFlagModel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public record GuiBannerResultRenderState(
   BannerFlagModel flag,
   DyeColor baseColor,
   BannerPatternLayers resultBannerPatterns,
   int x0,
   int y0,
   int x1,
   int y1,
   @Nullable ScreenRectangle scissorArea,
   @Nullable ScreenRectangle bounds
) implements PictureInPictureRenderState {
   public GuiBannerResultRenderState(
      BannerFlagModel $$0, DyeColor $$1, BannerPatternLayers $$2, int $$3, int $$4, int $$5, int $$6, @Nullable ScreenRectangle $$7
   ) {
      this($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, PictureInPictureRenderState.getBounds($$3, $$4, $$5, $$6, $$7));
   }

   @Override
   public float scale() {
      return 16.0F;
   }
}
