(() => {
    if (!globalThis.championsParity.changes.items) return;
    const {Dex} = require('./sim/dex');

    for (const dex of [Dex, Dex.mod('cobblemon')]) {
        const ejectButton = dex.data.Items.ejectbutton;
        if (ejectButton) {
            ejectButton.onAfterMoveSecondary = function (target, source, move) {
                if (!source || source === target || !target.hp || !move) return;
                if (move.category === 'Status' || move.flags['futuremove']) return;
                if (!this.canSwitch(target.side) || target.forceSwitchFlag || target.beingCalledBack) return;
                if (target.isSkyDropped() || target.volatiles['commanding'] || target.volatiles['commanded']) return;
                if (this.getAllActive().some((pokemon) => pokemon.switchFlag === true)) return;
                target.switchFlag = true;
                if (!target.useItem()) target.switchFlag = false;
            };
        }
        dex.items.itemCache?.clear();
        dex.items.allCache = null;
    }
    console.log('[championsparity] Item rules applied');
})();
