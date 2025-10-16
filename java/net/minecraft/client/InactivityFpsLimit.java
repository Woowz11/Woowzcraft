package net.minecraft.client;

import com.mojang.serialization.Codec;
import net.minecraft.util.OptionEnum;
import net.minecraft.util.StringRepresentable;

public enum InactivityFpsLimit implements OptionEnum, StringRepresentable {
   MINIMIZED(0, "minimized", "options.inactivityFpsLimit.minimized"),
   AFK(1, "afk", "options.inactivityFpsLimit.afk");

   public static final Codec<InactivityFpsLimit> CODEC = StringRepresentable.fromEnum(InactivityFpsLimit::values);
   private final int id;
   private final String serializedName;
   private final String key;

   private InactivityFpsLimit(final int param3, final String param4, final String param5) {
      this.id = $$0;
      this.serializedName = $$1;
      this.key = $$2;
   }

   @Override
   public int getId() {
      return this.id;
   }

   @Override
   public String getKey() {
      return this.key;
   }

   @Override
   public String getSerializedName() {
      return this.serializedName;
   }
}
