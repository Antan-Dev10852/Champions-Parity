package antan.championsparity.config;

import antan.championsparity.ChampionsParity;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Path FILE = Path.of("config", ChampionsParity.MOD_ID + ".json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static ChampionsConfig config;

    private ConfigManager() {
    }

    public static synchronized ChampionsConfig get() {
        if (config == null) {
            config = load();
        }
        return config;
    }

    private static ChampionsConfig load() {
        ChampionsConfig loaded = new ChampionsConfig();
        try {
            if (Files.exists(FILE)) {
                ChampionsConfig parsed = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), ChampionsConfig.class);
                if (parsed != null) {
                    loaded = parsed;
                }
            }
            loaded.validate();
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(loaded), StandardCharsets.UTF_8);
        } catch (IOException | JsonParseException exception) {
            ChampionsParity.LOGGER.error("Could not load {}, using defaults", FILE, exception);
            loaded = new ChampionsConfig();
        }
        return loaded;
    }
}
