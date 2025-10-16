package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

public class Time extends NeedleDirectionHelper implements RangeSelectItemModelProperty {
   public static final MapCodec<Time> MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               Codec.BOOL.optionalFieldOf("wobble", Boolean.valueOf(true)).forGetter(NeedleDirectionHelper::wobble),
               Time.TimeSource.CODEC.fieldOf("source").forGetter($$0x -> $$0x.source)
            )
            .apply($$0, Time::new)
   );
   private final Time.TimeSource source;
   private final RandomSource randomSource = RandomSource.create();
   private final NeedleDirectionHelper.Wobbler wobbler;

   public Time(boolean $$0, Time.TimeSource $$1) {
      super($$0);
      this.source = $$1;
      this.wobbler = this.newWobbler(0.9F);
   }

   @Override
   protected float calculate(ItemStack $$0, ClientLevel $$1, int $$2, @Nullable ItemOwner $$3) {
      float $$4 = this.source.get($$1, $$0, $$3, this.randomSource);
      long $$5 = $$1.getGameTime();
      if (this.wobbler.shouldUpdate($$5)) {
         this.wobbler.update($$5, $$4);
      }

      return this.wobbler.rotation();
   }

   @Override
   public MapCodec<Time> type() {
      return MAP_CODEC;
   }

   public static enum TimeSource implements StringRepresentable {
      RANDOM("random") {
         @Override
         public float get(@Nullable ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2, RandomSource $$3) {
            return $$3.nextFloat();
         }
      },
      DAYTIME("daytime") {
         @Override
         public float get(ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2, RandomSource $$3) {
            return $$0.getTimeOfDay(1.0F);
         }
      },
      MOON_PHASE("moon_phase") {
         @Override
         public float get(ClientLevel $$0, ItemStack $$1, @Nullable ItemOwner $$2, RandomSource $$3) {
            return (float)$$0.getMoonPhase() / 8.0F;
         }
      };

      public static final Codec<Time.TimeSource> CODEC = StringRepresentable.fromEnum(Time.TimeSource::values);
      private final String name;

      TimeSource(final String param3) {
         this.name = $$0;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      abstract float get(ClientLevel var1, ItemStack var2, @Nullable ItemOwner var3, RandomSource var4);
   }
}
