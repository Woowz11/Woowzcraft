package net.minecraft.client.gui.screens.advancements;

import net.minecraft.advancements.AdvancementType;
import net.minecraft.resources.ResourceLocation;

public enum AdvancementWidgetType {
   OBTAINED(
      ResourceLocation.withDefaultNamespace("advancements/box_obtained"),
      ResourceLocation.withDefaultNamespace("advancements/task_frame_obtained"),
      ResourceLocation.withDefaultNamespace("advancements/challenge_frame_obtained"),
      ResourceLocation.withDefaultNamespace("advancements/goal_frame_obtained")
   ),
   UNOBTAINED(
      ResourceLocation.withDefaultNamespace("advancements/box_unobtained"),
      ResourceLocation.withDefaultNamespace("advancements/task_frame_unobtained"),
      ResourceLocation.withDefaultNamespace("advancements/challenge_frame_unobtained"),
      ResourceLocation.withDefaultNamespace("advancements/goal_frame_unobtained")
   );

   private final ResourceLocation boxSprite;
   private final ResourceLocation taskFrameSprite;
   private final ResourceLocation challengeFrameSprite;
   private final ResourceLocation goalFrameSprite;

   private AdvancementWidgetType(final ResourceLocation param3, final ResourceLocation param4, final ResourceLocation param5, final ResourceLocation param6) {
      this.boxSprite = $$0;
      this.taskFrameSprite = $$1;
      this.challengeFrameSprite = $$2;
      this.goalFrameSprite = $$3;
   }

   public ResourceLocation boxSprite() {
      return this.boxSprite;
   }

   public ResourceLocation frameSprite(AdvancementType $$0) {
      return switch($$0) {
         case TASK -> this.taskFrameSprite;
         case CHALLENGE -> this.challengeFrameSprite;
         case GOAL -> this.goalFrameSprite;
         default -> throw new MatchException(null, null);
      };
   }
}
