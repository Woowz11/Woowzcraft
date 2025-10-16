package com.mojang.realmsclient.dto;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import javax.annotation.Nullable;

public class GuardedSerializer {
   ExclusionStrategy strategy = new ExclusionStrategy(this) {
      @Override
      public boolean shouldSkipClass(Class<?> $$0) {
         return false;
      }

      @Override
      public boolean shouldSkipField(FieldAttributes $$0) {
         return $$0.getAnnotation(Exclude.class) != null;
      }
   };
   private final Gson gson = new GsonBuilder().addSerializationExclusionStrategy(this.strategy).addDeserializationExclusionStrategy(this.strategy).create();

   public String toJson(ReflectionBasedSerialization $$0) {
      return this.gson.toJson($$0);
   }

   public String toJson(JsonElement $$0) {
      return this.gson.toJson($$0);
   }

   @Nullable
   public <T extends ReflectionBasedSerialization> T fromJson(String $$0, Class<T> $$1) {
      return this.gson.fromJson($$0, $$1);
   }
}
