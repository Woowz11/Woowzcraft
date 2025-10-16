package net.minecraft.client.gui.narration;

import com.google.common.collect.ImmutableList;
import net.minecraft.network.chat.Component;

public interface NarrationElementOutput {
   default void add(NarratedElementType $$0, Component $$1) {
      this.add($$0, NarrationThunk.from($$1.getString()));
   }

   default void add(NarratedElementType $$0, String $$1) {
      this.add($$0, NarrationThunk.from($$1));
   }

   default void add(NarratedElementType $$0, Component... $$1) {
      this.add($$0, NarrationThunk.from(ImmutableList.copyOf($$1)));
   }

   void add(NarratedElementType var1, NarrationThunk<?> var2);

   NarrationElementOutput nest();
}
