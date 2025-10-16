package net.minecraft.client.renderer.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;

public class TextFeatureRenderer {
   public void render(SubmitNodeCollection $$0, MultiBufferSource.BufferSource $$1) {
      Font $$2 = Minecraft.getInstance().font;

      for(SubmitNodeStorage.TextSubmit $$3 : $$0.getTextSubmits()) {
         if ($$3.outlineColor() == 0) {
            $$2.drawInBatch(
               $$3.string(), $$3.x(), $$3.y(), $$3.color(), $$3.dropShadow(), $$3.pose(), $$1, $$3.displayMode(), $$3.backgroundColor(), $$3.lightCoords()
            );
         } else {
            $$2.drawInBatch8xOutline($$3.string(), $$3.x(), $$3.y(), $$3.color(), $$3.outlineColor(), $$3.pose(), $$1, $$3.lightCoords());
         }
      }
   }
}
