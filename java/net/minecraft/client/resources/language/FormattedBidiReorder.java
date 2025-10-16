package net.minecraft.client.resources.language;

import com.google.common.collect.Lists;
import com.ibm.icu.lang.UCharacter;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.Bidi;
import com.ibm.icu.text.BidiRun;
import java.util.List;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.SubStringSource;
import net.minecraft.util.FormattedCharSequence;

public class FormattedBidiReorder {
   public static FormattedCharSequence reorder(FormattedText $$0, boolean $$1) {
      SubStringSource $$2 = SubStringSource.create($$0, UCharacter::getMirror, FormattedBidiReorder::shape);
      Bidi $$3 = new Bidi($$2.getPlainText(), $$1 ? 127 : 126);
      $$3.setReorderingMode(0);
      List<FormattedCharSequence> $$4 = Lists.<FormattedCharSequence>newArrayList();
      int $$5 = $$3.countRuns();

      for(int $$6 = 0; $$6 < $$5; ++$$6) {
         BidiRun $$7 = $$3.getVisualRun($$6);
         $$4.addAll($$2.substring($$7.getStart(), $$7.getLength(), $$7.isOddRun()));
      }

      return FormattedCharSequence.composite($$4);
   }

   private static String shape(String $$0) {
      try {
         return new ArabicShaping(8).shape($$0);
      } catch (Exception var2) {
         return $$0;
      }
   }
}
