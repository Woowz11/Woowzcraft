package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.phys.Vec3;

public class CompassAngleState extends NeedleDirectionHelper {
   public static final MapCodec<CompassAngleState> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               Codec.BOOL.optionalFieldOf("wobble", Boolean.valueOf(true)).forGetter(NeedleDirectionHelper::wobble),
               CompassAngleState.CompassTarget.CODEC.fieldOf("target").forGetter(CompassAngleState::target)
            )
            .apply($$0, CompassAngleState::new)
   );
   private final NeedleDirectionHelper.Wobbler wobbler;
   private final NeedleDirectionHelper.Wobbler noTargetWobbler;
   private final CompassAngleState.CompassTarget compassTarget;
   private final RandomSource random = RandomSource.create();

   public CompassAngleState(boolean $$0, CompassAngleState.CompassTarget $$1) {
      super($$0);
      this.wobbler = this.newWobbler(0.8F);
      this.noTargetWobbler = this.newWobbler(0.8F);
      this.compassTarget = $$1;
   }

   @Override
   protected float calculate(ItemStack $$0, ClientLevel $$1, int $$2, @Nullable ItemOwner $$3) {
      GlobalPos $$4 = this.compassTarget.get($$1, $$0, $$3);
      long $$5 = $$1.getGameTime();
      return !isValidCompassTargetPos($$3, $$4) ? this.getRandomlySpinningRotation($$2, $$5) : this.getRotationTowardsCompassTarget($$3, $$5, $$4.pos());
   }

   private float getRandomlySpinningRotation(int $$0, long $$1) {
      if (this.noTargetWobbler.shouldUpdate($$1)) {
         this.noTargetWobbler.update($$1, this.random.nextFloat());
      }

      float $$2 = this.noTargetWobbler.rotation() + (float)hash($$0) / 2.1474836E9F;
      return Mth.positiveModulo($$2, 1.0F);
   }

   private float getRotationTowardsCompassTarget(ItemOwner $$0, long $$1, BlockPos $$2) {
      float $$3 = (float)getAngleFromEntityToPos($$0, $$2);
      float $$4 = getWrappedVisualRotationY($$0);
      LivingEntity $$5 = $$0.asLivingEntity();
      if ($$5 instanceof Player $$6 && $$6.isLocalPlayer() && $$6.level().tickRateManager().runsNormally()) {
         if (this.wobbler.shouldUpdate($$1)) {
            this.wobbler.update($$1, 0.5F - ($$4 - 0.25F));
         }

         float $$7 = $$3 + this.wobbler.rotation();
         return Mth.positiveModulo($$7, 1.0F);
      }

      float $$8 = 0.5F - ($$4 - 0.25F - $$3);
      return Mth.positiveModulo($$8, 1.0F);
   }

   private static boolean isValidCompassTargetPos(@Nullable ItemOwner $$0, @Nullable GlobalPos $$1) {
      return $$1 != null && $$0 != null && $$1.dimension() == $$0.level().dimension() && !($$1.pos().distToCenterSqr($$0.position()) < 1.0E-5F);
   }

   private static double getAngleFromEntityToPos(ItemOwner $$0, BlockPos $$1) {
      Vec3 $$2 = Vec3.atCenterOf($$1);
      Vec3 $$3 = $$0.position();
      return Math.atan2($$2.z() - $$3.z(), $$2.x() - $$3.x()) / (float) (Math.PI * 2);
   }

   private static float getWrappedVisualRotationY(ItemOwner $$0) {
      return Mth.positiveModulo($$0.getVisualRotationYInDegrees() / 360.0F, 1.0F);
   }

   private static int hash(int $$0) {
      return $$0 * 1327217883;
   }

   protected CompassAngleState.CompassTarget target() {
      return this.compassTarget;
   }

   public static enum CompassTarget implements StringRepresentable {
      NONE("none") {
         @Nullable
         @Override
         public GlobalPos get(ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2) {
            return null;
         }
      },
      LODESTONE("lodestone") {
         @Nullable
         @Override
         public GlobalPos get(ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2) {
            LodestoneTracker $$3 = $$1.get(DataComponents.LODESTONE_TRACKER);
            return $$3 != null ? (GlobalPos)$$3.target().orElse(null) : null;
         }
      },
      SPAWN("spawn") {
         @Override
         public GlobalPos get(ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2) {
            return $$0.getRespawnData().globalPos();
         }
      },
      RECOVERY("recovery") {
         @Nullable
         @Override
         public GlobalPos get(ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2) {
            LivingEntity $$3 = $$2 == null ? null : $$2.asLivingEntity();
            return $$3 instanceof Player $$4 ? (GlobalPos)$$4.getLastDeathLocation().orElse(null) : null;
         }
      };

      public static final Codec<CompassAngleState.CompassTarget> CODEC = StringRepresentable.fromEnum(CompassAngleState.CompassTarget::values);
      private final String name;

      CompassTarget(final String param3) {
         this.name = $$0;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      @Nullable
      abstract GlobalPos get(ClientLevel var1, ItemStack var2, @Nullable ItemOwner var3);
   }
}
