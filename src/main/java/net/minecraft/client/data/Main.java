package net.minecraft.client.data;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.SharedConstants;
import net.minecraft.SuppressForbidden;
import net.minecraft.client.ClientBootstrap;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.WaypointStyleProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.server.Bootstrap;

public class Main {
   @DontObfuscate
   @SuppressForbidden(
      a = "System.out needed before bootstrap"
   )
   public static void main(String[] $$0) throws IOException {
      SharedConstants.tryDetectVersion();
      OptionParser $$1 = new OptionParser();
      OptionSpec<Void> $$2 = $$1.accepts("help", "Show the help menu").forHelp();
      OptionSpec<Void> $$3 = $$1.accepts("client", "Include client generators");
      OptionSpec<Void> $$4 = $$1.accepts("all", "Include all generators");
      OptionSpec<String> $$5 = $$1.accepts("output", "Output folder").withRequiredArg().defaultsTo("generated");
      OptionSet $$6 = $$1.parse($$0);
      if (!$$6.has($$2) && $$6.hasOptions()) {
         Path $$7 = Paths.get((String)$$5.value($$6));
         boolean $$8 = $$6.has($$4);
         boolean $$9 = $$8 || $$6.has($$3);
         Bootstrap.bootStrap();
         ClientBootstrap.bootstrap();
         DataGenerator $$10 = new DataGenerator($$7, SharedConstants.getCurrentVersion(), true);
         addClientProviders($$10, $$9);
         $$10.run();
      } else {
         $$1.printHelpOn(System.out);
      }
   }

   public static void addClientProviders(DataGenerator $$0, boolean $$1) {
      DataGenerator.PackGenerator $$2 = $$0.getVanillaPack($$1);
      $$2.addProvider(ModelProvider::new);
      $$2.addProvider(EquipmentAssetProvider::new);
      $$2.addProvider(WaypointStyleProvider::new);
      $$2.addProvider(AtlasProvider::new);
   }
}
