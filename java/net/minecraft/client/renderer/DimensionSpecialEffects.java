package net.minecraft.client.renderer;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;

public abstract class DimensionSpecialEffects {
   private static final Object2ObjectMap<ResourceLocation, DimensionSpecialEffects> EFFECTS = Util.make(new Object2ObjectArrayMap<>(), $$0 -> {
      DimensionSpecialEffects.OverworldEffects $$1 = new DimensionSpecialEffects.OverworldEffects();
      $$0.defaultReturnValue($$1);
      $$0.put(BuiltinDimensionTypes.OVERWORLD_EFFECTS, $$1);
      $$0.put(BuiltinDimensionTypes.NETHER_EFFECTS, new DimensionSpecialEffects.NetherEffects());
      $$0.put(BuiltinDimensionTypes.END_EFFECTS, new DimensionSpecialEffects.EndEffects());
   });
   private final DimensionSpecialEffects.SkyType skyType;
   private final boolean constantAmbientLight;
   private final boolean hasEndFlashes;

   public DimensionSpecialEffects(DimensionSpecialEffects.SkyType $$0, boolean $$1, boolean $$2) {
      this.skyType = $$0;
      this.constantAmbientLight = $$1;
      this.hasEndFlashes = $$2;
   }

   public static DimensionSpecialEffects forType(DimensionType $$0) {
      return EFFECTS.get($$0.effectsLocation());
   }

   public boolean isSunriseOrSunset(float $$0) {
      return false;
   }

   public int getSunriseOrSunsetColor(float $$0) {
      return 0;
   }

   public abstract Vec3 getBrightnessDependentFogColor(Vec3 var1, float var2);

   public abstract boolean isFoggyAt(int var1, int var2);

   public DimensionSpecialEffects.SkyType skyType() {
      return this.skyType;
   }

   public boolean constantAmbientLight() {
      return this.constantAmbientLight;
   }

   public boolean hasEndFlashes() {
      return this.hasEndFlashes;
   }

   public static class EndEffects extends DimensionSpecialEffects {
      public EndEffects() {
         super(DimensionSpecialEffects.SkyType.END, false, true);
      }

      @Override
      public Vec3 getBrightnessDependentFogColor(Vec3 $$0, float $$1) {
         return $$0.scale(0.15F);
      }

      @Override
      public boolean isFoggyAt(int $$0, int $$1) {
         return false;
      }
   }

   public static class NetherEffects extends DimensionSpecialEffects {
      public NetherEffects() {
         super(DimensionSpecialEffects.SkyType.NONE, true, false);
      }

      @Override
      public Vec3 getBrightnessDependentFogColor(Vec3 $$0, float $$1) {
         return $$0;
      }

      @Override
      public boolean isFoggyAt(int $$0, int $$1) {
         return true;
      }
   }

   public static class OverworldEffects extends DimensionSpecialEffects {
      private static final float SUNRISE_AND_SUNSET_TIMESPAN = 0.4F;

      public OverworldEffects() {
         super(DimensionSpecialEffects.SkyType.OVERWORLD, false, false);
      }

      @Override
      public boolean isSunriseOrSunset(float $$0) {
         float $$1 = Mth.cos($$0 * (float) (Math.PI * 2));
         return $$1 >= -0.4F && $$1 <= 0.4F;
      }

      @Override
      public int getSunriseOrSunsetColor(float $$0) {
         float $$1 = Mth.cos($$0 * (float) (Math.PI * 2));
         float $$2 = $$1 / 0.4F * 0.5F + 0.5F;
         float $$3 = Mth.square(1.0F - (1.0F - Mth.sin($$2 * (float) Math.PI)) * 0.99F);
         return ARGB.colorFromFloat($$3, $$2 * 0.3F + 0.7F, $$2 * $$2 * 0.7F + 0.2F, 0.2F);
      }

      @Override
      public Vec3 getBrightnessDependentFogColor(Vec3 $$0, float $$1) {
         return $$0.multiply((double)($$1 * 0.94F + 0.06F), (double)($$1 * 0.94F + 0.06F), (double)($$1 * 0.91F + 0.09F));
      }

      @Override
      public boolean isFoggyAt(int $$0, int $$1) {
         return false;
      }
   }

   public static enum SkyType {
      NONE,
      OVERWORLD,
      END;
   }
}
