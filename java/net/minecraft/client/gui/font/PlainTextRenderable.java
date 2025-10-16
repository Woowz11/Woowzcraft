package net.minecraft.client.gui.font;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

public interface PlainTextRenderable extends TextRenderable {
   @Override
   default void render(Matrix4f $$0, VertexConsumer $$1, int $$2, boolean $$3) {
      float $$4 = 0.0F;
      if (this.shadowColor() != 0) {
         this.renderSprite($$0, $$1, $$2, this.x() + this.shadowOffset(), this.y() + this.shadowOffset(), 0.0F, this.shadowColor());
         if (!$$3) {
            $$4 += 0.03F;
         }
      }

      this.renderSprite($$0, $$1, $$2, this.x(), this.y(), $$4, this.color());
   }

   void renderSprite(Matrix4f var1, VertexConsumer var2, int var3, float var4, float var5, float var6, int var7);

   float x();

   float y();

   int color();

   int shadowColor();

   float shadowOffset();
}
