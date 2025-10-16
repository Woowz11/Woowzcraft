package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Type;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public record ItemTransform(Vector3fc rotation, Vector3fc translation, Vector3fc scale) {
   public static final ItemTransform NO_TRANSFORM = new ItemTransform(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));

   public void apply(boolean $$0, PoseStack.Pose $$1) {
      if (this == NO_TRANSFORM) {
         $$1.translate(-0.5F, -0.5F, -0.5F);
      } else {
         float $$2;
         float $$3;
         float $$4;
         if ($$0) {
            $$2 = -this.translation.x();
            $$3 = -this.rotation.y();
            $$4 = -this.rotation.z();
         } else {
            $$2 = this.translation.x();
            $$3 = this.rotation.y();
            $$4 = this.rotation.z();
         }

         $$1.translate($$2, this.translation.y(), this.translation.z());
         $$1.rotate(
            new Quaternionf().rotationXYZ(this.rotation.x() * (float) (Math.PI / 180.0), $$3 * (float) (Math.PI / 180.0), $$4 * (float) (Math.PI / 180.0))
         );
         $$1.scale(this.scale.x(), this.scale.y(), this.scale.z());
         $$1.translate(-0.5F, -0.5F, -0.5F);
      }
   }

   protected static class Deserializer implements JsonDeserializer<ItemTransform> {
      private static final Vector3f DEFAULT_ROTATION = new Vector3f(0.0F, 0.0F, 0.0F);
      private static final Vector3f DEFAULT_TRANSLATION = new Vector3f(0.0F, 0.0F, 0.0F);
      private static final Vector3f DEFAULT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);
      public static final float MAX_TRANSLATION = 5.0F;
      public static final float MAX_SCALE = 4.0F;

      public ItemTransform deserialize(JsonElement $$0, Type $$1, JsonDeserializationContext $$2) throws JsonParseException {
         JsonObject $$3 = $$0.getAsJsonObject();
         Vector3f $$4 = this.getVector3f($$3, "rotation", DEFAULT_ROTATION);
         Vector3f $$5 = this.getVector3f($$3, "translation", DEFAULT_TRANSLATION);
         $$5.mul(0.0625F);
         $$5.set(Mth.clamp($$5.x, -5.0F, 5.0F), Mth.clamp($$5.y, -5.0F, 5.0F), Mth.clamp($$5.z, -5.0F, 5.0F));
         Vector3f $$6 = this.getVector3f($$3, "scale", DEFAULT_SCALE);
         $$6.set(Mth.clamp($$6.x, -4.0F, 4.0F), Mth.clamp($$6.y, -4.0F, 4.0F), Mth.clamp($$6.z, -4.0F, 4.0F));
         return new ItemTransform($$4, $$5, $$6);
      }

      private Vector3f getVector3f(JsonObject $$0, String $$1, Vector3f $$2) {
         if (!$$0.has($$1)) {
            return $$2;
         } else {
            JsonArray $$3 = GsonHelper.getAsJsonArray($$0, $$1);
            if ($$3.size() != 3) {
               throw new JsonParseException("Expected 3 " + $$1 + " values, found: " + $$3.size());
            } else {
               float[] $$4 = new float[3];

               for(int $$5 = 0; $$5 < $$4.length; ++$$5) {
                  $$4[$$5] = GsonHelper.convertToFloat($$3.get($$5), $$1 + "[" + $$5 + "]");
               }

               return new Vector3f($$4[0], $$4[1], $$4[2]);
            }
         }
      }
   }
}
