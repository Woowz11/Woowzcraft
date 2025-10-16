package net.minecraft.client.tutorial;

import java.util.function.Function;

public enum TutorialSteps {
   MOVEMENT("movement", MovementTutorialStepInstance::new),
   FIND_TREE("find_tree", FindTreeTutorialStepInstance::new),
   PUNCH_TREE("punch_tree", PunchTreeTutorialStepInstance::new),
   OPEN_INVENTORY("open_inventory", OpenInventoryTutorialStep::new),
   CRAFT_PLANKS("craft_planks", CraftPlanksTutorialStep::new),
   NONE("none", CompletedTutorialStepInstance::new);

   private final String name;
   private final Function<Tutorial, ? extends TutorialStepInstance> constructor;

   private <T extends TutorialStepInstance> TutorialSteps(final String param3, final Function<Tutorial, T> param4) {
      this.name = $$0;
      this.constructor = $$1;
   }

   public TutorialStepInstance create(Tutorial $$0) {
      return (TutorialStepInstance)this.constructor.apply($$0);
   }

   public String getName() {
      return this.name;
   }

   public static TutorialSteps getByName(String $$0) {
      for(TutorialSteps $$1 : values()) {
         if ($$1.name.equals($$0)) {
            return $$1;
         }
      }

      return NONE;
   }
}
