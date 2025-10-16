package net.minecraft.client.renderer.item.properties.numeric;

import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class NeedleDirectionHelper {
   private final boolean wobble;

   protected NeedleDirectionHelper(boolean $$0) {
      this.wobble = $$0;
   }

   public float get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable ItemOwner $$2, int $$3) {
      if ($$2 == null) {
         $$2 = $$0.getEntityRepresentation();
      }

      if ($$2 == null) {
         return 0.0F;
      } else {
         if ($$1 == null && $$2 != null) {
            Level var6 = $$2.level();
            if (var6 instanceof ClientLevel $$4) {
               $$1 = $$4;
            }
         }

         return $$1 == null ? 0.0F : this.calculate($$0, $$1, $$3, $$2);
      }
   }

   protected abstract float calculate(ItemStack var1, ClientLevel var2, int var3, @Nullable ItemOwner var4);

   protected boolean wobble() {
      return this.wobble;
   }

   protected NeedleDirectionHelper.Wobbler newWobbler(float $$0) {
      return this.wobble ? standardWobbler($$0) : nonWobbler();
   }

   public static NeedleDirectionHelper.Wobbler standardWobbler(final float $$0) {
      return new NeedleDirectionHelper.Wobbler() {
         private float rotation;
         private float deltaRotation;
         private long lastUpdateTick;

         @Override
         public float rotation() {
            return this.rotation;
         }

         @Override
         public boolean shouldUpdate(long $$0x) {
            return this.lastUpdateTick != $$0;
         }

         @Override
         public void update(long $$0x, float $$1) {
            this.lastUpdateTick = $$0;
            float $$2 = Mth.positiveModulo($$1 - this.rotation + 0.5F, 1.0F) - 0.5F;
            this.deltaRotation += $$2 * 0.1F;
            this.deltaRotation *= $$0;
            this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0F);
         }
      };
   }

   public static NeedleDirectionHelper.Wobbler nonWobbler() {
      return new NeedleDirectionHelper.Wobbler() {
         private float targetValue;

         @Override
         public float rotation() {
            return this.targetValue;
         }

         @Override
         public boolean shouldUpdate(long $$0) {
            return true;
         }

         @Override
         public void update(long $$0, float $$1) {
            this.targetValue = $$1;
         }
      };
   }

   public interface Wobbler {
      float rotation();

      boolean shouldUpdate(long var1);

      void update(long var1, float var3);
   }
}
