package com.mojang.blaze3d.font;

public interface GlyphInfo {
   float getAdvance();

   default float getAdvance(boolean $$0) {
      return this.getAdvance() + ($$0 ? this.getBoldOffset() : 0.0F);
   }

   default float getBoldOffset() {
      return 1.0F;
   }

   default float getShadowOffset() {
      return 1.0F;
   }

   static GlyphInfo simple(float $$0) {
      return () -> $$0;
   }
}
