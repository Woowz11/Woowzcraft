package net.minecraft.client.gui.narration;

import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Consumer;

public class ScreenNarrationCollector {
   int generation;
   final Map<ScreenNarrationCollector.EntryKey, ScreenNarrationCollector.NarrationEntry> entries = Maps.newTreeMap(
      Comparator.comparing($$0 -> $$0.type).thenComparing($$0 -> $$0.depth)
   );

   public void update(Consumer<NarrationElementOutput> $$0) {
      ++this.generation;
      $$0.accept(new ScreenNarrationCollector.Output(0));
   }

   public String collectNarrationText(boolean $$0) {
      final StringBuilder $$1 = new StringBuilder();
      Consumer<String> $$2 = new Consumer<String>(this) {
         private boolean firstEntry = true;

         public void accept(String $$0) {
            if (!this.firstEntry) {
               $$1.append(". ");
            }

            this.firstEntry = false;
            $$1.append($$0);
         }
      };
      this.entries.forEach(($$2x, $$3) -> {
         if ($$3.generation == this.generation && ($$0 || !$$3.alreadyNarrated)) {
            $$3.contents.getText($$2);
            $$3.alreadyNarrated = true;
         }
      });
      return $$1.toString();
   }

   static record EntryKey(NarratedElementType type, int depth) {
      final NarratedElementType type;
      final int depth;
   }

   static class NarrationEntry {
      NarrationThunk<?> contents = NarrationThunk.EMPTY;
      int generation = -1;
      boolean alreadyNarrated;

      public ScreenNarrationCollector.NarrationEntry update(int $$0, NarrationThunk<?> $$1) {
         if (!this.contents.equals($$1)) {
            this.contents = $$1;
            this.alreadyNarrated = false;
         } else if (this.generation + 1 != $$0) {
            this.alreadyNarrated = false;
         }

         this.generation = $$0;
         return this;
      }
   }

   class Output implements NarrationElementOutput {
      private final int depth;

      Output(final int param2) {
         this.depth = $$0;
      }

      @Override
      public void add(NarratedElementType $$0, NarrationThunk<?> $$1) {
         ((ScreenNarrationCollector.NarrationEntry)ScreenNarrationCollector.this.entries
               .computeIfAbsent(new ScreenNarrationCollector.EntryKey($$0, this.depth), $$0x -> new ScreenNarrationCollector.NarrationEntry()))
            .update(ScreenNarrationCollector.this.generation, $$1);
      }

      @Override
      public NarrationElementOutput nest() {
         return ScreenNarrationCollector.this.new Output(this.depth + 1);
      }
   }
}
