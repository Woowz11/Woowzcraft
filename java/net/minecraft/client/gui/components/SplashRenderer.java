package net.minecraft.client.gui.components;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class SplashRenderer {
   public static final SplashRenderer CHRISTMAS = new SplashRenderer("Merry X-mas!");
   public static final SplashRenderer NEW_YEAR = new SplashRenderer("Happy new year!");
   public static final SplashRenderer HALLOWEEN = new SplashRenderer("OOoooOOOoooo! Spooky!");
   private static final int WIDTH_OFFSET = 123;
   private static final int HEIGH_OFFSET = 69;
   private final String splash;

   public SplashRenderer(String $$0) {
      this.splash = $$0;
   }

   public void render(GuiGraphics $$0, int $$1, Font $$2, float $$3) {
      $$0.pose().pushMatrix();
      $$0.pose().translate((float)$$1 / 2.0F + 123.0F, 69.0F);
      $$0.pose().rotate((float) (-Math.PI / 9));
      float $$4 = 1.8F - Mth.abs(Mth.sin((float)(Util.getMillis() % 1000L) / 1000.0F * (float) (Math.PI * 2)) * 0.1F);
      $$4 = $$4 * 100.0F / (float)($$2.width(this.splash) + 32);
      $$0.pose().scale($$4, $$4);
      $$0.drawCenteredString($$2, this.splash, 0, -8, ARGB.color($$3, -256));
      $$0.pose().popMatrix();
   }
}
