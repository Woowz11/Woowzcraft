package net.minecraft.client;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class KeyMapping implements Comparable<KeyMapping> {
   private static final Map<String, KeyMapping> ALL = Maps.newHashMap();
   private static final Map<InputConstants.Key, List<KeyMapping>> MAP = Maps.newHashMap();
   private final String name;
   private final InputConstants.Key defaultKey;
   private final KeyMapping.Category category;
   protected InputConstants.Key key;
   private boolean isDown;
   private int clickCount;

   public static void click(InputConstants.Key $$0) {
      forAllKeyMappings($$0, $$0x -> ++$$0x.clickCount);
   }

   public static void set(InputConstants.Key $$0, boolean $$1) {
      forAllKeyMappings($$0, $$1x -> $$1x.setDown($$1));
   }

   private static void forAllKeyMappings(InputConstants.Key $$0, Consumer<KeyMapping> $$1) {
      List<KeyMapping> $$2 = (List)MAP.get($$0);
      if ($$2 != null && !$$2.isEmpty()) {
         for(KeyMapping $$3 : $$2) {
            $$1.accept($$3);
         }
      }
   }

   public static void setAll() {
      Window $$0 = Minecraft.getInstance().getWindow();

      for(KeyMapping $$1 : ALL.values()) {
         if ($$1.shouldSetOnIngameFocus()) {
            $$1.setDown(InputConstants.isKeyDown($$0, $$1.key.getValue()));
         }
      }
   }

   public static void releaseAll() {
      for(KeyMapping $$0 : ALL.values()) {
         $$0.release();
      }
   }

   public static void restoreToggleStatesOnScreenClosed() {
      for(KeyMapping $$0 : ALL.values()) {
         if ($$0 instanceof ToggleKeyMapping $$1 && $$1.shouldRestoreStateOnScreenClosed()) {
            $$1.setDown(true);
         }
      }
   }

   public static void resetToggleKeys() {
      for(KeyMapping $$0 : ALL.values()) {
         if ($$0 instanceof ToggleKeyMapping $$1) {
            $$1.reset();
         }
      }
   }

   public static void resetMapping() {
      MAP.clear();

      for(KeyMapping $$0 : ALL.values()) {
         $$0.registerMapping($$0.key);
      }
   }

   public KeyMapping(String $$0, int $$1, KeyMapping.Category $$2) {
      this($$0, InputConstants.Type.KEYSYM, $$1, $$2);
   }

   public KeyMapping(String $$0, InputConstants.Type $$1, int $$2, KeyMapping.Category $$3) {
      this.name = $$0;
      this.key = $$1.getOrCreate($$2);
      this.defaultKey = this.key;
      this.category = $$3;
      ALL.put($$0, this);
      this.registerMapping(this.key);
   }

   public boolean isDown() {
      return this.isDown;
   }

   public KeyMapping.Category getCategory() {
      return this.category;
   }

   public boolean consumeClick() {
      if (this.clickCount == 0) {
         return false;
      } else {
         --this.clickCount;
         return true;
      }
   }

   protected void release() {
      this.clickCount = 0;
      this.setDown(false);
   }

   protected boolean shouldSetOnIngameFocus() {
      return this.key.getType() == InputConstants.Type.KEYSYM && this.key.getValue() != InputConstants.UNKNOWN.getValue();
   }

   public String getName() {
      return this.name;
   }

   public InputConstants.Key getDefaultKey() {
      return this.defaultKey;
   }

   public void setKey(InputConstants.Key $$0) {
      this.key = $$0;
   }

   public int compareTo(KeyMapping $$0) {
      return this.category == $$0.category
         ? I18n.get(this.name).compareTo(I18n.get($$0.name))
         : Integer.compare(KeyMapping.Category.SORT_ORDER.indexOf(this.category), KeyMapping.Category.SORT_ORDER.indexOf($$0.category));
   }

   public static Supplier<Component> createNameSupplier(String $$0) {
      KeyMapping $$1 = (KeyMapping)ALL.get($$0);
      return $$1 == null ? () -> Component.translatable($$0) : $$1::getTranslatedKeyMessage;
   }

   public boolean same(KeyMapping $$0) {
      return this.key.equals($$0.key);
   }

   public boolean isUnbound() {
      return this.key.equals(InputConstants.UNKNOWN);
   }

   public boolean matches(KeyEvent $$0) {
      if ($$0.key() == InputConstants.UNKNOWN.getValue()) {
         return this.key.getType() == InputConstants.Type.SCANCODE && this.key.getValue() == $$0.scancode();
      } else {
         return this.key.getType() == InputConstants.Type.KEYSYM && this.key.getValue() == $$0.key();
      }
   }

   public boolean matchesMouse(MouseButtonEvent $$0) {
      return this.key.getType() == InputConstants.Type.MOUSE && this.key.getValue() == $$0.button();
   }

   public Component getTranslatedKeyMessage() {
      return this.key.getDisplayName();
   }

   public boolean isDefault() {
      return this.key.equals(this.defaultKey);
   }

   public String saveString() {
      return this.key.getName();
   }

   public void setDown(boolean $$0) {
      this.isDown = $$0;
   }

   private void registerMapping(InputConstants.Key $$0) {
      ((List)MAP.computeIfAbsent($$0, $$0x -> new ArrayList())).add(this);
   }

   @Nullable
   public static KeyMapping get(String $$0) {
      return (KeyMapping)ALL.get($$0);
   }

   public static record Category(ResourceLocation id) {
      static final List<KeyMapping.Category> SORT_ORDER = new ArrayList();
      public static final KeyMapping.Category MOVEMENT = register("movement");
      public static final KeyMapping.Category MISC = register("misc");
      public static final KeyMapping.Category MULTIPLAYER = register("multiplayer");
      public static final KeyMapping.Category GAMEPLAY = register("gameplay");
      public static final KeyMapping.Category INVENTORY = register("inventory");
      public static final KeyMapping.Category CREATIVE = register("creative");
      public static final KeyMapping.Category SPECTATOR = register("spectator");

      private static KeyMapping.Category register(String $$0) {
         return register(ResourceLocation.withDefaultNamespace($$0));
      }

      public static KeyMapping.Category register(ResourceLocation $$0) {
         KeyMapping.Category $$1 = new KeyMapping.Category($$0);
         if (SORT_ORDER.contains($$1)) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "Category '%s' is already registered.", $$0));
         } else {
            SORT_ORDER.add($$1);
            return $$1;
         }
      }

      public Component label() {
         return Component.translatable(this.id.toLanguageKey("key.category"));
      }
   }
}
