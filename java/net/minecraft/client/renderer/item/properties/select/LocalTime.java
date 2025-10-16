package net.minecraft.client.renderer.item.properties.select;

import com.ibm.icu.text.DateFormat;
import com.ibm.icu.text.SimpleDateFormat;
import com.ibm.icu.util.Calendar;
import com.ibm.icu.util.TimeZone;
import com.ibm.icu.util.ULocale;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import java.util.Date;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LocalTime implements SelectItemModelProperty<String> {
   public static final String ROOT_LOCALE = "";
   private static final long UPDATE_INTERVAL_MS = TimeUnit.SECONDS.toMillis(1L);
   public static final Codec<String> VALUE_CODEC = Codec.STRING;
   private static final Codec<TimeZone> TIME_ZONE_CODEC = VALUE_CODEC.comapFlatMap($$0 -> {
      TimeZone $$1 = TimeZone.getTimeZone($$0);
      return $$1.equals(TimeZone.UNKNOWN_ZONE) ? DataResult.error(() -> "Unknown timezone: " + $$0) : DataResult.success($$1);
   }, TimeZone::getID);
   private static final MapCodec<LocalTime.Data> DATA_MAP_CODEC = RecordCodecBuilder.mapCodec(
      $$0 -> $$0.group(
               Codec.STRING.fieldOf("pattern").forGetter($$0x -> $$0x.format),
               Codec.STRING.optionalFieldOf("locale", "").forGetter($$0x -> $$0x.localeId),
               TIME_ZONE_CODEC.optionalFieldOf("time_zone").forGetter($$0x -> $$0x.timeZone)
            )
            .apply($$0, LocalTime.Data::new)
   );
   public static final SelectItemModelProperty.Type<LocalTime, String> TYPE = SelectItemModelProperty.Type.create(
      DATA_MAP_CODEC.flatXmap(LocalTime::create, $$0 -> DataResult.success($$0.data)), VALUE_CODEC
   );
   private final LocalTime.Data data;
   private final DateFormat parsedFormat;
   private long nextUpdateTimeMs;
   private String lastResult = "";

   private LocalTime(LocalTime.Data $$0, DateFormat $$1) {
      this.data = $$0;
      this.parsedFormat = $$1;
   }

   public static LocalTime create(String $$0, String $$1, Optional<TimeZone> $$2) {
      return create(new LocalTime.Data($$0, $$1, $$2)).getOrThrow($$0x -> new IllegalStateException("Failed to validate format: " + $$0x));
   }

   private static DataResult<LocalTime> create(LocalTime.Data $$0) {
      ULocale $$1 = new ULocale($$0.localeId);
      Calendar $$2 = (Calendar)$$0.timeZone.map($$1x -> Calendar.getInstance($$1x, $$1)).orElseGet(() -> Calendar.getInstance($$1));
      SimpleDateFormat $$3 = new SimpleDateFormat($$0.format, $$1);
      $$3.setCalendar($$2);

      try {
         $$3.format(new Date());
      } catch (Exception var5) {
         return DataResult.error(() -> "Invalid time format '" + $$3 + "': " + var5.getMessage());
      }

      return DataResult.success(new LocalTime($$0, $$3));
   }

   @Nullable
   public String get(ItemStack $$0, @Nullable ClientLevel $$1, @Nullable LivingEntity $$2, int $$3, ItemDisplayContext $$4) {
      long $$5 = Util.getMillis();
      if ($$5 > this.nextUpdateTimeMs) {
         this.lastResult = this.update();
         this.nextUpdateTimeMs = $$5 + UPDATE_INTERVAL_MS;
      }

      return this.lastResult;
   }

   private String update() {
      return this.parsedFormat.format(new Date());
   }

   @Override
   public SelectItemModelProperty.Type<LocalTime, String> type() {
      return TYPE;
   }

   @Override
   public Codec<String> valueCodec() {
      return VALUE_CODEC;
   }

   static record Data(String format, String localeId, Optional<TimeZone> timeZone) {
      final String format;
      final String localeId;
      final Optional<TimeZone> timeZone;
   }
}
