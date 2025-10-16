package net.minecraft.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public abstract class AirBasedFogEnvironment extends FogEnvironment {
   @Override
   public int getBaseColor(ClientLevel $$0, Camera $$1, int $$2, float $$3) {
      float $$4 = Mth.clamp(Mth.cos($$0.getTimeOfDay($$3) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
      BiomeManager $$5 = $$0.getBiomeManager();
      Vec3 $$6 = $$1.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
      Vec3 $$7 = $$0.effects()
         .getBrightnessDependentFogColor(
            CubicSampler.gaussianSampleVec3($$6, ($$1x, $$2x, $$3x) -> Vec3.fromRGB24($$5.getNoiseBiomeAtQuart($$1x, $$2x, $$3x).value().getFogColor())), $$4
         );
      float $$8 = (float)$$7.x();
      float $$9 = (float)$$7.y();
      float $$10 = (float)$$7.z();
      if ($$2 >= 4) {
         float $$11 = Mth.sin($$0.getSunAngle($$3)) > 0.0F ? -1.0F : 1.0F;
         Vector3f $$12 = new Vector3f($$11, 0.0F, 0.0F);
         float $$13 = $$1.getLookVector().dot($$12);
         if ($$13 > 0.0F && $$0.effects().isSunriseOrSunset($$0.getTimeOfDay($$3))) {
            int $$14 = $$0.effects().getSunriseOrSunsetColor($$0.getTimeOfDay($$3));
            $$13 *= ARGB.alphaFloat($$14);
            $$8 = Mth.lerp($$13, $$8, ARGB.redFloat($$14));
            $$9 = Mth.lerp($$13, $$9, ARGB.greenFloat($$14));
            $$10 = Mth.lerp($$13, $$10, ARGB.blueFloat($$14));
         }
      }

      int $$15 = $$0.getSkyColor($$1.getPosition(), $$3);
      float $$16 = ARGB.redFloat($$15);
      float $$17 = ARGB.greenFloat($$15);
      float $$18 = ARGB.blueFloat($$15);
      float $$19 = 0.25F + 0.75F * (float)$$2 / 32.0F;
      $$19 = 1.0F - (float)Math.pow((double)$$19, 0.25);
      $$8 += ($$16 - $$8) * $$19;
      $$9 += ($$17 - $$9) * $$19;
      $$10 += ($$18 - $$10) * $$19;
      float $$20 = $$0.getRainLevel($$3);
      if ($$20 > 0.0F) {
         float $$21 = 1.0F - $$20 * 0.5F;
         float $$22 = 1.0F - $$20 * 0.4F;
         $$8 *= $$21;
         $$9 *= $$21;
         $$10 *= $$22;
      }

      float $$23 = $$0.getThunderLevel($$3);
      if ($$23 > 0.0F) {
         float $$24 = 1.0F - $$23 * 0.5F;
         $$8 *= $$24;
         $$9 *= $$24;
         $$10 *= $$24;
      }

      return ARGB.colorFromFloat(1.0F, $$8, $$9, $$10);
   }
}
