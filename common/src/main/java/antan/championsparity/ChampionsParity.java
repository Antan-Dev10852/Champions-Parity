package antan.championsparity;

import antan.championsparity.config.ChampionsConfig;
import antan.championsparity.config.ConfigManager;
import antan.championsparity.moveset.MovesetChanges;
import com.mojang.logging.LogUtils;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;

public final class ChampionsParity {
    public static final String MOD_ID = "championsparity";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean();

    private ChampionsParity() {
    }

    public static void init() {
        if (INITIALIZED.compareAndSet(false, true)) {
            ChampionsConfig config = ConfigManager.get();
            if (config.general.enabled && config.changes.movesets) {
                MovesetChanges.register();
            }
            LOGGER.info("Initialized {}", MOD_ID);
        }
    }
}
