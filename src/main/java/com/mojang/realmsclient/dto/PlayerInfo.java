package com.mojang.realmsclient.dto;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.mojang.util.UUIDTypeAdapter;
import java.util.UUID;
import javax.annotation.Nullable;

public class PlayerInfo extends ValueObject implements ReflectionBasedSerialization {
   @SerializedName("name")
   @Nullable
   private String name;
   @SerializedName("uuid")
   @JsonAdapter(UUIDTypeAdapter.class)
   private UUID uuid;
   @SerializedName("operator")
   private boolean operator;
   @SerializedName("accepted")
   private boolean accepted;
   @SerializedName("online")
   private boolean online;

   public String getName() {
      return this.name == null ? "" : this.name;
   }

   public void setName(String $$0) {
      this.name = $$0;
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public void setUuid(UUID $$0) {
      this.uuid = $$0;
   }

   public boolean isOperator() {
      return this.operator;
   }

   public void setOperator(boolean $$0) {
      this.operator = $$0;
   }

   public boolean getAccepted() {
      return this.accepted;
   }

   public void setAccepted(boolean $$0) {
      this.accepted = $$0;
   }

   public boolean getOnline() {
      return this.online;
   }

   public void setOnline(boolean $$0) {
      this.online = $$0;
   }
}
