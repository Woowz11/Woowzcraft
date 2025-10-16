package net.minecraft.client.gui.layouts;

public interface LayoutSettings {
   LayoutSettings padding(int var1);

   LayoutSettings padding(int var1, int var2);

   LayoutSettings padding(int var1, int var2, int var3, int var4);

   LayoutSettings paddingLeft(int var1);

   LayoutSettings paddingTop(int var1);

   LayoutSettings paddingRight(int var1);

   LayoutSettings paddingBottom(int var1);

   LayoutSettings paddingHorizontal(int var1);

   LayoutSettings paddingVertical(int var1);

   LayoutSettings align(float var1, float var2);

   LayoutSettings alignHorizontally(float var1);

   LayoutSettings alignVertically(float var1);

   default LayoutSettings alignHorizontallyLeft() {
      return this.alignHorizontally(0.0F);
   }

   default LayoutSettings alignHorizontallyCenter() {
      return this.alignHorizontally(0.5F);
   }

   default LayoutSettings alignHorizontallyRight() {
      return this.alignHorizontally(1.0F);
   }

   default LayoutSettings alignVerticallyTop() {
      return this.alignVertically(0.0F);
   }

   default LayoutSettings alignVerticallyMiddle() {
      return this.alignVertically(0.5F);
   }

   default LayoutSettings alignVerticallyBottom() {
      return this.alignVertically(1.0F);
   }

   LayoutSettings copy();

   LayoutSettings.LayoutSettingsImpl getExposed();

   static LayoutSettings defaults() {
      return new LayoutSettings.LayoutSettingsImpl();
   }

   public static class LayoutSettingsImpl implements LayoutSettings {
      public int paddingLeft;
      public int paddingTop;
      public int paddingRight;
      public int paddingBottom;
      public float xAlignment;
      public float yAlignment;

      public LayoutSettingsImpl() {
      }

      public LayoutSettingsImpl(LayoutSettings.LayoutSettingsImpl $$0) {
         this.paddingLeft = $$0.paddingLeft;
         this.paddingTop = $$0.paddingTop;
         this.paddingRight = $$0.paddingRight;
         this.paddingBottom = $$0.paddingBottom;
         this.xAlignment = $$0.xAlignment;
         this.yAlignment = $$0.yAlignment;
      }

      public LayoutSettings.LayoutSettingsImpl padding(int $$0) {
         return this.padding($$0, $$0);
      }

      public LayoutSettings.LayoutSettingsImpl padding(int $$0, int $$1) {
         return this.paddingHorizontal($$0).paddingVertical($$1);
      }

      public LayoutSettings.LayoutSettingsImpl padding(int $$0, int $$1, int $$2, int $$3) {
         return this.paddingLeft($$0).paddingRight($$2).paddingTop($$1).paddingBottom($$3);
      }

      public LayoutSettings.LayoutSettingsImpl paddingLeft(int $$0) {
         this.paddingLeft = $$0;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingTop(int $$0) {
         this.paddingTop = $$0;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingRight(int $$0) {
         this.paddingRight = $$0;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingBottom(int $$0) {
         this.paddingBottom = $$0;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl paddingHorizontal(int $$0) {
         return this.paddingLeft($$0).paddingRight($$0);
      }

      public LayoutSettings.LayoutSettingsImpl paddingVertical(int $$0) {
         return this.paddingTop($$0).paddingBottom($$0);
      }

      public LayoutSettings.LayoutSettingsImpl align(float $$0, float $$1) {
         this.xAlignment = $$0;
         this.yAlignment = $$1;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl alignHorizontally(float $$0) {
         this.xAlignment = $$0;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl alignVertically(float $$0) {
         this.yAlignment = $$0;
         return this;
      }

      public LayoutSettings.LayoutSettingsImpl copy() {
         return new LayoutSettings.LayoutSettingsImpl(this);
      }

      @Override
      public LayoutSettings.LayoutSettingsImpl getExposed() {
         return this;
      }
   }
}
