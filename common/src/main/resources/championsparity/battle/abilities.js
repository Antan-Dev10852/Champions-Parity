(() => {
    if (!globalThis.championsParity.changes.abilities) return;
    const {Dex} = require('./sim/dex');
    const protections = [
        'protect', 'spikyshield', 'kingsshield', 'banefulbunker', 'silktrap', 'obstruct', 'burningbulwark', 'maxguard',
    ];
    const isGuarded = (target, move) => protections.some((id) => target.volatiles[id]) ||
        !!target.side.sideConditions['matblock'] ||
        (!!target.side.sideConditions['quickguard'] && move.priority > 0.1) ||
        (!!target.side.sideConditions['wideguard'] && ['allAdjacent', 'allAdjacentFoes'].includes(move.target));

    for (const dex of [Dex, Dex.mod('cobblemon')]) {
        const abilities = dex.data.Abilities;
        const edit = (id, apply) => {
            if (abilities[id]) apply(abilities[id]);
        };
        edit('unseenfist', (ability) => ability.onModifyDamage = function (damage, source, target, move) {
            if (move.flags['contact'] && isGuarded(target, move)) return this.chainModify(0.25);
        });
        edit('healer', (ability) => ability.onResidual = function (pokemon) {
            for (const ally of pokemon.adjacentAllies()) {
                if (ally.status && this.randomChance(1, 2)) {
                    this.add('-activate', pokemon, 'ability: Healer');
                    ally.cureStatus();
                }
            }
        });
        edit('runaway', (ability) => {
            ability.onTrapPokemonPriority = -10;
            ability.onTrapPokemon = function (pokemon) {
                pokemon.trapped = false;
            };
            ability.onMaybeTrapPokemonPriority = -10;
            ability.onMaybeTrapPokemon = function (pokemon) {
                pokemon.maybeTrapped = false;
            };
        });
        edit('flashfire', (ability) => {
            delete ability.onEnd;
            const boost = function (stat, attacker, defender, move) {
                if (move.type === 'Fire') return this.chainModify(1.5);
            };
            ability.condition.onModifyAtk = boost;
            ability.condition.onModifySpA = boost;
        });
        edit('stalwart', (ability) => ability.onModifyMove = function (move) {
            move.tracksTarget = move.target !== 'scripted';
            move.flags = {...move.flags, bypasssub: 1};
        });
        edit('toxicboost', (ability) => ability.onBasePower = function (basePower, attacker, defender, move) {
            if ((attacker.status === 'psn' || attacker.status === 'tox') && move.category === 'Physical') {
                return this.chainModify(2);
            }
        });
        dex.abilities.abilityCache?.clear();
        dex.abilities.allCache = null;
    }
    console.log('[championsparity] Ability rules applied');
})();
