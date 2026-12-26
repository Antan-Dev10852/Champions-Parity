package antan.championsparity.config;

public final class ChampionsConfig {
    public General general = new General();
    public StatusEffects statusEffects = new StatusEffects();
    public Changes changes = new Changes();
    public Debug debug = new Debug();

    void validate() {
        if (general == null) {
            general = new General();
        }
        if (statusEffects == null) {
            statusEffects = new StatusEffects();
        }
        if (changes == null) {
            changes = new Changes();
        }
        if (debug == null) {
            debug = new Debug();
        }
        statusEffects.validate();
    }

    public static final class General {
        public boolean enabled = true;
    }

    public static final class StatusEffects {
        public boolean paralysis = true;
        public double paralysisSkipPercent = 12.5;
        public boolean freeze = true;
        public double freezeThawPercent = 25.0;
        public int freezeGuaranteedThawTurn = 3;
        public boolean rest = true;
        public int restSleepTurns = 3;

        private void validate() {
            if (!Double.isFinite(paralysisSkipPercent)) {
                paralysisSkipPercent = 12.5;
            }
            paralysisSkipPercent = Math.clamp(paralysisSkipPercent, 0.0, 100.0);
            if (!Double.isFinite(freezeThawPercent)) {
                freezeThawPercent = 25.0;
            }
            freezeThawPercent = Math.clamp(freezeThawPercent, 0.0, 100.0);
            freezeGuaranteedThawTurn = Math.clamp(freezeGuaranteedThawTurn, 1, 10);
            restSleepTurns = Math.clamp(restSleepTurns, 1, 10);
        }
    }

    public static final class Changes {
        public boolean moves = true;
        public boolean abilities = true;
        public boolean items = true;
        public boolean movesets = true;
        public boolean addedMovesRelearnable = true;
    }

    public static final class Debug {
        public boolean logBattlePatch = false;
    }
}
