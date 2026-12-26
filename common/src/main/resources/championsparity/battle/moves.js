(() => {
    if (!globalThis.championsParity.changes.moves) return;
    const {Dex} = require('./sim/dex');
    const {Pokemon} = require('./sim/pokemon');
    const dexes = [Dex, Dex.mod('cobblemon')];

    const values = {
        basePower: {
            appleacid: 90, beakblast: 120, bonerush: 30, firelash: 90, firstimpression: 100, gravapple: 90,
            infernalparade: 65, meteorassault: 170, mountaingale: 120, nightdaze: 90, psyshieldbash: 90,
            slash: 80, snipeshot: 85, spiritshackle: 90, tropkick: 85,
        },
        accuracy: {
            crabhammer: 95, frostbreath: 100, makeitrain: 95, metalsound: 100, rockslide: 95, screech: 100,
            steelwing: 100, syrupbomb: 90,
        },
        pp: {beakblast: 5, nightslash: 20, sandstorm: 5, snowscape: 5, strengthsap: 5, wish: 5},
        type: {growth: 'Grass', snaptrap: 'Steel'},
        target: {milkdrink: 'adjacentAllyOrSelf'},
    };
    const addedFlags = {
        slicing: ['direclaw', 'dragonclaw', 'shadowclaw'],
        punch: ['doubleshock'],
        sound: ['dragoncheer'],
    };
    const secondaryChances = {direclaw: 30, ironhead: 20, moonblast: 10, rockslide: 20};

    for (const dex of dexes) {
        const moves = dex.data.Moves;
        const edit = (id, apply) => {
            if (moves[id]) apply(moves[id]);
        };
        for (const [property, entries] of Object.entries(values)) {
            for (const [id, value] of Object.entries(entries)) {
                edit(id, (move) => move[property] = value);
            }
        }
        for (const [flag, ids] of Object.entries(addedFlags)) {
            for (const id of ids) edit(id, (move) => move.flags = {...move.flags, [flag]: 1});
        }
        for (const [id, chance] of Object.entries(secondaryChances)) {
            edit(id, (move) => move.secondary = {...move.secondary, chance});
        }
        edit('freezedry', (move) => move.secondary = null);
        edit('makeitrain', (move) => move.self = {boosts: {spa: -2}});
        edit('toxicthread', (move) => move.boosts = {spe: -2});
        edit('saltcure', (move) => move.condition.onResidual = function (pokemon) {
            this.damage(pokemon.baseMaxhp / (pokemon.hasType(['Water', 'Steel']) ? 8 : 16));
        });
        for (const id of ['fakeout', 'firstimpression']) {
            edit(id, (move) => move.onDisableMove = function (pokemon) {
                if (pokemon.activeMoveActions) pokemon.disableMove(id);
            });
        }
        dex.moves.moveCache?.clear();
        dex.moves.allCache = null;
    }

    if (!Pokemon.prototype.championsParityClearVolatile) {
        const clearVolatile = Pokemon.prototype.clearVolatile;
        Pokemon.prototype.championsParityClearVolatile = true;
        Pokemon.prototype.clearVolatile = function (...args) {
            clearVolatile.apply(this, args);
            this.timesAttacked = 0;
        };
    }
    console.log('[championsparity] Move rules applied');
})();
