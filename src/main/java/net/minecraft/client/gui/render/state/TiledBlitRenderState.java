package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;

public record TiledBlitRenderState(
   RenderPipeline pipeline,
   TextureSetup textureSetup,
   Matrix3x2f pose,
   int tileWidth,
   int tileHeight,
   int x0,
   int y0,
   int x1,
   int y1,
   float u0,
   float u1,
   float v0,
   float v1,
   int color,
   @Nullable ScreenRectangle scissorArea,
   @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {
   public TiledBlitRenderState(
      RenderPipeline $$0,
      TextureSetup $$1,
      Matrix3x2f $$2,
      int $$3,
      int $$4,
      int $$5,
      int $$6,
      int $$7,
      int $$8,
      float $$9,
      float $$10,
      float $$11,
      float $$12,
      int $$13,
      @Nullable ScreenRectangle $$14
   ) {
      this($$0, $$1, $$2, $$3, $$4, $$5, $$6, $$7, $$8, $$9, $$10, $$11, $$12, $$13, $$14, getBounds($$5, $$6, $$7, $$8, $$2, $$14));
   }

   @Override
   public void buildVertices(VertexConsumer $$0) {
      int $$1 = this.x1() - this.x0();
      int $$2 = this.y1() - this.y0();

      for(int $$3 = 0; $$3 < $$1; $$3 += this.tileWidth()) {
         int $$4 = $$1 - $$3;
         int $$5;
         float $$6;
         if (this.tileWidth() <= $$4) {
            $$5 = this.tileWidth();
            $$6 = this.u1();
         } else {
            $$5 = $$4;
            $$6 = Mth.lerp((float)$$4 / (float)this.tileWidth(), this.u0(), this.u1());
         }

         for(int $$9 = 0; $$9 < $$2; $$9 += this.tileHeight()) {
            int $$10 = $$2 - $$9;
            int $$11;
            float $$12;
            if (this.tileHeight() <= $$10) {
               $$11 = this.tileHeight();
               $$12 = this.v1();
            } else {
               $$11 = $$10;
               $$12 = Mth.lerp((float)$$10 / (float)this.tileHeight(), this.v0(), this.v1());
            }

            int $$15 = this.x0() + $$3;
            int $$16 = this.x0() + $$3 + $$5;
            int $$17 = this.y0() + $$9;
            int $$18 = this.y0() + $$9 + $$11;
            $$0.addVertexWith2DPose(this.pose(), (float)$$15, (float)$$17).setUv(this.u0(), this.v0()).setColor(this.color());
            $$0.addVertexWith2DPose(this.pose(), (float)$$15, (float)$$18).setUv(this.u0(), $$12).setColor(this.color());
            $$0.addVertexWith2DPose(this.pose(), (float)$$16, (float)$$18).setUv($$6, $$12).setColor(this.color());
            $$0.addVertexWith2DPose(this.pose(), (float)$$16, (float)$$17).setUv($$6, this.v0()).setColor(this.color());
         }
      }
   }

   @Nullable
   private static ScreenRectangle getBounds(int $$0, int $$1, int $$2, int $$3, Matrix3x2f $$4, @Nullable ScreenRectangle $$5) {
      ScreenRectangle $$6 = new ScreenRectangle($$0, $$1, $$2 - $$0, $$3 - $$1).transformMaxBounds($$4);
      return $$5 != null ? $$5.intersection($$6) : $$6;
   }
}
