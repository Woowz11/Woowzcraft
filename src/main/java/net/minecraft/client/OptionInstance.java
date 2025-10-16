package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractOptionSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.OptionEnum;
import org.slf4j.Logger;

public final class OptionInstance<T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final OptionInstance.Enum<Boolean> BOOLEAN_VALUES = new OptionInstance.Enum(ImmutableList.of((T)Boolean.TRUE, (T)Boolean.FALSE), Codec.BOOL);
   public static final OptionInstance.CaptionBasedToString<Boolean> BOOLEAN_TO_STRING = ($$0, $$1) -> $$1
         ? CommonComponents.OPTION_ON
         : CommonComponents.OPTION_OFF;
   private final OptionInstance.TooltipSupplier<T> tooltip;
   final Function<T, Component> toString;
   private final OptionInstance.ValueSet<T> values;
   private final Codec<T> codec;
   private final T initialValue;
   private final Consumer<T> onValueUpdate;
   final Component caption;
   T value;

   public static OptionInstance<Boolean> createBoolean(String $$0, boolean $$1, Consumer<Boolean> $$2) {
      return createBoolean($$0, noTooltip(), $$1, $$2);
   }

   public static OptionInstance<Boolean> createBoolean(String $$0, boolean $$1) {
      return createBoolean($$0, noTooltip(), $$1, $$0x -> {
      });
   }

   public static OptionInstance<Boolean> createBoolean(String $$0, OptionInstance.TooltipSupplier<Boolean> $$1, boolean $$2) {
      return createBoolean($$0, $$1, $$2, $$0x -> {
      });
   }

   public static OptionInstance<Boolean> createBoolean(String $$0, OptionInstance.TooltipSupplier<Boolean> $$1, boolean $$2, Consumer<Boolean> $$3) {
      return createBoolean($$0, $$1, BOOLEAN_TO_STRING, $$2, $$3);
   }

   public static OptionInstance<Boolean> createBoolean(
      String $$0, OptionInstance.TooltipSupplier<Boolean> $$1, OptionInstance.CaptionBasedToString<Boolean> $$2, boolean $$3, Consumer<Boolean> $$4
   ) {
      return new OptionInstance($$0, $$1, $$2, BOOLEAN_VALUES, (T)$$3, $$4);
   }

   public OptionInstance(
      String $$0, OptionInstance.TooltipSupplier<T> $$1, OptionInstance.CaptionBasedToString<T> $$2, OptionInstance.ValueSet<T> $$3, T $$4, Consumer<T> $$5
   ) {
      this($$0, $$1, $$2, $$3, $$3.codec(), $$4, $$5);
   }

   public OptionInstance(
      String $$0,
      OptionInstance.TooltipSupplier<T> $$1,
      OptionInstance.CaptionBasedToString<T> $$2,
      OptionInstance.ValueSet<T> $$3,
      Codec<T> $$4,
      T $$5,
      Consumer<T> $$6
   ) {
      this.caption = Component.translatable($$0);
      this.tooltip = $$1;
      this.toString = $$1x -> $$2.toString(this.caption, (T)$$1x);
      this.values = $$3;
      this.codec = $$4;
      this.initialValue = $$5;
      this.onValueUpdate = $$6;
      this.value = this.initialValue;
   }

   public static <T> OptionInstance.TooltipSupplier<T> noTooltip() {
      return $$0 -> null;
   }

   public static <T> OptionInstance.TooltipSupplier<T> cachedConstantTooltip(Component $$0) {
      return $$1 -> Tooltip.create($$0);
   }

   public static <T extends OptionEnum> OptionInstance.CaptionBasedToString<T> forOptionEnum() {
      return ($$0, $$1) -> $$1.getCaption();
   }

   public AbstractWidget createButton(Options $$0) {
      return this.createButton($$0, 0, 0, 150);
   }

   public AbstractWidget createButton(Options $$0, int $$1, int $$2, int $$3) {
      return this.createButton($$0, $$1, $$2, $$3, $$0x -> {
      });
   }

   public AbstractWidget createButton(Options $$0, int $$1, int $$2, int $$3, Consumer<T> $$4) {
      return (AbstractWidget)this.values.createButton(this.tooltip, $$0, $$1, $$2, $$3, $$4).apply(this);
   }

   public T get() {
      return this.value;
   }

   public Codec<T> codec() {
      return this.codec;
   }

   public String toString() {
      return this.caption.getString();
   }

   public void set(T $$0) {
      T $$1 = (T)this.values.validateValue($$0).orElseGet(() -> {
         LOGGER.error("Illegal option value {} for {}", $$0, this.caption.getString());
         return this.initialValue;
      });
      if (!Minecraft.getInstance().isRunning()) {
         this.value = $$1;
      } else {
         if (!Objects.equals(this.value, $$1)) {
            this.value = $$1;
            this.onValueUpdate.accept(this.value);
         }
      }
   }

   public OptionInstance.ValueSet<T> values() {
      return this.values;
   }

   public static record AltEnum<T>(
      List<T> values, List<T> altValues, BooleanSupplier altCondition, OptionInstance.CycleableValueSet.ValueSetter<T> valueSetter, Codec<T> codec
   ) implements OptionInstance.CycleableValueSet<T> {
      @Override
      public CycleButton.ValueListSupplier<T> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(this.altCondition, this.values, this.altValues);
      }

      @Override
      public Optional<T> validateValue(T $$0) {
         return (this.altCondition.getAsBoolean() ? this.altValues : this.values).contains($$0) ? Optional.of($$0) : Optional.empty();
      }
   }

   public interface CaptionBasedToString<T> {
      Component toString(Component var1, T var2);
   }

   public static record ClampingLazyMaxIntRange(int minInclusive, IntSupplier maxSupplier, int encodableMaxInclusive)
      implements OptionInstance.IntRangeBase,
      OptionInstance.SliderableOrCyclableValueSet<Integer> {
      public Optional<Integer> validateValue(Integer $$0) {
         return Optional.of(Mth.clamp($$0, this.minInclusive(), this.maxInclusive()));
      }

      @Override
      public int maxInclusive() {
         return this.maxSupplier.getAsInt();
      }

      @Override
      public Codec<Integer> codec() {
         return Codec.INT
            .validate(
               $$0 -> {
                  int $$1 = this.encodableMaxInclusive + 1;
                  return $$0.compareTo(this.minInclusive) >= 0 && $$0.compareTo($$1) <= 0
                     ? DataResult.success($$0)
                     : DataResult.error(() -> "Value " + $$0 + " outside of range [" + this.minInclusive + ":" + $$1 + "]", $$0);
               }
            );
      }

      @Override
      public boolean createCycleButton() {
         return true;
      }

      @Override
      public CycleButton.ValueListSupplier<Integer> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(IntStream.range(this.minInclusive, this.maxInclusive() + 1).boxed().toList());
      }
   }

   interface CycleableValueSet<T> extends OptionInstance.ValueSet<T> {
      CycleButton.ValueListSupplier<T> valueListSupplier();

      default OptionInstance.CycleableValueSet.ValueSetter<T> valueSetter() {
         return OptionInstance::set;
      }

      @Override
      default Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> $$0, Options $$1, int $$2, int $$3, int $$4, Consumer<T> $$5
      ) {
         return $$6 -> CycleButton.builder($$6.toString)
               .withValues(this.valueListSupplier())
               .withTooltip($$0)
               .withInitialValue($$6.value)
               .create($$2, $$3, $$4, 20, $$6.caption, ($$3xx, $$4xx) -> {
                  this.valueSetter().set($$6, (T)$$4xx);
                  $$1.save();
                  $$5.accept($$4xx);
               });
      }

      public interface ValueSetter<T> {
         void set(OptionInstance<T> var1, T var2);
      }
   }

   public static record Enum<T>(List<T> values, Codec<T> codec) implements OptionInstance.CycleableValueSet<T> {
      @Override
      public Optional<T> validateValue(T $$0) {
         return this.values.contains($$0) ? Optional.of($$0) : Optional.empty();
      }

      @Override
      public CycleButton.ValueListSupplier<T> valueListSupplier() {
         return CycleButton.ValueListSupplier.create(this.values);
      }
   }

   public static record IntRange(int minInclusive, int maxInclusive, boolean applyValueImmediately) implements OptionInstance.IntRangeBase {
      public IntRange(int $$0, int $$1) {
         this($$0, $$1, true);
      }

      public Optional<Integer> validateValue(Integer $$0) {
         return $$0.compareTo(this.minInclusive()) >= 0 && $$0.compareTo(this.maxInclusive()) <= 0 ? Optional.of($$0) : Optional.empty();
      }

      @Override
      public Codec<Integer> codec() {
         return Codec.intRange(this.minInclusive, this.maxInclusive + 1);
      }
   }

   interface IntRangeBase extends OptionInstance.SliderableValueSet<Integer> {
      int minInclusive();

      int maxInclusive();

      default double toSliderValue(Integer $$0) {
         if ($$0 == this.minInclusive()) {
            return 0.0;
         } else {
            return $$0 == this.maxInclusive()
               ? 1.0
               : Mth.map((double)$$0.intValue() + 0.5, (double)this.minInclusive(), (double)this.maxInclusive() + 1.0, 0.0, 1.0);
         }
      }

      default Integer fromSliderValue(double $$0) {
         if ($$0 >= 1.0) {
            $$0 = 0.99999F;
         }

         return Mth.floor(Mth.map($$0, 0.0, 1.0, (double)this.minInclusive(), (double)this.maxInclusive() + 1.0));
      }

      default <R> OptionInstance.SliderableValueSet<R> xmap(final IntFunction<? extends R> $$0, final ToIntFunction<? super R> $$1) {
         return new OptionInstance.SliderableValueSet<R>() {
            @Override
            public Optional<R> validateValue(R $$0x) {
               return IntRangeBase.this.validateValue((T)Integer.valueOf($$1.applyAsInt($$0))).map($$0::apply);
            }

            @Override
            public double toSliderValue(R $$0x) {
               return IntRangeBase.this.toSliderValue($$1.applyAsInt($$0));
            }

            @Override
            public R fromSliderValue(double $$0x) {
               return (R)$$0.apply(IntRangeBase.this.fromSliderValue($$0));
            }

            @Override
            public Codec<R> codec() {
               return IntRangeBase.this.codec().xmap($$0::apply, $$1::applyAsInt);
            }
         };
      }
   }

   public static record LazyEnum<T>(Supplier<List<T>> values, Function<T, Optional<T>> validateValue, Codec<T> codec)
      implements OptionInstance.CycleableValueSet<T> {
      @Override
      public Optional<T> validateValue(T $$0) {
         return (Optional<T>)this.validateValue.apply($$0);
      }

      @Override
      public CycleButton.ValueListSupplier<T> valueListSupplier() {
         return CycleButton.ValueListSupplier.create((Collection<T>)this.values.get());
      }
   }

   public static final class OptionInstanceSliderButton<N> extends AbstractOptionSliderButton {
      private final OptionInstance<N> instance;
      private final OptionInstance.SliderableValueSet<N> values;
      private final OptionInstance.TooltipSupplier<N> tooltipSupplier;
      private final Consumer<N> onValueChanged;
      @Nullable
      private Long delayedApplyAt;
      private final boolean applyValueImmediately;

      OptionInstanceSliderButton(
         Options $$0,
         int $$1,
         int $$2,
         int $$3,
         int $$4,
         OptionInstance<N> $$5,
         OptionInstance.SliderableValueSet<N> $$6,
         OptionInstance.TooltipSupplier<N> $$7,
         Consumer<N> $$8,
         boolean $$9
      ) {
         super($$0, $$1, $$2, $$3, $$4, $$6.toSliderValue($$5.get()));
         this.instance = $$5;
         this.values = $$6;
         this.tooltipSupplier = $$7;
         this.onValueChanged = $$8;
         this.applyValueImmediately = $$9;
         this.updateMessage();
      }

      @Override
      protected void updateMessage() {
         this.setMessage((Component)this.instance.toString.apply(this.values.fromSliderValue(this.value)));
         this.setTooltip(this.tooltipSupplier.apply(this.values.fromSliderValue(this.value)));
      }

      @Override
      protected void applyValue() {
         if (this.applyValueImmediately) {
            this.applyUnsavedValue();
         } else {
            this.delayedApplyAt = Util.getMillis() + 600L;
         }
      }

      public void applyUnsavedValue() {
         N $$0 = this.values.fromSliderValue(this.value);
         if (!Objects.equals($$0, this.instance.get())) {
            this.instance.set($$0);
            this.onValueChanged.accept(this.instance.get());
         }
      }

      @Override
      public void renderWidget(GuiGraphics $$0, int $$1, int $$2, float $$3) {
         super.renderWidget($$0, $$1, $$2, $$3);
         if (this.delayedApplyAt != null && Util.getMillis() >= this.delayedApplyAt) {
            this.delayedApplyAt = null;
            this.applyUnsavedValue();
         }
      }
   }

   interface SliderableOrCyclableValueSet<T> extends OptionInstance.CycleableValueSet<T>, OptionInstance.SliderableValueSet<T> {
      boolean createCycleButton();

      @Override
      default Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> $$0, Options $$1, int $$2, int $$3, int $$4, Consumer<T> $$5
      ) {
         return this.createCycleButton()
            ? OptionInstance.CycleableValueSet.super.createButton($$0, $$1, $$2, $$3, $$4, $$5)
            : OptionInstance.SliderableValueSet.super.createButton($$0, $$1, $$2, $$3, $$4, $$5);
      }
   }

   interface SliderableValueSet<T> extends OptionInstance.ValueSet<T> {
      double toSliderValue(T var1);

      T fromSliderValue(double var1);

      default boolean applyValueImmediately() {
         return true;
      }

      @Override
      default Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> $$0, Options $$1, int $$2, int $$3, int $$4, Consumer<T> $$5
      ) {
         return $$6 -> new OptionInstance.OptionInstanceSliderButton<>($$1, $$2, $$3, $$4, 20, $$6, this, $$0, $$5, this.applyValueImmediately());
      }
   }

   @FunctionalInterface
   public interface TooltipSupplier<T> {
      @Nullable
      Tooltip apply(T var1);
   }

   public static enum UnitDouble implements OptionInstance.SliderableValueSet<Double> {
      INSTANCE;

      public Optional<Double> validateValue(Double $$0) {
         return $$0 >= 0.0 && $$0 <= 1.0 ? Optional.of($$0) : Optional.empty();
      }

      public double toSliderValue(Double $$0) {
         return $$0;
      }

      public Double fromSliderValue(double $$0) {
         return $$0;
      }

      public <R> OptionInstance.SliderableValueSet<R> xmap(final DoubleFunction<? extends R> $$0, final ToDoubleFunction<? super R> $$1) {
         return new OptionInstance.SliderableValueSet<R>() {
            @Override
            public Optional<R> validateValue(R $$0x) {
               return UnitDouble.this.validateValue($$1.applyAsDouble($$0)).map($$0::apply);
            }

            @Override
            public double toSliderValue(R $$0x) {
               return UnitDouble.this.toSliderValue($$1.applyAsDouble($$0));
            }

            @Override
            public R fromSliderValue(double $$0x) {
               return (R)$$0.apply(UnitDouble.this.fromSliderValue($$0));
            }

            @Override
            public Codec<R> codec() {
               return UnitDouble.this.codec().xmap($$0::apply, $$1::applyAsDouble);
            }
         };
      }

      @Override
      public Codec<Double> codec() {
         return Codec.withAlternative(Codec.doubleRange(0.0, 1.0), Codec.BOOL, $$0 -> $$0 ? 1.0 : 0.0);
      }
   }

   interface ValueSet<T> {
      Function<OptionInstance<T>, AbstractWidget> createButton(
         OptionInstance.TooltipSupplier<T> var1, Options var2, int var3, int var4, int var5, Consumer<T> var6
      );

      Optional<T> validateValue(T var1);

      Codec<T> codec();
   }
}
