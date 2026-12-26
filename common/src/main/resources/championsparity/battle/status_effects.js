(() => {
    const settings = globalThis.championsParity.statusEffects;
    const {Dex} = require('./sim/dex');
    const dexes = [Dex];
    try {
        dexes.push(Dex.mod('cobblemon'));
    } catch (error) {
        console.log('[championsparity] No cobblemon dex, patching the base dex only: ' + error);
    }

    const patched = new Set();
    const patch = (entry, apply) => {
        if (!entry || patched.has(entry)) return;
        patched.add(entry);
        apply(entry);
    };
    const chance = (battle, percent) => battle.randomChance(Math.round(percent * 10), 1000);

    const patchParalysis = (condition) => {
        condition.onBeforeMove = function (pokemon) {
            if (chance(this, settings.paralysisSkipPercent)) {
                this.add('cant', pokemon, 'par');
                return false;
            }
        };
    };

    const patchFreeze = (condition) => {
        const onStart = condition.onStart;
        condition.onStart = function (...args) {
            const result = onStart?.apply(this, args);
            this.effectState.time = settings.freezeGuaranteedThawTurn;
            return result;
        };
        condition.onBeforeMove = function (pokemon, target, move) {
            if (move.flags['defrost'] && !(move.id === 'burnup' && !pokemon.hasType('Fire'))) return;
            pokemon.statusState.time--;
            if (pokemon.statusState.time <= 0 || chance(this, settings.freezeThawPercent)) {
                pokemon.cureStatus();
                return;
            }
            this.add('cant', pokemon, 'frz');
            return false;
        };
    };

    const patchRest = (move) => {
        const onHit = move.onHit;
        move.onHit = function (target, ...args) {
            const result = onHit.call(this, target, ...args);
            if (result !== false && result !== null && target.status === 'slp') {
                target.statusState.time = settings.restSleepTurns + 1;
                target.statusState.startTime = settings.restSleepTurns + 1;
            }
            return result;
        };
    };

    for (const dex of dexes) {
        if (settings.paralysis) patch(dex.data.Conditions.par, patchParalysis);
        if (settings.freeze) patch(dex.data.Conditions.frz, patchFreeze);
        if (settings.rest) patch(dex.data.Moves.rest, patchRest);
        dex.conditions.conditionCache?.clear();
        dex.moves.moveCache?.clear();
    }
    console.log('[championsparity] Status effect rules applied');
})();
