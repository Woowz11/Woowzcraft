package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.world.item.ItemDisplayContext;

public record ItemTransforms(
   ItemTransform thirdPersonLeftHand,
   ItemTransform thirdPersonRightHand,
   ItemTransform firstPersonLeftHand,
   ItemTransform firstPersonRightHand,
   ItemTransform head,
   ItemTransform gui,
   ItemTransform ground,
   ItemTransform fixed,
   ItemTransform fixedFromBottom
) {
   public static final ItemTransforms NO_TRANSFORMS = new ItemTransforms(
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM,
      ItemTransform.NO_TRANSFORM
   );

   public ItemTransform getTransform(ItemDisplayContext $$0) {
      return switch($$0) {
         case THIRD_PERSON_LEFT_HAND -> this.thirdPersonLeftHand;
         case THIRD_PERSON_RIGHT_HAND -> this.thirdPersonRightHand;
         case FIRST_PERSON_LEFT_HAND -> this.firstPersonLeftHand;
         case FIRST_PERSON_RIGHT_HAND -> this.firstPersonRightHand;
         case HEAD -> this.head;
         case GUI -> this.gui;
         case GROUND -> this.ground;
         case FIXED -> this.fixed;
         case ON_SHELF -> this.fixedFromBottom;
         default -> ItemTransform.NO_TRANSFORM;
      };
   }

   protected static class Deserializer implements JsonDeserializer<ItemTransforms> {
      public ItemTransforms deserialize(JsonElement $$0, Type $$1, JsonDeserializationContext $$2) throws JsonParseException {
         JsonObject $$3 = $$0.getAsJsonObject();
         ItemTransform $$4 = this.getTransform($$2, $$3, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
         ItemTransform $$5 = this.getTransform($$2, $$3, ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
         if ($$5 == ItemTransform.NO_TRANSFORM) {
            $$5 = $$4;
         }

         ItemTransform $$6 = this.getTransform($$2, $$3, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
         ItemTransform $$7 = this.getTransform($$2, $$3, ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
         if ($$7 == ItemTransform.NO_TRANSFORM) {
            $$7 = $$6;
         }

         ItemTransform $$8 = this.getTransform($$2, $$3, ItemDisplayContext.HEAD);
         ItemTransform $$9 = this.getTransform($$2, $$3, ItemDisplayContext.GUI);
         ItemTransform $$10 = this.getTransform($$2, $$3, ItemDisplayContext.GROUND);
         ItemTransform $$11 = this.getTransform($$2, $$3, ItemDisplayContext.FIXED);
         ItemTransform $$12 = this.getTransform($$2, $$3, ItemDisplayContext.ON_SHELF);
         return new ItemTransforms($$5, $$4, $$7, $$6, $$8, $$9, $$10, $$11, $$12);
      }

      private ItemTransform getTransform(JsonDeserializationContext $$0, JsonObject $$1, ItemDisplayContext $$2) {
         String $$3 = $$2.getSerializedName();
         return $$1.has($$3) ? $$0.deserialize($$1.get($$3), ItemTransform.class) : ItemTransform.NO_TRANSFORM;
      }
   }
}
