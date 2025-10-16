package net.minecraft.client.gui.screens.dialog.input;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.action.Action;
import net.minecraft.server.dialog.input.BooleanInput;
import net.minecraft.server.dialog.input.InputControl;
import net.minecraft.server.dialog.input.NumberRangeInput;
import net.minecraft.server.dialog.input.SingleOptionInput;
import net.minecraft.server.dialog.input.TextInput;
import org.slf4j.Logger;

public class InputControlHandlers {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<MapCodec<? extends InputControl>, InputControlHandler<?>> HANDLERS = new HashMap();

   private static <T extends InputControl> void register(MapCodec<T> $$0, InputControlHandler<? super T> $$1) {
      HANDLERS.put($$0, $$1);
   }

   @Nullable
   private static <T extends InputControl> InputControlHandler<T> get(T $$0) {
      return (InputControlHandler<T>)HANDLERS.get($$0.mapCodec());
   }

   public static <T extends InputControl> void createHandler(T $$0, Screen $$1, InputControlHandler.Output $$2) {
      InputControlHandler<T> $$3 = get($$0);
      if ($$3 == null) {
         LOGGER.warn("Unrecognized input control {}", $$0);
      } else {
         $$3.addControl($$0, $$1, $$2);
      }
   }

   public static void bootstrap() {
      register(TextInput.MAP_CODEC, new InputControlHandlers.TextInputHandler());
      register(SingleOptionInput.MAP_CODEC, new InputControlHandlers.SingleOptionHandler());
      register(BooleanInput.MAP_CODEC, new InputControlHandlers.BooleanHandler());
      register(NumberRangeInput.MAP_CODEC, new InputControlHandlers.NumberRangeHandler());
   }

   static class BooleanHandler implements InputControlHandler<BooleanInput> {
      public void addControl(final BooleanInput $$0, Screen $$1, InputControlHandler.Output $$2) {
         Font $$3 = $$1.getFont();
         final Checkbox $$4 = Checkbox.builder($$0.label(), $$3).selected($$0.initial()).build();
         $$2.accept($$4, new Action.ValueGetter(this) {
            @Override
            public String asTemplateSubstitution() {
               return $$4.selected() ? $$0.onTrue() : $$0.onFalse();
            }

            @Override
            public Tag asTag() {
               return ByteTag.valueOf($$4.selected());
            }
         });
      }
   }

   static class NumberRangeHandler implements InputControlHandler<NumberRangeInput> {
      public void addControl(NumberRangeInput $$0, Screen $$1, InputControlHandler.Output $$2) {
         float $$3 = $$0.rangeInfo().initialSliderValue();
         final InputControlHandlers.NumberRangeHandler.SliderImpl $$4 = new InputControlHandlers.NumberRangeHandler.SliderImpl($$0, (double)$$3);
         $$2.accept($$4, new Action.ValueGetter(this) {
            @Override
            public String asTemplateSubstitution() {
               return $$4.stringValueToSend();
            }

            @Override
            public Tag asTag() {
               return FloatTag.valueOf($$4.floatValueToSend());
            }
         });
      }

      static class SliderImpl extends AbstractSliderButton {
         private final NumberRangeInput input;

         SliderImpl(NumberRangeInput $$0, double $$1) {
            super(0, 0, $$0.width(), 20, computeMessage($$0, $$1), $$1);
            this.input = $$0;
         }

         @Override
         protected void updateMessage() {
            this.setMessage(computeMessage(this.input, this.value));
         }

         @Override
         protected void applyValue() {
         }

         public String stringValueToSend() {
            return sliderValueToString(this.input, this.value);
         }

         public float floatValueToSend() {
            return scaledValue(this.input, this.value);
         }

         private static float scaledValue(NumberRangeInput $$0, double $$1) {
            return $$0.rangeInfo().computeScaledValue((float)$$1);
         }

         private static String sliderValueToString(NumberRangeInput $$0, double $$1) {
            return valueToString(scaledValue($$0, $$1));
         }

         private static Component computeMessage(NumberRangeInput $$0, double $$1) {
            return $$0.computeLabel(sliderValueToString($$0, $$1));
         }

         private static String valueToString(float $$0) {
            int $$1 = (int)$$0;
            return (float)$$1 == $$0 ? Integer.toString($$1) : Float.toString($$0);
         }
      }
   }

   static class SingleOptionHandler implements InputControlHandler<SingleOptionInput> {
      public void addControl(SingleOptionInput $$0, Screen $$1, InputControlHandler.Output $$2) {
         CycleButton.Builder<SingleOptionInput.Entry> $$3 = CycleButton.builder(SingleOptionInput.Entry::displayOrDefault)
            .withValues($$0.entries())
            .displayOnlyValue(!$$0.labelVisible());
         Optional<SingleOptionInput.Entry> $$4 = $$0.initial();
         if ($$4.isPresent()) {
            $$3 = $$3.withInitialValue((SingleOptionInput.Entry)$$4.get());
         }

         CycleButton<SingleOptionInput.Entry> $$5 = $$3.create(0, 0, $$0.width(), 20, $$0.label());
         $$2.accept($$5, Action.ValueGetter.of((Supplier<String>)(() -> ((SingleOptionInput.Entry)$$5.getValue()).id())));
      }
   }

   static class TextInputHandler implements InputControlHandler<TextInput> {
      public void addControl(TextInput $$0, Screen $$1, InputControlHandler.Output $$2) {
         Font $$3 = $$1.getFont();
         LayoutElement $$7;
         final Supplier<String> $$8;
         if ($$0.multiline().isPresent()) {
            TextInput.MultilineOptions $$4 = (TextInput.MultilineOptions)$$0.multiline().get();
            int $$5 = $$4.height().orElseGet(() -> {
               int $$2xx = $$4.maxLines().orElse(4);
               return Math.min(9 * $$2xx + 8, 512);
            });
            MultiLineEditBox $$6 = MultiLineEditBox.builder().build($$3, $$0.width(), $$5, CommonComponents.EMPTY);
            $$6.setCharacterLimit($$0.maxLength());
            $$4.maxLines().ifPresent($$6::setLineLimit);
            $$6.setValue($$0.initial());
            $$7 = $$6;
            $$8 = $$6::getValue;
         } else {
            EditBox $$9 = new EditBox($$3, $$0.width(), 20, $$0.label());
            $$9.setMaxLength($$0.maxLength());
            $$9.setValue($$0.initial());
            $$7 = $$9;
            $$8 = $$9::getValue;
         }

         LayoutElement $$12 = (LayoutElement)($$0.labelVisible() ? CommonLayouts.labeledElement($$3, $$7, $$0.label()) : $$7);
         $$2.accept($$12, new Action.ValueGetter(this) {
            @Override
            public String asTemplateSubstitution() {
               return StringTag.escapeWithoutQuotes((String)$$8.get());
            }

            @Override
            public Tag asTag() {
               return StringTag.valueOf((String)$$8.get());
            }
         });
      }
   }
}
