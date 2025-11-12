package idk.mc127110_revert;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Path;

public class Mc127110_revert implements ModInitializer {
    public static final String MOD_ID = "mc127110_revert";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);


    public static ModConfig CONFIG;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json");

    @Override
    public void onInitialize() {

        CONFIG = loadConfig();
        LOGGER.info("MC-127110 Revert Mod loaded! Water buckets are buggy again. Config: {}", CONFIG);
    }


    public static class ModConfig {
        public boolean revertPlayerBucketInteraction = true;
        public boolean revertDispenserInteraction = true;

        @Override
        public String toString() {
            return "Config{" +
                    "player=" + revertPlayerBucketInteraction +
                    ", dispenser=" + revertDispenserInteraction +
                    '}';
        }
    }


    private static ModConfig loadConfig() {
        File configFile = CONFIG_PATH.toFile();
        if (configFile.exists()) {
            try (Reader reader = new FileReader(configFile)) {
                LOGGER.info("Loaded configuration from: {}", CONFIG_PATH.toString());
                ModConfig loadedConfig = GSON.fromJson(reader, ModConfig.class);
                if (loadedConfig == null) {
                    LOGGER.warn("Configuration file was empty or corrupt! Loading default.");
                    return saveDefaultConfig();
                }
                return loadedConfig;
            } catch (IOException e) {
                LOGGER.error("Failed to read configuration file: ", e);
            }
        }
        return saveDefaultConfig();
    }

    private static ModConfig saveDefaultConfig() {
        ModConfig defaultConfig = new ModConfig();
        try (FileWriter writer = new FileWriter(CONFIG_PATH.toFile())) {
            GSON.toJson(defaultConfig, writer);
            LOGGER.info("Saved default configuration to: {}", CONFIG_PATH.toString());
        } catch (IOException e) {
            LOGGER.error("Failed to write configuration file: ", e);
        }
        return defaultConfig;
    }
}