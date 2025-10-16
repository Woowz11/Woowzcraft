package com.mojang.realmsclient.client;

import com.mojang.realmsclient.exception.RealmsHttpException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;

public abstract class Request<T extends Request<T>> {
   protected HttpURLConnection connection;
   private boolean connected;
   protected String url;
   private static final int DEFAULT_READ_TIMEOUT = 60000;
   private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
   private static final String IS_SNAPSHOT_KEY = "Is-Prerelease";
   private static final String COOKIE_KEY = "Cookie";

   public Request(String $$0, int $$1, int $$2) {
      try {
         this.url = $$0;
         Proxy $$3 = RealmsClientConfig.getProxy();
         if ($$3 != null) {
            this.connection = (HttpURLConnection)new URL($$0).openConnection($$3);
         } else {
            this.connection = (HttpURLConnection)new URL($$0).openConnection();
         }

         this.connection.setConnectTimeout($$1);
         this.connection.setReadTimeout($$2);
      } catch (MalformedURLException var5) {
         throw new RealmsHttpException(var5.getMessage(), var5);
      } catch (IOException var6) {
         throw new RealmsHttpException(var6.getMessage(), var6);
      }
   }

   public void cookie(String $$0, String $$1) {
      cookie(this.connection, $$0, $$1);
   }

   public static void cookie(HttpURLConnection $$0, String $$1, String $$2) {
      String $$3 = $$0.getRequestProperty("Cookie");
      if ($$3 == null) {
         $$0.setRequestProperty("Cookie", $$1 + "=" + $$2);
      } else {
         $$0.setRequestProperty("Cookie", $$3 + ";" + $$1 + "=" + $$2);
      }
   }

   public void addSnapshotHeader(boolean $$0) {
      this.connection.addRequestProperty("Is-Prerelease", String.valueOf($$0));
   }

   public int getRetryAfterHeader() {
      return getRetryAfterHeader(this.connection);
   }

   public static int getRetryAfterHeader(HttpURLConnection $$0) {
      String $$1 = $$0.getHeaderField("Retry-After");

      try {
         return Integer.valueOf($$1);
      } catch (Exception var3) {
         return 5;
      }
   }

   public int responseCode() {
      try {
         this.connect();
         return this.connection.getResponseCode();
      } catch (Exception var2) {
         throw new RealmsHttpException(var2.getMessage(), var2);
      }
   }

   public String text() {
      try {
         this.connect();
         String $$0;
         if (this.responseCode() >= 400) {
            $$0 = this.read(this.connection.getErrorStream());
         } else {
            $$0 = this.read(this.connection.getInputStream());
         }

         this.dispose();
         return $$0;
      } catch (IOException var2) {
         throw new RealmsHttpException(var2.getMessage(), var2);
      }
   }

   private String read(@Nullable InputStream $$0) throws IOException {
      if ($$0 == null) {
         return "";
      } else {
         InputStreamReader $$1 = new InputStreamReader($$0, StandardCharsets.UTF_8);
         StringBuilder $$2 = new StringBuilder();

         for(int $$3 = $$1.read(); $$3 != -1; $$3 = $$1.read()) {
            $$2.append((char)$$3);
         }

         return $$2.toString();
      }
   }

   private void dispose() {
      byte[] $$0 = new byte[1024];

      try {
         InputStream $$1 = this.connection.getInputStream();

         while($$1.read($$0) > 0) {
         }

         $$1.close();
         return;
      } catch (Exception var9) {
         try {
            InputStream $$3 = this.connection.getErrorStream();
            if ($$3 != null) {
               while($$3.read($$0) > 0) {
               }

               $$3.close();
               return;
            }
         } catch (IOException var8) {
            return;
         }
      } finally {
         if (this.connection != null) {
            this.connection.disconnect();
         }
      }
   }

   protected T connect() {
      if (this.connected) {
         return (T)this;
      } else {
         T $$0 = this.doConnect();
         this.connected = true;
         return $$0;
      }
   }

   protected abstract T doConnect();

   public static Request<?> get(String $$0) {
      return new Request.Get($$0, 5000, 60000);
   }

   public static Request<?> get(String $$0, int $$1, int $$2) {
      return new Request.Get($$0, $$1, $$2);
   }

   public static Request<?> post(String $$0, String $$1) {
      return new Request.Post($$0, $$1, 5000, 60000);
   }

   public static Request<?> post(String $$0, String $$1, int $$2, int $$3) {
      return new Request.Post($$0, $$1, $$2, $$3);
   }

   public static Request<?> delete(String $$0) {
      return new Request.Delete($$0, 5000, 60000);
   }

   public static Request<?> put(String $$0, String $$1) {
      return new Request.Put($$0, $$1, 5000, 60000);
   }

   public static Request<?> put(String $$0, String $$1, int $$2, int $$3) {
      return new Request.Put($$0, $$1, $$2, $$3);
   }

   public String getHeader(String $$0) {
      return getHeader(this.connection, $$0);
   }

   public static String getHeader(HttpURLConnection $$0, String $$1) {
      try {
         return $$0.getHeaderField($$1);
      } catch (Exception var3) {
         return "";
      }
   }

   public static class Delete extends Request<Request.Delete> {
      public Delete(String $$0, int $$1, int $$2) {
         super($$0, $$1, $$2);
      }

      public Request.Delete doConnect() {
         try {
            this.connection.setDoOutput(true);
            this.connection.setRequestMethod("DELETE");
            this.connection.connect();
            return this;
         } catch (Exception var2) {
            throw new RealmsHttpException(var2.getMessage(), var2);
         }
      }
   }

   public static class Get extends Request<Request.Get> {
      public Get(String $$0, int $$1, int $$2) {
         super($$0, $$1, $$2);
      }

      public Request.Get doConnect() {
         try {
            this.connection.setDoInput(true);
            this.connection.setDoOutput(true);
            this.connection.setUseCaches(false);
            this.connection.setRequestMethod("GET");
            return this;
         } catch (Exception var2) {
            throw new RealmsHttpException(var2.getMessage(), var2);
         }
      }
   }

   public static class Post extends Request<Request.Post> {
      private final String content;

      public Post(String $$0, String $$1, int $$2, int $$3) {
         super($$0, $$2, $$3);
         this.content = $$1;
      }

      public Request.Post doConnect() {
         try {
            if (this.content != null) {
               this.connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            }

            this.connection.setDoInput(true);
            this.connection.setDoOutput(true);
            this.connection.setUseCaches(false);
            this.connection.setRequestMethod("POST");
            OutputStream $$0 = this.connection.getOutputStream();
            OutputStreamWriter $$1 = new OutputStreamWriter($$0, "UTF-8");
            $$1.write(this.content);
            $$1.close();
            $$0.flush();
            return this;
         } catch (Exception var3) {
            throw new RealmsHttpException(var3.getMessage(), var3);
         }
      }
   }

   public static class Put extends Request<Request.Put> {
      private final String content;

      public Put(String $$0, String $$1, int $$2, int $$3) {
         super($$0, $$2, $$3);
         this.content = $$1;
      }

      public Request.Put doConnect() {
         try {
            if (this.content != null) {
               this.connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            }

            this.connection.setDoOutput(true);
            this.connection.setDoInput(true);
            this.connection.setRequestMethod("PUT");
            OutputStream $$0 = this.connection.getOutputStream();
            OutputStreamWriter $$1 = new OutputStreamWriter($$0, "UTF-8");
            $$1.write(this.content);
            $$1.close();
            $$0.flush();
            return this;
         } catch (Exception var3) {
            throw new RealmsHttpException(var3.getMessage(), var3);
         }
      }
   }
}
