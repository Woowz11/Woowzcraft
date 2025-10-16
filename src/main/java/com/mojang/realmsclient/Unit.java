package com.mojang.realmsclient;

import java.util.Locale;

public enum Unit {
   B,
   KB,
   MB,
   GB;

   private static final int BASE_UNIT = 1024;

   public static Unit getLargest(long $$0) {
      if ($$0 < 1024L) {
         return B;
      } else {
         try {
            int $$1 = (int)(Math.log((double)$$0) / Math.log(1024.0));
            String $$2 = String.valueOf("KMGTPE".charAt($$1 - 1));
            return valueOf($$2 + "B");
         } catch (Exception var4) {
            return GB;
         }
      }
   }

   public static double convertTo(long $$0, Unit $$1) {
      return $$1 == B ? (double)$$0 : (double)$$0 / Math.pow(1024.0, (double)$$1.ordinal());
   }

   public static String humanReadable(long $$0) {
      int $$1 = 1024;
      if ($$0 < 1024L) {
         return $$0 + " B";
      } else {
         int $$2 = (int)(Math.log((double)$$0) / Math.log(1024.0));
         String $$3 = "KMGTPE".charAt($$2 - 1) + "";
         return String.format(Locale.ROOT, "%.1f %sB", (double)$$0 / Math.pow(1024.0, (double)$$2), $$3);
      }
   }

   public static String humanReadable(long $$0, Unit $$1) {
      return String.format(Locale.ROOT, "%." + ($$1 == GB ? "1" : "0") + "f %s", convertTo($$0, $$1), $$1.name());
   }
}
