package antan.championsparity.fabric;

import antan.championsparity.ChampionsParity;
import net.fabricmc.api.ModInitializer;

public final class ChampionsParityFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ChampionsParity.init();
    }
}
