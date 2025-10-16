package com.mojang.realmsclient.gui.screens;

import javax.annotation.Nullable;

public class UploadResult {
   public final int statusCode;
   @Nullable
   public final String errorMessage;

   UploadResult(int $$0, String $$1) {
      this.statusCode = $$0;
      this.errorMessage = $$1;
   }

   @Nullable
   public String getSimplifiedErrorMessage() {
      if (this.statusCode >= 200 && this.statusCode < 300) {
         return null;
      } else {
         return this.statusCode == 400 && this.errorMessage != null ? this.errorMessage : String.valueOf(this.statusCode);
      }
   }

   public static class Builder {
      private int statusCode = -1;
      private String errorMessage;

      public UploadResult.Builder withStatusCode(int $$0) {
         this.statusCode = $$0;
         return this;
      }

      public UploadResult.Builder withErrorMessage(@Nullable String $$0) {
         this.errorMessage = $$0;
         return this;
      }

      public UploadResult build() {
         return new UploadResult(this.statusCode, this.errorMessage);
      }
   }
}
