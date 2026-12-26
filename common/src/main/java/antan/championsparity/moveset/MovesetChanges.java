package antan.championsparity.moveset;

import antan.championsparity.ChampionsParity;
import antan.championsparity.config.ChampionsConfig;
import antan.championsparity.config.ConfigManager;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.pokemon.SpeciesAdditions;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MovesetChanges {
    private static final String DATA_PATH = "/championsparity/movesets.json";

    private MovesetChanges() {
    }

    public static void register() {
        Map<String, Change> changes = load();
        SpeciesAdditions.INSTANCE.getObservable().subscribe(Priority.LOWEST, (SpeciesAdditions additions) -> apply(changes));
    }

    private static Map<String, Change> load() {
        try (InputStream stream = MovesetChanges.class.getResourceAsStream(DATA_PATH)) {
            if (stream == null) {
                throw new IllegalStateException("Missing " + DATA_PATH);
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return new Gson().fromJson(reader, new TypeToken<Map<String, Change>>() {
                });
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read " + DATA_PATH, exception);
        }
    }

    private static void apply(Map<String, Change> changes) {
        ChampionsConfig config = ConfigManager.get();
        changes.forEach((key, change) -> {
            String[] parts = key.split("#", 2);
            Species species = PokemonSpecies.getByName(parts[0]);
            if (species == null) {
                ChampionsParity.LOGGER.warn("Unknown species in moveset changes: {}", parts[0]);
                return;
            }
            String formName = parts.length > 1 ? parts[1] : null;
            List<MoveTemplate> removals = resolve(change.remove());
            List<MoveTemplate> additions = resolve(change.add());
            Set<Learnset> learnsets = Collections.newSetFromMap(new IdentityHashMap<>());
            if (formName == null) {
                learnsets.add(species.getMoves());
            }
            for (FormData form : species.getForms()) {
                if (formName == null || formName.equals(form.getName())) {
                    learnsets.add(form.getMoves());
                }
            }
            for (Learnset learnset : learnsets) {
                if (!learnset.getAllLegalMoves().isEmpty()) {
                    removals.forEach(move -> remove(learnset, move));
                    additions.forEach(move -> add(learnset, move, config.changes.addedMovesRelearnable));
                }
            }
        });
        ChampionsParity.LOGGER.info("Applied moveset changes to {} entries", changes.size());
    }

    private static List<MoveTemplate> resolve(List<String> names) {
        if (names == null) {
            return List.of();
        }
        return names.stream()
                .map(name -> {
                    MoveTemplate move = Moves.getByName(name);
                    if (move == null) {
                        ChampionsParity.LOGGER.warn("Unknown move in moveset changes: {}", name);
                    }
                    return move;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    private static void remove(Learnset learnset, MoveTemplate move) {
        learnset.getLevelUpMoves().values().forEach(moves -> moves.remove(move));
        learnset.getLevelUpMoves().values().removeIf(List::isEmpty);
        learnset.getEggMoves().remove(move);
        learnset.getTutorMoves().remove(move);
        learnset.getLegacyMoves().remove(move);
        learnset.getSpecialMoves().remove(move);
        learnset.getTmMoves().remove(move);
        learnset.getFormChangeMoves().remove(move);
        learnset.getEvolutionMoves().remove(move);
    }

    private static void add(Learnset learnset, MoveTemplate move, boolean relearnable) {
        if (!learnset.getTmMoves().contains(move)) {
            learnset.getTmMoves().add(move);
        }
        boolean learnedByLevel = learnset.getLevelUpMoves().values().stream().anyMatch(moves -> moves.contains(move));
        if (relearnable && !learnedByLevel) {
            learnset.getLevelUpMoves().computeIfAbsent(1, level -> new ArrayList<>()).add(0, move);
        }
    }

    private record Change(List<String> remove, List<String> add) {
    }
}
