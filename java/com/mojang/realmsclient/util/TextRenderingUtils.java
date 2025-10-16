package com.mojang.realmsclient.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;

public class TextRenderingUtils {
   private TextRenderingUtils() {
   }

   @VisibleForTesting
   protected static List<String> lineBreak(String $$0) {
      return Arrays.asList($$0.split("\\n"));
   }

   public static List<TextRenderingUtils.Line> decompose(String $$0, TextRenderingUtils.LineSegment... $$1) {
      return decompose($$0, Arrays.asList($$1));
   }

   private static List<TextRenderingUtils.Line> decompose(String $$0, List<TextRenderingUtils.LineSegment> $$1) {
      List<String> $$2 = lineBreak($$0);
      return insertLinks($$2, $$1);
   }

   private static List<TextRenderingUtils.Line> insertLinks(List<String> $$0, List<TextRenderingUtils.LineSegment> $$1) {
      int $$2 = 0;
      List<TextRenderingUtils.Line> $$3 = Lists.<TextRenderingUtils.Line>newArrayList();

      for(String $$4 : $$0) {
         List<TextRenderingUtils.LineSegment> $$5 = Lists.<TextRenderingUtils.LineSegment>newArrayList();

         for(String $$7 : split($$4, "%link")) {
            if ("%link".equals($$7)) {
               $$5.add((TextRenderingUtils.LineSegment)$$1.get($$2++));
            } else {
               $$5.add(TextRenderingUtils.LineSegment.text($$7));
            }
         }

         $$3.add(new TextRenderingUtils.Line($$5));
      }

      return $$3;
   }

   public static List<String> split(String $$0, String $$1) {
      if ($$1.isEmpty()) {
         throw new IllegalArgumentException("Delimiter cannot be the empty string");
      } else {
         List<String> $$2 = Lists.newArrayList();

         int $$3;
         int $$4;
         for($$3 = 0; ($$4 = $$0.indexOf($$1, $$3)) != -1; $$3 = $$4 + $$1.length()) {
            if ($$4 > $$3) {
               $$2.add($$0.substring($$3, $$4));
            }

            $$2.add($$1);
         }

         if ($$3 < $$0.length()) {
            $$2.add($$0.substring($$3));
         }

         return $$2;
      }
   }

   public static class Line {
      public final List<TextRenderingUtils.LineSegment> segments;

      Line(TextRenderingUtils.LineSegment... $$0) {
         this(Arrays.asList($$0));
      }

      Line(List<TextRenderingUtils.LineSegment> $$0) {
         this.segments = $$0;
      }

      public String toString() {
         return "Line{segments=" + this.segments + "}";
      }

      public boolean equals(Object $$0) {
         if (this == $$0) {
            return true;
         } else if ($$0 != null && this.getClass() == $$0.getClass()) {
            TextRenderingUtils.Line $$1 = (TextRenderingUtils.Line)$$0;
            return Objects.equals(this.segments, $$1.segments);
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.segments});
      }
   }

   public static class LineSegment {
      private final String fullText;
      @Nullable
      private final String linkTitle;
      @Nullable
      private final String linkUrl;

      private LineSegment(String $$0) {
         this.fullText = $$0;
         this.linkTitle = null;
         this.linkUrl = null;
      }

      private LineSegment(String $$0, @Nullable String $$1, @Nullable String $$2) {
         this.fullText = $$0;
         this.linkTitle = $$1;
         this.linkUrl = $$2;
      }

      public boolean equals(Object $$0) {
         if (this == $$0) {
            return true;
         } else if ($$0 != null && this.getClass() == $$0.getClass()) {
            TextRenderingUtils.LineSegment $$1 = (TextRenderingUtils.LineSegment)$$0;
            return Objects.equals(this.fullText, $$1.fullText) && Objects.equals(this.linkTitle, $$1.linkTitle) && Objects.equals(this.linkUrl, $$1.linkUrl);
         } else {
            return false;
         }
      }

      public int hashCode() {
         return Objects.hash(new Object[]{this.fullText, this.linkTitle, this.linkUrl});
      }

      public String toString() {
         return "Segment{fullText='" + this.fullText + "', linkTitle='" + this.linkTitle + "', linkUrl='" + this.linkUrl + "'}";
      }

      public String renderedText() {
         return this.isLink() ? this.linkTitle : this.fullText;
      }

      public boolean isLink() {
         return this.linkTitle != null;
      }

      public String getLinkUrl() {
         if (!this.isLink()) {
            throw new IllegalStateException("Not a link: " + this);
         } else {
            return this.linkUrl;
         }
      }

      public static TextRenderingUtils.LineSegment link(String $$0, String $$1) {
         return new TextRenderingUtils.LineSegment(null, $$0, $$1);
      }

      @VisibleForTesting
      protected static TextRenderingUtils.LineSegment text(String $$0) {
         return new TextRenderingUtils.LineSegment($$0);
      }
   }
}
