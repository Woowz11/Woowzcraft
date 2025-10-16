package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public abstract class RenderStateShard {
   public static final double MAX_ENCHANTMENT_GLINT_SPEED_MILLIS = 8.0;
   protected final String name;
   private final Runnable setupState;
   private final Runnable clearState;
   protected static final RenderStateShard.TextureStateShard BLOCK_SHEET_MIPPED = new RenderStateShard.TextureStateShard(TextureAtlas.LOCATION_BLOCKS, true);
   protected static final RenderStateShard.TextureStateShard BLOCK_SHEET = new RenderStateShard.TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false);
   protected static final RenderStateShard.EmptyTextureStateShard NO_TEXTURE = new RenderStateShard.EmptyTextureStateShard();
   protected static final RenderStateShard.TexturingStateShard DEFAULT_TEXTURING = new RenderStateShard.TexturingStateShard("default_texturing", () -> {
   }, () -> {
   });
   protected static final RenderStateShard.TexturingStateShard GLINT_TEXTURING = new RenderStateShard.TexturingStateShard(
      "glint_texturing", () -> setupGlintTexturing(8.0F), RenderSystem::resetTextureMatrix
   );
   protected static final RenderStateShard.TexturingStateShard ENTITY_GLINT_TEXTURING = new RenderStateShard.TexturingStateShard(
      "entity_glint_texturing", () -> setupGlintTexturing(0.5F), RenderSystem::resetTextureMatrix
   );
   protected static final RenderStateShard.TexturingStateShard ARMOR_ENTITY_GLINT_TEXTURING = new RenderStateShard.TexturingStateShard(
      "armor_entity_glint_texturing", () -> setupGlintTexturing(0.16F), RenderSystem::resetTextureMatrix
   );
   protected static final RenderStateShard.LightmapStateShard LIGHTMAP = new RenderStateShard.LightmapStateShard(true);
   protected static final RenderStateShard.LightmapStateShard NO_LIGHTMAP = new RenderStateShard.LightmapStateShard(false);
   protected static final RenderStateShard.OverlayStateShard OVERLAY = new RenderStateShard.OverlayStateShard(true);
   protected static final RenderStateShard.OverlayStateShard NO_OVERLAY = new RenderStateShard.OverlayStateShard(false);
   protected static final RenderStateShard.LayeringStateShard NO_LAYERING = new RenderStateShard.LayeringStateShard("no_layering", () -> {
   }, () -> {
   });
   protected static final RenderStateShard.LayeringStateShard VIEW_OFFSET_Z_LAYERING = new RenderStateShard.LayeringStateShard(
      "view_offset_z_layering", () -> {
         Matrix4fStack $$0 = RenderSystem.getModelViewStack();
         $$0.pushMatrix();
         RenderSystem.getProjectionType().applyLayeringTransform($$0, 1.0F);
      }, () -> {
         Matrix4fStack $$0 = RenderSystem.getModelViewStack();
         $$0.popMatrix();
      }
   );
   protected static final RenderStateShard.LayeringStateShard VIEW_OFFSET_Z_LAYERING_FORWARD = new RenderStateShard.LayeringStateShard(
      "view_offset_z_layering_forward", () -> {
         Matrix4fStack $$0 = RenderSystem.getModelViewStack();
         $$0.pushMatrix();
         RenderSystem.getProjectionType().applyLayeringTransform($$0, -1.0F);
      }, () -> {
         Matrix4fStack $$0 = RenderSystem.getModelViewStack();
         $$0.popMatrix();
      }
   );
   protected static final RenderStateShard.OutputStateShard MAIN_TARGET = new RenderStateShard.OutputStateShard(
      "main_target", () -> Minecraft.getInstance().getMainRenderTarget()
   );
   protected static final RenderStateShard.OutputStateShard OUTLINE_TARGET = new RenderStateShard.OutputStateShard("outline_target", () -> {
      RenderTarget $$0 = Minecraft.getInstance().levelRenderer.entityOutlineTarget();
      return $$0 != null ? $$0 : Minecraft.getInstance().getMainRenderTarget();
   });
   protected static final RenderStateShard.OutputStateShard WEATHER_TARGET = new RenderStateShard.OutputStateShard("weather_target", () -> {
      RenderTarget $$0 = Minecraft.getInstance().levelRenderer.getWeatherTarget();
      return $$0 != null ? $$0 : Minecraft.getInstance().getMainRenderTarget();
   });
   protected static final RenderStateShard.OutputStateShard ITEM_ENTITY_TARGET = new RenderStateShard.OutputStateShard("item_entity_target", () -> {
      RenderTarget $$0 = Minecraft.getInstance().levelRenderer.getItemEntityTarget();
      return $$0 != null ? $$0 : Minecraft.getInstance().getMainRenderTarget();
   });
   protected static final RenderStateShard.LineStateShard DEFAULT_LINE = new RenderStateShard.LineStateShard(OptionalDouble.of(1.0));

   public RenderStateShard(String $$0, Runnable $$1, Runnable $$2) {
      this.name = $$0;
      this.setupState = $$1;
      this.clearState = $$2;
   }

   public void setupRenderState() {
      this.setupState.run();
   }

   public void clearRenderState() {
      this.clearState.run();
   }

   public String toString() {
      return this.name;
   }

   public String getName() {
      return this.name;
   }

   private static void setupGlintTexturing(float $$0) {
      long $$1 = (long)((double)Util.getMillis() * Minecraft.getInstance().options.glintSpeed().get() * 8.0);
      float $$2 = (float)($$1 % 110000L) / 110000.0F;
      float $$3 = (float)($$1 % 30000L) / 30000.0F;
      Matrix4f $$4 = new Matrix4f().translation(-$$2, $$3, 0.0F);
      $$4.rotateZ((float) (Math.PI / 18)).scale($$0);
      RenderSystem.setTextureMatrix($$4);
   }

   static class BooleanStateShard extends RenderStateShard {
      private final boolean enabled;

      public BooleanStateShard(String $$0, Runnable $$1, Runnable $$2, boolean $$3) {
         super($$0, $$1, $$2);
         this.enabled = $$3;
      }

      @Override
      public String toString() {
         return this.name + "[" + this.enabled + "]";
      }
   }

   protected static class EmptyTextureStateShard extends RenderStateShard {
      public EmptyTextureStateShard(Runnable $$0, Runnable $$1) {
         super("texture", $$0, $$1);
      }

      EmptyTextureStateShard() {
         super("texture", () -> {
         }, () -> {
         });
      }

      protected Optional<ResourceLocation> cutoutTexture() {
         return Optional.empty();
      }
   }

   protected static class LayeringStateShard extends RenderStateShard {
      public LayeringStateShard(String $$0, Runnable $$1, Runnable $$2) {
         super($$0, $$1, $$2);
      }
   }

   protected static class LightmapStateShard extends RenderStateShard.BooleanStateShard {
      public LightmapStateShard(boolean $$0) {
         super("lightmap", () -> {
            if ($$0) {
               Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
            }
         }, () -> {
            if ($$0) {
               Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
            }
         }, $$0);
      }
   }

   protected static class LineStateShard extends RenderStateShard {
      private final OptionalDouble width;

      public LineStateShard(OptionalDouble $$0) {
         super("line_width", () -> {
            if (!Objects.equals($$0, OptionalDouble.of(1.0))) {
               if ($$0.isPresent()) {
                  RenderSystem.lineWidth((float)$$0.getAsDouble());
               } else {
                  RenderSystem.lineWidth(Math.max(2.5F, (float)Minecraft.getInstance().getWindow().getWidth() / 1920.0F * 2.5F));
               }
            }
         }, () -> {
            if (!Objects.equals($$0, OptionalDouble.of(1.0))) {
               RenderSystem.lineWidth(1.0F);
            }
         });
         this.width = $$0;
      }

      @Override
      public String toString() {
         return this.name + "[" + (this.width.isPresent() ? this.width.getAsDouble() : "window_scale") + "]";
      }
   }

   protected static class MultiTextureStateShard extends RenderStateShard.EmptyTextureStateShard {
      private final Optional<ResourceLocation> cutoutTexture;

      MultiTextureStateShard(List<RenderStateShard.MultiTextureStateShard.Entry> $$0) {
         super(() -> {
            for(int $$1 = 0; $$1 < $$0.size(); ++$$1) {
               RenderStateShard.MultiTextureStateShard.Entry $$2 = (RenderStateShard.MultiTextureStateShard.Entry)$$0.get($$1);
               TextureManager $$3 = Minecraft.getInstance().getTextureManager();
               AbstractTexture $$4 = $$3.getTexture($$2.id);
               $$4.setUseMipmaps($$2.mipmap);
               RenderSystem.setShaderTexture($$1, $$4.getTextureView());
            }
         }, () -> {
         });
         this.cutoutTexture = $$0.isEmpty() ? Optional.empty() : Optional.of(((RenderStateShard.MultiTextureStateShard.Entry)$$0.getFirst()).id);
      }

      @Override
      protected Optional<ResourceLocation> cutoutTexture() {
         return this.cutoutTexture;
      }

      public static RenderStateShard.MultiTextureStateShard.Builder builder() {
         return new RenderStateShard.MultiTextureStateShard.Builder();
      }

      public static final class Builder {
         private final ImmutableList.Builder<RenderStateShard.MultiTextureStateShard.Entry> builder = new ImmutableList.Builder();

         public RenderStateShard.MultiTextureStateShard.Builder add(ResourceLocation $$0, boolean $$1) {
            this.builder.add(new RenderStateShard.MultiTextureStateShard.Entry($$0, $$1));
            return this;
         }

         public RenderStateShard.MultiTextureStateShard build() {
            return new RenderStateShard.MultiTextureStateShard(this.builder.build());
         }
      }

      static record Entry(ResourceLocation id, boolean mipmap) {
         final ResourceLocation id;
         final boolean mipmap;
      }
   }

   protected static final class OffsetTexturingStateShard extends RenderStateShard.TexturingStateShard {
      public OffsetTexturingStateShard(float $$0, float $$1) {
         super("offset_texturing", () -> RenderSystem.setTextureMatrix(new Matrix4f().translation($$0, $$1, 0.0F)), () -> RenderSystem.resetTextureMatrix());
      }
   }

   protected static class OutputStateShard extends RenderStateShard {
      private final Supplier<RenderTarget> renderTargetSupplier;

      public OutputStateShard(String $$0, Supplier<RenderTarget> $$1) {
         super($$0, () -> {
         }, () -> {
         });
         this.renderTargetSupplier = $$1;
      }

      public RenderTarget getRenderTarget() {
         return (RenderTarget)this.renderTargetSupplier.get();
      }
   }

   protected static class OverlayStateShard extends RenderStateShard.BooleanStateShard {
      public OverlayStateShard(boolean $$0) {
         super("overlay", () -> {
            if ($$0) {
               Minecraft.getInstance().gameRenderer.overlayTexture().setupOverlayColor();
            }
         }, () -> {
            if ($$0) {
               Minecraft.getInstance().gameRenderer.overlayTexture().teardownOverlayColor();
            }
         }, $$0);
      }
   }

   protected static class TextureStateShard extends RenderStateShard.EmptyTextureStateShard {
      private final Optional<ResourceLocation> texture;
      private final boolean mipmap;

      public TextureStateShard(ResourceLocation $$0, boolean $$1) {
         super(() -> {
            TextureManager $$2 = Minecraft.getInstance().getTextureManager();
            AbstractTexture $$3 = $$2.getTexture($$0);
            $$3.setUseMipmaps($$1);
            RenderSystem.setShaderTexture(0, $$3.getTextureView());
         }, () -> {
         });
         this.texture = Optional.of($$0);
         this.mipmap = $$1;
      }

      @Override
      public String toString() {
         return this.name + "[" + this.texture + "(mipmap=" + this.mipmap + ")]";
      }

      @Override
      protected Optional<ResourceLocation> cutoutTexture() {
         return this.texture;
      }
   }

   protected static class TexturingStateShard extends RenderStateShard {
      public TexturingStateShard(String $$0, Runnable $$1, Runnable $$2) {
         super($$0, $$1, $$2);
      }
   }
}
