package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.ComponentCollector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public class ComponentRenderUtils {
   private static final FormattedCharSequence INDENT = FormattedCharSequence.codepoint(32, Style.EMPTY);

   private static String stripColor(String $$0) {
      return Minecraft.getInstance().options.chatColors().get() ? $$0 : ChatFormatting.stripFormatting($$0);
   }

   public static List<FormattedCharSequence> wrapComponents(FormattedText $$0, int $$1, Font $$2) {
      ComponentCollector $$3 = new ComponentCollector();
      $$0.visit(($$1x, $$2x) -> {
         $$3.append(FormattedText.of(stripColor($$2x), $$1x));
         return Optional.empty();
      }, Style.EMPTY);
      List<FormattedCharSequence> $$4 = Lists.<FormattedCharSequence>newArrayList();
      $$2.getSplitter().splitLines($$3.getResultOrEmpty(), $$1, Style.EMPTY, ($$1x, $$2x) -> {
         FormattedCharSequence $$3xx = Language.getInstance().getVisualOrder($$1x);
         $$4.add($$2x ? FormattedCharSequence.composite(INDENT, $$3xx) : $$3xx);
      });
      return (List<FormattedCharSequence>)($$4.isEmpty() ? Lists.<FormattedCharSequence>newArrayList(FormattedCharSequence.EMPTY) : $$4);
   }
}
