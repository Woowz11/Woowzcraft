package net.minecraft.client.model;

public record AdultAndBabyModelPair<T extends Model>(T adultModel, T babyModel) {
   public T getModel(boolean $$0) {
      return (T)($$0 ? this.babyModel : this.adultModel);
   }
}
