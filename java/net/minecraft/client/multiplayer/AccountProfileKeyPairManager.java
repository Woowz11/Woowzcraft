package net.minecraft.client.multiplayer;

import com.google.common.base.Strings;
import com.google.gson.JsonElement;
import com.mojang.authlib.exceptions.MinecraftClientException;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.minecraft.InsecurePublicKeyException.MissingException;
import com.mojang.authlib.yggdrasil.response.KeyPairResponse;
import com.mojang.authlib.yggdrasil.response.KeyPairResponse.KeyPair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.PublicKey;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;
import org.slf4j.Logger;

public class AccountProfileKeyPairManager implements ProfileKeyPairManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Duration MINIMUM_PROFILE_KEY_REFRESH_INTERVAL = Duration.ofHours(1L);
   private static final Path PROFILE_KEY_PAIR_DIR = Path.of("profilekeys");
   private final UserApiService userApiService;
   private final Path profileKeyPairPath;
   private CompletableFuture<Optional<ProfileKeyPair>> keyPair = CompletableFuture.completedFuture(Optional.empty());
   private Instant nextProfileKeyRefreshTime = Instant.EPOCH;

   public AccountProfileKeyPairManager(UserApiService $$0, UUID $$1, Path $$2) {
      this.userApiService = $$0;
      this.profileKeyPairPath = $$2.resolve(PROFILE_KEY_PAIR_DIR).resolve($$1 + ".json");
   }

   @Override
   public CompletableFuture<Optional<ProfileKeyPair>> prepareKeyPair() {
      this.nextProfileKeyRefreshTime = Instant.now().plus(MINIMUM_PROFILE_KEY_REFRESH_INTERVAL);
      this.keyPair = this.keyPair.thenCompose(this::readOrFetchProfileKeyPair);
      return this.keyPair;
   }

   @Override
   public boolean shouldRefreshKeyPair() {
      return this.keyPair.isDone() && Instant.now().isAfter(this.nextProfileKeyRefreshTime)
         ? ((Optional)this.keyPair.join()).map(ProfileKeyPair::dueRefresh).orElse(true)
         : false;
   }

   private CompletableFuture<Optional<ProfileKeyPair>> readOrFetchProfileKeyPair(Optional<ProfileKeyPair> $$0) {
      return CompletableFuture.supplyAsync(() -> {
         if ($$0.isPresent() && !((ProfileKeyPair)$$0.get()).dueRefresh()) {
            if (!SharedConstants.IS_RUNNING_IN_IDE) {
               this.writeProfileKeyPair(null);
            }

            return $$0;
         } else {
            try {
               ProfileKeyPair $$1 = this.fetchProfileKeyPair(this.userApiService);
               this.writeProfileKeyPair($$1);
               return Optional.ofNullable($$1);
            } catch (CryptException | MinecraftClientException | IOException var3) {
               LOGGER.error("Failed to retrieve profile key pair", var3);
               this.writeProfileKeyPair(null);
               return $$0;
            }
         }
      }, Util.nonCriticalIoPool());
   }

   private Optional<ProfileKeyPair> readProfileKeyPair() {
      if (Files.notExists(this.profileKeyPairPath, new LinkOption[0])) {
         return Optional.empty();
      } else {
         try {
            BufferedReader $$0 = Files.newBufferedReader(this.profileKeyPairPath);

            Optional var2;
            try {
               var2 = ProfileKeyPair.CODEC.parse(JsonOps.INSTANCE, StrictJsonParser.parse($$0)).result();
            } catch (Throwable var5) {
               if ($$0 != null) {
                  try {
                     $$0.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if ($$0 != null) {
               $$0.close();
            }

            return var2;
         } catch (Exception var6) {
            LOGGER.error("Failed to read profile key pair file {}", this.profileKeyPairPath, var6);
            return Optional.empty();
         }
      }
   }

   private void writeProfileKeyPair(@Nullable ProfileKeyPair $$0) {
      try {
         Files.deleteIfExists(this.profileKeyPairPath);
      } catch (IOException var3) {
         LOGGER.error("Failed to delete profile key pair file {}", this.profileKeyPairPath, var3);
      }

      if ($$0 != null) {
         if (SharedConstants.IS_RUNNING_IN_IDE) {
            ProfileKeyPair.CODEC.encodeStart(JsonOps.INSTANCE, $$0).ifSuccess($$0x -> {
               try {
                  Files.createDirectories(this.profileKeyPairPath.getParent());
                  Files.writeString(this.profileKeyPairPath, $$0x.toString());
               } catch (Exception var3xx) {
                  LOGGER.error("Failed to write profile key pair file {}", this.profileKeyPairPath, var3xx);
               }
            });
         }
      }
   }

   @Nullable
   private ProfileKeyPair fetchProfileKeyPair(UserApiService $$0) throws CryptException, IOException {
      KeyPairResponse $$1 = $$0.getKeyPair();
      if ($$1 != null) {
         ProfilePublicKey.Data $$2 = parsePublicKey($$1);
         return new ProfileKeyPair(Crypt.stringToPemRsaPrivateKey($$1.keyPair().privateKey()), new ProfilePublicKey($$2), Instant.parse($$1.refreshedAfter()));
      } else {
         return null;
      }
   }

   private static ProfilePublicKey.Data parsePublicKey(KeyPairResponse $$0) throws CryptException {
      KeyPair $$1 = $$0.keyPair();
      if ($$1 != null && !Strings.isNullOrEmpty($$1.publicKey()) && $$0.publicKeySignature() != null && $$0.publicKeySignature().array().length != 0) {
         try {
            Instant $$2 = Instant.parse($$0.expiresAt());
            PublicKey $$3 = Crypt.stringToRsaPublicKey($$1.publicKey());
            ByteBuffer $$4 = $$0.publicKeySignature();
            return new ProfilePublicKey.Data($$2, $$3, $$4.array());
         } catch (IllegalArgumentException | DateTimeException var5) {
            throw new CryptException(var5);
         }
      } else {
         throw new CryptException(new MissingException("Missing public key"));
      }
   }
}
