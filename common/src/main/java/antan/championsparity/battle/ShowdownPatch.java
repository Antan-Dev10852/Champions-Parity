package antan.championsparity.battle;

import antan.championsparity.ChampionsParity;
import antan.championsparity.config.ChampionsConfig;
import antan.championsparity.config.ConfigManager;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ShowdownPatch {
    private static final Gson GSON = new Gson();
    private static final List<String> SCRIPTS = List.of("status_effects.js", "moves.js", "abilities.js", "items.js");

    private ShowdownPatch() {
    }

    public static String apply(String source) {
        ChampionsConfig config = ConfigManager.get();
        if (!config.general.enabled) {
            return source;
        }
        StringBuilder patched = new StringBuilder(source)
                .append("\n;\nglobalThis.championsParity = Object.freeze(")
                .append(GSON.toJson(config))
                .append(");\n");
        for (String script : SCRIPTS) {
            patched.append("try {\n")
                    .append(read(script))
                    .append("\n} catch (error) {\n")
                    .append("console.log('[championsparity] Failed to apply ").append(script).append(": ' + error.stack);\n")
                    .append("}\n");
        }
        if (config.debug.logBattlePatch) {
            ChampionsParity.LOGGER.info("Appending battle engine patch with settings {}", GSON.toJson(config));
        }
        return patched.toString();
    }

    private static String read(String script) {
        String path = "/championsparity/battle/" + script;
        try (InputStream stream = ShowdownPatch.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing battle script " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read battle script " + path, exception);
        }
    }
}
